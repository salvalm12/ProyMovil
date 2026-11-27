package com.example.turnofacil.ui.settings

/** Estado de UI para la pantalla de configuración y ajustes. */

data class SettingsUiState(
    val idioma: String = "sistema",
    val horaApertura: String = "09:00",
    val horaCierre: String = "19:00",
    val syncAutomatica: Boolean = true,
    val ultimaSincronizacion: String = "Hoy, 09:30 a. m.",
    val ultimaSyncMs: Long? = null,
    val mensajeExito: String? = null,
)
