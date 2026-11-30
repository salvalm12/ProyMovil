package com.example.turnofacil.data.local.dao

/** Objeto de acceso a datos DAO para gestionar citas y relaciones en Room. */

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.turnofacil.data.local.entity.AppointmentAddonCrossRef
import com.example.turnofacil.data.local.entity.AppointmentEntity
import com.example.turnofacil.data.local.relation.AppointmentWithDetails
import com.example.turnofacil.domain.model.AppointmentStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime

@Dao
interface AppointmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(appointment: AppointmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAddonCrossRef(crossRef: AppointmentAddonCrossRef)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAddonCrossRefs(crossRefs: List<AppointmentAddonCrossRef>)

    @Query("DELETE FROM appointment_addon_cross_ref WHERE appointment_id = :appointmentId")
    suspend fun deleteAddonCrossRefs(appointmentId: Long)

    @Query(
        """
        UPDATE appointment
        SET status = :status,
            sync_state = 'PENDING_UPDATE',
            updated_at = :updatedAt
        WHERE id = :id
        """
    )
    suspend fun updateStatus(id: Long, status: AppointmentStatus, updatedAt: Long): Int

    @Query(
        """
        UPDATE appointment
        SET date = :date,
            time = :time,
            sync_state = 'PENDING_UPDATE',
            updated_at = :updatedAt
        WHERE id = :id
        """
    )
    suspend fun reschedule(id: Long, date: LocalDate, time: LocalTime, updatedAt: Long): Int

    @Query(
        """
        SELECT COUNT(*) FROM appointment
        WHERE date = :date AND time = :time AND id != :ignoreId
          AND status IN ('PENDING', 'CONFIRMED')
        """
    )
    suspend fun countActiveAt(date: LocalDate, time: LocalTime, ignoreId: Long = 0): Int

    @Transaction
    @Query("SELECT * FROM appointment WHERE date = :date ORDER BY time ASC")
    fun observeByDate(date: LocalDate): Flow<List<AppointmentWithDetails>>

    /** "Mis citas" del rol CLIENTE: todas las citas del usuario, de la más próxima a la más lejana. */
    @Transaction
    @Query("SELECT * FROM appointment WHERE user_id = :userId ORDER BY date ASC, time ASC")
    fun observeByUser(userId: Long): Flow<List<AppointmentWithDetails>>

    @Transaction
    @Query("SELECT * FROM appointment WHERE id = :id")
    fun observeById(id: Long): Flow<AppointmentWithDetails?>

    @Transaction
    @Query("SELECT * FROM appointment WHERE id = :id")
    suspend fun getById(id: Long): AppointmentWithDetails?

    @Transaction
    @Query("SELECT * FROM appointment WHERE remote_id = :remoteId LIMIT 1")
    suspend fun getByRemoteId(remoteId: String): AppointmentWithDetails?

    /** Citas con cambios locales que aún no se suben al servidor (indicador de la Agenda). */
    @Query("SELECT COUNT(*) FROM appointment WHERE sync_state != 'SYNCED'")
    fun observePendingCount(): Flow<Int>

    @Transaction
    @Query("SELECT * FROM appointment WHERE sync_state != 'SYNCED'")
    suspend fun getPendingSync(): List<AppointmentWithDetails>

    @Query(
        """
        UPDATE appointment
        SET sync_state = 'SYNCED', remote_id = :remoteId
        WHERE id = :id
        """
    )
    suspend fun markSynced(id: Long, remoteId: String): Int
}
