package com.example.turnofacil.ui.admin

/** ViewModel que gestiona la lógica y operaciones de administración de servicios. */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turnofacil.data.fake.FakeServiceRepository
import com.example.turnofacil.data.repository.ServiceRepository
import com.example.turnofacil.domain.model.Service
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ServiceAdminViewModel(
    private val serviceRepository: ServiceRepository = FakeServiceRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ServiceAdminUiState())
    val uiState: StateFlow<ServiceAdminUiState> = _uiState.asStateFlow()

    init {
        cargarServicios()
    }

    private fun cargarServicios() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            serviceRepository.observeActive().collect { lista ->
                _uiState.update { it.copy(servicios = lista, isLoading = false) }
            }
        }
    }

    fun abrirDialogoCrear() {
        _uiState.update { it.copy(servicioEditando = null, mostrarDialogoServicio = true) }
    }

    fun abrirDialogoEditar(servicio: Service) {
        _uiState.update { it.copy(servicioEditando = servicio, mostrarDialogoServicio = true) }
    }

    fun cerrarDialogoServicio() {
        _uiState.update { it.copy(mostrarDialogoServicio = false, servicioEditando = null) }
    }

    fun guardarServicio(servicio: Service) {
        viewModelScope.launch {
            if (servicio.name.isBlank()) {
                _uiState.update { it.copy(mensajeError = "admin_error_nombre_vacio") }
                return@launch
            }
            if (servicio.price <= 0) {
                _uiState.update { it.copy(mensajeError = "admin_error_precio_invalido") }
                return@launch
            }
            if (servicio.durationMin <= 0) {
                _uiState.update { it.copy(mensajeError = "admin_error_duracion_invalida") }
                return@launch
            }

            if (servicio.id > 0) {
                serviceRepository.update(servicio)
            } else {
                serviceRepository.create(servicio)
            }
            cerrarDialogoServicio()
        }
    }

    fun solicitarEliminar(servicio: Service) {
        _uiState.update { it.copy(servicioParaBajaLogica = servicio, mostrarDialogoBajaLogica = true) }
    }

    fun confirmarBajaLogica() {
        val servicio = _uiState.value.servicioParaBajaLogica ?: return
        viewModelScope.launch {
            serviceRepository.deactivate(servicio.id)
            cerrarDialogoBajaLogica()
        }
    }

    fun cerrarDialogoBajaLogica() {
        _uiState.update { it.copy(mostrarDialogoBajaLogica = false, servicioParaBajaLogica = null) }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensajeError = null, mensajeExito = null) }
    }
}
