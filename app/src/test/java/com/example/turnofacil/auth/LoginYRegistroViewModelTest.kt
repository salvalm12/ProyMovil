package com.example.turnofacil.auth

import com.example.turnofacil.MainDispatcherRule
import com.example.turnofacil.data.fake.FakeAuthRepository
import com.example.turnofacil.domain.model.Rol
import com.example.turnofacil.ui.auth.ErrorLogin
import com.example.turnofacil.ui.auth.LoginViewModel
import com.example.turnofacil.ui.auth.RegistroViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginYRegistroViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `login con campos vacios marca error`() {
        val vm = LoginViewModel(FakeAuthRepository())
        vm.entrar()
        assertEquals(ErrorLogin.CAMPOS_VACIOS, vm.uiState.value.error)
    }

    @Test
    fun `login con contrasena incorrecta marca credenciales invalidas`() {
        val vm = LoginViewModel(FakeAuthRepository())
        vm.onEmailChange("admin@turnofacil.com")
        vm.onPasswordChange("incorrecta")
        vm.entrar()
        assertEquals(ErrorLogin.CREDENCIALES_INVALIDAS, vm.uiState.value.error)
        assertFalse(vm.uiState.value.loginExitoso)
    }

    @Test
    fun `login correcto abre la sesion`() = runTest {
        val auth = FakeAuthRepository()
        val vm = LoginViewModel(auth)
        vm.onEmailChange(" Empleado@TurnoFacil.com ")
        vm.onPasswordChange("Empleado123")
        vm.entrar()
        assertTrue(vm.uiState.value.loginExitoso)
        assertEquals(Rol.EMPLEADO, auth.usuarioActual()?.rol)
    }

    @Test
    fun `registro valida email, contrasena y confirmacion`() {
        val vm = RegistroViewModel(FakeAuthRepository())
        vm.onNombreChange("Luis")
        vm.onEmailChange("luis@")
        vm.onPasswordChange("corta")
        vm.onConfirmacionChange("otra")
        vm.registrar()
        val s = vm.uiState.value
        assertTrue(s.errorEmail)
        assertTrue(s.errorPassword)
        assertTrue(s.errorConfirmacion)
        assertFalse(s.registroExitoso)
    }

    @Test
    fun `registro correcto crea un cliente y rechaza el email repetido`() = runTest {
        val auth = FakeAuthRepository()
        val vm = RegistroViewModel(auth)
        vm.onNombreChange("Luis")
        vm.onEmailChange("luis@correo.com")
        vm.onPasswordChange("Segura123")
        vm.onConfirmacionChange("Segura123")
        vm.registrar()
        assertTrue(vm.uiState.value.registroExitoso)
        assertEquals(Rol.CLIENTE, auth.usuarioActual()?.rol)

        val repetido = RegistroViewModel(auth)
        repetido.onNombreChange("Otro")
        repetido.onEmailChange("LUIS@correo.com")
        repetido.onPasswordChange("Segura123")
        repetido.onConfirmacionChange("Segura123")
        repetido.registrar()
        assertTrue(repetido.uiState.value.errorEmailRegistrado)
    }
}
