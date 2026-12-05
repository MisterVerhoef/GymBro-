package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalGymBroPalette = staticCompositionLocalOf { GymBroThemePreset.CYBER_VOLT.palette }

private fun GymBroPalette.toColorScheme(): ColorScheme {
    return if (isLight) {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = glassSurfaceHighlight,
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = onPrimary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = secondary,
            tertiary = tertiary,
            onTertiary = onPrimary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = tertiary,
            background = background,
            onBackground = onSurface,
            surface = glassSurfaceDark,
            onSurface = onSurface,
            surfaceVariant = glassSurfaceElevated,
            onSurfaceVariant = onSurfaceVariant,
            surfaceContainerLowest = glassSurfaceDark,
            surfaceContainerLow = backgroundElevated,
            surfaceContainer = glassSurfaceDark,
            surfaceContainerHigh = glassSurfaceElevated,
            surfaceContainerHighest = glassSurfaceHighlight,
            outline = glassBorderBright,
            outlineVariant = glassBorderSubtle,
            error = danger,
            onError = PureStageWhite,
            errorContainer = dangerContainer,
            onErrorContainer = danger
        )
    } else {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = glassSurfaceHighlight,
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = background,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = secondary,
            tertiary = tertiary,
            onTertiary = onSurface,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onSurface,
            background = background,
            onBackground = onSurface,
            surface = glassSurfaceDark,
            onSurface = onSurface,
            surfaceVariant = glassSurfaceElevated,
            onSurfaceVariant = onSurfaceVariant,
            surfaceContainerLowest = background,
            surfaceContainerLow = backgroundElevated,
            surfaceContainer = glassSurfaceDark,
            surfaceContainerHigh = glassSurfaceElevated,
            surfaceContainerHighest = glassSurfaceHighlight,
            outline = glassBorderBright,
            outlineVariant = glassBorderSubtle,
            error = danger,
            onError = PureStageWhite,
            errorContainer = dangerContainer,
            onErrorContainer = danger
        )
    }
}

val GymBroShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GymBroTheme(
    themePreset: GymBroThemePreset = GymBroThemePreset.CYBER_VOLT,
    content: @Composable () -> Unit
) {
    val palette = themePreset.palette
    if (currentGymBroPalette != palette) {
        currentGymBroPalette = palette
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = palette.isLight
                    isAppearanceLightNavigationBars = palette.isLight
                }
            }
        }
    }

    CompositionLocalProvider(LocalGymBroPalette provides palette) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(),
            typography = GymBroTypography,
            shapes = GymBroShapes,
            content = content
        )
    }
}
