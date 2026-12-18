package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CapSemanticColors(
    val correct: Color,
    val correctContainer: Color,
    val onCorrectContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val onWrongContainer: Color,
    val signalAmber: Color,
    val onSignalAmber: Color,
    val signalAmberContainer: Color,
    val onSignalAmberContainer: Color,
    val heroScrimTop: Color,
    val heroScrimBottom: Color,
    val cardBorder: Color
)

private val LightSemanticColors = CapSemanticColors(
    correct = CorrectGreenLight,
    correctContainer = CorrectGreenContainerLight,
    onCorrectContainer = OnCorrectGreenContainerLight,
    wrong = WrongRedLight,
    wrongContainer = WrongRedContainerLight,
    onWrongContainer = OnWrongRedContainerLight,
    signalAmber = EmeraldAccent,
    onSignalAmber = OnEmerald,
    signalAmberContainer = EmeraldContainer,
    onSignalAmberContainer = OnEmeraldContainer,
    heroScrimTop = Color(0x280B2545),
    heroScrimBottom = Color(0xE8071930),
    cardBorder = LightOutlineVariant
)

private val DarkSemanticColors = CapSemanticColors(
    correct = CorrectGreenDark,
    correctContainer = CorrectGreenContainerDark,
    onCorrectContainer = OnCorrectGreenContainerDark,
    wrong = WrongRedDark,
    wrongContainer = WrongRedContainerDark,
    onWrongContainer = OnWrongRedContainerDark,
    signalAmber = DarkEmerald,
    onSignalAmber = DarkOnEmerald,
    signalAmberContainer = DarkEmeraldContainer,
    onSignalAmberContainer = DarkOnEmeraldContainer,
    heroScrimTop = Color(0x4406101B),
    heroScrimBottom = Color(0xF006101B),
    cardBorder = DarkOutlineVariant
)

val LocalCapColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldAccent,
    onPrimary = OnEmerald,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = NavyPrimary,
    onSecondary = Color.White,
    secondaryContainer = NavyPrimaryContainer,
    onSecondaryContainer = OnNavyPrimaryContainer,
    tertiary = SlateTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SlateTertiaryContainer,
    onTertiaryContainer = Color(0xFF1E3A8A),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = WrongRedLight,
    onError = Color.White,
    errorContainer = WrongRedContainerLight,
    onErrorContainer = OnWrongRedContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = Color(0xFF9AC5FF),
    onSecondary = Color(0xFF061E38),
    secondaryContainer = Color(0xFF1A3A61),
    onSecondaryContainer = Color(0xFFDCEBFF),
    tertiary = Color(0xFF60A5FA),
    onTertiary = Color(0xFF0B2545),
    tertiaryContainer = Color(0xFF1E3A5F),
    onTertiaryContainer = Color(0xFFDBEAFE),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = WrongRedDark,
    onError = Color(0xFF3E0B0B),
    errorContainer = WrongRedContainerDark,
    onErrorContainer = OnWrongRedContainerDark
)

private val CapShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TestCapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalCapColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = CapShapes,
            content = content
        )
    }
}

object CapTheme {
    val colors: CapSemanticColors
        @Composable get() = LocalCapColors.current
}
