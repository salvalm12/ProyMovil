package com.example.turnofacil.data.repository

/** Implementación de repositorios basados en Room para persistencia local robusta. */

import androidx.room.withTransaction
import com.example.turnofacil.data.local.TurnoDatabase
import com.example.turnofacil.data.local.entity.AppointmentAddonCrossRef
import com.example.turnofacil.data.local.entity.AppointmentEntity
import com.example.turnofacil.data.local.entity.ServiceEntity
import com.example.turnofacil.data.local.relation.AppointmentWithDetails
import com.example.turnofacil.domain.model.Addon
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.domain.model.SyncState
import com.example.turnofacil.ui.viewmodel.Adicional
import com.example.turnofacil.ui.viewmodel.CitaRepositorio
import com.example.turnofacil.ui.viewmodel.ResultadoAgendar
import com.example.turnofacil.ui.viewmodel.ServicioRepositorio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime

class ServicioRepositorioRoom(
    private val database: TurnoDatabase,
) : ServicioRepositorio {

    private val serviceDao = database.serviceDao()
    private val addonDao = database.addonDao()

    override fun observarServicios(): Flow<List<Service>> =
        serviceDao.observeActive().map { lista -> lista.map { it.aDominio() } }

    override fun observarAdicionales(): Flow<List<Adicional>> =
        addonDao.observeActive().map { lista -> lista.map { Adicional(it.name, it.price) } }

    override suspend fun obtenerServicio(id: String): Service? =
        id.toLongOrNull()?.let { serviceDao.getById(it) }?.aDominio()

    override fun observarTodosServicios(): Flow<List<Service>> =
        serviceDao.observeAll().map { lista -> lista.map { it.aDominio() } }

    override suspend fun guardarServicio(servicio: Service): String {
        val existente = if (servicio.id > 0) serviceDao.getById(servicio.id) else null
        val ahora = System.currentTimeMillis()
        val entidad = if (existente != null) {
            existente.copy(
                name = servicio.name,
                price = servicio.price,
                durationMin = servicio.durationMin,
                active = servicio.active,
                syncState = SyncState.PENDING_UPDATE,
                updatedAt = ahora,
            )
        } else {
            ServiceEntity(
                name = servicio.name,
                price = servicio.price,
                durationMin = servicio.durationMin,
                active = servicio.active,
                syncState = SyncState.PENDING_CREATE,
                updatedAt = ahora,
            )
        }

        return if (existente != null) {
            serviceDao.update(entidad)
            entidad.id.toString()
        } else {
            serviceDao.insert(entidad).toString()
        }
    }

    override suspend fun eliminarServicio(id: String): Boolean {
        val idLocal = id.toLongOrNull() ?: return false
        return serviceDao.softDelete(idLocal, System.currentTimeMillis()) > 0
    }

    private fun ServiceEntity.aDominio(): Service = Service(
        id = id,
        remoteId = remoteId,
        name = name,
        price = price,
        durationMin = durationMin,
        active = active,
        updatedAt = updatedAt
    )
}

class CitaRepositorioRoom(
    private val database: TurnoDatabase,
) : CitaRepositorio {

    private val appointmentDao = database.appointmentDao()

    override suspend fun horarioOcupado(fecha: String, hora: String): Boolean {
        val date = parseLocalDate(fecha) ?: return false
        val time = parseLocalTime(hora) ?: return false
        return appointmentDao.countActiveAt(date, time) > 0
    }

    override suspend fun agendar(cita: Appointment): ResultadoAgendar {
        return database.withTransaction {
            if (appointmentDao.countActiveAt(cita.date, cita.time) > 0) {
                return@withTransaction ResultadoAgendar.HorarioOcupado
            }

            val appointmentId = appointmentDao.insert(
                AppointmentEntity(
                    serviceId = cita.service.id,
                    customerName = cita.customerName,
                    attentionType = cita.attentionType,
                    date = cita.date,
                    time = cita.time,
                    status = AppointmentStatus.PENDING,
                    totalPrice = cita.totalPrice,
                    syncState = SyncState.PENDING_CREATE,
                    updatedAt = System.currentTimeMillis(),
                )
            )

            for (addon in cita.addons) {
                appointmentDao.insertAddonCrossRef(
                    AppointmentAddonCrossRef(appointmentId = appointmentId, addonId = addon.id)
                )
            }

            ResultadoAgendar.Exito
        }
    }

    override fun observarCitas(fecha: String): Flow<List<Appointment>> {
        val date = parseLocalDate(fecha) ?: LocalDate.now()
        return appointmentDao.observeByDate(date).map { lista -> lista.map { it.aDominio() } }
    }

    override fun observarCita(id: String): Flow<Appointment?> {
        val idLong = id.toLongOrNull() ?: return flowOf(null)
        return appointmentDao.observeById(idLong).map { it?.aDominio() }
    }

    override suspend fun confirmar(id: String): Boolean {
        val idLong = id.toLongOrNull() ?: return false
        return appointmentDao.updateStatus(idLong, AppointmentStatus.CONFIRMED, System.currentTimeMillis()) > 0
    }

    override suspend fun cancelar(id: String): Boolean {
        val idLong = id.toLongOrNull() ?: return false
        return appointmentDao.updateStatus(idLong, AppointmentStatus.CANCELED, System.currentTimeMillis()) > 0
    }

    private fun AppointmentWithDetails.aDominio(): Appointment = Appointment(
        id = appointment.id,
        remoteId = appointment.remoteId,
        service = Service(
            id = service.id,
            remoteId = service.remoteId,
            name = service.name,
            price = service.price,
            durationMin = service.durationMin,
            active = service.active,
            updatedAt = service.updatedAt
        ),
        addons = addons.map { Addon(id = it.id, name = it.name, price = it.price, active = it.active) },
        customerName = appointment.customerName,
        attentionType = appointment.attentionType,
        date = appointment.date,
        time = appointment.time,
        status = appointment.status,
        totalPrice = appointment.totalPrice,
        updatedAt = appointment.updatedAt
    )

    private fun parseLocalDate(s: String): LocalDate? {
        return try {
            if (s.equals("Hoy", ignoreCase = true)) LocalDate.now()
            else LocalDate.parse(s)
        } catch (e: Exception) {
            LocalDate.now()
        }
    }

    private fun parseLocalTime(s: String): LocalTime? {
        return try {
            LocalTime.parse(s)
        } catch (e: Exception) {
            null
        }
    }
}
