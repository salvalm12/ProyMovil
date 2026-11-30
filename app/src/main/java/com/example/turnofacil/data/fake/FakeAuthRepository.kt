package com.example.turnofacil.data.fake

/** AuthRepository en memoria para pruebas unitarias y @Preview (sin Room ni hash). */

import com.example.turnofacil.data.auth.AuthRepository
import com.example.turnofacil.domain.model.AppError
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Rol
import com.example.turnofacil.domain.model.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

class FakeAuthRepository(sesionInicial: Long? = null) : AuthRepository {

    private val usuarios = MutableStateFlow(
        listOf(
            Usuario(1, "Administrador", "admin@turnofacil.com", Rol.ADMIN),
            Usuario(2, "Empleado Demo", "empleado@turnofacil.com", Rol.EMPLEADO),
            Usuario(3, "Cliente Demo", "cliente@turnofacil.com", Rol.CLIENTE),
        )
    )
    private val passwords = mutableMapOf(
        "admin@turnofacil.com" to "Admin123",
        "empleado@turnofacil.com" to "Empleado123",
        "cliente@turnofacil.com" to "Cliente123",
    )
    private val sesion = MutableStateFlow(sesionInicial)

    override fun observarUsuarioActual(): Flow<Usuario?> =
        combine(sesion, usuarios) { id, lista -> lista.find { it.id == id && it.activo } }

    override suspend fun usuarioActual(): Usuario? =
        usuarios.value.find { it.id == sesion.value && it.activo }

    override suspend fun login(email: String, password: String): Result<Usuario> {
        val correo = email.trim().lowercase()
        val usuario = usuarios.value.find { it.email == correo }
        if (usuario == null || passwords[correo] != password) return Result.Failure(AppError.CREDENCIALES_INVALIDAS)
        if (!usuario.activo) return Result.Failure(AppError.USUARIO_INACTIVO)
        sesion.value = usuario.id
        return Result.Success(usuario)
    }

    override suspend fun registrarCliente(nombre: String, email: String, password: String): Result<Usuario> {
        val correo = email.trim().lowercase()
        if (usuarios.value.any { it.email == correo }) return Result.Failure(AppError.EMAIL_YA_REGISTRADO)
        val nuevo = Usuario((usuarios.value.maxOfOrNull { it.id } ?: 0) + 1, nombre.trim(), correo, Rol.CLIENTE)
        usuarios.value = usuarios.value + nuevo
        passwords[correo] = password
        sesion.value = nuevo.id
        return Result.Success(nuevo)
    }

    override fun logout() {
        sesion.value = null
    }

    override fun observarUsuarios(): Flow<List<Usuario>> = usuarios

    override suspend fun cambiarRol(usuarioId: Long, rol: Rol): Result<Unit> {
        if (usuarioId == sesion.value && rol != Rol.ADMIN) return Result.Failure(AppError.SIN_PERMISO)
        usuarios.value = usuarios.value.map { if (it.id == usuarioId) it.copy(rol = rol) else it }
        return Result.Success(Unit)
    }

    override suspend fun activarDesactivar(usuarioId: Long, activo: Boolean): Result<Unit> {
        if (usuarioId == sesion.value && !activo) return Result.Failure(AppError.SIN_PERMISO)
        usuarios.value = usuarios.value.map { if (it.id == usuarioId) it.copy(activo = activo) else it }
        return Result.Success(Unit)
    }
}
