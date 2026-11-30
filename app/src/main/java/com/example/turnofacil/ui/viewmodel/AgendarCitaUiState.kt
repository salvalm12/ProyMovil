package com.example.turnofacil.ui.viewmodel

/** Estado de UI para el flujo de agendamiento de citas. */

import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.Service
import java.time.LocalDate
import java.time.LocalTime

/** Adicional tal como lo muestra el formulario (Checkbox). */
data class Adicional(
    val id: Long,
    val nombre: String,
    val precio: Double,
)

data class AgendarCitaUiState(
    val serviciosDisponibles: List<Service> = emptyList(),
    val adicionalesDisponibles: List<Adicional> = emptyList(),
    val servicioSeleccionado: Service? = null,
    val nombreCliente: String = "",
    /** false para el rol CLIENTE: la cita siempre va a su nombre. */
    val nombreEditable: Boolean = true,
    val tipoAtencion: AttentionType = AttentionType.IN_STORE,
    val adicionalesSeleccionados: Set<Adicional> = emptySet(),
    val fecha: LocalDate = LocalDate.now(),
    /** null = el usuario aún no elige hora. */
    val hora: LocalTime? = null,
    /** Vienen de Configuración (SettingsRepository.observeHours). */
    val horaApertura: LocalTime = LocalTime.of(9, 0),
    val horaCierre: LocalTime = LocalTime.of(18, 0),
    val errorNombreVacio: Boolean = false,
    val errorHoraVacia: Boolean = false,
    val errorHoraFueraHorario: Boolean = false,
    val errorFechaPasada: Boolean = false,
    val errorHorarioOcupado: Boolean = false,
    val errorGeneral: Boolean = false,
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    /** Cuando pasa a true, la pantalla navega a la Agenda. */
    val guardadoExitoso: Boolean = false,
) {
    val total: Double
        get() {
            val precioServicio = servicioSeleccionado?.price ?: 0.0
            val precioAdicionales = adicionalesSeleccionados.sumOf { it.precio }
            return precioServicio + precioAdicionales
        }
}
