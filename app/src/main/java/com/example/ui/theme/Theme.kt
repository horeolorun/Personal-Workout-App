package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StrideDarkColorScheme = darkColorScheme(
    primary = AmberGlow,
    onPrimary = Color(0xFF1A1000),
    primaryContainer = AmberGlowSoft,
    onPrimaryContainer = FrostWhite,
    secondary = SkyCyan,
    onSecondary = Color(0xFF041C2C),
    tertiary = EmeraldVital,
    onTertiary = Color(0xFF042117),
    background = DeepNightBottom,
    onBackground = FrostWhite,
    surface = ModalDarkBg,
    onSurface = FrostWhite,
    surfaceVariant = ModalDarkCard,
    onSurfaceVariant = SoftSlate,
    outline = GlassBorder,
    error = CoralWarm,
    onError = Color(0xFF28050D)
)

@Composable
fun Stride200Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StrideDarkColorScheme,
        typography = StrideTypography,
        content = content
    )
}
