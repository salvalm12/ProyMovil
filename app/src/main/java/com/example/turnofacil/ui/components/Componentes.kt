package com.example.turnofacil.ui.components

/** Componentes reutilizables de UI: estado de cita, filas de detalle y selectores de fecha/hora. */

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.turnofacil.R
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.Rol
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

fun formatearPrecio(precio: Double): String =
    String.format(Locale.getDefault(), "%.2f", precio)

/** Fecha en formato local del idioma activo (ej. "27 nov 2026" / "Nov 27, 2026"). */
fun formatearFecha(fecha: LocalDate): String =
    fecha.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault()))

/** Hora en formato 24 h "HH:mm". */
fun formatearHora(hora: LocalTime): String =
    String.format(Locale.US, "%02d:%02d", hora.hour, hora.minute)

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

/**
 * Diálogo de calendario (Material 3 DatePicker).
 * El DatePicker trabaja en milisegundos UTC, por eso se convierte con ZoneOffset.UTC.
 * @param permitirPasado false = no se pueden elegir días anteriores a hoy.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorFechaDialog(
    fechaInicial: LocalDate,
    onConfirmar: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    permitirPasado: Boolean = false,
) {
    val hoyUtcMillis = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val estado = rememberDatePickerState(
        initialSelectedDateMillis = fechaInicial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                permitirPasado || utcTimeMillis >= hoyUtcMillis
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    estado.selectedDateMillis?.let { millis ->
                        onConfirmar(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    onDismiss()
                },
            ) { Text(stringResource(R.string.accion_aceptar)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.accion_cancelar)) }
        },
    ) {
        DatePicker(state = estado)
    }
}

/** Diálogo de reloj (Material 3 TimePicker) en formato 24 h. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorHoraDialog(
    titulo: String,
    horaInicial: LocalTime,
    onConfirmar: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val estado = rememberTimePickerState(
        initialHour = horaInicial.hour,
        initialMinute = horaInicial.minute,
        is24Hour = true,
    )
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.extraLarge, tonalElevation = 6.dp) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(text = titulo, style = MaterialTheme.typography.labelMedium)
                TimePicker(state = estado)
                Row(
                    modifier = Modifier.align(Alignment.End),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.accion_cancelar))
                    }
                    TextButton(
                        onClick = {
                            onConfirmar(LocalTime.of(estado.hour, estado.minute))
                            onDismiss()
                        },
                    ) {
                        Text(stringResource(R.string.accion_aceptar))
                    }
                }
            }
        }
    }
}

/** Nombre del rol en el idioma activo. */
@Composable
fun nombreRol(rol: Rol): String = stringResource(
    when (rol) {
        Rol.ADMIN -> R.string.rol_admin
        Rol.EMPLEADO -> R.string.rol_empleado
        Rol.CLIENTE -> R.string.rol_cliente
    }
)
