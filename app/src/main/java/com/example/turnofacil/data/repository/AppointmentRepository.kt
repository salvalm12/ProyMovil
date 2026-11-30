// Contrato de repositorio para gestionar citas, disponibilidad y sincronización.
package com.example.turnofacil.data.repository

import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.SyncSummary
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime

interface AppointmentRepository {
    fun observeByDate(date: LocalDate): Flow<List<Appointment>>
    fun observe(id: Long): Flow<Appointment?>
    /** Citas de un usuario (pantalla "Mis citas" del rol CLIENTE). */
    fun observeByUser(userId: Long): Flow<List<Appointment>>
    /** Número de cambios locales (servicios + citas) pendientes de subir al servidor. */
    fun observePendingSyncCount(): Flow<Int>
    suspend fun isSlotFree(date: LocalDate, time: LocalTime, ignoreId: Long = 0): Boolean
    suspend fun book(
        serviceId: Long,
        customerName: String,
        attentionType: AttentionType,
        addonIds: Set<Long>,
        date: LocalDate,
        time: LocalTime
    ): Result<Long>
    suspend fun updateStatus(id: Long, status: AppointmentStatus): Result<Unit>
    suspend fun reschedule(id: Long, date: LocalDate, time: LocalTime): Result<Unit>
    suspend fun cancel(id: Long): Result<Unit>
    suspend fun sync(): Result<SyncSummary>
}
