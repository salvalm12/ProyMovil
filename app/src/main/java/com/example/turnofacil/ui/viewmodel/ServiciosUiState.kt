package com.example.turnofacil.ui.viewmodel

/** Estado de UI para la lista de servicios. */

import com.example.turnofacil.domain.model.Service

data class ServiciosUiState(
    val servicios: List<Service> = emptyList(),
    val cargando: Boolean = true,
    /** true si falló la lectura; la pantalla muestra R.string.servicios_error_cargar. */
    val hayError: Boolean = false,
)
