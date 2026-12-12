package com.example.impactlogger.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Burgundy,
    onPrimary = Sand,
    primaryContainer = BurgundyLight,
    onPrimaryContainer = Night,
    secondary = Slate,
    secondaryContainer = SlateLight,
    background = Sand,
    surface = Sand
)

private val DarkColors = darkColorScheme(
    primary = BurgundyDark,
    onPrimary = Night,
    primaryContainer = Burgundy,
    onPrimaryContainer = Sand,
    secondary = SlateLight,
    background = Night,
    surface = Night
)

@Composable
fun ImpactLoggerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
