package com.example.turnofacil

import com.example.turnofacil.data.fake.FakeServiceRepository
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
        val repo = FakeServiceRepository()
        val viewModel = ServiciosViewModel(repo)

        val state = viewModel.uiState.value

        assertFalse(state.cargando)
        assertEquals(5, state.servicios.size)
    }
}
