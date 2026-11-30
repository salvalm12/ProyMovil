package com.example.turnofacil.ui.auth

/** Estado y lógica de la pantalla de inicio de sesión (RF12). */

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

enum class ErrorLogin { CAMPOS_VACIOS, CREDENCIALES_INVALIDAS, USUARIO_INACTIVO }

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val mostrarPassword: Boolean = false,
    val cargando: Boolean = false,
    val error: ErrorLogin? = null,
    /** true tras un login correcto. TurnoFacilApp cambia sola a la app al detectar la sesión. */
    val loginExitoso: Boolean = false,
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(valor: String) = _uiState.update { it.copy(email = valor, error = null) }

    fun onPasswordChange(valor: String) = _uiState.update { it.copy(password = valor, error = null) }

    fun alternarMostrarPassword() = _uiState.update { it.copy(mostrarPassword = !it.mostrarPassword) }

    fun entrar() {
        val estado = _uiState.value
        if (estado.cargando) return
        if (estado.email.isBlank() || estado.password.isBlank()) {
            _uiState.update { it.copy(error = ErrorLogin.CAMPOS_VACIOS) }
            return
        }
        _uiState.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            val resultado = authRepository.login(estado.email, estado.password)
            _uiState.update {
                when (resultado) {
                    is Result.Success -> it.copy(cargando = false, loginExitoso = true, password = "")
                    is Result.Failure -> it.copy(
                        cargando = false,
                        error = if (resultado.error == AppError.USUARIO_INACTIVO) ErrorLogin.USUARIO_INACTIVO
                        else ErrorLogin.CREDENCIALES_INVALIDAS,
                    )
                }
            }
        }
    }
}
