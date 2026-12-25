package com.college26.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

val CollegeDarkPurple = darkColorScheme(
    background = Color(0xFF09090F),
    surface = Color(0xFF141420),
    surfaceContainer = Color(0xFF1B1928),
    primary = Color(0xFF8B5CF6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF2A1F4A),
    onPrimaryContainer = Color(0xFFE4D7FF),
    secondary = Color(0xFFA78BFA),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF3A2E6B),
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFFC084FC),
    onTertiary = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFF242133),
    surfaceDim = Color(0xFF0F0E16),
    surfaceBright = Color(0xFF141420),
    onSurface = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFF9693A8),
    outline = Color(0xFF332E4A),
    outlineVariant = Color(0xFF1B1928),
    inverseSurface = Color(0xFF141420),
    inverseOnSurface = Color(0xFFFFFFFF),
    inversePrimary = Color(0xFFA78BFA),
    surfaceContainerHighest = Color(0xFF3A2E6B),
    error = Color(0xFFF48FB1),
    onError = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFF1B1928)
)

/**
 * Цветовые константы для использования в коде (градиенты, свечения, акценты).
 */
object CollegeColors {
    val Background = 0xFF09090F.toInt()
    val CardSurface = 0xFF141420.toInt()
    val SecondaryBackground = 0xFF1B1928.toInt()
    val PrimaryPurple = 0xFF8B5CF6.toInt()
    val BrightAccent = 0xFFA78BFA.toInt()
    val AdditionalAccent = 0xFFC084FC.toInt()
    val PrimaryText = 0xFFFFFFFF.toInt()
    val SecondaryText = 0xFF9693A8.toInt()
    val GlowPurple = 0x338B5CF6.toInt() // мягкое свечение
    val GlowBright = 0x1AA78BFA.toInt()
    val Divider = 0xFF242133.toInt()
    val Success = 0xFF10B981.toInt()
    val Warning = 0xFFF59E0B.toInt()
}
