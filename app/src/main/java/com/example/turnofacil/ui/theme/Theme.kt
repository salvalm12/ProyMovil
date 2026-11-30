package com.example.turnofacil.ui.theme

/** Tema Material 3 de TurnoFácil (claro y oscuro) con paleta propia. */

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Violeta,
    onPrimary = SobreVioleta,
    primaryContainer = VioletaSuave,
    onPrimaryContainer = SobreVioletaSuave,
    secondary = Coral,
    onSecondary = SobreCoral,
    secondaryContainer = CoralSuave,
    onSecondaryContainer = SobreCoralSuave,
    tertiary = Ambar,
    onTertiary = SobreAmbar,
    tertiaryContainer = AmbarSuave,
    onTertiaryContainer = SobreAmbarSuave,
    background = Fondo,
    onBackground = SobreFondo,
    surface = Superficie,
    onSurface = SobreFondo,
    surfaceVariant = SuperficieVariante,
    onSurfaceVariant = SobreSuperficieVariante,
    outline = Contorno,
    surfaceContainerLowest = ContenedorMasBajo,
    surfaceContainerLow = ContenedorBajo,
    surfaceContainer = Contenedor,
    surfaceContainerHigh = ContenedorAlto,
    surfaceContainerHighest = ContenedorMasAlto,
    error = Error,
    errorContainer = ErrorSuave,
)

private val DarkColorScheme = darkColorScheme(
    primary = VioletaOscuro,
    onPrimary = SobreVioletaOscuro,
    primaryContainer = VioletaSuaveOscuro,
    onPrimaryContainer = VioletaSuave,
    secondary = CoralOscuro,
    secondaryContainer = CoralSuaveOscuro,
    onSecondaryContainer = CoralSuave,
    tertiary = AmbarOscuro,
    tertiaryContainer = AmbarSuaveOscuro,
    onTertiaryContainer = AmbarSuave,
    background = FondoOscuro,
    surface = SuperficieOscura,
    surfaceContainerLow = SuperficieOscura,
    surfaceContainer = ContenedorOscuro,
    surfaceContainerHigh = ContenedorAltoOscuro,
    surfaceContainerHighest = ContenedorAltoOscuro,
)

/**
 * Se quitó el "color dinámico" (Android 12+), porque tomaba los colores del fondo de
 * pantalla del teléfono e ignoraba esta paleta.
 */
@Composable
fun TurnoFacilTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = TurnoFacilShapes,
        content = content
    )
}

/** Barra superior de color (violeta con texto blanco). Se usa en el `colors` de cada TopAppBar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun barraSuperiorColores(): TopAppBarColors = TopAppBarDefaults.topAppBarColors(
    containerColor = MaterialTheme.colorScheme.primary,
    titleContentColor = MaterialTheme.colorScheme.onPrimary,
    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
)
