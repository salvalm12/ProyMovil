package com.example.turnofacil

import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.ui.viewmodel.Adicional
import com.example.turnofacil.ui.viewmodel.AgendarCitaViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AgendarCitaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val servicioPrueba = Service(id = 1, name = "Corte de cabello", price = 150.0, durationMin = 30, active = true)
    private val adicionalLavado = Adicional("Lavado", 50.0)
    private val adicionalMasaje = Adicional("Masaje", 80.0)

    @Test
    fun `total suma el precio del servicio mas los adicionales seleccionados`() {
        val servicioRepo = FakeServicioRepositorio(
            serviciosIniciales = listOf(servicioPrueba),
            adicionalesIniciales = listOf(adicionalLavado, adicionalMasaje),
        )
        val citaRepo = FakeCitaRepositorio()
        val viewModel = AgendarCitaViewModel(servicioRepo, citaRepo)

        assertEquals(150.0, viewModel.uiState.value.total, 0.01)

        viewModel.onAdicionalToggle(adicionalLavado)
        assertEquals(200.0, viewModel.uiState.value.total, 0.01)

        viewModel.onAdicionalToggle(adicionalMasaje)
        assertEquals(280.0, viewModel.uiState.value.total, 0.01)
    }

    @Test
    fun `nombre vacio marca error`() {
        val servicioRepo = FakeServicioRepositorio(serviciosIniciales = listOf(servicioPrueba))
        val citaRepo = FakeCitaRepositorio()
        val viewModel = AgendarCitaViewModel(servicioRepo, citaRepo)

        viewModel.onNombreChange("")
        viewModel.enviar()

        assertTrue(viewModel.uiState.value.errorNombreVacio)
    }
}
