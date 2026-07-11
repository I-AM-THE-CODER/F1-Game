package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = FormulaRed,
    secondary = SpeedYellow,
    tertiary = ErsTeal,
    background = CarbonDark,
    surface = CarbonCard,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = SoftWhite,
    onSurface = SoftWhite,
    surfaceVariant = AsphaltGray,
    onSurfaceVariant = SoftWhite,
    error = BarrierRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force premium dark racing atmosphere
    dynamicColor: Boolean = false, // Disable device dynamic color to maintain branded F1 look
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
