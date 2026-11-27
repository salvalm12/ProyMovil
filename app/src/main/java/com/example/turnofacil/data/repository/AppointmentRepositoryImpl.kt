package com.example.turnofacil.data.repository

/** Implementación del repositorio de citas combinando fuentes locales y remotas. */

import com.example.turnofacil.data.local.LocalDataSource
import com.example.turnofacil.data.remote.RemoteDataSource
import com.example.turnofacil.domain.model.AppError
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.SyncState
import com.example.turnofacil.domain.model.SyncSummary
import com.example.turnofacil.domain.model.SyncTable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime

class AppointmentRepositoryImpl(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource,
    private val settingsRepository: SettingsRepository,
    private val onLocalChange: () -> Unit = {}
) : AppointmentRepository {

    override fun observeByDate(date: LocalDate): Flow<List<Appointment>> =
        localDataSource.observeAppointmentsByDate(date)

    override fun observe(id: Long): Flow<Appointment?> =
        localDataSource.observeAppointment(id)

    override suspend fun isSlotFree(date: LocalDate, time: LocalTime, ignoreId: Long): Boolean {
        return localDataSource.countActiveAt(date, time, ignoreId) == 0
    }

    override suspend fun book(
        serviceId: Long,
        customerName: String,
        attentionType: AttentionType,
        addonIds: Set<Long>,
        date: LocalDate,
        time: LocalTime
    ): Result<Long> {
        if (customerName.isBlank()) return Result.Failure(AppError.INVALID_NAME)

        val hours = settingsRepository.observeHours().first()
        if (time.isBefore(hours.open) || time.isAfter(hours.close)) {
            return Result.Failure(AppError.OUTSIDE_HOURS)
        }

        if (!isSlotFree(date, time)) {
            return Result.Failure(AppError.SLOT_TAKEN)
        }

        val service = localDataSource.observeService(serviceId).first()
            ?: return Result.Failure(AppError.NOT_FOUND)

        val addons = localDataSource.observeAddons().first().filter { it.id in addonIds }
        val totalPrice = service.price + addons.sumOf { it.price }

        val newApp = Appointment(
            service = service,
            addons = addons,
            customerName = customerName,
            attentionType = attentionType,
            date = date,
            time = time,
            status = AppointmentStatus.PENDING,
            totalPrice = totalPrice,
            updatedAt = System.currentTimeMillis()
        )

        val res = localDataSource.insertAppointment(newApp, SyncState.PENDING_CREATE)
        if (res is Result.Success) {
            onLocalChange()
        }
        return res
    }

    override suspend fun updateStatus(id: Long, status: AppointmentStatus): Result<Unit> {
        localDataSource.updateStatus(id, status)
        val app = localDataSource.observeAppointment(id).first()
        if (app != null) {
            val rId = app.remoteId ?: app.id.toString()
            remoteDataSource.setStatus(rId, status)
        }
        onLocalChange()
        return Result.Success(Unit)
    }

    override suspend fun reschedule(id: Long, date: LocalDate, time: LocalTime): Result<Unit> {
        val app = localDataSource.observeAppointment(id).first()
            ?: return Result.Failure(AppError.NOT_FOUND)

        if (!isSlotFree(date, time, ignoreId = id)) {
            return Result.Failure(AppError.SLOT_TAKEN)
        }

        val updated = app.copy(date = date, time = time, updatedAt = System.currentTimeMillis())
        val res = localDataSource.updateAppointment(updated, SyncState.PENDING_UPDATE)
        if (res is Result.Success) {
            onLocalChange()
        }
        return res
    }

    override suspend fun cancel(id: Long): Result<Unit> {
        val res = updateStatus(id, AppointmentStatus.CANCELED)
        onLocalChange()
        return res
    }

    override suspend fun sync(): Result<SyncSummary> {
        var sent = 0
        var received = 0

        val pending = localDataSource.pendingAppointments()
        for ((app, state) in pending) {
            when (state) {
                SyncState.PENDING_CREATE -> {
                    val result = remoteDataSource.createAppointment(app)
                    if (result is Result.Success) {
                        localDataSource.markSynced(SyncTable.APPOINTMENT, app.id, result.value)
                        sent++
                    }
                }
                SyncState.PENDING_UPDATE, SyncState.PENDING_DELETE -> {
                    val result = remoteDataSource.updateAppointment(app)
                    if (result is Result.Success) {
                        localDataSource.markSynced(SyncTable.APPOINTMENT, app.id, app.remoteId ?: app.id.toString())
                        sent++
                    }
                }
                else -> {}
            }
        }

        val lastSync = settingsRepository.observeLastSync().first() ?: 0L
        val changes = remoteDataSource.changesSince(lastSync)
        if (changes is Result.Success) {
            localDataSource.applyRemote(changes.value)
            settingsRepository.setLastSync(changes.value.serverTime)
            received = changes.value.appointments.size
        }

        return Result.Success(SyncSummary(sent, received))
    }
}
