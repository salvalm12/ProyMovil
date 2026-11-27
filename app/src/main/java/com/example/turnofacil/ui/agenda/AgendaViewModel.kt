package com.example.turnofacil.ui.agenda

/** ViewModel que gestiona la agenda de citas y filtrado temporal. */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turnofacil.data.fake.FakeAppointmentRepository
import com.example.turnofacil.data.repository.AppointmentRepository
import com.example.turnofacil.domain.model.AppointmentStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class AgendaViewModel(
    private val appointmentRepository: AppointmentRepository = FakeAppointmentRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AgendaUiState())
    val uiState: StateFlow<AgendaUiState> = _uiState.asStateFlow()

    init {
        observarAgenda()
    }

    private fun observarAgenda() {
        viewModelScope.launch {
            val date = LocalDate.now()
            appointmentRepository.observeByDate(date).collect { todasLasCitas ->
                val filtroEstado = _uiState.value.estadoFiltro
                val citasFiltradas = todasLasCitas
                    .filter { cita -> filtroEstado == null || cita.status == filtroEstado }
                    .sortedBy { it.time }

                _uiState.update { current ->
                    current.copy(
                        citas = citasFiltradas,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun filtrarPorEstado(estado: AppointmentStatus?) {
        _uiState.update { it.copy(estadoFiltro = estado) }
        observarAgenda()
    }

    fun seleccionarFecha(fecha: String) {
        _uiState.update { it.copy(fechaFiltro = fecha) }
        observarAgenda()
    }

    fun confirmarCita(citaId: String) {
        viewModelScope.launch {
            val idLong = citaId.toLongOrNull() ?: return@launch
            appointmentRepository.updateStatus(idLong, AppointmentStatus.CONFIRMED)
        }
    }

    fun cancelarCita(citaId: String) {
        viewModelScope.launch {
            val idLong = citaId.toLongOrNull() ?: return@launch
            appointmentRepository.cancel(idLong)
        }
    }
}
