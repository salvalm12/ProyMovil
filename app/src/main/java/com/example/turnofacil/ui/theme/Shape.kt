package com.example.turnofacil.ui.theme

/** Esquinas más redondeadas para tarjetas, botones y diálogos. */

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val TurnoFacilShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),      // botones, chips
    medium = RoundedCornerShape(20.dp),     // tarjetas
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp), // diálogos
)
