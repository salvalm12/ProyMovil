package com.example.turnofacil.ui.agenda

/** Estado de UI para la pantalla de agenda diaria de citas. */

import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import java.time.LocalDate

data class AgendaUiState(
    /** Citas de [fecha], ya filtradas por [estadoFiltro] y ordenadas por hora. */
    val citas: List<Appointment> = emptyList(),
    val fecha: LocalDate = LocalDate.now(),
    val estadoFiltro: AppointmentStatus? = null,
    /** Hay red (ConnectivityObserver). */
    val conectado: Boolean = true,
    /** Cambios locales que faltan por subir al servidor. */
    val cambiosPendientes: Int = 0,
    val isLoading: Boolean = true,
    /** true en "Mis citas" (CLIENTE): se listan todas sus citas, sin selector de día. */
    val modoMisCitas: Boolean = false,
)
