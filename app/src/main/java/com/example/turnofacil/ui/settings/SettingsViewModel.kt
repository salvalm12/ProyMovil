package com.example.turnofacil.ui.settings

/** ViewModel que gestiona las preferencias de configuración y sincronización. */

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turnofacil.data.fake.FakeSettingsRepository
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
    private val settingsRepository: SettingsRepository = FakeSettingsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observarPreferencias()
    }

    private fun observarPreferencias() {
        viewModelScope.launch {
            settingsRepository.observeHours().collect { hours ->
                _uiState.update {
                    it.copy(
                        horaApertura = hours.open.toString(),
                        horaCierre = hours.close.toString()
                    )
                }
            }
        }
        viewModelScope.launch {
            settingsRepository.observeLastSync().collect { lastSync ->
                _uiState.update { it.copy(ultimaSyncMs = lastSync) }
            }
        }
    }

    fun cargarPreferencias(context: Context) {
        val idiomaActual = PreferenciasApp.idioma(context)
        _uiState.update { it.copy(idioma = idiomaActual) }
    }

    fun cambiarIdioma(context: Context, nuevoIdioma: String) {
        if (nuevoIdioma != _uiState.value.idioma) {
            PreferenciasApp.establecerIdioma(context, nuevoIdioma)
            _uiState.update { it.copy(idioma = nuevoIdioma) }
            context.buscarActivity()?.recreate()
        }
    }

    fun actualizarHoraApertura(hora: String) {
        val cierre = _uiState.value.horaCierre
        guardarHorarios(hora, cierre)
    }

    fun actualizarHoraCierre(hora: String) {
        val apertura = _uiState.value.horaApertura
        guardarHorarios(apertura, hora)
    }

    fun toggleSyncAutomatica(activada: Boolean) {
        _uiState.update { it.copy(syncAutomatica = activada) }
    }

    fun guardarHorarios(apertura: String, cierre: String) {
        viewModelScope.launch {
            try {
                val open = LocalTime.parse(apertura)
                val close = LocalTime.parse(cierre)
                settingsRepository.setHours(BusinessHours(open = open, close = close))
                _uiState.update {
                    it.copy(
                        horaApertura = apertura,
                        horaCierre = cierre,
                        mensajeExito = "settings_horario_guardado"
                    )
                }
            } catch (e: Exception) {
                // Ignore parse errors
            }
        }
    }

    fun forzarSincronizacion(context: Context) {
        SyncScheduler.scheduleSync(context)
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensajeExito = null) }
    }
}
