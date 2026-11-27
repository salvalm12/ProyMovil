package com.example.turnofacil.ui.admin

/** Estado de UI para la pantalla de administración de servicios. */

import com.example.turnofacil.domain.model.Service

data class ServiceAdminUiState(
    val servicios: List<Service> = emptyList(),
    val isLoading: Boolean = false,
    val servicioEditando: Service? = null,
    val mostrarDialogoServicio: Boolean = false,
    val servicioParaBajaLogica: Service? = null,
    val mostrarDialogoBajaLogica: Boolean = false,
    val mensajeError: String? = null,
    val mensajeExito: String? = null,
)
