package com.example.turnofacil.data.auth

/** Punto único donde los repositorios preguntan quién es el usuario y qué puede hacer. */

import com.example.turnofacil.domain.model.Permiso
import com.example.turnofacil.domain.model.Usuario
import com.example.turnofacil.domain.model.puede

interface ControlAcceso {
    suspend fun usuario(): Usuario?
    suspend fun puede(permiso: Permiso): Boolean
}

/** Usa la sesión real: sin sesión no se permite nada. */
class ControlAccesoSesion(private val authRepository: AuthRepository) : ControlAcceso {
    override suspend fun usuario(): Usuario? = authRepository.usuarioActual()
    override suspend fun puede(permiso: Permiso): Boolean = usuario()?.puede(permiso) == true
}

/** Para pruebas unitarias y el SyncWorker: no restringe nada. */
object SinRestricciones : ControlAcceso {
    override suspend fun usuario(): Usuario? = null
    override suspend fun puede(permiso: Permiso): Boolean = true
}
