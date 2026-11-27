package com.example.turnofacil.data.repository

/** Implementación del repositorio de servicios integrando fuentes locales y remotas. */

import com.example.turnofacil.data.local.LocalDataSource
import com.example.turnofacil.data.remote.RemoteDataSource
import com.example.turnofacil.domain.model.Addon
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.domain.model.SyncState
import com.example.turnofacil.domain.model.SyncSummary
import com.example.turnofacil.domain.model.SyncTable
import kotlinx.coroutines.flow.Flow

class ServiceRepositoryImpl(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource,
    private val onLocalChange: () -> Unit = {}
) : ServiceRepository {

    override fun observeActive(): Flow<List<Service>> =
        localDataSource.observeActiveServices()

    override fun observe(id: Long): Flow<Service?> =
        localDataSource.observeService(id)

    override fun observeAddons(): Flow<List<Addon>> =
        localDataSource.observeAddons()

    override suspend fun create(service: Service): Result<Long> {
        val id = localDataSource.saveService(service, SyncState.PENDING_CREATE)
        onLocalChange()
        return Result.Success(id)
    }

    override suspend fun update(service: Service): Result<Unit> {
        localDataSource.saveService(service, SyncState.PENDING_UPDATE)
        onLocalChange()
        return Result.Success(Unit)
    }

    override suspend fun deactivate(id: Long): Result<Unit> {
        localDataSource.deactivateService(id)
        onLocalChange()
        return Result.Success(Unit)
    }

    override suspend fun sync(): Result<SyncSummary> {
        var sent = 0
        var received = 0

        val pending = localDataSource.pendingServices()
        for ((service, state) in pending) {
            when (state) {
                SyncState.PENDING_CREATE -> {
                    val result = remoteDataSource.createService(service)
                    if (result is Result.Success) {
                        localDataSource.markSynced(SyncTable.SERVICE, service.id, result.value)
                        sent++
                    }
                }
                SyncState.PENDING_UPDATE, SyncState.PENDING_DELETE -> {
                    val result = remoteDataSource.updateService(service)
                    if (result is Result.Success) {
                        localDataSource.markSynced(SyncTable.SERVICE, service.id, service.remoteId ?: service.id.toString())
                        sent++
                    }
                }
                else -> {}
            }
        }

        val remoteRes = remoteDataSource.getServices()
        if (remoteRes is Result.Success) {
            received = remoteRes.value.size
        }

        return Result.Success(SyncSummary(sent, received))
    }
}
