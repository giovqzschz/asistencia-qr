package com.alan.asistenciaqr.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaClaro = lightColorScheme(
    primary = VerdePrimario,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = VerdeOscuro,
    background = GrisFondo
)

private val EsquemaOscuro = darkColorScheme(
    primary = VerdePrimario,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = VerdeClaro
)

@Composable
fun AsistenciaQRTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        content = content
    )
}
