package com.example.turnofacil.data.local.entity

/** Entidad de base de datos para representar los servicios ofrecidos. */

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.turnofacil.domain.model.SyncState

@Entity(tableName = "service")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "remote_id")
    val remoteId: String? = null,
    val name: String,
    val price: Double,
    @ColumnInfo(name = "duration_min")
    val durationMin: Int,
    val active: Boolean = true,
    @ColumnInfo(name = "sync_state")
    val syncState: SyncState = SyncState.PENDING_CREATE,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
)
