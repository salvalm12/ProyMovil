package com.example.turnofacil.ui.agenda

import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus

data class AgendaUiState(
    val citas: List<Appointment> = emptyList(),
    val fechaFiltro: String = "Hoy",
    val estadoFiltro: AppointmentStatus? = null,
    val estaSincronizado: Boolean = true,
    val isLoading: Boolean = false,
    val mensajeError: String? = null,
)
