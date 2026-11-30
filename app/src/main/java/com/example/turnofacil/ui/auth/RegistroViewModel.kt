package com.example.turnofacil.ui.auth

/** Registro de nuevos clientes: valida los datos y crea la cuenta con rol CLIENTE. */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turnofacil.data.auth.AuthRepository
import com.example.turnofacil.domain.model.AppError
import com.example.turnofacil.domain.model.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistroUiState(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val errorNombre: Boolean = false,
    val errorEmail: Boolean = false,
    /** Menos de 8 caracteres o sin letra y número. */
    val errorPassword: Boolean = false,
    val errorConfirmacion: Boolean = false,
    val errorEmailRegistrado: Boolean = false,
    val errorGeneral: Boolean = false,
    val cargando: Boolean = false,
    val registroExitoso: Boolean = false,
)

class RegistroViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v, errorNombre = false) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, errorEmail = false, errorEmailRegistrado = false) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, errorPassword = false) }
    fun onConfirmacionChange(v: String) = _uiState.update { it.copy(confirmacion = v, errorConfirmacion = false) }

    fun registrar() {
        val s = _uiState.value
        if (s.cargando) return
        val errores = s.copy(
            errorNombre = s.nombre.isBlank(),
            errorEmail = !esEmailValido(s.email),
            errorPassword = !esPasswordSegura(s.password),
            errorConfirmacion = s.password != s.confirmacion,
            errorGeneral = false,
        )
        if (errores.errorNombre || errores.errorEmail || errores.errorPassword || errores.errorConfirmacion) {
            _uiState.value = errores
            return
        }
        _uiState.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val resultado = authRepository.registrarCliente(s.nombre, s.email, s.password)
            _uiState.update {
                when (resultado) {
                    is Result.Success -> it.copy(cargando = false, registroExitoso = true)
                    is Result.Failure -> if (resultado.error == AppError.EMAIL_YA_REGISTRADO) {
                        it.copy(cargando = false, errorEmailRegistrado = true)
                    } else {
                        it.copy(cargando = false, errorGeneral = true)
                    }
                }
            }
        }
    }

    companion object {
        private val PATRON_EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

        fun esEmailValido(email: String): Boolean = PATRON_EMAIL.matches(email.trim())

        /** Mínimo 8 caracteres, con al menos una letra y un número. */
        fun esPasswordSegura(password: String): Boolean =
            password.length >= 8 && password.any { it.isLetter() } && password.any { it.isDigit() }
    }
}
