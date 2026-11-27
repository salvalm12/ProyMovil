package com.example.turnofacil.ui.viewmodel

/** Modelos y contratos provisionales de soporte para ViewModels. */

import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.Service
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

data class Adicional(
    val nombre: String,
    val precio: Double,
)

interface ServicioRepositorio {
    fun observarServicios(): Flow<List<Service>>
    fun observarAdicionales(): Flow<List<Adicional>>
    suspend fun obtenerServicio(id: String): Service?

    fun observarTodosServicios(): Flow<List<Service>> = observarServicios()

    suspend fun guardarServicio(servicio: Service): String = servicio.id.toString()

    suspend fun eliminarServicio(id: String): Boolean = false
}

sealed interface ResultadoAgendar {
    data object Exito : ResultadoAgendar
    data object HorarioOcupado : ResultadoAgendar
}

interface CitaRepositorio {
    suspend fun horarioOcupado(fecha: String, hora: String): Boolean
    suspend fun agendar(cita: Appointment): ResultadoAgendar

    fun observarCitas(fecha: String): Flow<List<Appointment>> = flowOf(emptyList())

    fun observarCita(id: String): Flow<Appointment?> = flowOf(null)

    suspend fun confirmar(id: String): Boolean = false
    suspend fun cancelar(id: String): Boolean = false
}
