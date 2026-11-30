package com.example.turnofacil.ui.screens

/** Pantalla para agendar una nueva cita: servicio, cliente, tipo, adicionales, fecha y hora. */

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.turnofacil.R
import com.example.turnofacil.ui.theme.barraSuperiorColores
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.ui.components.SelectorFechaDialog
import com.example.turnofacil.ui.components.SelectorHoraDialog
import com.example.turnofacil.ui.components.formatearFecha
import com.example.turnofacil.ui.components.formatearHora
import com.example.turnofacil.ui.components.formatearPrecio
import com.example.turnofacil.ui.navigation.WindowSizeCategory
import com.example.turnofacil.ui.viewmodel.Adicional
import com.example.turnofacil.ui.viewmodel.AgendarCitaUiState
import java.time.LocalDate
import java.time.LocalTime

/**
 * - Teléfono (COMPACT): un solo formulario con el total y el botón al final.
 * - Tablet / horizontal (MEDIUM, EXPANDED): formulario a la izquierda y un panel de
 *   resumen fijo a la derecha con el total y el botón Confirmar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendarCitaScreen(
    uiState: AgendarCitaUiState,
    onNombreChange: (String) -> Unit,
    onServicioChange: (Service) -> Unit,
    onTipoAtencionChange: (AttentionType) -> Unit,
    onAdicionalToggle: (Adicional) -> Unit,
    onFechaChange: (LocalDate) -> Unit,
    onHoraChange: (LocalTime) -> Unit,
    onConfirmar: () -> Unit,
    onGuardado: () -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    windowSizeCategory: WindowSizeCategory = WindowSizeCategory.COMPACT,
) {
    // Navega solo cuando la cita realmente se guardó en Room.
    LaunchedEffect(uiState.guardadoExitoso) {
        if (uiState.guardadoExitoso) onGuardado()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                colors = barraSuperiorColores(),
                title = { Text(stringResource(R.string.agendar_titulo)) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.accion_volver),
                        )
                    }
                }
            )
        },
    ) { innerPadding ->
        if (uiState.cargando) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
        } else if (windowSizeCategory == WindowSizeCategory.COMPACT) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                CamposFormulario(
                    uiState, onNombreChange, onServicioChange, onTipoAtencionChange,
                    onAdicionalToggle, onFechaChange, onHoraChange,
                )
                ResumenYConfirmar(uiState, onConfirmar)
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.4f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    CamposFormulario(
                        uiState, onNombreChange, onServicioChange, onTipoAtencionChange,
                        onAdicionalToggle, onFechaChange, onHoraChange,
                    )
                }
                Card(modifier = Modifier.weight(1f).widthIn(max = 420.dp)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.agendar_resumen),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        uiState.servicioSeleccionado?.let {
                            Text("${it.name} · ${stringResource(R.string.precio_formato, formatearPrecio(it.price))}")
                        }
                        uiState.adicionalesSeleccionados.forEach {
                            Text(
                                text = "+ ${it.nombre} · ${stringResource(R.string.precio_formato, formatearPrecio(it.precio))}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        Text(
                            text = formatearFecha(uiState.fecha) + (uiState.hora?.let { " · " + formatearHora(it) } ?: ""),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        HorizontalDivider()
                        ResumenYConfirmar(uiState, onConfirmar)
                    }
                }
            }
        }
    }
}

@Composable
private fun CamposFormulario(
    uiState: AgendarCitaUiState,
    onNombreChange: (String) -> Unit,
    onServicioChange: (Service) -> Unit,
    onTipoAtencionChange: (AttentionType) -> Unit,
    onAdicionalToggle: (Adicional) -> Unit,
    onFechaChange: (LocalDate) -> Unit,
    onHoraChange: (LocalTime) -> Unit,
) {
    var menuServicios by remember { mutableStateOf(false) }
    var mostrarFecha by remember { mutableStateOf(false) }
    var mostrarHora by remember { mutableStateOf(false) }

    // Nombre del cliente
    OutlinedTextField(
        value = uiState.nombreCliente,
        onValueChange = onNombreChange,
        label = { Text(stringResource(R.string.agendar_nombre)) },
        isError = uiState.errorNombreVacio,
        readOnly = !uiState.nombreEditable,
        supportingText = {
            if (uiState.errorNombreVacio) {
                Text(stringResource(R.string.agendar_error_nombre), color = MaterialTheme.colorScheme.error)
            }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )

    // Servicio (menú desplegable)
    Text(stringResource(R.string.agendar_servicio), style = MaterialTheme.typography.titleSmall)
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { menuServicios = true }, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = uiState.servicioSeleccionado?.let {
                    "${it.name} — " + stringResource(R.string.precio_formato, formatearPrecio(it.price))
                } ?: stringResource(R.string.agendar_seleccionar_servicio),
                modifier = Modifier.weight(1f),
            )
        }
        DropdownMenu(expanded = menuServicios, onDismissRequest = { menuServicios = false }) {
            uiState.serviciosDisponibles.forEach { servicio ->
                DropdownMenuItem(
                    text = {
                        Text("${servicio.name} — " + stringResource(R.string.precio_formato, formatearPrecio(servicio.price)))
                    },
                    onClick = {
                        onServicioChange(servicio)
                        menuServicios = false
                    },
                )
            }
        }
    }
    if (uiState.errorGeneral) {
        Text(
            text = stringResource(R.string.agendar_error_general),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }

    // Tipo de atención (RadioButton)
    Text(stringResource(R.string.agendar_tipo_atencion), style = MaterialTheme.typography.titleSmall)
    Column {
        FilaRadio(
            texto = stringResource(R.string.agendar_tipo_local),
            seleccionado = uiState.tipoAtencion == AttentionType.IN_STORE,
            onClick = { onTipoAtencionChange(AttentionType.IN_STORE) },
        )
        FilaRadio(
            texto = stringResource(R.string.agendar_tipo_domicilio),
            seleccionado = uiState.tipoAtencion == AttentionType.AT_HOME,
            onClick = { onTipoAtencionChange(AttentionType.AT_HOME) },
        )
    }

    // Adicionales (Checkbox)
    if (uiState.adicionalesDisponibles.isNotEmpty()) {
        Text(stringResource(R.string.agendar_adicionales), style = MaterialTheme.typography.titleSmall)
        Column {
            uiState.adicionalesDisponibles.forEach { adicional ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAdicionalToggle(adicional) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = uiState.adicionalesSeleccionados.contains(adicional),
                        onCheckedChange = { onAdicionalToggle(adicional) },
                    )
                    Text("${adicional.nombre} (+" + stringResource(R.string.precio_formato, formatearPrecio(adicional.precio)) + ")")
                }
            }
        }
    }

    // Fecha (DatePicker)
    Text(stringResource(R.string.agendar_fecha), style = MaterialTheme.typography.titleSmall)
    OutlinedButton(onClick = { mostrarFecha = true }, modifier = Modifier.fillMaxWidth()) {
        Icon(painterResource(R.drawable.ic_calendar_today), contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(formatearFecha(uiState.fecha))
    }

    // Hora (TimePicker)
    Text(stringResource(R.string.agendar_hora), style = MaterialTheme.typography.titleSmall)
    OutlinedButton(onClick = { mostrarHora = true }, modifier = Modifier.fillMaxWidth()) {
        Icon(painterResource(R.drawable.ic_schedule), contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(uiState.hora?.let { formatearHora(it) } ?: stringResource(R.string.agendar_seleccionar_hora))
    }
    Text(
        text = stringResource(
            R.string.agendar_horario_atencion,
            formatearHora(uiState.horaApertura),
            formatearHora(uiState.horaCierre),
        ),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    MensajeError(uiState.errorHoraVacia, R.string.agendar_error_hora_vacia)
    MensajeError(uiState.errorHoraFueraHorario, R.string.agendar_error_fuera_horario)
    MensajeError(uiState.errorFechaPasada, R.string.agendar_error_fecha_pasada)
    MensajeError(uiState.errorHorarioOcupado, R.string.agendar_error_horario_ocupado)

    if (mostrarFecha) {
        SelectorFechaDialog(
            fechaInicial = uiState.fecha,
            onConfirmar = onFechaChange,
            onDismiss = { mostrarFecha = false },
        )
    }
    if (mostrarHora) {
        SelectorHoraDialog(
            titulo = stringResource(R.string.agendar_hora),
            horaInicial = uiState.hora ?: uiState.horaApertura,
            onConfirmar = onHoraChange,
            onDismiss = { mostrarHora = false },
        )
    }
}

@Composable
private fun ResumenYConfirmar(uiState: AgendarCitaUiState, onConfirmar: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.agendar_total), style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.precio_formato, formatearPrecio(uiState.total)),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    Button(
        onClick = onConfirmar,
        enabled = !uiState.guardando,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (uiState.guardando) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
            )
        } else {
            Text(stringResource(R.string.agendar_confirmar))
        }
    }
}

@Composable
private fun MensajeError(visible: Boolean, textoRes: Int) {
    if (visible) {
        Text(
            text = stringResource(textoRes),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun FilaRadio(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectable(selected = seleccionado, onClick = onClick, role = Role.RadioButton),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = seleccionado, onClick = onClick)
        Text(texto)
    }
}
