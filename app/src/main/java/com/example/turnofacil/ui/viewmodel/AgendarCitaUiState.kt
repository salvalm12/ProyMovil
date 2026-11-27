package com.example.turnofacil.ui.viewmodel

/** Estado de UI para el flujo de agendamiento de citas. */

import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.Service

data class AgendarCitaUiState(
    val serviciosDisponibles: List<Service> = emptyList(),
    val adicionalesDisponibles: List<Adicional> = emptyList(),
    val servicioSeleccionado: Service? = null,
    val nombreCliente: String = "",
    val tipoAtencion: AttentionType = AttentionType.IN_STORE,
    val adicionalesSeleccionados: Set<Adicional> = emptySet(),
    val hora: String = "",
    val fecha: String = "Hoy",
    val horaApertura: String = "09:00",
    val horaCierre: String = "18:00",
    val errorNombreVacio: Boolean = false,
    val errorHoraFueraHorario: Boolean = false,
    val errorHorarioOcupado: Boolean = false,
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val guardadoExitoso: Boolean = false,
    val errorGeneral: String? = null,
) {
    val total: Double
        get() {
            val precioServicio = servicioSeleccionado?.price ?: 0.0
            val precioAdicionales = adicionalesSeleccionados.sumOf { it.precio }
            return precioServicio + precioAdicionales
        }
}
