package com.example.turnofacil.ui.admin

/** Pantalla de administración del catálogo: alta, edición, baja lógica y reactivación (RF6). */

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.turnofacil.R
import com.example.turnofacil.ui.theme.barraSuperiorColores
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.ui.components.formatearPrecio

/**
 * En teléfono se ve una columna de tarjetas; en tablet la cuadrícula adaptable
 * (GridCells.Adaptive) acomoda 2 o 3 columnas según el ancho disponible.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceAdminScreen(
    viewModel: ServiceAdminViewModel,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val textos = mapOf(
        MensajeAdmin.NOMBRE_VACIO to stringResource(R.string.admin_error_nombre_vacio),
        MensajeAdmin.PRECIO_INVALIDO to stringResource(R.string.admin_error_precio_invalido),
        MensajeAdmin.DURACION_INVALIDA to stringResource(R.string.admin_error_duracion_invalida),
        MensajeAdmin.GUARDADO to stringResource(R.string.admin_guardado),
        MensajeAdmin.DADO_DE_BAJA to stringResource(R.string.admin_dado_de_baja),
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
                title = { Text(stringResource(R.string.admin_titulo)) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.accion_volver),
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::abrirDialogoCrear) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.admin_nuevo_servicio),
                )
            }
        },
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 340.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(R.string.admin_subtitulo),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!uiState.isLoading && uiState.servicios.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(stringResource(R.string.admin_sin_servicios))
                }
            }
            items(uiState.servicios, key = { it.id }) { servicio ->
                TarjetaServicio(
                    servicio = servicio,
                    onEditar = { viewModel.abrirDialogoEditar(servicio) },
                    onEliminar = { viewModel.solicitarEliminar(servicio) },
                )
            }
        }
    }

    if (uiState.mostrarDialogoServicio) {
        DialogoFormularioServicio(
            servicio = uiState.servicioEditando,
            onDismiss = viewModel::cerrarDialogoServicio,
            onGuardar = viewModel::guardarServicio,
        )
    }

    if (uiState.mostrarDialogoBajaLogica && uiState.servicioParaBajaLogica != null) {
        AlertDialog(
            onDismissRequest = viewModel::cerrarDialogoBajaLogica,
            title = { Text(stringResource(R.string.admin_eliminar_servicio)) },
            text = { Text(stringResource(R.string.admin_baja_logica_mensaje)) },
            confirmButton = {
                TextButton(onClick = viewModel::confirmarBajaLogica) {
                    Text(stringResource(R.string.accion_aceptar))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cerrarDialogoBajaLogica) {
                    Text(stringResource(R.string.accion_cancelar))
                }
            }
        )
    }
}

@Composable
private fun TarjetaServicio(
    servicio: Service,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        ListItem(
            headlineContent = {
                Text(text = servicio.name, fontWeight = FontWeight.SemiBold)
            },
            supportingContent = {
                Column {
                    Text(
                        text = stringResource(R.string.precio_formato, formatearPrecio(servicio.price)) +
                            " · " + stringResource(R.string.servicios_duracion, servicio.durationMin),
                    )
                    Text(
                        text = stringResource(
                            if (servicio.active) R.string.admin_estado_activo else R.string.admin_estado_inactivo
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (servicio.active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    )
                }
            },
            trailingContent = {
                Row {
                    IconButton(onClick = onEditar) {
                        Icon(
                            painter = painterResource(R.drawable.ic_edit),
                            contentDescription = stringResource(R.string.accion_editar),
                        )
                    }
                    if (servicio.active) {
                        IconButton(onClick = onEliminar) {
                            Icon(
                                painter = painterResource(R.drawable.ic_delete),
                                contentDescription = stringResource(R.string.accion_eliminar),
                            )
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun DialogoFormularioServicio(
    servicio: Service?,
    onDismiss: () -> Unit,
    onGuardar: (nombre: String, precio: String, duracion: String, activo: Boolean) -> Unit,
) {
    var nombre by remember { mutableStateOf(servicio?.name ?: "") }
    var precio by remember { mutableStateOf(servicio?.let { formatearPrecio(it.price) } ?: "") }
    var duracion by remember { mutableStateOf(servicio?.durationMin?.toString() ?: "30") }
    var activo by remember { mutableStateOf(servicio?.active ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (servicio == null) R.string.admin_nuevo_servicio else R.string.admin_editar_servicio
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text(stringResource(R.string.admin_nombre)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = precio,
                    onValueChange = { precio = it },
                    label = { Text(stringResource(R.string.admin_precio)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = duracion,
                    onValueChange = { duracion = it },
                    label = { Text(stringResource(R.string.admin_duracion)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(R.string.admin_disponible))
                    Switch(checked = activo, onCheckedChange = { activo = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onGuardar(nombre, precio, duracion, activo) }) {
                Text(stringResource(R.string.accion_guardar))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.accion_cancelar))
            }
        },
    )
}
