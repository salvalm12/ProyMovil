package com.example.turnofacil.ui.agenda

/** ViewModel que gestiona la agenda de citas: fecha, filtro por estado y estado de sincronización. */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turnofacil.data.repository.AppointmentRepository
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * @param isOnline flujo de conectividad (ConnectivityObserver.isConnected en la app real).
 * @param usuarioId si no es null, modo "Mis citas": solo las citas de ese usuario (rol CLIENTE).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AgendaViewModel(
    private val appointmentRepository: AppointmentRepository,
    isOnline: Flow<Boolean>,
    private val usuarioId: Long? = null,
) : ViewModel() {

    private val fecha = MutableStateFlow(LocalDate.now())
    private val filtro = MutableStateFlow<AppointmentStatus?>(null)

    // Cada vez que cambia la fecha se cancela la consulta anterior (flatMapLatest)
    // y se observa la nueva directamente desde Room.
    private val citasDelDia: Flow<List<Appointment>> =
        if (usuarioId != null) appointmentRepository.observeByUser(usuarioId)
        else fecha.flatMapLatest { appointmentRepository.observeByDate(it) }

    val uiState: StateFlow<AgendaUiState> = combine(
        citasDelDia,
        fecha,
        filtro,
        isOnline,
        appointmentRepository.observePendingSyncCount(),
    ) { citas, dia, estado, online, pendientes ->
        AgendaUiState(
            citas = citas
                .filter { estado == null || it.status == estado }
                .sortedWith(compareBy({ it.date }, { it.time })),
            fecha = dia,
            estadoFiltro = estado,
            conectado = online,
            cambiosPendientes = pendientes,
            isLoading = false,
            modoMisCitas = usuarioId != null,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AgendaUiState())

    fun filtrarPorEstado(estado: AppointmentStatus?) {
        filtro.value = estado
    }

    fun seleccionarFecha(nuevaFecha: LocalDate) {
        fecha.value = nuevaFecha
    }

    fun diaAnterior() {
        fecha.value = fecha.value.minusDays(1)
    }

    fun diaSiguiente() {
        fecha.value = fecha.value.plusDays(1)
    }

    fun confirmarCita(citaId: Long) {
        viewModelScope.launch {
            appointmentRepository.updateStatus(citaId, AppointmentStatus.CONFIRMED)
        }
    }

    fun cancelarCita(citaId: Long) {
        viewModelScope.launch {
            appointmentRepository.cancel(citaId)
        }
    }
}
