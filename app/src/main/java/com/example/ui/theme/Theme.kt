package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class HunterExtendedColors(
    val themeId: HunterThemeId = HunterThemeId.HUNTER_SYSTEM,
    val background: Color = HunterObsidian,
    val surface: Color = HunterGraphite,
    val surfaceElevated: Color = HunterGraphiteElevated,
    val primary: Color = HunterCyan,
    val secondary: Color = HunterNeonBlue,
    val tertiary: Color = HunterViolet,
    val border: Color = HunterBorder,
    val muted: Color = HunterMuted,
    val silver: Color = HunterSilver,
    val success: Color = HunterSuccess,
    val warning: Color = HunterWarning,
    val error: Color = HunterError,
    val hasAnimeBackdrop: Boolean = false
)

val LocalHunterColors = staticCompositionLocalOf { HunterExtendedColors() }
val LocalReducedMotion = staticCompositionLocalOf { false }

val HunterShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object HunterThemeTokens {
    val colors: HunterExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHunterColors.current

    val reducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalReducedMotion.current
}

@Composable
fun HunterAITheme(
    themeId: HunterThemeId = HunterThemeId.HUNTER_SYSTEM,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = themeId.primary,
        onPrimary = Color(0xFF041018),
        primaryContainer = themeId.primary.copy(alpha = 0.16f),
        onPrimaryContainer = themeId.onBackground,
        secondary = themeId.secondary,
        onSecondary = HunterWhite,
        secondaryContainer = themeId.secondary.copy(alpha = 0.18f),
        onSecondaryContainer = HunterWhite,
        tertiary = themeId.tertiary,
        onTertiary = HunterWhite,
        background = themeId.background,
        onBackground = themeId.onBackground,
        surface = themeId.surface,
        onSurface = themeId.onSurface,
        surfaceVariant = themeId.surfaceElevated,
        onSurfaceVariant = themeId.muted,
        outline = themeId.border,
        outlineVariant = themeId.border.copy(alpha = 0.6f),
        error = HunterError,
        onError = Color(0xFF200005)
    )

    val extendedColors = HunterExtendedColors(
        themeId = themeId,
        background = themeId.background,
        surface = themeId.surface,
        surfaceElevated = themeId.surfaceElevated,
        primary = themeId.primary,
        secondary = themeId.secondary,
        tertiary = themeId.tertiary,
        border = themeId.border,
        muted = themeId.muted,
        hasAnimeBackdrop = themeId.hasAnimeBackdrop
    )

    CompositionLocalProvider(
        LocalHunterColors provides extendedColors,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = HunterShapes,
            content = content
        )
    }
}
