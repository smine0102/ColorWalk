package com.colorwalk.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColorWalkLightColors = lightColorScheme(
    primary = InkDark,
    onPrimary = Color.White,
    primaryContainer = Neutral200,
    onPrimaryContainer = InkDark,
    secondary = Neutral600,
    onSecondary = Color.White,
    background = Paper,
    onBackground = InkDark,
    surface = Color.White,
    onSurface = InkDark,
    surfaceVariant = Neutral100,
    onSurfaceVariant = Neutral700,
    outline = BorderSoft,
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun ColorWalkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorWalkLightColors,
        typography = ColorWalkTypography,
        content = content
    )
}
