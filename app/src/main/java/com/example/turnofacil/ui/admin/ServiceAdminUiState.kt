package com.example.turnofacil.ui.admin

/** Estado de UI para la pantalla de administración de servicios. */

import com.example.turnofacil.domain.model.Service

/** Mensajes de una sola vez; la pantalla los traduce con stringResource. */
enum class MensajeAdmin { NOMBRE_VACIO, PRECIO_INVALIDO, DURACION_INVALIDA, GUARDADO, DADO_DE_BAJA }

data class ServiceAdminUiState(
    /** Todos los servicios, activos e inactivos (los inactivos se pueden reactivar al editarlos). */
    val servicios: List<Service> = emptyList(),
    val isLoading: Boolean = true,
    val servicioEditando: Service? = null,
    val mostrarDialogoServicio: Boolean = false,
    val servicioParaBajaLogica: Service? = null,
    val mostrarDialogoBajaLogica: Boolean = false,
    val mensaje: MensajeAdmin? = null,
)
