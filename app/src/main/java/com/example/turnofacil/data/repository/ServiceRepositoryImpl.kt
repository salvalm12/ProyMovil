package com.example.turnofacil.data.repository

/** Implementación del repositorio de servicios integrando fuentes locales y remotas. */

import com.example.turnofacil.data.auth.ControlAcceso
import com.example.turnofacil.data.auth.SinRestricciones
import com.example.turnofacil.data.local.LocalDataSource
import com.example.turnofacil.data.remote.RemoteDataSource
import com.example.turnofacil.domain.model.Addon
import com.example.turnofacil.domain.model.AppError
import com.example.turnofacil.domain.model.Permiso
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.domain.model.SyncState
import com.example.turnofacil.domain.model.SyncSummary
import com.example.turnofacil.domain.model.SyncTable
import kotlinx.coroutines.flow.Flow

/**
 * Offline-first: toda escritura va primero a Room (fuente de verdad) marcada como
 * pendiente, y [onLocalChange] programa la subida al servidor con WorkManager.
 */
class ServiceRepositoryImpl(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource,
    private val onLocalChange: () -> Unit = {},
    private val controlAcceso: ControlAcceso = SinRestricciones,
) : ServiceRepository {

    override fun observeActive(): Flow<List<Service>> =
        localDataSource.observeActiveServices()

    override fun observeAll(): Flow<List<Service>> =
        localDataSource.observeAllServices()

    override fun observe(id: Long): Flow<Service?> =
        localDataSource.observeService(id)

    override fun observeAddons(): Flow<List<Addon>> =
        localDataSource.observeAddons()

    override suspend fun create(service: Service): Result<Long> {
        if (!controlAcceso.puede(Permiso.ADMINISTRAR_SERVICIOS)) return Result.Failure(AppError.SIN_PERMISO)
        val id = localDataSource.saveService(
            service.copy(updatedAt = System.currentTimeMillis()),
            SyncState.PENDING_CREATE
        )
        onLocalChange()
        return Result.Success(id)
    }

    override suspend fun update(service: Service): Result<Unit> {
        if (!controlAcceso.puede(Permiso.ADMINISTRAR_SERVICIOS)) return Result.Failure(AppError.SIN_PERMISO)
        // Si nunca llegó al servidor sigue siendo una creación pendiente.
        val state = if (service.remoteId == null) SyncState.PENDING_CREATE else SyncState.PENDING_UPDATE
        localDataSource.saveService(service.copy(updatedAt = System.currentTimeMillis()), state)
        onLocalChange()
        return Result.Success(Unit)
    }

    override suspend fun deactivate(id: Long): Result<Unit> {
        if (!controlAcceso.puede(Permiso.ADMINISTRAR_SERVICIOS)) return Result.Failure(AppError.SIN_PERMISO)
        localDataSource.deactivateService(id)
        onLocalChange()
        return Result.Success(Unit)
    }

    override suspend fun sync(): Result<SyncSummary> {
        var sent = 0
        var failed = 0

        for ((service, state) in localDataSource.pendingServices()) {
            val remoteId = service.remoteId
            val result: Result<String> = when {
                state == SyncState.SYNCED -> continue
                remoteId == null -> remoteDataSource.createService(service)
                else -> when (val r = remoteDataSource.updateService(service)) {
                    is Result.Success -> Result.Success(remoteId)
                    is Result.Failure -> r
                }
            }
            when (result) {
                is Result.Success -> {
                    localDataSource.markSynced(SyncTable.SERVICE, service.id, result.value)
                    sent++
                }
                is Result.Failure -> failed++
            }
        }

        // La descarga de cambios remotos (servicios y citas) la hace
        // AppointmentRepositoryImpl.sync() con GET /sync en una sola llamada.
        return if (failed == 0) Result.Success(SyncSummary(sent, 0))
        else Result.Failure(AppError.NETWORK)
    }
}
