package com.example.safeopsrafael.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = YellowIndustrial,
    secondary = CompliantGreenDark,
    error = HighRiskRedDark,
    background = DarkIndustrial,
    surface = DarkIndustrial
)

private val LightColorScheme = lightColorScheme(
    primary = YellowIndustrial,
    secondary = CompliantGreen,
    error = HighRiskRed,
    background = LightSurface
)

@Composable
fun SafeOpsRafaelTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}