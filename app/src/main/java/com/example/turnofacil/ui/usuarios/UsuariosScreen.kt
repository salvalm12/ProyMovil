package com.example.turnofacil.ui.usuarios

/** Pantalla de usuarios (solo ADMIN). En tablet se acomoda en 2 o 3 columnas. */

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.turnofacil.R
import com.example.turnofacil.domain.model.Rol
import com.example.turnofacil.domain.model.Usuario
import com.example.turnofacil.ui.components.nombreRol
import com.example.turnofacil.ui.theme.barraSuperiorColores

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuariosScreen(viewModel: UsuariosViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val textoActualizado = stringResource(R.string.usuarios_actualizado)
    val textoNoPermitido = stringResource(R.string.usuarios_no_permitido)

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let { mensaje ->
            viewModel.limpiarMensaje()
            snackbarHostState.showSnackbar(
                if (mensaje == MensajeUsuarios.ACTUALIZADO) textoActualizado else textoNoPermitido
            )
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.usuarios_titulo)) }, colors = barraSuperiorColores()) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        if (uiState.cargando) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 340.dp),
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(uiState.usuarios, key = { it.id }) { usuario ->
                    TarjetaUsuario(
                        usuario = usuario,
                        esYo = usuario.id == uiState.miId,
                        onCambiarRol = { rol -> viewModel.cambiarRol(usuario, rol) },
                        onCambiarActivo = { activo -> viewModel.cambiarActivo(usuario, activo) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaUsuario(
    usuario: Usuario,
    esYo: Boolean,
    onCambiarRol: (Rol) -> Unit,
    onCambiarActivo: (Boolean) -> Unit,
) {
    var menuAbierto by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (esYo) stringResource(R.string.usuarios_tu, usuario.nombre) else usuario.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = usuario.email,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box {
                    // El admin no puede cambiar su propio rol (se quedaría sin acceso).
                    OutlinedButton(onClick = { menuAbierto = true }, enabled = !esYo) {
                        Text(stringResource(R.string.usuarios_rol, nombreRol(usuario.rol)))
                    }
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        Rol.entries.forEach { rol ->
                            DropdownMenuItem(
                                text = { Text(nombreRol(rol)) },
                                onClick = {
                                    menuAbierto = false
                                    onCambiarRol(rol)
                                },
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(if (usuario.activo) R.string.usuarios_activo else R.string.usuarios_inactivo),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                    Switch(checked = usuario.activo, onCheckedChange = onCambiarActivo, enabled = !esYo)
                }
            }
        }
    }
}
