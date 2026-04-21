package com.example.biometricos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaDeportivoOscuro = darkColorScheme(
    primary              = NaranjaFuego,
    onPrimary            = TextoPrimario,
    primaryContainer     = NaranjaOscuro,
    onPrimaryContainer   = TextoPrimario,
    secondary            = AcentoAmarillo,
    onSecondary          = FondoOscuro,
    tertiary             = NaranjaClaro,
    background           = FondoOscuro,
    onBackground         = TextoPrimario,
    surface              = FondoCard,
    onSurface            = TextoPrimario,
    surfaceVariant       = FondoSurface,
    onSurfaceVariant     = TextoSecundario,
    error                = Color(0xFFFF5252),
    onError              = TextoPrimario,
)

// Necesario para el color de error inline
private val Color = androidx.compose.ui.graphics.Color

@Composable
fun BiometricosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaDeportivoOscuro,
        typography  = Typography,
        content     = content
    )
}
