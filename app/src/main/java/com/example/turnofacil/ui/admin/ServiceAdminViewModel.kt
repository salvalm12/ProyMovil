package com.example.turnofacil.ui.admin

/** ViewModel que gestiona alta, edición y baja lógica de servicios. */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turnofacil.data.repository.ServiceRepository
import com.example.turnofacil.domain.model.Service
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ServiceAdminViewModel(
    private val serviceRepository: ServiceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ServiceAdminUiState())
    val uiState: StateFlow<ServiceAdminUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            serviceRepository.observeAll().collect { lista ->
                _uiState.update {
                    it.copy(
                        servicios = lista.sortedWith(compareByDescending<Service> { s -> s.active }.thenBy { s -> s.name }),
                        isLoading = false
                    )
                }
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

    /**
     * Valida y guarda. Al editar se parte del servicio original (copy) para conservar
     * su remoteId; si no, el servidor no sabría qué registro actualizar.
     */
    fun guardarServicio(nombre: String, precioTexto: String, duracionTexto: String, activo: Boolean) {
        val precio = precioTexto.replace(',', '.').toDoubleOrNull()
        val duracion = duracionTexto.toIntOrNull()
        val error = when {
            nombre.isBlank() -> MensajeAdmin.NOMBRE_VACIO
            precio == null || precio <= 0 -> MensajeAdmin.PRECIO_INVALIDO
            duracion == null || duracion <= 0 -> MensajeAdmin.DURACION_INVALIDA
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(mensaje = error) }
            return
        }

        val original = _uiState.value.servicioEditando
        viewModelScope.launch {
            if (original != null) {
                serviceRepository.update(
                    original.copy(name = nombre.trim(), price = precio!!, durationMin = duracion!!, active = activo)
                )
            } else {
                serviceRepository.create(
                    Service(name = nombre.trim(), price = precio!!, durationMin = duracion!!, active = activo)
                )
            }
            cerrarDialogoServicio()
            _uiState.update { it.copy(mensaje = MensajeAdmin.GUARDADO) }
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
            _uiState.update { it.copy(mensaje = MensajeAdmin.DADO_DE_BAJA) }
        }
    }

    fun cerrarDialogoBajaLogica() {
        _uiState.update { it.copy(mostrarDialogoBajaLogica = false, servicioParaBajaLogica = null) }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
