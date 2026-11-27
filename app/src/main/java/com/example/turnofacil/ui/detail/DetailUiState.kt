package com.example.turnofacil.ui.detail

/** Estado de UI para la pantalla de detalle de una cita. */

import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.Service

data class DetailUiState(
    val cita: Appointment? = null,
    val servicio: Service? = null,
    val precioBase: Double = 0.0,
    val precioAdicionales: Double = 0.0,
    val precioTotal: Double = 0.0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val mensajeExito: String? = null,
    val mostrarDialogoReprogramar: Boolean = false,
)
