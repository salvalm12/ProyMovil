package com.example.turnofacil

import com.example.turnofacil.data.fake.FakeAppointmentRepository
import com.example.turnofacil.data.fake.FakeServiceRepository
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.ui.agenda.AgendaViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class AgendaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `filtra por fecha y por estado`() = runTest(mainDispatcherRule.testDispatcher) {
        val citaRepo = FakeAppointmentRepository(FakeServiceRepository())
        val manana = LocalDate.now().plusDays(1)
        citaRepo.book(1, "Ana", AttentionType.IN_STORE, emptySet(), manana, LocalTime.of(10, 0))
        citaRepo.book(2, "Luis", AttentionType.AT_HOME, emptySet(), manana, LocalTime.of(11, 0))

        val online = MutableStateFlow(true)
        val viewModel = AgendaViewModel(citaRepo, online)
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.seleccionarFecha(manana)
        assertEquals(2, viewModel.uiState.value.citas.size)

        viewModel.cancelarCita(viewModel.uiState.value.citas.first().id)
        viewModel.filtrarPorEstado(AppointmentStatus.CANCELED)
        assertEquals(1, viewModel.uiState.value.citas.size)

        online.value = false
        assertFalse(viewModel.uiState.value.conectado)
    }

    @Test
    fun `mis citas muestra solo las del usuario`() = runTest(mainDispatcherRule.testDispatcher) {
        val citaRepo = FakeAppointmentRepository(FakeServiceRepository())
        val manana = LocalDate.now().plusDays(1)
        citaRepo.usuarioIdParaNuevasCitas = 3L
        citaRepo.book(1, "Cliente Demo", AttentionType.IN_STORE, emptySet(), manana, LocalTime.of(10, 0))
        citaRepo.usuarioIdParaNuevasCitas = 9L
        citaRepo.book(2, "Otra persona", AttentionType.IN_STORE, emptySet(), manana, LocalTime.of(11, 0))

        val viewModel = AgendaViewModel(citaRepo, MutableStateFlow(true), usuarioId = 3L)
        backgroundScope.launch { viewModel.uiState.collect {} }

        assertEquals(1, viewModel.uiState.value.citas.size)
        assertEquals("Cliente Demo", viewModel.uiState.value.citas.first().customerName)
        assertTrue(viewModel.uiState.value.modoMisCitas)
    }
}
