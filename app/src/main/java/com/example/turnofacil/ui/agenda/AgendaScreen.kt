package com.example.turnofacil.ui.agenda

/** Pantalla de agenda: citas de un día, filtro por estado, indicador de sincronización y lista-detalle en tablet. */

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.turnofacil.R
import com.example.turnofacil.ui.theme.barraSuperiorColores
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.ui.components.EtiquetaEstado
import com.example.turnofacil.ui.components.SelectorFechaDialog
import com.example.turnofacil.ui.components.formatearFecha
import com.example.turnofacil.ui.components.formatearHora
import com.example.turnofacil.ui.navigation.WindowSizeCategory
import java.time.LocalDate

/**
 * - COMPACT (teléfono): solo la lista; "Ver detalle" navega a la ruta detail/{id}.
 * - MEDIUM / EXPANDED (tablet, horizontal): lista a la izquierda y [panelDetalle] a la derecha
 *   con la cita seleccionada (patrón lista-detalle).
 *
 * @param panelDetalle lo provee AppNavHost con un DetailViewModel que usa los repositorios reales.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaScreen(
    viewModel: AgendaViewModel,
    onVerDetalle: (Long) -> Unit,
    panelDetalle: @Composable (Long) -> Unit,
    modifier: Modifier = Modifier,
    windowSizeCategory: WindowSizeCategory = WindowSizeCategory.COMPACT,
    puedeConfirmar: Boolean = true,
    puedeCancelar: Boolean = true,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var citaSeleccionadaId by rememberSaveable { mutableStateOf<Long?>(null) }
    var mostrarCalendario by remember { mutableStateOf(false) }
    val dosPaneles = windowSizeCategory != WindowSizeCategory.COMPACT
    val permisos = PermisosTarjeta(
        confirmar = puedeConfirmar,
        cancelar = puedeCancelar,
        mostrarFecha = uiState.modoMisCitas,
        textoVacioRes = if (uiState.modoMisCitas) R.string.mis_citas_vacia else R.string.agenda_vacia,
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(if (uiState.modoMisCitas) R.string.mis_citas_titulo else R.string.agenda_titulo))
                },
                colors = barraSuperiorColores(),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            IndicadorSincronizacion(conectado = uiState.conectado, pendientes = uiState.cambiosPendientes)

            if (!uiState.modoMisCitas) {
                SelectorDia(
                    fecha = uiState.fecha,
                    onAnterior = viewModel::diaAnterior,
                    onSiguiente = viewModel::diaSiguiente,
                    onAbrirCalendario = { mostrarCalendario = true },
                    onHoy = { viewModel.seleccionarFecha(LocalDate.now()) },
                )
            }

            FilaFiltrosEstado(
                estadoSeleccionado = uiState.estadoFiltro,
                onSeleccionarEstado = viewModel::filtrarPorEstado
            )

            if (!dosPaneles) {
                ListaCitas(
                    citas = uiState.citas,
                    seleccionadaId = null,
                    onVerDetalle = onVerDetalle,
                    onConfirmar = viewModel::confirmarCita,
                    onCancelar = viewModel::cancelarCita,
                    permisos = permisos,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                // Si la cita seleccionada ya no está en la lista (cambió el día o el filtro), se toma la primera.
                val idDetalle = citaSeleccionadaId?.takeIf { id -> uiState.citas.any { it.id == id } }
                    ?: uiState.citas.firstOrNull()?.id

                Row(modifier = Modifier.fillMaxSize()) {
                    ListaCitas(
                        citas = uiState.citas,
                        seleccionadaId = idDetalle,
                        onVerDetalle = { id -> citaSeleccionadaId = id },
                        onConfirmar = viewModel::confirmarCita,
                        onCancelar = viewModel::cancelarCita,
                        permisos = permisos,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    VerticalDivider()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        if (idDetalle != null) {
                            panelDetalle(idDetalle)
                        } else {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(R.string.agenda_selecciona_cita),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarCalendario) {
        SelectorFechaDialog(
            fechaInicial = uiState.fecha,
            onConfirmar = viewModel::seleccionarFecha,
            onDismiss = { mostrarCalendario = false },
            permitirPasado = true,
        )
    }
}

/** Qué acciones y datos muestra cada tarjeta según el rol. */
private data class PermisosTarjeta(
    val confirmar: Boolean,
    val cancelar: Boolean,
    val mostrarFecha: Boolean,
    val textoVacioRes: Int,
)

