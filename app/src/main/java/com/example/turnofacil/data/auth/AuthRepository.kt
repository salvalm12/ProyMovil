package com.example.turnofacil.data.auth

/** Contrato de autenticación y administración de usuarios. */

import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Rol
import com.example.turnofacil.domain.model.Usuario
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /** Usuario con sesión abierta; emite null si no hay sesión o si su cuenta fue desactivada. */
    fun observarUsuarioActual(): Flow<Usuario?>

    /** Lectura puntual del usuario actual (la usan los repositorios para validar permisos). */
    suspend fun usuarioActual(): Usuario?

    suspend fun login(email: String, password: String): Result<Usuario>

    /** Crea una cuenta con rol CLIENTE e inicia sesión con ella. */
    suspend fun registrarCliente(nombre: String, email: String, password: String): Result<Usuario>

    fun logout()

    // ---- Solo ADMIN (devuelven SIN_PERMISO para otros roles) ----
    fun observarUsuarios(): Flow<List<Usuario>>
    suspend fun cambiarRol(usuarioId: Long, rol: Rol): Result<Unit>
    suspend fun activarDesactivar(usuarioId: Long, activo: Boolean): Result<Unit>
}
