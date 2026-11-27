package com.example.turnofacil

import com.example.turnofacil.data.fake.FakeAppointmentRepository
import com.example.turnofacil.data.fake.FakeServiceRepository
import com.example.turnofacil.data.fake.FakeSettingsRepository
import com.example.turnofacil.ui.viewmodel.Adicional
import com.example.turnofacil.ui.viewmodel.AgendarCitaViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class AgendarCitaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val servicioRepo = FakeServiceRepository()
    private val settingsRepo = FakeSettingsRepository()
    private val citaRepo = FakeAppointmentRepository(servicioRepo, settingsRepo)

    private fun crearViewModel() = AgendarCitaViewModel(servicioRepo, citaRepo, settingsRepo)

    private val adicionalLavado = Adicional(1, "Lavado", 50.0)
    private val adicionalBarba = Adicional(4, "Barba", 80.0)

    @Test
    fun `total suma el precio del servicio mas los adicionales seleccionados`() {
        val viewModel = crearViewModel()

        assertEquals(150.0, viewModel.uiState.value.total, 0.01)

        viewModel.onAdicionalToggle(adicionalLavado)
        assertEquals(200.0, viewModel.uiState.value.total, 0.01)

        viewModel.onAdicionalToggle(adicionalBarba)
        assertEquals(280.0, viewModel.uiState.value.total, 0.01)

        viewModel.onAdicionalToggle(adicionalLavado)
        assertEquals(230.0, viewModel.uiState.value.total, 0.01)
    }

    @Test
    fun `nombre vacio marca error`() {
        val viewModel = crearViewModel()

        viewModel.onNombreChange("")
        viewModel.enviar()

        assertTrue(viewModel.uiState.value.errorNombreVacio)
        assertFalse(viewModel.uiState.value.guardadoExitoso)
    }

    @Test
    fun `sin hora marca error y no guarda`() {
        val viewModel = crearViewModel()

        viewModel.onNombreChange("Ana")
        viewModel.enviar()

        assertTrue(viewModel.uiState.value.errorHoraVacia)
        assertFalse(viewModel.uiState.value.guardadoExitoso)
    }

    @Test
    fun `hora fuera del horario de atencion marca error`() {
        val viewModel = crearViewModel()

        viewModel.onNombreChange("Ana")
        viewModel.onFechaChange(LocalDate.now().plusDays(1))
        viewModel.onHoraChange(LocalTime.of(20, 0))
        viewModel.enviar()

        assertTrue(viewModel.uiState.value.errorHoraFueraHorario)
        assertFalse(viewModel.uiState.value.guardadoExitoso)
    }

    @Test
    fun `cita valida se guarda y la segunda en el mismo horario se rechaza`() {
        val manana = LocalDate.now().plusDays(1)

        val primera = crearViewModel()
        primera.onNombreChange("Ana")
        primera.onFechaChange(manana)
        primera.onHoraChange(LocalTime.of(10, 0))
        primera.enviar()
        assertTrue(primera.uiState.value.guardadoExitoso)

        val segunda = crearViewModel()
        segunda.onNombreChange("Luis")
        segunda.onFechaChange(manana)
        segunda.onHoraChange(LocalTime.of(10, 0))
        segunda.enviar()
        assertTrue(segunda.uiState.value.errorHorarioOcupado)
        assertFalse(segunda.uiState.value.guardadoExitoso)
    }
}
