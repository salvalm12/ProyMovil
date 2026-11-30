package com.example.turnofacil.ui.usuarios

/** Gestión de usuarios (solo ADMIN): cambiar rol y activar/desactivar cuentas. */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turnofacil.data.auth.AuthRepository
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Rol
import com.example.turnofacil.domain.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MensajeUsuarios { ACTUALIZADO, NO_PERMITIDO }

data class UsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),
    /** Id del admin con sesión: no puede quitarse su rol ni desactivarse. */
    val miId: Long? = null,
    val cargando: Boolean = true,
    val mensaje: MensajeUsuarios? = null,
)

class UsuariosViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val mensaje = MutableStateFlow<MensajeUsuarios?>(null)

    val uiState: StateFlow<UsuariosUiState> = combine(
        authRepository.observarUsuarios(),
        authRepository.observarUsuarioActual(),
        mensaje,
    ) { usuarios, yo, msg ->
        UsuariosUiState(usuarios = usuarios, miId = yo?.id, cargando = false, mensaje = msg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UsuariosUiState())

    fun cambiarRol(usuario: Usuario, rol: Rol) {
        if (usuario.rol == rol) return
        viewModelScope.launch { informar(authRepository.cambiarRol(usuario.id, rol)) }
    }

    fun cambiarActivo(usuario: Usuario, activo: Boolean) {
        viewModelScope.launch { informar(authRepository.activarDesactivar(usuario.id, activo)) }
    }

    fun limpiarMensaje() {
        mensaje.value = null
    }

    private fun informar(resultado: Result<Unit>) {
        mensaje.value = if (resultado is Result.Success) MensajeUsuarios.ACTUALIZADO else MensajeUsuarios.NO_PERMITIDO
    }
}
