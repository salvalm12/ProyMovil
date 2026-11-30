package com.example.turnofacil.ui.detail

/** ViewModel que observa una cita y ejecuta Confirmar, Cancelar y Reprogramar. */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turnofacil.data.repository.AppointmentRepository
import com.example.turnofacil.domain.model.AppError
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class DetailViewModel(
    private val citaId: Long,
    private val appointmentRepository: AppointmentRepository,
    /** Si no es null (rol CLIENTE), solo se muestra la cita si pertenece a este usuario. */
    private val soloDelUsuario: Long? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        // Observa la cita en Room: cualquier cambio (confirmar, cancelar, sync) se refleja solo.
        viewModelScope.launch {
            appointmentRepository.observe(citaId).collect { encontrada ->
                val cita = encontrada?.takeIf { soloDelUsuario == null || it.userId == soloDelUsuario }
                _uiState.update {
                    if (cita == null) {
                        it.copy(cita = null, isLoading = false, noEncontrada = true)
                    } else {
                        it.copy(
                            cita = cita,
                            precioBase = cita.service.price,
                            precioAdicionales = cita.addons.sumOf { addon -> addon.price },
                            precioTotal = cita.totalPrice,
                            isLoading = false,
                            noEncontrada = false,
                        )
                    }
                }
            }
        }
    }

    fun confirmarCita() {
        viewModelScope.launch {
            val res = appointmentRepository.updateStatus(citaId, AppointmentStatus.CONFIRMED)
            mostrar(if (res is Result.Success) MensajeDetalle.CONFIRMADA else MensajeDetalle.ERROR)
        }
    }

    fun cancelarCita() {
        viewModelScope.launch {
            val res = appointmentRepository.cancel(citaId)
            mostrar(if (res is Result.Success) MensajeDetalle.CANCELADA else MensajeDetalle.ERROR)
        }
    }

    fun abrirDialogoReprogramar() {
        _uiState.update { it.copy(mostrarDialogoReprogramar = true) }
    }

    fun cerrarDialogoReprogramar() {
        _uiState.update { it.copy(mostrarDialogoReprogramar = false) }
    }

    fun reprogramarCita(nuevaFecha: LocalDate, nuevaHora: LocalTime) {
        viewModelScope.launch {
            when (val res = appointmentRepository.reschedule(citaId, nuevaFecha, nuevaHora)) {
                is Result.Success -> {
                    cerrarDialogoReprogramar()
                    mostrar(MensajeDetalle.REPROGRAMADA)
                }
                is Result.Failure -> mostrar(
                    when (res.error) {
                        AppError.SLOT_TAKEN -> MensajeDetalle.HORARIO_OCUPADO
                        AppError.OUTSIDE_HOURS -> MensajeDetalle.FUERA_HORARIO
                        else -> MensajeDetalle.ERROR
                    }
                )
            }
        }
    }

    private fun mostrar(mensaje: MensajeDetalle) {
        _uiState.update { it.copy(mensaje = mensaje) }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
