package com.example.turnofacil.ui.viewmodel

/** ViewModel que administra el proceso y validación al agendar citas. */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turnofacil.data.repository.AppointmentRepository
import com.example.turnofacil.data.repository.ServiceRepository
import com.example.turnofacil.data.repository.SettingsRepository
import com.example.turnofacil.domain.model.AppError
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Service
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class AgendarCitaViewModel(
    private val serviceRepository: ServiceRepository,
    private val appointmentRepository: AppointmentRepository,
    private val settingsRepository: SettingsRepository,
    servicioIdInicial: Long? = null,
    /** Nombre del usuario CLIENTE con sesión; null si quien agenda es empleado o admin. */
    nombreFijo: String? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AgendarCitaUiState(
            cargando = true,
            nombreCliente = nombreFijo.orEmpty(),
            nombreEditable = nombreFijo == null,
        )
    )
    val uiState: StateFlow<AgendarCitaUiState> = _uiState.asStateFlow()

    init {
        cargarDatos(servicioIdInicial)
        observarHorario()
    }

    private fun cargarDatos(servicioIdInicial: Long?) {
        viewModelScope.launch {
            combine(
                serviceRepository.observeActive(),
                serviceRepository.observeAddons()
            ) { servicios, addons ->
                servicios.filter { it.active } to addons.map { Adicional(it.id, it.name, it.price) }
            }.collect { (activos, adicionales) ->
                _uiState.update { actual ->
                    val preseleccion = activos.firstOrNull { it.id == servicioIdInicial } ?: activos.firstOrNull()
                    actual.copy(
                        serviciosDisponibles = activos,
                        adicionalesDisponibles = adicionales,
                        servicioSeleccionado = actual.servicioSeleccionado ?: preseleccion,
                        cargando = false
                    )
                }
            }
        }
    }

    private fun observarHorario() {
        viewModelScope.launch {
            settingsRepository.observeHours().collect { horario ->
                _uiState.update { it.copy(horaApertura = horario.open, horaCierre = horario.close) }
            }
        }
    }

    fun onNombreChange(nuevoNombre: String) {
        if (!_uiState.value.nombreEditable) return
        _uiState.update { it.copy(nombreCliente = nuevoNombre, errorNombreVacio = false) }
    }

    fun onServicioChange(servicio: Service) {
        _uiState.update { it.copy(servicioSeleccionado = servicio, errorGeneral = false) }
    }

    fun onTipoAtencionChange(tipo: AttentionType) {
        _uiState.update { it.copy(tipoAtencion = tipo) }
    }

    fun onAdicionalToggle(adicional: Adicional) {
        _uiState.update { actual ->
            val seleccionados = actual.adicionalesSeleccionados.toMutableSet()
            if (!seleccionados.remove(adicional)) seleccionados.add(adicional)
            actual.copy(adicionalesSeleccionados = seleccionados)
        }
    }

    fun onFechaChange(nuevaFecha: LocalDate) {
        _uiState.update {
            it.copy(fecha = nuevaFecha, errorFechaPasada = false, errorHorarioOcupado = false)
        }
    }

    fun onHoraChange(nuevaHora: LocalTime) {
        _uiState.update {
            it.copy(
                hora = nuevaHora,
                errorHoraVacia = false,
                errorHoraFueraHorario = false,
                errorFechaPasada = false,
                errorHorarioOcupado = false
            )
        }
    }

    /**
     * Valida el formulario y guarda la cita. Si todo sale bien, [AgendarCitaUiState.guardadoExitoso]
     * pasa a true y la pantalla navega; si no, se prende el error correspondiente y el usuario
     * se queda en el formulario para corregirlo.
     */
    fun enviar() {
        val estado = _uiState.value
        if (estado.guardando) return

        val hora = estado.hora
        val nombreVacio = estado.nombreCliente.isBlank()
        val horaVacia = hora == null
        val fueraDeHorario = hora != null &&
            (hora.isBefore(estado.horaApertura) || hora.isAfter(estado.horaCierre))
        val enElPasado = hora != null && LocalDateTime.of(estado.fecha, hora).isBefore(LocalDateTime.now())
        val servicio = estado.servicioSeleccionado

        if (nombreVacio || horaVacia || fueraDeHorario || enElPasado || servicio == null) {
            _uiState.update {
                it.copy(
                    errorNombreVacio = nombreVacio,
                    errorHoraVacia = horaVacia,
                    errorHoraFueraHorario = fueraDeHorario,
                    errorFechaPasada = enElPasado,
                    errorGeneral = servicio == null
                )
            }
            return
        }

        _uiState.update { it.copy(guardando = true, errorHorarioOcupado = false, errorGeneral = false) }

        viewModelScope.launch {
            val resultado = appointmentRepository.book(
                serviceId = servicio.id,
                customerName = estado.nombreCliente.trim(),
                attentionType = estado.tipoAtencion,
                addonIds = estado.adicionalesSeleccionados.map { it.id }.toSet(),
                date = estado.fecha,
                time = hora!!
            )

            _uiState.update {
                when (resultado) {
                    is Result.Success -> it.copy(guardando = false, guardadoExitoso = true)
                    is Result.Failure -> when (resultado.error) {
                        AppError.SLOT_TAKEN -> it.copy(guardando = false, errorHorarioOcupado = true)
                        AppError.OUTSIDE_HOURS -> it.copy(guardando = false, errorHoraFueraHorario = true)
                        AppError.INVALID_NAME -> it.copy(guardando = false, errorNombreVacio = true)
                        else -> it.copy(guardando = false, errorGeneral = true)
                    }
                }
            }
        }
    }
}
