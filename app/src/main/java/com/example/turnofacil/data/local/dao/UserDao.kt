package com.example.turnofacil.data.local.dao

/** DAO de usuarios: login, registro y administración de cuentas. */

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.turnofacil.data.local.entity.UserEntity
import com.example.turnofacil.domain.model.Rol
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    /** ABORT: si el email ya existe, el índice único lanza SQLiteConstraintException. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM usuario WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): UserEntity?

    @Query("SELECT * FROM usuario WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): UserEntity?

    @Query("SELECT * FROM usuario WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM usuario ORDER BY rol, nombre")
    fun observeAll(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM usuario WHERE rol = :rol AND activo = 1")
    suspend fun countActiveByRole(rol: Rol): Int

    @Query("UPDATE usuario SET rol = :rol, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateRole(id: Long, rol: Rol, updatedAt: Long): Int

    @Query("UPDATE usuario SET activo = :activo, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateActive(id: Long, activo: Boolean, updatedAt: Long): Int
}
