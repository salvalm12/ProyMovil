package com.example.turnofacil.ui.settings

/** Pantalla de configuración: idioma, horario de atención y sincronización (RF7). */

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.turnofacil.R
import com.example.turnofacil.ui.theme.barraSuperiorColores
import com.example.turnofacil.data.prefs.PreferenciasApp
import com.example.turnofacil.domain.model.Usuario
import com.example.turnofacil.ui.components.nombreRol
import com.example.turnofacil.ui.components.SelectorHoraDialog
import com.example.turnofacil.ui.components.formatearHora
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    usuario: Usuario,
    /** Solo ADMIN cambia horario y sincronización; los demás roles solo el idioma. */
    puedeConfigurar: Boolean,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.cargarPreferencias(context)
    }

    val textos = mapOf(
        MensajeSettings.HORARIO_GUARDADO to stringResource(R.string.settings_horario_guardado),
        MensajeSettings.HORARIO_INVALIDO to stringResource(R.string.settings_horario_invalido),
        MensajeSettings.SINCRONIZACION_SOLICITADA to stringResource(R.string.settings_sync_solicitada),
    )
    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let { mensaje ->
            viewModel.limpiarMensajes()
            snackbarHostState.showSnackbar(textos.getValue(mensaje))
        }
    }

    val ultimaSync = uiState.ultimaSyncMs?.let { ms ->
        Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(
            DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
                .withLocale(Locale.getDefault())
        )
    } ?: stringResource(R.string.settings_nunca)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text(stringResource(R.string.settings_titulo)) }, colors = barraSuperiorColores()) },
    ) { innerPadding ->
        // En tablet el contenido se centra con un ancho máximo para que sea legible.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Cuenta (RF12)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(stringResource(R.string.settings_cuenta), style = MaterialTheme.typography.titleMedium)
                        Text(usuario.nombre, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = usuario.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(R.string.settings_rol, nombreRol(usuario.rol)),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = onCerrarSesion, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = stringResource(R.string.settings_cerrar_sesion),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }

                // Idioma (RNF3)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.settings_idioma), style = MaterialTheme.typography.titleMedium)
                        FilaIdiomaSettings(
                            texto = stringResource(R.string.settings_idioma_sistema),
                            seleccionado = uiState.idioma == PreferenciasApp.IDIOMA_SISTEMA,
                            onClick = { viewModel.cambiarIdioma(context, PreferenciasApp.IDIOMA_SISTEMA) },
                        )
                        FilaIdiomaSettings(
                            texto = stringResource(R.string.settings_idioma_es),
                            seleccionado = uiState.idioma == PreferenciasApp.IDIOMA_ES,
                            onClick = { viewModel.cambiarIdioma(context, PreferenciasApp.IDIOMA_ES) },
                        )
                        FilaIdiomaSettings(
                            texto = stringResource(R.string.settings_idioma_en),
                            seleccionado = uiState.idioma == PreferenciasApp.IDIOMA_EN,
                            onClick = { viewModel.cambiarIdioma(context, PreferenciasApp.IDIOMA_EN) },
                        )
                    }
                }

                // Horario de atención: lo usa Agendar para validar la hora (solo ADMIN).
                if (puedeConfigurar) Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(stringResource(R.string.settings_horario), style = MaterialTheme.typography.titleMedium)
                        CampoHoraSettings(
                            etiqueta = stringResource(R.string.settings_horario_apertura),
                            valor = uiState.horaApertura,
                            onValor = viewModel::actualizarHoraApertura,
                        )
                        CampoHoraSettings(
                            etiqueta = stringResource(R.string.settings_horario_cierre),
                            valor = uiState.horaCierre,
                            onValor = viewModel::actualizarHoraCierre,
                        )
                    }
                }

                // Sincronización (RF9, solo ADMIN)
                if (puedeConfigurar) Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(R.string.settings_sync_activada),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(
                                checked = uiState.syncAutomatica,
                                onCheckedChange = { viewModel.cambiarSyncAutomatica(context, it) },
                            )
                        }
                        Text(
                            text = stringResource(R.string.settings_sync_descripcion),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        HorizontalDivider()
                        Text(
                            text = stringResource(R.string.settings_ultima_sincronizacion_valor, ultimaSync),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        OutlinedButton(
                            onClick = { viewModel.sincronizarAhora(context) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_sync),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.settings_sincronizar_ahora))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaIdiomaSettings(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = seleccionado, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = seleccionado, onClick = null)
        Spacer(Modifier.width(8.dp))
        Text(texto)
    }
}

@Composable
private fun CampoHoraSettings(
    etiqueta: String,
    valor: LocalTime,
    onValor: (LocalTime) -> Unit,
) {
    var mostrarDialogo by remember { mutableStateOf(false) }

    OutlinedButton(onClick = { mostrarDialogo = true }, modifier = Modifier.fillMaxWidth()) {
        Icon(
            painter = painterResource(R.drawable.ic_schedule),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.settings_etiqueta_valor, etiqueta, formatearHora(valor)),
            modifier = Modifier.weight(1f),
        )
    }

    if (mostrarDialogo) {
        SelectorHoraDialog(
            titulo = etiqueta,
            horaInicial = valor,
            onConfirmar = onValor,
            onDismiss = { mostrarDialogo = false },
        )
    }
}
