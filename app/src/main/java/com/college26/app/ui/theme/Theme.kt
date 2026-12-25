package com.college26.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.Color
import com.college26.app.ui.theme.CollegeDarkPurple

@Composable
fun CollegeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (!darkTheme) {
        lightColorScheme(primary = Color(0xFF8B5CF6))
    } else {
        CollegeDarkPurple
    }
    SideEffect {
        val view = LocalView.current
        if (!darkTheme) {
            view.setBackgroundColor(Color(0xFFFFFFFF).toArgb() or 0xFF000000)
        } else {
            view.setBackgroundColor(Color(0xFF09090F).toArgb() or 0xFF000000)
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = androidx.compose.material3.Typography(
            displayLarge = CollegeTypography.DisplayLarge,
            displayMedium = CollegeTypography.DisplayMedium,
            headlineLarge = CollegeTypography.HeadlineLarge,
            headlineMedium = CollegeTypography.HeadlineMedium,
            titleLarge = CollegeTypography.TitleLarge,
            titleMedium = CollegeTypography.TitleMedium,
            bodyLarge = CollegeTypography.BodyLarge,
            bodyMedium = CollegeTypography.BodyMedium,
            labelLarge = CollegeTypography.LabelLarge,
            bodySmall = CollegeTypography.BodySmall,
            labelSmall = CollegeTypography.LabelSmall
        ),
        shapes = androidx.compose.material3.Shapes(
            small = androidx.compose.ui.unit.dp(CollegeShapes.Button.value),
            medium = androidx.compose.ui.unit.dp(CollegeShapes.Card.value),
            large = androidx.compose.ui.unit.dp(28)
        ),
        content = content
    )
}

private fun Color.toArgb(): Int {
    val red = (this.red * 255).toInt()
    val green = (this.green * 255).toInt()
    val blue = (this.blue * 255).toInt()
    val alpha = (this.alpha * 255).toInt()
    return (alpha shl 24) or (red shl 16) or (green shl 8) or blue
}
