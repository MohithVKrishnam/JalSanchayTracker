package com.example.jalsanchaytracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    secondary = WaterCyan,
    tertiary = GreenAccent,
    background = BackgroundDark,
    surface = CardBackground,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = TextWhite,
    onSurface = TextWhite,
    error = ErrorRed,
    onError = Color.Black
)

@Composable
fun JalSanchayTrackerTheme(
    content: @Composable () -> Unit
) {
    // Force Dark Mode as per requirements
    val colorScheme = DarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

