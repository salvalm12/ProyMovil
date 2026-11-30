package com.example.turnofacil.data.auth

/** Guarda qué usuario tiene la sesión abierta (solo su id; nunca la contraseña). */

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SessionRepository {
    /** null = no hay sesión. */
    val usuarioIdActual: StateFlow<Long?>
    fun iniciar(usuarioId: Long)
    fun cerrar()
}

class SessionRepositoryImpl(context: Context) : SessionRepository {

    private val prefs = context.applicationContext
        .getSharedPreferences("turnofacil_sesion", Context.MODE_PRIVATE)

    private val _usuarioIdActual = MutableStateFlow(
        prefs.getLong(KEY_USUARIO, SIN_SESION).takeIf { it != SIN_SESION }
    )
    override val usuarioIdActual: StateFlow<Long?> = _usuarioIdActual.asStateFlow()

    override fun iniciar(usuarioId: Long) {
        prefs.edit().putLong(KEY_USUARIO, usuarioId).apply()
        _usuarioIdActual.value = usuarioId
    }

    override fun cerrar() {
        prefs.edit().remove(KEY_USUARIO).apply()
        _usuarioIdActual.value = null
    }

    private companion object {
        const val KEY_USUARIO = "usuario_id"
        const val SIN_SESION = -1L
    }
}

/** Sesión en memoria para pruebas y vistas previas. */
class FakeSessionRepository(inicial: Long? = null) : SessionRepository {
    private val _usuarioIdActual = MutableStateFlow(inicial)
    override val usuarioIdActual: StateFlow<Long?> = _usuarioIdActual.asStateFlow()
    override fun iniciar(usuarioId: Long) { _usuarioIdActual.value = usuarioId }
    override fun cerrar() { _usuarioIdActual.value = null }
}
