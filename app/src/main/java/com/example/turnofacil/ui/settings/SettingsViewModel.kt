package com.example.turnofacil.ui.settings

/** ViewModel de Configuración: idioma, horario de atención y sincronización. */

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turnofacil.data.prefs.PreferenciasApp
import com.example.turnofacil.data.prefs.buscarActivity
import com.example.turnofacil.data.repository.SettingsRepository
import com.example.turnofacil.data.sync.SyncScheduler
import com.example.turnofacil.domain.model.BusinessHours
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.observeHours().collect { hours ->
                _uiState.update { it.copy(horaApertura = hours.open, horaCierre = hours.close) }
            }
        }
        viewModelScope.launch {
            settingsRepository.observeLastSync().collect { lastSync ->
                _uiState.update { it.copy(ultimaSyncMs = lastSync) }
            }
        }
        viewModelScope.launch {
            settingsRepository.observeAutoSync().collect { activa ->
                _uiState.update { it.copy(syncAutomatica = activa) }
            }
        }
    }

    fun cargarPreferencias(context: Context) {
        _uiState.update { it.copy(idioma = PreferenciasApp.idioma(context)) }
    }

    /** Guarda el idioma y recrea la Activity para que se vuelvan a leer los strings. */
    fun cambiarIdioma(context: Context, nuevoIdioma: String) {
        if (nuevoIdioma != _uiState.value.idioma) {
            PreferenciasApp.establecerIdioma(context, nuevoIdioma)
            _uiState.update { it.copy(idioma = nuevoIdioma) }
            context.buscarActivity()?.recreate()
        }
    }

    fun actualizarHoraApertura(hora: LocalTime) = guardarHorarios(hora, _uiState.value.horaCierre)

    fun actualizarHoraCierre(hora: LocalTime) = guardarHorarios(_uiState.value.horaApertura, hora)

    private fun guardarHorarios(apertura: LocalTime, cierre: LocalTime) {
        if (!apertura.isBefore(cierre)) {
            _uiState.update { it.copy(mensaje = MensajeSettings.HORARIO_INVALIDO) }
            return
        }
        viewModelScope.launch {
            settingsRepository.setHours(BusinessHours(open = apertura, close = cierre))
            _uiState.update { it.copy(mensaje = MensajeSettings.HORARIO_GUARDADO) }
        }
    }

    /** Activa o desactiva la sincronización periódica (WorkManager) y tras cada cambio. */
    fun cambiarSyncAutomatica(context: Context, activada: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAutoSync(activada)
            SyncScheduler.scheduleSync(context.applicationContext)
        }
    }

    fun sincronizarAhora(context: Context) {
        SyncScheduler.syncNow(context.applicationContext)
        _uiState.update { it.copy(mensaje = MensajeSettings.SINCRONIZACION_SOLICITADA) }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
