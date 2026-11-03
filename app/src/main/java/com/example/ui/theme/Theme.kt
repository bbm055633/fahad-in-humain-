package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val FahadLightColorScheme = lightColorScheme(
    primary = SaudiGreenPrimary,
    onPrimary = FahadWhite,
    primaryContainer = SaudiGreenLight,
    onPrimaryContainer = SaudiGreenDark,
    secondary = SaudiGold,
    onSecondary = FahadWhite,
    secondaryContainer = SaudiGoldLight,
    onSecondaryContainer = TextPrimary,
    tertiary = Color(0xFF2C6B56),
    background = FahadBackground,
    onBackground = TextPrimary,
    surface = FahadSurface,
    onSurface = TextPrimary,
    surfaceVariant = FahadSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = FahadBorder,
    error = ConflictRed
)

private val FahadDarkColorScheme = darkColorScheme(
    primary = Color(0xFF4DD09E),
    onPrimary = Color(0xFF003827),
    primaryContainer = Color(0xFF00543D),
    onPrimaryContainer = Color(0xFFC7F3DE),
    secondary = SaudiGold,
    onSecondary = Color(0xFF1E1500),
    background = Color(0xFF121B17),
    onBackground = Color(0xFFE8ECE9),
    surface = Color(0xFF192520),
    onSurface = Color(0xFFE8ECE9),
    surfaceVariant = Color(0xFF24332D),
    onSurfaceVariant = Color(0xFFA5B5AD),
    outline = Color(0xFF384B42)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // White smooth flowing default
    dynamicColor: Boolean = false, // Keep consistent branding
    customPrimaryColor: Color? = null,
    content: @Composable () -> Unit
) {
    val baseScheme = if (darkTheme) FahadDarkColorScheme else FahadLightColorScheme
    val effectiveScheme = if (customPrimaryColor != null) {
        baseScheme.copy(primary = customPrimaryColor)
    } else {
        baseScheme
    }

    MaterialTheme(
        colorScheme = effectiveScheme,
        typography = Typography,
        content = content
    )
}
