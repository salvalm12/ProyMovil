package com.example.turnofacil.ui.screens

/** Pantalla contenedor para la agenda diaria de citas. */

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.turnofacil.ui.agenda.AgendaScreen

@Composable
fun AgendaDelDiaScreen(
    onVerDetalle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AgendaScreen(onVerDetalle = onVerDetalle, modifier = modifier)
}
