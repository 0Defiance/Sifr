package com.sifr.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = OnIndigoContainer,
    secondary = Orange,
    onSecondary = Color.White,
    secondaryContainer = OrangeContainer,
    onSecondaryContainer = OnOrangeContainer,
    tertiary = Turquoise,
    onTertiary = Color.White,
    tertiaryContainer = TurquoiseContainer,
    onTertiaryContainer = OnTurquoiseContainer,
    background = CreamBackground,
    onBackground = OnIndigoContainer,
    surface = CreamSurface,
    onSurface = OnIndigoContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = IndigoLight,
    onPrimary = Color(0xFF1B0F52),
    primaryContainer = Color(0xFF372A73),
    onPrimaryContainer = Color(0xFFE6DEFF),
    secondary = OrangeLight,
    onSecondary = Color(0xFF3D2200),
    secondaryContainer = Color(0xFF5A3A12),
    onSecondaryContainer = Color(0xFFFFE3C2),
    tertiary = Color(0xFF6FD6E2),
    onTertiary = Color(0xFF00363D),
    tertiaryContainer = Color(0xFF13505A),
    onTertiaryContainer = Color(0xFFB9F1F7),
    background = NightBackground,
    onBackground = Color(0xFFEDE6F5),
    surface = NightSurface,
    onSurface = Color(0xFFEDE6F5),
)

@Composable
fun SifrTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = SifrTypography,
        content = content,
    )
}
