package com.example.turnofacil.ui.settings

/** Estado de UI para la pantalla de configuración y ajustes. */

import java.time.LocalTime

data class SettingsUiState(
    val idioma: String = "sistema",
    val horaApertura: LocalTime = LocalTime.of(9, 0),
    val horaCierre: LocalTime = LocalTime.of(18, 0),
    val syncAutomatica: Boolean = true,
    /** Epoch ms de la última sincronización exitosa; null = nunca. */
    val ultimaSyncMs: Long? = null,
    val mensaje: MensajeSettings? = null,
)

enum class MensajeSettings { HORARIO_GUARDADO, HORARIO_INVALIDO, SINCRONIZACION_SOLICITADA }
