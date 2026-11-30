package com.example.turnofacil.data.local.entity

/** Entidad de base de datos para almacenar citas o turnos agendados. */

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.SyncState
import java.time.LocalDate
import java.time.LocalTime

@Entity(
    tableName = "appointment",
    foreignKeys = [
        ForeignKey(
            entity = ServiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["service_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
        // Si se borra el usuario, la cita se conserva sin dueño.
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["service_id"]),
        Index(value = ["date", "time"]),
        Index(value = ["user_id"]),
    ],
)
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "service_id")
    val serviceId: Long,
    @ColumnInfo(name = "remote_id")
    val remoteId: String? = null,
    @ColumnInfo(name = "customer_name")
    val customerName: String,
    @ColumnInfo(name = "attention_type")
    val attentionType: AttentionType,
    val date: LocalDate,
    val time: LocalTime,
    val status: AppointmentStatus = AppointmentStatus.PENDING,
    @ColumnInfo(name = "total_price")
    val totalPrice: Double,
    @ColumnInfo(name = "sync_state")
    val syncState: SyncState = SyncState.PENDING_CREATE,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
    /** Usuario que agendó la cita (versión 2 de la base). */
    @ColumnInfo(name = "user_id")
    val userId: Long? = null,
)
