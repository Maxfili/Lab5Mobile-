package com.example.lab5.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AppBlue,
    secondary = SearchBarBlue,
    background = AppBackground,
    surface = AppBackground,
    surfaceContainerHigh = RouteCardBackground,
    onPrimary = AppBackground,
    onSecondary = AppBlueDark
)

private val LightColorScheme = lightColorScheme(
    primary = AppBlue,
    secondaryContainer = SearchBarBlue,
    background = AppBackground,
    surface = AppBackground,
    surfaceContainerHigh = RouteCardBackground,
    onPrimary = AppBackground,
    onSurface = AppBlueDark,
    onSurfaceVariant = TextSecondary
)

@Composable
fun Lab5Theme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
