package com.example.turnofacil.ui.detail

/** ViewModel que gestiona la carga y acciones sobre el detalle de una cita. */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turnofacil.data.fake.FakeAppointmentRepository
import com.example.turnofacil.data.fake.FakeServiceRepository
import com.example.turnofacil.data.repository.AppointmentRepository
import com.example.turnofacil.data.repository.ServiceRepository
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class DetailViewModel(
    private val citaId: String,
    private val appointmentRepository: AppointmentRepository = FakeAppointmentRepository(),
    private val serviceRepository: ServiceRepository = FakeServiceRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        cargarCita()
    }

    fun cargarCita() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val idLong = citaId.toLongOrNull() ?: 1L
            val cita = appointmentRepository.observe(idLong).first()
            if (cita != null) {
                val precioBase = cita.service.price
                val precioAdicionales = cita.addons.sumOf { it.price }
                val precioTotal = cita.totalPrice

                _uiState.update {
                    it.copy(
                        cita = cita,
                        servicio = cita.service,
                        precioBase = precioBase,
                        precioAdicionales = precioAdicionales,
                        precioTotal = precioTotal,
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false, error = "Cita no encontrada") }
            }
        }
    }

    fun confirmarCita() {
        viewModelScope.launch {
            val idLong = citaId.toLongOrNull() ?: 1L
            val res = appointmentRepository.updateStatus(idLong, AppointmentStatus.CONFIRMED)
            if (res is Result.Success) {
                cargarCita()
                _uiState.update { it.copy(mensajeExito = "detail_exito_confirmada") }
            }
        }
    }

    fun cancelarCita() {
        viewModelScope.launch {
            val idLong = citaId.toLongOrNull() ?: 1L
            val res = appointmentRepository.cancel(idLong)
            if (res is Result.Success) {
                cargarCita()
                _uiState.update { it.copy(mensajeExito = "detail_exito_cancelada") }
            }
        }
    }

    fun abrirDialogoReprogramar() {
        _uiState.update { it.copy(mostrarDialogoReprogramar = true) }
    }

    fun cerrarDialogoReprogramar() {
        _uiState.update { it.copy(mostrarDialogoReprogramar = false) }
    }

    fun reprogramarCita(nuevaFecha: String, nuevaHora: String) {
        viewModelScope.launch {
            val idLong = citaId.toLongOrNull() ?: 1L
            val date = try {
                if (nuevaFecha.equals("Hoy", ignoreCase = true)) LocalDate.now()
                else LocalDate.parse(nuevaFecha)
            } catch (e: Exception) {
                LocalDate.now()
            }
            val time = try { LocalTime.parse(nuevaHora) } catch (e: Exception) { LocalTime.of(10, 0) }

            val res = appointmentRepository.reschedule(idLong, date, time)
            if (res is Result.Success) {
                cerrarDialogoReprogramar()
                cargarCita()
                _uiState.update { it.copy(mensajeExito = "detail_exito_reprogramada") }
            } else if (res is Result.Failure) {
                _uiState.update { it.copy(error = res.error.name) }
            }
        }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(error = null, mensajeExito = null) }
    }
}
