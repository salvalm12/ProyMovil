package com.example.turnofacil.data.local.entity

/** Usuario final de la app. La contraseña se guarda como hash PBKDF2 + salt, nunca en texto plano. */

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.turnofacil.domain.model.Rol

@Entity(
    tableName = "usuario",
    indices = [Index(value = ["email"], unique = true)],
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    /** Siempre en minúsculas y sin espacios (lo normaliza AuthRepositoryImpl). */
    val email: String,
    @ColumnInfo(name = "password_hash")
    val passwordHash: String,
    val salt: String,
    val rol: Rol,
    val activo: Boolean = true,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
)
