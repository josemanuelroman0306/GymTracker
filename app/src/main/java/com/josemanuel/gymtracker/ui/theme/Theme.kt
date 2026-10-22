
package com.josemanuel.gymtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = GymRedLight,
    onPrimary = DarkBackground,
    primaryContainer = GymRedDark,
    onPrimaryContainer = Color.White,

    secondary = GymRedLight,
    onSecondary = DarkBackground,

    tertiary = GymRed,
    onTertiary = Color.White,

    background = DarkBackground,
    onBackground = DarkOnBackground,

    surface = DarkSurface,
    onSurface = DarkOnSurface,

    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurface,

    error = Color(0xFFFF6B6B),
    onError = Color(0xFF2B0000),

    outline = Color(0xFF77777F)
)

private val LightColorScheme = lightColorScheme(
    primary = GymRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFADADD),
    onPrimaryContainer = Color(0xFF410008),

    secondary = GymRedDark,
    onSecondary = Color.White,

    tertiary = GymRed,
    onTertiary = Color.White,

    background = LightBackground,
    onBackground = LightOnBackground,

    surface = LightSurface,
    onSurface = LightOnSurface,

    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurface,

    error = Color(0xFFBA1A1A),
    onError = Color.White,

    outline = Color(0xFF79767A)
)

@Composable
fun GymTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
