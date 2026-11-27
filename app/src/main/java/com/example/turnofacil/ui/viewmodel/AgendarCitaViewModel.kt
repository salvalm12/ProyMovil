package com.example.turnofacil.ui.viewmodel

/** ViewModel que administra el proceso y validación al agendar citas. */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turnofacil.data.repository.AppointmentRepository
import com.example.turnofacil.data.repository.ServiceRepository
import com.example.turnofacil.domain.model.Addon
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Service
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class AgendarCitaViewModel(
    private val serviceRepository: ServiceRepository,
    private val appointmentRepository: AppointmentRepository,
    servicioIdInicial: String? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AgendarCitaUiState(cargando = true))
    val uiState: StateFlow<AgendarCitaUiState> = _uiState.asStateFlow()

    init {
        cargarDatos(servicioIdInicial)
    }

    private fun cargarDatos(servicioIdInicial: String?) {
        viewModelScope.launch {
            combine(
                serviceRepository.observeActive(),
                serviceRepository.observeAddons()
            ) { servicios, addonsDomain ->
                val adicionales = addonsDomain.map { Adicional(it.name, it.price) }
                val activos = servicios.filter { it.active }
                val seleccionado = if (!servicioIdInicial.isNullOrEmpty()) {
                    activos.firstOrNull { it.id.toString() == servicioIdInicial } ?: activos.firstOrNull()
                } else {
                    activos.firstOrNull()
                }
                activos to (adicionales to seleccionado)
            }.collect { (servicios, adicionalesYSeleccionado) ->
                val (adicionales, seleccionado) = adicionalesYSeleccionado
                _uiState.update { actual ->
                    actual.copy(
                        serviciosDisponibles = servicios,
                        adicionalesDisponibles = adicionales,
                        servicioSeleccionado = actual.servicioSeleccionado ?: seleccionado,
                        cargando = false
                    )
                }
            }
        }
    }

    fun onNombreChange(nuevoNombre: String) {
        _uiState.update { it.copy(nombreCliente = nuevoNombre, errorNombreVacio = false) }
    }

    fun onServicioChange(servicio: Service) {
        _uiState.update { it.copy(servicioSeleccionado = servicio) }
    }

    fun onTipoAtencionChange(tipo: AttentionType) {
        _uiState.update { it.copy(tipoAtencion = tipo) }
    }

    fun onAdicionalToggle(adicional: Adicional) {
        _uiState.update { actual ->
            val seleccionados = actual.adicionalesSeleccionados.toMutableSet()
            if (seleccionados.contains(adicional)) {
                seleccionados.remove(adicional)
            } else {
                seleccionados.add(adicional)
            }
            actual.copy(adicionalesSeleccionados = seleccionados)
        }
    }

    fun onHoraChange(nuevaHora: String) {
        _uiState.update {
            it.copy(
                hora = nuevaHora,
                errorHoraFueraHorario = false,
                errorHorarioOcupado = false
            )
        }
    }

    fun enviar() {
        val estadoActual = _uiState.value

        val nombreVacio = estadoActual.nombreCliente.trim().isEmpty()
        val horaValida = estaEnHorarioAtencion(
            hora = estadoActual.hora,
            apertura = estadoActual.horaApertura,
            cierre = estadoActual.horaCierre
        )

        if (nombreVacio || !horaValida) {
            _uiState.update {
                it.copy(
                    errorNombreVacio = nombreVacio,
                    errorHoraFueraHorario = !horaValida
                )
            }
            return
        }

        val servicio = estadoActual.servicioSeleccionado ?: return

        _uiState.update { it.copy(guardando = true, errorHorarioOcupado = false) }

        viewModelScope.launch {
            val date = try {
                if (estadoActual.fecha.equals("Hoy", ignoreCase = true)) LocalDate.now()
                else LocalDate.parse(estadoActual.fecha)
            } catch (e: Exception) {
                LocalDate.now()
            }
            val time = try { LocalTime.parse(estadoActual.hora) } catch (e: Exception) { LocalTime.of(10, 0) }

            val addonList = serviceRepository.observeAddons().first()
            val selectedAddonIds = addonList.filter { addon ->
                estadoActual.adicionalesSeleccionados.any { it.nombre == addon.name }
            }.map { it.id }.toSet()

            val res = appointmentRepository.book(
                serviceId = servicio.id,
                customerName = estadoActual.nombreCliente.trim(),
                attentionType = estadoActual.tipoAtencion,
                addonIds = selectedAddonIds,
                date = date,
                time = time
            )

            when (res) {
                is Result.Success -> {
                    _uiState.update { it.copy(guardando = false, guardadoExitoso = true) }
                }
                is Result.Failure -> {
                    _uiState.update { it.copy(guardando = false, errorHorarioOcupado = true) }
                }
            }
        }
    }

    private fun estaEnHorarioAtencion(hora: String, apertura: String, cierre: String): Boolean {
        return try {
            val target = LocalTime.parse(hora)
            val open = LocalTime.parse(apertura)
            val close = LocalTime.parse(cierre)
            !target.isBefore(open) && !target.isAfter(close)
        } catch (e: Exception) {
            true
        }
    }
}
