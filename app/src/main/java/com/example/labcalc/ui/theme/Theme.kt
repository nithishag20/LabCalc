package com.example.labcalc.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

private val darkSurface = Color(0xFF102421)
private val lightInk = Color(0xFF102825)
private val darkInk = Color(0xFFE1F4ED)

private val DarkColorScheme = darkColorScheme(
    primary = CrystalMint,
    onPrimary = CrystalTeal,
    primaryContainer = Color(0xFF204B43),
    onPrimaryContainer = CrystalMint,
    background = darkSurface,
    onBackground = darkInk,
    surface = darkSurface,
    onSurface = darkInk,
    onSurfaceVariant = Color(0xFFBED6CF),
    surfaceContainer = Color(0xFF1B332E),
    surfaceContainerHigh = Color(0xFF213D37)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF00695C),
    onPrimary = Color.White,
    primaryContainer = CrystalResult,
    onPrimaryContainer = CrystalTeal,
    background = CrystalSurface,
    onBackground = lightInk,
    surface = CrystalSurface,
    onSurface = lightInk,
    onSurfaceVariant = Color(0xFF405D56),
    surfaceContainer = Color(0xFFEDF5F1),
    surfaceContainerHigh = Color(0xFFE5EFEB)
)

@Composable
fun LabCalcTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography.copy(
            headlineMedium = Typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            headlineSmall = Typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            titleLarge = Typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
        ),
        content = content
    )
}
