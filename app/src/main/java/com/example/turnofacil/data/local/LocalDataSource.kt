// Interfaz de fuente de datos local para operaciones directas en Room.
package com.example.turnofacil.data.local

import com.example.turnofacil.domain.model.Addon
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.RemoteChanges
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.domain.model.SyncState
import com.example.turnofacil.domain.model.SyncTable
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime

interface LocalDataSource {
    fun observeActiveServices(): Flow<List<Service>>
    fun observeAllServices(): Flow<List<Service>>
    fun observeService(id: Long): Flow<Service?>
    fun observeAddons(): Flow<List<Addon>>
    fun observeAppointmentsByDate(date: LocalDate): Flow<List<Appointment>>
    fun observeAppointmentsByUser(userId: Long): Flow<List<Appointment>>
    fun observeAppointment(id: Long): Flow<Appointment?>
    fun observePendingSyncCount(): Flow<Int>
    suspend fun countActiveAt(date: LocalDate, time: LocalTime, ignoreId: Long = 0): Int
    suspend fun saveService(service: Service, state: SyncState): Long
    suspend fun deactivateService(id: Long)
    suspend fun insertAppointment(a: Appointment, state: SyncState): Result<Long>
    suspend fun updateAppointment(a: Appointment, state: SyncState): Result<Unit>
    suspend fun updateStatus(id: Long, status: AppointmentStatus)
    suspend fun pendingServices(): List<Pair<Service, SyncState>>
    suspend fun pendingAppointments(): List<Pair<Appointment, SyncState>>
    suspend fun markSynced(table: SyncTable, id: Long, remoteId: String)
    suspend fun applyRemote(changes: RemoteChanges)
}
