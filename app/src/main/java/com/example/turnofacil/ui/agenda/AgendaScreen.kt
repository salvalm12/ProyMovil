package com.example.turnofacil.ui.agenda

/** Pantalla de agenda diaria que muestra citas y filtros por estado o fecha. */

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.turnofacil.R
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.ui.components.EtiquetaEstado
import com.example.turnofacil.ui.detail.DetailScreen
import com.example.turnofacil.ui.navigation.WindowSizeCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaScreen(
    onVerDetalle: (String) -> Unit,
    windowSizeCategory: WindowSizeCategory = WindowSizeCategory.COMPACT,
    modifier: Modifier = Modifier,
    viewModel: AgendaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var citaSeleccionadaId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.agenda_titulo)) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            IndicadorSincronizacion(estaSincronizado = uiState.estaSincronizado)

            FilaFiltrosEstado(
                estadoSeleccionado = uiState.estadoFiltro,
                onSeleccionarEstado = viewModel::filtrarPorEstado
            )

            if (windowSizeCategory == WindowSizeCategory.COMPACT) {
                if (uiState.citas.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.agenda_vacia),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.citas, key = { it.id }) { cita ->
                            TarjetaCitaAgenda(
                                cita = cita,
                                onVerDetalle = onVerDetalle,
                                onConfirmar = { viewModel.confirmarCita(cita.id.toString()) },
                                onCancelar = { viewModel.cancelarCita(cita.id.toString()) }
                            )
                        }
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (uiState.citas.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.agenda_vacia),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(uiState.citas, key = { it.id }) { cita ->
                                    TarjetaCitaAgenda(
                                        cita = cita,
                                        onVerDetalle = { idStr ->
                                            citaSeleccionadaId = idStr
                                        },
                                        onConfirmar = { viewModel.confirmarCita(cita.id.toString()) },
                                        onCancelar = { viewModel.cancelarCita(cita.id.toString()) }
                                    )
                                }
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        val idParam = citaSeleccionadaId ?: uiState.citas.firstOrNull()?.id?.toString() ?: "0"
                        if (idParam != "0") {
                            DetailScreen(
                                citaIdParam = idParam,
                                onVolver = {}
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.agenda_vacia),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IndicadorSincronizacion(
    estaSincronizado: Boolean,
    modifier: Modifier = Modifier
) {
    val containerColor = if (estaSincronizado) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val contentColor = if (estaSincronizado) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }

    Surface(
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(
                    if (estaSincronizado) R.string.agenda_sync_conectado else R.string.agenda_sync_pendiente
                ),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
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
    onVerDetalle: (String) -> Unit,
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
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                    text = cita.time.toString(),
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
                text = "${cita.service.name} · $tipoTexto",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { onVerDetalle(cita.id.toString()) }) {
                    Text(stringResource(R.string.agenda_ver_detalle))
                }
                if (cita.status == AppointmentStatus.PENDING) {
                    TextButton(onClick = onConfirmar) {
                        Text(stringResource(R.string.agenda_accion_confirmar))
                    }
                }
                if (cita.status != AppointmentStatus.CANCELED) {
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
