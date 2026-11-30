package com.example.turnofacil.ui.detail

/** Pantalla de detalle de cita: información completa, desglose de precio y acciones (RF5). */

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.turnofacil.R
import com.example.turnofacil.ui.theme.barraSuperiorColores
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.ui.components.EtiquetaEstado
import com.example.turnofacil.ui.components.FilaDetalle
import com.example.turnofacil.ui.components.SelectorFechaDialog
import com.example.turnofacil.ui.components.SelectorHoraDialog
import com.example.turnofacil.ui.components.formatearFecha
import com.example.turnofacil.ui.components.formatearHora
import com.example.turnofacil.ui.components.formatearPrecio
import java.time.LocalDate
import java.time.LocalTime

/**
 * @param onVolver null cuando la pantalla se muestra como panel derecho de la Agenda en
 *   tablet (no hay a dónde regresar, así que se oculta la flecha).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    onVolver: (() -> Unit)?,
    modifier: Modifier = Modifier,
    puedeConfirmar: Boolean = true,
    puedeReprogramar: Boolean = true,
    puedeCancelar: Boolean = true,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val textos = mapOf(
        MensajeDetalle.CONFIRMADA to stringResource(R.string.detail_exito_confirmada),
        MensajeDetalle.CANCELADA to stringResource(R.string.detail_exito_cancelada),
        MensajeDetalle.REPROGRAMADA to stringResource(R.string.detail_exito_reprogramada),
        MensajeDetalle.HORARIO_OCUPADO to stringResource(R.string.detail_error_horario_ocupado),
        MensajeDetalle.FUERA_HORARIO to stringResource(R.string.agendar_error_fuera_horario),
        MensajeDetalle.ERROR to stringResource(R.string.error_generico),
    )

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let { mensaje ->
            viewModel.limpiarMensajes()
            snackbarHostState.showSnackbar(textos.getValue(mensaje))
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = barraSuperiorColores(),
                title = { Text(stringResource(R.string.detail_titulo)) },
                navigationIcon = {
                    if (onVolver != null) {
                        IconButton(onClick = onVolver) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.accion_volver),
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        val cita = uiState.cita
        when {
            uiState.isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            cita == null -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.detail_no_encontrada),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.detail_precio_total),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = stringResource(R.string.precio_formato, formatearPrecio(uiState.precioTotal)),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            EtiquetaEstado(estado = cita.status)
                        }

                        HorizontalDivider()

                        // Desglose: total = servicio + adicionales
                        FilaPrecio(stringResource(R.string.detail_precio_base), uiState.precioBase)
                        if (uiState.precioAdicionales > 0) {
                            FilaPrecio(stringResource(R.string.detail_precio_adicionales), uiState.precioAdicionales)
                        }

                        HorizontalDivider()

                        FilaDetalle(stringResource(R.string.detail_cliente), cita.customerName)
                        FilaDetalle(stringResource(R.string.detail_servicio), cita.service.name)
                        FilaDetalle(
                            stringResource(R.string.detail_tipo_atencion),
                            stringResource(
                                if (cita.attentionType == AttentionType.IN_STORE) R.string.agendar_tipo_local
                                else R.string.agendar_tipo_domicilio
                            ),
                        )
                        FilaDetalle(
                            stringResource(R.string.detail_adicionales),
                            if (cita.addons.isEmpty()) "—" else cita.addons.joinToString(", ") { it.name },
                        )
                        FilaDetalle(
                            stringResource(R.string.detail_fecha_hora),
                            "${formatearFecha(cita.date)} · ${formatearHora(cita.time)}",
                        )
                    }
                }

                // Acciones (RF5)
                if (puedeConfirmar && cita.status == AppointmentStatus.PENDING) {
                    Button(onClick = viewModel::confirmarCita, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.detail_confirmar))
                    }
                }
                if (puedeReprogramar && cita.status != AppointmentStatus.CANCELED) {
                    OutlinedButton(onClick = viewModel::abrirDialogoReprogramar, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.detail_reprogramar))
                    }
                }
                if (puedeCancelar && cita.status != AppointmentStatus.CANCELED) {
                    OutlinedButton(onClick = viewModel::cancelarCita, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.detail_cancelar),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    val cita = uiState.cita
    if (uiState.mostrarDialogoReprogramar && cita != null) {
        DialogoReprogramarCita(
            fechaActual = cita.date,
            horaActual = cita.time,
            onDismiss = viewModel::cerrarDialogoReprogramar,
            onGuardar = viewModel::reprogramarCita,
        )
    }
}

@Composable
private fun FilaPrecio(etiqueta: String, monto: Double) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = etiqueta, style = MaterialTheme.typography.bodySmall)
        Text(
            text = stringResource(R.string.precio_formato, formatearPrecio(monto)),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Reprogramar con DatePicker + TimePicker (en lugar de escribir la fecha a mano). */
@Composable
private fun DialogoReprogramarCita(
    fechaActual: LocalDate,
    horaActual: LocalTime,
    onDismiss: () -> Unit,
    onGuardar: (LocalDate, LocalTime) -> Unit,
) {
    var fecha by remember { mutableStateOf(fechaActual) }
    var hora by remember { mutableStateOf(horaActual) }
    var mostrarFecha by remember { mutableStateOf(false) }
    var mostrarHora by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.detail_dialogo_reprogramar_titulo)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.detail_nueva_fecha), style = MaterialTheme.typography.labelMedium)
                OutlinedButton(onClick = { mostrarFecha = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(painterResource(R.drawable.ic_calendar_today), contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(formatearFecha(fecha))
                }
                Text(stringResource(R.string.detail_nueva_hora), style = MaterialTheme.typography.labelMedium)
                OutlinedButton(onClick = { mostrarHora = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(painterResource(R.drawable.ic_schedule), contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(formatearHora(hora))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onGuardar(fecha, hora) }) {
                Text(stringResource(R.string.accion_guardar))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.accion_cancelar))
            }
        },
    )

    if (mostrarFecha) {
        SelectorFechaDialog(
            fechaInicial = fecha,
            onConfirmar = { fecha = it },
            onDismiss = { mostrarFecha = false },
        )
    }
    if (mostrarHora) {
        SelectorHoraDialog(
            titulo = stringResource(R.string.detail_nueva_hora),
            horaInicial = hora,
            onConfirmar = { hora = it },
            onDismiss = { mostrarHora = false },
        )
    }
}
