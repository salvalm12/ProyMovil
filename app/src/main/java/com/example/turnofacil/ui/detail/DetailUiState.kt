package com.example.turnofacil.ui.detail

/** Estado de UI para la pantalla de detalle de una cita. */

import com.example.turnofacil.domain.model.Appointment

/** Mensajes de una sola vez (Snackbar); la pantalla los traduce con stringResource. */
enum class MensajeDetalle { CONFIRMADA, CANCELADA, REPROGRAMADA, HORARIO_OCUPADO, FUERA_HORARIO, ERROR }

data class DetailUiState(
    val cita: Appointment? = null,
    val precioBase: Double = 0.0,
    val precioAdicionales: Double = 0.0,
    val precioTotal: Double = 0.0,
    val isLoading: Boolean = true,
    /** true cuando ya se consultó Room y la cita no existe. */
    val noEncontrada: Boolean = false,
    val mensaje: MensajeDetalle? = null,
    val mostrarDialogoReprogramar: Boolean = false,
)
