package com.example.turnofacil.ui.viewmodel

/** Repositorios de demostración y utilidades para datos locales. */

import com.example.turnofacil.data.demo.DatosDemo
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.Service
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime

class ServicioRepositorioDemo : ServicioRepositorio {
    private val _servicios = MutableStateFlow(DatosDemo.servicios)
    private val _adicionales = MutableStateFlow(
        DatosDemo.adicionales.map { Adicional(it.name, it.price) },
    )

    override fun observarServicios(): Flow<List<Service>> = _servicios.asStateFlow()

    override fun observarAdicionales(): Flow<List<Adicional>> = _adicionales.asStateFlow()

    override suspend fun obtenerServicio(id: String): Service? {
        val idLong = id.toLongOrNull() ?: return null
        return _servicios.value.firstOrNull { it.id == idLong }
    }

    override fun observarTodosServicios(): Flow<List<Service>> = _servicios.asStateFlow()

    override suspend fun guardarServicio(servicio: Service): String {
        val nextId = if (servicio.id > 0) servicio.id else (_servicios.value.maxOfOrNull { it.id } ?: 0) + 1
        val nuevo = servicio.copy(id = nextId)
        val indice = _servicios.value.indexOfFirst { it.id == nextId }
        _servicios.value = if (indice >= 0) {
            _servicios.value.toMutableList().also { it[indice] = nuevo }
        } else {
            _servicios.value + nuevo
        }
        return nextId.toString()
    }

    override suspend fun eliminarServicio(id: String): Boolean {
        val idLong = id.toLongOrNull() ?: return false
        val indice = _servicios.value.indexOfFirst { it.id == idLong }
        if (indice < 0) return false
        _servicios.value = _servicios.value.toMutableList().also {
            it[indice] = it[indice].copy(active = false)
        }
        return true
    }
}

class CitaRepositorioDemo : CitaRepositorio {
    private val _citas = MutableStateFlow(DatosDemo.citas)

    override suspend fun horarioOcupado(fecha: String, hora: String): Boolean {
        val date = try { if (fecha.equals("Hoy", ignoreCase = true)) LocalDate.now() else LocalDate.parse(fecha) } catch (e: Exception) { LocalDate.now() }
        val time = try { LocalTime.parse(hora) } catch (e: Exception) { return false }
        return _citas.value.any { cita ->
            cita.date == date &&
                cita.time == time &&
                (cita.status == AppointmentStatus.PENDING || cita.status == AppointmentStatus.CONFIRMED)
        }
    }

    override suspend fun agendar(cita: Appointment): ResultadoAgendar {
        if (horarioOcupado(cita.date.toString(), cita.time.toString())) {
            return ResultadoAgendar.HorarioOcupado
        }
        val nextId = if (cita.id > 0) cita.id else (_citas.value.maxOfOrNull { it.id } ?: 0) + 1
        val nuevaCita = cita.copy(
            id = nextId,
            status = AppointmentStatus.PENDING,
        )
        _citas.value = _citas.value + nuevaCita
        return ResultadoAgendar.Exito
    }

    override fun observarCitas(fecha: String): Flow<List<Appointment>> {
        val date = try { if (fecha.equals("Hoy", ignoreCase = true)) LocalDate.now() else LocalDate.parse(fecha) } catch (e: Exception) { LocalDate.now() }
        return _citas.map { lista -> lista.filter { it.date == date } }
    }

    override fun observarCita(id: String): Flow<Appointment?> {
        val idLong = id.toLongOrNull() ?: return MutableStateFlow(null)
        return _citas.map { lista -> lista.firstOrNull { it.id == idLong } }
    }

    override suspend fun confirmar(id: String): Boolean =
        cambiarEstado(id, AppointmentStatus.CONFIRMED)

    override suspend fun cancelar(id: String): Boolean =
        cambiarEstado(id, AppointmentStatus.CANCELED)

    private fun cambiarEstado(id: String, status: AppointmentStatus): Boolean {
        val idLong = id.toLongOrNull() ?: return false
        val indice = _citas.value.indexOfFirst { it.id == idLong }
        if (indice < 0) return false
        _citas.value = _citas.value.toMutableList().also {
            it[indice] = it[indice].copy(status = status)
        }
        return true
    }
}