@Composable
private fun ListaCitas(
    citas: List<Appointment>,
    seleccionadaId: Long?,
    onVerDetalle: (Long) -> Unit,
    onConfirmar: (Long) -> Unit,
    onCancelar: (Long) -> Unit,
    permisos: PermisosTarjeta,
    modifier: Modifier = Modifier,
) {
    if (citas.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(text = stringResource(permisos.textoVacioRes), style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(citas, key = { it.id }) { cita ->
                TarjetaCitaAgenda(
                    cita = cita,
                    permisos = permisos,
                    seleccionada = cita.id == seleccionadaId,
                    onVerDetalle = { onVerDetalle(cita.id) },
                    onConfirmar = { onConfirmar(cita.id) },
                    onCancelar = { onCancelar(cita.id) },
                )
            }
        }
    }
}

@Composable
private fun SelectorDia(
    fecha: LocalDate,
    onAnterior: () -> Unit,
    onSiguiente: () -> Unit,
    onAbrirCalendario: () -> Unit,
    onHoy: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onAnterior) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.agenda_dia_anterior),
            )
        }
        TextButton(onClick = onAbrirCalendario, modifier = Modifier.weight(1f)) {
            Icon(
                painter = painterResource(R.drawable.ic_calendar_today),
                contentDescription = null,
            )
            Spacer(Modifier.width(8.dp))
            Text(formatearFecha(fecha), style = MaterialTheme.typography.titleMedium)
        }
        IconButton(onClick = onSiguiente) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.agenda_dia_siguiente),
                modifier = Modifier.rotate(180f),
            )
        }
        if (fecha != LocalDate.now()) {
            TextButton(onClick = onHoy) { Text(stringResource(R.string.agenda_hoy)) }
        }
    }
}

@Composable
private fun IndicadorSincronizacion(
    conectado: Boolean,
    pendientes: Int,
    modifier: Modifier = Modifier
) {
    val sincronizado = conectado && pendientes == 0
    val containerColor = when {
        sincronizado -> MaterialTheme.colorScheme.primaryContainer
        conectado -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val contentColor = when {
        sincronizado -> MaterialTheme.colorScheme.onPrimaryContainer
        conectado -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onTertiaryContainer
    }
    val texto = when {
        sincronizado -> stringResource(R.string.agenda_sync_conectado)
        conectado -> stringResource(R.string.agenda_sync_pendiente, pendientes)
        else -> stringResource(R.string.agenda_sync_sin_conexion, pendientes)
    }

    Surface(color = containerColor, contentColor = contentColor, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_sync),
                contentDescription = null,
            )
            Spacer(Modifier.width(8.dp))
            Text(text = texto, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun FilaFiltrosEstado(
    estadoSeleccionado: AppointmentStatus?,
    onSeleccionarEstado: (AppointmentStatus?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = estadoSeleccionado == null,
            onClick = { onSeleccionarEstado(null) },
            label = { Text(stringResource(R.string.agenda_filtro_todos)) }
        )
        FilterChip(
            selected = estadoSeleccionado == AppointmentStatus.PENDING,
            onClick = { onSeleccionarEstado(AppointmentStatus.PENDING) },
            label = { Text(stringResource(R.string.agenda_filtro_pendiente)) }
        )
        FilterChip(
            selected = estadoSeleccionado == AppointmentStatus.CONFIRMED,
            onClick = { onSeleccionarEstado(AppointmentStatus.CONFIRMED) },
            label = { Text(stringResource(R.string.agenda_filtro_confirmada)) }
        )
        FilterChip(
            selected = estadoSeleccionado == AppointmentStatus.CANCELED,
            onClick = { onSeleccionarEstado(AppointmentStatus.CANCELED) },
            label = { Text(stringResource(R.string.agenda_filtro_cancelada)) }
        )
    }
}

@Composable
private fun TarjetaCitaAgenda(
    cita: Appointment,
    permisos: PermisosTarjeta,
    seleccionada: Boolean,
    onVerDetalle: () -> Unit,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tipoTexto = if (cita.attentionType == AttentionType.IN_STORE) {
        stringResource(R.string.agendar_tipo_local)
    } else {
        stringResource(R.string.agendar_tipo_domicilio)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = if (seleccionada) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        } else {
            CardDefaults.cardColors()
        },
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (permisos.mostrarFecha) "${formatearFecha(cita.date)} · ${formatearHora(cita.time)}"
                    else formatearHora(cita.time),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                EtiquetaEstado(estado = cita.status)
            }
            Text(
                text = cita.customerName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.agenda_servicio_y_tipo, cita.service.name, tipoTexto),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onVerDetalle) {
                    Text(stringResource(R.string.agenda_ver_detalle))
                }
                if (permisos.confirmar && cita.status == AppointmentStatus.PENDING) {
                    TextButton(onClick = onConfirmar) {
                        Text(stringResource(R.string.agenda_accion_confirmar))
                    }
                }
                if (permisos.cancelar && cita.status != AppointmentStatus.CANCELED) {
                    TextButton(onClick = onCancelar) {
                        Text(
                            text = stringResource(R.string.agenda_accion_cancelar),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}
