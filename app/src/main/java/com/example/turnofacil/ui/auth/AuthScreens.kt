package com.example.turnofacil.ui.auth

/** Pantallas de inicio de sesión y registro (RF12). En tablet la tarjeta queda centrada (máx. 480 dp). */

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.turnofacil.BuildConfig
import com.example.turnofacil.R

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onCrearCuenta: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FondoAuth {
        Text(
            text = stringResource(R.string.login_titulo),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.login_subtitulo),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChange,
            label = { Text(stringResource(R.string.auth_email)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        CampoPassword(
            valor = uiState.password,
            onCambio = viewModel::onPasswordChange,
            etiqueta = stringResource(R.string.auth_password),
            visible = uiState.mostrarPassword,
            onAlternarVisible = viewModel::alternarMostrarPassword,
        )
        uiState.error?.let { error ->
            Text(
                text = stringResource(
                    when (error) {
                        ErrorLogin.CAMPOS_VACIOS -> R.string.login_error_campos_vacios
                        ErrorLogin.CREDENCIALES_INVALIDAS -> R.string.login_error_credenciales
                        ErrorLogin.USUARIO_INACTIVO -> R.string.login_error_inactivo
                    }
                ),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Button(
            onClick = viewModel::entrar,
            enabled = !uiState.cargando,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (uiState.cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text(stringResource(R.string.login_entrar))
            }
        }
        HorizontalDivider()
        TextButton(onClick = onCrearCuenta, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(stringResource(R.string.login_crear_cuenta))
        }
        // Ayuda para la demo: solo aparece en la versión debug, nunca en release.
        if (BuildConfig.DEBUG) {
            Text(
                text = stringResource(R.string.login_cuentas_demo),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun RegistroScreen(
    viewModel: RegistroViewModel,
    onVolver: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var mostrarPassword by remember { mutableStateOf(false) }

    FondoAuth {
        Text(
            text = stringResource(R.string.registro_titulo),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.registro_subtitulo),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = uiState.nombre,
            onValueChange = viewModel::onNombreChange,
            label = { Text(stringResource(R.string.registro_nombre)) },
            isError = uiState.errorNombre,
            supportingText = { if (uiState.errorNombre) Text(stringResource(R.string.registro_error_nombre)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChange,
            label = { Text(stringResource(R.string.auth_email)) },
            isError = uiState.errorEmail || uiState.errorEmailRegistrado,
            supportingText = {
                when {
                    uiState.errorEmail -> Text(stringResource(R.string.registro_error_email))
                    uiState.errorEmailRegistrado -> Text(stringResource(R.string.registro_error_email_registrado))
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        CampoPassword(
            valor = uiState.password,
            onCambio = viewModel::onPasswordChange,
            etiqueta = stringResource(R.string.auth_password),
            visible = mostrarPassword,
            onAlternarVisible = { mostrarPassword = !mostrarPassword },
            error = if (uiState.errorPassword) stringResource(R.string.registro_error_password) else null,
            ayuda = stringResource(R.string.registro_ayuda_password),
        )
        CampoPassword(
            valor = uiState.confirmacion,
            onCambio = viewModel::onConfirmacionChange,
            etiqueta = stringResource(R.string.registro_confirmar_password),
            visible = mostrarPassword,
            onAlternarVisible = { mostrarPassword = !mostrarPassword },
            error = if (uiState.errorConfirmacion) stringResource(R.string.registro_error_confirmacion) else null,
        )
        if (uiState.errorGeneral) {
            Text(
                text = stringResource(R.string.error_generico),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Button(
            onClick = viewModel::registrar,
            enabled = !uiState.cargando,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (uiState.cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text(stringResource(R.string.registro_crear))
            }
        }
        TextButton(onClick = onVolver, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(stringResource(R.string.registro_ya_tengo_cuenta))
        }
    }
}

/** Fondo degradado con el nombre de la app y una tarjeta blanca centrada. */
@Composable
private fun FondoAuth(contenido: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                )
            )
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(top = 32.dp),
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = contenido,
                )
            }
        }
    }
}

@Composable
private fun CampoPassword(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    visible: Boolean,
    onAlternarVisible: () -> Unit,
    error: String? = null,
    ayuda: String? = null,
) {
    val textoApoyo = error ?: ayuda
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        isError = error != null,
        supportingText = if (textoApoyo != null) {
            { Text(textoApoyo) }
        } else {
            null
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            TextButton(onClick = onAlternarVisible) {
                Text(stringResource(if (visible) R.string.auth_ocultar else R.string.auth_mostrar))
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}
