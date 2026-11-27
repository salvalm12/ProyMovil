package com.example.turnofacil

import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.ui.viewmodel.ServiciosViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class ServiciosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun serviciosInactivosNoAparecenEnLaLista() {
        val servicioActivo = Service(id = 1, name = "Corte", price = 100.0, durationMin = 30, active = true)
        val servicioInactivo = Service(id = 2, name = "Tinte Inactivo", price = 200.0, durationMin = 60, active = false)

        val repo = FakeServicioRepositorio(
            serviciosIniciales = listOf(servicioActivo, servicioInactivo),
        )
        val viewModel = ServiciosViewModel(repo)

        val state = viewModel.uiState.value

        assertFalse(state.cargando)
        assertEquals(1, state.servicios.size)
        assertEquals(1L, state.servicios.first().id)
    }
}
