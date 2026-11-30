package com.example.turnofacil.data.repository

/** Implementación del repositorio de citas combinando fuentes locales y remotas. */

import com.example.turnofacil.data.auth.ControlAcceso
import com.example.turnofacil.data.auth.SinRestricciones
import com.example.turnofacil.data.local.LocalDataSource
import com.example.turnofacil.data.remote.RemoteDataSource
import com.example.turnofacil.domain.model.AppError
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.Permiso
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.SyncState
import com.example.turnofacil.domain.model.SyncSummary
import com.example.turnofacil.domain.model.SyncTable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime

/**
 * Reglas de negocio de las citas:
 * - nombre obligatorio, hora dentro del horario de atención y horario libre;
 * - total = precio del servicio + adicionales;
 * - toda cita nueva nace PENDING y se guarda primero en Room (offline-first);
 * - cada operación valida el permiso del usuario con sesión ([ControlAcceso], RF13).
 */
class AppointmentRepositoryImpl(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource,
    private val settingsRepository: SettingsRepository,
    private val onLocalChange: () -> Unit = {},
    private val controlAcceso: ControlAcceso = SinRestricciones,
) : AppointmentRepository {

    override fun observeByDate(date: LocalDate): Flow<List<Appointment>> =
        localDataSource.observeAppointmentsByDate(date)

    override fun observe(id: Long): Flow<Appointment?> =
        localDataSource.observeAppointment(id)

    override fun observeByUser(userId: Long): Flow<List<Appointment>> =
        localDataSource.observeAppointmentsByUser(userId)

    override fun observePendingSyncCount(): Flow<Int> =
        localDataSource.observePendingSyncCount()

    override suspend fun isSlotFree(date: LocalDate, time: LocalTime, ignoreId: Long): Boolean {
        return localDataSource.countActiveAt(date, time, ignoreId) == 0
    }

    private suspend fun isWithinBusinessHours(time: LocalTime): Boolean {
        val hours = settingsRepository.observeHours().first()
        return !time.isBefore(hours.open) && !time.isAfter(hours.close)
    }

    override suspend fun book(
        serviceId: Long,
        customerName: String,
        attentionType: AttentionType,
        addonIds: Set<Long>,
        date: LocalDate,
        time: LocalTime
    ): Result<Long> {
        if (!controlAcceso.puede(Permiso.AGENDAR)) return Result.Failure(AppError.SIN_PERMISO)
        val usuario = controlAcceso.usuario()
        // Un cliente solo puede agendar a su propio nombre.
        val nombre = if (usuario != null && !controlAcceso.puede(Permiso.VER_AGENDA_COMPLETA)) usuario.nombre
        else customerName
        if (nombre.isBlank()) return Result.Failure(AppError.INVALID_NAME)
        if (!isWithinBusinessHours(time)) return Result.Failure(AppError.OUTSIDE_HOURS)
        if (!isSlotFree(date, time)) return Result.Failure(AppError.SLOT_TAKEN)

        val service = localDataSource.observeService(serviceId).first()
            ?: return Result.Failure(AppError.NOT_FOUND)

        val addons = localDataSource.observeAddons().first().filter { it.id in addonIds }
        val totalPrice = service.price + addons.sumOf { it.price }

        val newApp = Appointment(
            service = service,
            addons = addons,
            customerName = nombre.trim(),
            attentionType = attentionType,
            date = date,
            time = time,
            status = AppointmentStatus.PENDING,
            totalPrice = totalPrice,
            updatedAt = System.currentTimeMillis(),
            userId = usuario?.id
        )

        // insertAppointment vuelve a verificar el horario dentro de una transacción.
        val res = localDataSource.insertAppointment(newApp, SyncState.PENDING_CREATE)
        if (res is Result.Success) onLocalChange()
        return res
    }

    override suspend fun updateStatus(id: Long, status: AppointmentStatus): Result<Unit> {
        val app = localDataSource.observeAppointment(id).first() ?: return Result.Failure(AppError.NOT_FOUND)
        val permiso = if (status == AppointmentStatus.CANCELED) Permiso.CANCELAR_CITA else Permiso.CONFIRMAR_CITA
        if (!controlAcceso.puede(permiso) || !puedeTocar(app)) return Result.Failure(AppError.SIN_PERMISO)
        // Solo local: el DAO marca la fila como PENDING_UPDATE y el SyncWorker la sube.
        localDataSource.updateStatus(id, status)
        onLocalChange()
        return Result.Success(Unit)
    }

    override suspend fun reschedule(id: Long, date: LocalDate, time: LocalTime): Result<Unit> {
        val app = localDataSource.observeAppointment(id).first()
            ?: return Result.Failure(AppError.NOT_FOUND)
        if (!controlAcceso.puede(Permiso.REPROGRAMAR_CITA) || !puedeTocar(app)) {
            return Result.Failure(AppError.SIN_PERMISO)
        }

        if (!isWithinBusinessHours(time)) return Result.Failure(AppError.OUTSIDE_HOURS)
        if (!isSlotFree(date, time, ignoreId = id)) return Result.Failure(AppError.SLOT_TAKEN)

        val updated = app.copy(date = date, time = time, updatedAt = System.currentTimeMillis())
        val state = if (app.remoteId == null) SyncState.PENDING_CREATE else SyncState.PENDING_UPDATE
        val res = localDataSource.updateAppointment(updated, state)
        if (res is Result.Success) onLocalChange()
        return res
    }

    /** Quien no ve la agenda completa (cliente) solo puede modificar sus propias citas. */
    private suspend fun puedeTocar(app: Appointment): Boolean {
        if (controlAcceso.puede(Permiso.VER_AGENDA_COMPLETA)) return true
        val usuario = controlAcceso.usuario() ?: return false
        return app.userId == usuario.id
    }

    /** Cancelar libera el horario: countActiveAt solo cuenta citas PENDING o CONFIRMED. */
    override suspend fun cancel(id: Long): Result<Unit> =
        updateStatus(id, AppointmentStatus.CANCELED)

    override suspend fun sync(): Result<SyncSummary> {
        var sent = 0
        var failed = 0

        // 1) Subir cambios locales pendientes.
        for ((app, state) in localDataSource.pendingAppointments()) {
            val remoteId = app.remoteId
            val result: Result<String> = when {
                state == SyncState.SYNCED -> continue
                // Nunca llegó al servidor (aunque luego se haya editado): se crea.
                remoteId == null -> remoteDataSource.createAppointment(app)
                else -> when (val r = remoteDataSource.updateAppointment(app)) {
                    is Result.Success -> Result.Success(remoteId)
                    is Result.Failure -> r
                }
            }
            when (result) {
                is Result.Success -> {
                    localDataSource.markSynced(SyncTable.APPOINTMENT, app.id, result.value)
                    sent++
                }
                is Result.Failure -> failed++
            }
        }

        // 2) Bajar cambios remotos desde la última sincronización (servicios + citas).
        val lastSync = settingsRepository.observeLastSync().first() ?: 0L
        var received = 0
        when (val changes = remoteDataSource.changesSince(lastSync)) {
            is Result.Success -> {
                localDataSource.applyRemote(changes.value)
                settingsRepository.setLastSync(changes.value.serverTime)
                received = changes.value.appointments.size + changes.value.services.size
            }
            is Result.Failure -> return Result.Failure(changes.error)
        }

        return if (failed == 0) Result.Success(SyncSummary(sent, received))
        else Result.Failure(AppError.NETWORK)
    }
}
