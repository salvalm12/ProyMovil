package com.example.turnofacil.data.auth

/** Autenticación local contra Room (tabla `usuario`) con contraseñas PBKDF2. */

import android.database.sqlite.SQLiteConstraintException
import com.example.turnofacil.data.local.dao.UserDao
import com.example.turnofacil.data.local.entity.UserEntity
import com.example.turnofacil.data.local.mapper.toDomain
import com.example.turnofacil.domain.model.AppError
import com.example.turnofacil.domain.model.Permiso
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Rol
import com.example.turnofacil.domain.model.Usuario
import com.example.turnofacil.domain.model.puede
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryImpl(
    private val userDao: UserDao,
    private val session: SessionRepository,
) : AuthRepository {

    override fun observarUsuarioActual(): Flow<Usuario?> =
        session.usuarioIdActual.flatMapLatest { id ->
            if (id == null) flowOf(null)
            else userDao.observeById(id).map { entity -> entity?.takeIf { it.activo }?.toDomain() }
        }

    override suspend fun usuarioActual(): Usuario? {
        val id = session.usuarioIdActual.value ?: return null
        return userDao.getById(id)?.takeIf { it.activo }?.toDomain()
    }

    override suspend fun login(email: String, password: String): Result<Usuario> {
        val entity = userDao.getByEmail(normalizar(email))
            ?: return Result.Failure(AppError.CREDENCIALES_INVALIDAS)
        // PBKDF2 es costoso a propósito: se calcula fuera del hilo principal.
        val valido = withContext(Dispatchers.Default) {
            PasswordHasher.verificar(password, entity.passwordHash, entity.salt)
        }
        if (!valido) return Result.Failure(AppError.CREDENCIALES_INVALIDAS)
        if (!entity.activo) return Result.Failure(AppError.USUARIO_INACTIVO)
        session.iniciar(entity.id)
        return Result.Success(entity.toDomain())
    }

    override suspend fun registrarCliente(nombre: String, email: String, password: String): Result<Usuario> {
        val correo = normalizar(email)
        if (userDao.getByEmail(correo) != null) return Result.Failure(AppError.EMAIL_YA_REGISTRADO)
        val credencial = withContext(Dispatchers.Default) { PasswordHasher.hash(password) }
        val entity = UserEntity(
            nombre = nombre.trim(),
            email = correo,
            passwordHash = credencial.hash,
            salt = credencial.salt,
            rol = Rol.CLIENTE,
        )
        val id = try {
            userDao.insert(entity)
        } catch (e: SQLiteConstraintException) {
            return Result.Failure(AppError.EMAIL_YA_REGISTRADO)
        }
        session.iniciar(id)
        return Result.Success(entity.copy(id = id).toDomain())
    }

    override fun logout() = session.cerrar()

    override fun observarUsuarios(): Flow<List<Usuario>> =
        userDao.observeAll().map { lista -> lista.map { it.toDomain() } }

    override suspend fun cambiarRol(usuarioId: Long, rol: Rol): Result<Unit> {
        val admin = adminActual() ?: return Result.Failure(AppError.SIN_PERMISO)
        // El admin no puede quitarse su propio rol (se quedaría sin acceso a esta pantalla).
        if (usuarioId == admin.id && rol != Rol.ADMIN) return Result.Failure(AppError.SIN_PERMISO)
        return if (userDao.updateRole(usuarioId, rol, System.currentTimeMillis()) > 0) Result.Success(Unit)
        else Result.Failure(AppError.NOT_FOUND)
    }

    override suspend fun activarDesactivar(usuarioId: Long, activo: Boolean): Result<Unit> {
        val admin = adminActual() ?: return Result.Failure(AppError.SIN_PERMISO)
        if (usuarioId == admin.id && !activo) return Result.Failure(AppError.SIN_PERMISO)
        return if (userDao.updateActive(usuarioId, activo, System.currentTimeMillis()) > 0) Result.Success(Unit)
        else Result.Failure(AppError.NOT_FOUND)
    }

    private suspend fun adminActual(): Usuario? =
        usuarioActual()?.takeIf { it.puede(Permiso.ADMINISTRAR_USUARIOS) }

    private fun normalizar(email: String) = email.trim().lowercase()
}
