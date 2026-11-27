package com.example.turnofacil.ui.screens

/** Pantalla contenedor para visualizar el detalle de una cita. */

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.turnofacil.ui.detail.DetailScreen

@Composable
fun DetalleCitaScreen(
    citaIdParam: String,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    DetailScreen(citaIdParam = citaIdParam, onVolver = onVolver, modifier = modifier)
}
