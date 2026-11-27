package com.example.turnofacil.ui

import app.cash.turbine.test
import com.example.turnofacil.data.fake.FakeAppointmentRepository
import com.example.turnofacil.data.fake.FakeServiceRepository
import com.example.turnofacil.data.fake.FakeSettingsRepository
import com.example.turnofacil.ui.viewmodel.AgendarCitaViewModel
import com.example.turnofacil.ui.viewmodel.ServicioRepositorioDemo
import com.example.turnofacil.ui.viewmodel.CitaRepositorioDemo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AgendarCitaViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val servicioRepo = ServicioRepositorioDemo()
    private val citaRepo = CitaRepositorioDemo()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun test_actualizar_nombre_actualiza_estado() = runTest {
        val viewModel = AgendarCitaViewModel(servicioRepo, citaRepo)
        viewModel.onNombreChange("Carlos")
        assertEquals("Carlos", viewModel.uiState.value.nombreCliente)
        assertFalse(viewModel.uiState.value.errorNombreVacio)
    }

    @Test
    fun test_nombre_vacio_muestra_error() = runTest {
        val viewModel = AgendarCitaViewModel(servicioRepo, citaRepo)
        viewModel.onNombreChange("")
        viewModel.enviar()
        assertTrue(viewModel.uiState.value.errorNombreVacio)
    }
}
