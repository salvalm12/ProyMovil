package com.example.turnofacil

import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.ui.viewmodel.Adicional
import com.example.turnofacil.ui.viewmodel.CitaRepositorio
import com.example.turnofacil.ui.viewmodel.ResultadoAgendar
import com.example.turnofacil.ui.viewmodel.ServicioRepositorio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.LocalTime

class FakeServicioRepositorio(
    serviciosIniciales: List<Service> = emptyList(),
    adicionalesIniciales: List<Adicional> = emptyList(),
) : ServicioRepositorio {

    private val _servicios = MutableStateFlow(serviciosIniciales)
    private val _adicionales = MutableStateFlow(adicionalesIniciales)

    override fun observarServicios(): Flow<List<Service>> = _servicios.asStateFlow()

    override fun observarAdicionales(): Flow<List<Adicional>> = _adicionales.asStateFlow()

    override suspend fun obtenerServicio(id: String): Service? {
        val idLong = id.toLongOrNull() ?: return null
        return _servicios.value.firstOrNull { it.id == idLong }
    }
}

class FakeCitaRepositorio(
    citasIniciales: List<Appointment> = emptyList(),
) : CitaRepositorio {

    val citas = citasIniciales.toMutableList()

    override suspend fun horarioOcupado(fecha: String, hora: String): Boolean {
        val date = try { LocalDate.parse(fecha) } catch (e: Exception) { LocalDate.now() }
        val time = try { LocalTime.parse(hora) } catch (e: Exception) { return false }
        return citas.any { cita ->
            cita.date == date &&
                cita.time == time &&
                (cita.status == AppointmentStatus.PENDING || cita.status == AppointmentStatus.CONFIRMED)
        }
    }

    override suspend fun agendar(cita: Appointment): ResultadoAgendar {
        if (horarioOcupado(cita.date.toString(), cita.time.toString())) {
            return ResultadoAgendar.HorarioOcupado
        }
        val nuevaCita = cita.copy(
            id = if (cita.id == 0L) (citas.size + 1).toLong() else cita.id,
            status = AppointmentStatus.PENDING,
        )
        citas.add(nuevaCita)
        return ResultadoAgendar.Exito
    }
}
