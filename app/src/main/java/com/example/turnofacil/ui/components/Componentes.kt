package com.example.turnofacil.ui.components

/** Componentes reutilizables de UI para tarjetas, botones y elementos comunes. */

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.turnofacil.R
import com.example.turnofacil.domain.model.AppointmentStatus
import java.util.Locale

fun formatearPrecio(precio: Double): String =
    String.format(Locale.getDefault(), "%.2f", precio)

@Composable
fun TarjetaResumen(
    valor: String,
    etiqueta: String,
    @DrawableRes icono: Int,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                painter = painterResource(icono),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(valor, style = MaterialTheme.typography.headlineMedium)
            Text(etiqueta, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun BotonAccion(
    texto: String,
    @DrawableRes icono: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Icon(
            painter = painterResource(icono),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(texto)
    }
}

@Composable
fun EtiquetaEstado(estado: AppointmentStatus, modifier: Modifier = Modifier) {
    val container: Color
    val content: Color
    val labelRes: Int
    when (estado) {
        AppointmentStatus.PENDING -> {
            container = MaterialTheme.colorScheme.tertiaryContainer
            content = MaterialTheme.colorScheme.onTertiaryContainer
            labelRes = R.string.estado_pendiente
        }
        AppointmentStatus.CONFIRMED -> {
            container = MaterialTheme.colorScheme.primaryContainer
            content = MaterialTheme.colorScheme.onPrimaryContainer
            labelRes = R.string.estado_confirmada
        }
        AppointmentStatus.CANCELED -> {
            container = MaterialTheme.colorScheme.errorContainer
            content = MaterialTheme.colorScheme.onErrorContainer
            labelRes = R.string.estado_cancelada
        }
    }
    AssistChip(
        onClick = {},
        label = { Text(stringResource(labelRes)) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = container,
            labelColor = content,
        ),
        modifier = modifier,
    )
}

@Composable
fun FilaDetalle(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
