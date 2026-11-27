package com.example.turnofacil.data.local

/** Implementación de fuente de datos local utilizando Room y base de datos SQLite. */

import androidx.room.withTransaction
import com.example.turnofacil.data.local.entity.AppointmentAddonCrossRef
import com.example.turnofacil.data.local.mapper.toDomain
import com.example.turnofacil.data.local.mapper.toEntity
import com.example.turnofacil.domain.model.Addon
import com.example.turnofacil.domain.model.AppError
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.RemoteChanges
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.domain.model.SyncState
import com.example.turnofacil.domain.model.SyncTable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime

class RoomLocalDataSource(
    private val database: TurnoDatabase
) : LocalDataSource {

    private val serviceDao = database.serviceDao()
    private val addonDao = database.addonDao()
    private val appointmentDao = database.appointmentDao()

    override fun observeActiveServices(): Flow<List<Service>> =
        serviceDao.observeActive().map { list -> list.map { it.toDomain() } }

    override fun observeService(id: Long): Flow<Service?> =
        serviceDao.observeAll().map { list -> list.find { it.id == id }?.toDomain() }

    override fun observeAddons(): Flow<List<Addon>> =
        addonDao.observeActive().map { list -> list.map { it.toDomain() } }

    override fun observeAppointmentsByDate(date: LocalDate): Flow<List<Appointment>> =
        appointmentDao.observeByDate(date).map { list -> list.map { it.toDomain() } }

    override fun observeAppointment(id: Long): Flow<Appointment?> =
        appointmentDao.observeById(id).map { it?.toDomain() }

    override suspend fun countActiveAt(date: LocalDate, time: LocalTime, ignoreId: Long): Int =
        appointmentDao.countActiveAt(date, time, ignoreId)

    override suspend fun saveService(service: Service, state: SyncState): Long {
        val entity = service.toEntity(state)
        return if (entity.id == 0L) {
            serviceDao.insert(entity)
        } else {
            serviceDao.update(entity)
            entity.id
        }
    }

    override suspend fun deactivateService(id: Long) {
        serviceDao.softDelete(id, System.currentTimeMillis())
    }

    override suspend fun insertAppointment(a: Appointment, state: SyncState): Result<Long> {
        return database.withTransaction {
            val busy = appointmentDao.countActiveAt(a.date, a.time, ignoreId = a.id)
            if (busy > 0) {
                Result.Failure(AppError.SLOT_TAKEN)
            } else {
                val entity = a.toEntity(state)
                val id = appointmentDao.insert(entity)
                if (a.addons.isNotEmpty()) {
                    val refs = a.addons.map { AppointmentAddonCrossRef(appointmentId = id, addonId = it.id) }
                    appointmentDao.insertAddonCrossRefs(refs)
                }
                Result.Success(id)
            }
        }
    }

    override suspend fun updateAppointment(a: Appointment, state: SyncState): Result<Unit> {
        return database.withTransaction {
            val busy = appointmentDao.countActiveAt(a.date, a.time, ignoreId = a.id)
            if (busy > 0) {
                Result.Failure(AppError.SLOT_TAKEN)
            } else {
                val entity = a.toEntity(state)
                appointmentDao.insert(entity)
                appointmentDao.deleteAddonCrossRefs(a.id)
                if (a.addons.isNotEmpty()) {
                    val refs = a.addons.map { AppointmentAddonCrossRef(appointmentId = a.id, addonId = it.id) }
                    appointmentDao.insertAddonCrossRefs(refs)
                }
                Result.Success(Unit)
            }
        }
    }

    override suspend fun updateStatus(id: Long, status: AppointmentStatus) {
        appointmentDao.updateStatus(id, status, System.currentTimeMillis())
    }

    override suspend fun pendingServices(): List<Pair<Service, SyncState>> {
        val all = serviceDao.observeAll().first()
        return all.filter { it.syncState != SyncState.SYNCED }.map { it.toDomain() to it.syncState }
    }

    override suspend fun pendingAppointments(): List<Pair<Appointment, SyncState>> {
        val pending = appointmentDao.getPendingSync()
        return pending.map { it.toDomain() to it.appointment.syncState }
    }

    override suspend fun markSynced(table: SyncTable, id: Long, remoteId: String) {
        when (table) {
            SyncTable.SERVICE -> {
                val s = serviceDao.getById(id)
                if (s != null) {
                    serviceDao.update(s.copy(syncState = SyncState.SYNCED, remoteId = remoteId))
                }
            }
            SyncTable.APPOINTMENT -> {
                appointmentDao.markSynced(id, remoteId)
            }
        }
    }

    override suspend fun applyRemote(changes: RemoteChanges) {
        database.withTransaction {
            for (service in changes.services) {
                val local = service.remoteId?.let { serviceDao.getByRemoteId(it) } ?: serviceDao.getById(service.id)
                if (local == null || local.updatedAt < service.updatedAt) {
                    val entity = service.toEntity(SyncState.SYNCED).copy(
                        id = local?.id ?: 0L,
                        remoteId = service.remoteId
                    )
                    if (entity.id == 0L) serviceDao.insert(entity) else serviceDao.update(entity)
                }
            }

            for (app in changes.appointments) {
                val localWithDetails = app.remoteId?.let { rId ->
                    appointmentDao.getPendingSync().find { it.appointment.remoteId == rId }
                } ?: appointmentDao.getById(app.id)

                val local = localWithDetails?.appointment
                if (local == null || local.updatedAt < app.updatedAt) {
                    val serviceId = serviceDao.getByRemoteId(app.service.remoteId ?: "")?.id
                        ?: app.service.id
                    val entity = app.toEntity(SyncState.SYNCED).copy(
                        id = local?.id ?: 0L,
                        serviceId = serviceId,
                        remoteId = app.remoteId
                    )
                    val id = appointmentDao.insert(entity)
                    if (app.addons.isNotEmpty()) {
                        appointmentDao.deleteAddonCrossRefs(id)
                        val refs = app.addons.map { AppointmentAddonCrossRef(appointmentId = id, addonId = it.id) }
                        appointmentDao.insertAddonCrossRefs(refs)
                    }
                }
            }
        }
    }
}
