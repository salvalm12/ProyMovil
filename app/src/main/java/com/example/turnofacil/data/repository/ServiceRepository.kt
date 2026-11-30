// Contrato de repositorio para gestionar el catálogo y sincronización de servicios.
package com.example.turnofacil.data.repository

import com.example.turnofacil.domain.model.Addon
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.domain.model.SyncSummary
import kotlinx.coroutines.flow.Flow

interface ServiceRepository {
    /** Catálogo visible para agendar (solo activos). */
    fun observeActive(): Flow<List<Service>>
    /** Todos los servicios, incluidos los dados de baja (pantalla de administración). */
    fun observeAll(): Flow<List<Service>>
    fun observe(id: Long): Flow<Service?>
    fun observeAddons(): Flow<List<Addon>>
    suspend fun create(service: Service): Result<Long>
    suspend fun update(service: Service): Result<Unit>
    suspend fun deactivate(id: Long): Result<Unit>
    suspend fun sync(): Result<SyncSummary>
}
