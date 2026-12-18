package com.ridvanosma.aidat.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = AidatGreen,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = AidatGreenContainer,
    onPrimaryContainer = AidatGreen,
    secondary = AidatBlue,
    tertiary = AidatOrange,
    error = AidatRed,
    background = AidatBackground
)

private val DarkColors = darkColorScheme(
    primary = AidatGreenBright,
    secondary = androidx.compose.ui.graphics.Color(0xFF93C5FD),
    tertiary = androidx.compose.ui.graphics.Color(0xFFFBBF24),
    background = AidatDarkBackground
)

@Composable
fun AidatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colors, typography = AidatTypography, content = content)
}
