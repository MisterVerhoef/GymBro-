package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * Snapshot-backed active theme palette so every composable token in GymBro
 * updates reactively and immediately when the user switches themes.
 */
var currentGymBroPalette: GymBroPalette by mutableStateOf(GymBroThemePreset.CYBER_VOLT.palette)

// Fixed photo-scrim & 3D stage colors (stay dark even in Light Glass mode)
val PureOledBlack = Color(0xFF000000)
val PureStageWhite = Color(0xFFFFFFFF)

// Dynamic Liquid Glass Surface Tokens
val OledBlack: Color get() = currentGymBroPalette.background
val DeepObsidian: Color get() = currentGymBroPalette.backgroundElevated
val GlassSurfaceDark: Color get() = currentGymBroPalette.glassSurfaceDark
val GlassSurfaceElevated: Color get() = currentGymBroPalette.glassSurfaceElevated
val GlassSurfaceHighlight: Color get() = currentGymBroPalette.glassSurfaceHighlight

// Dynamic High-Contrast Neon Accents
val VoltLime: Color get() = currentGymBroPalette.primary
val VoltLimeDark: Color get() = currentGymBroPalette.onPrimary
val CyberCyan: Color get() = currentGymBroPalette.secondary
val CyberCyanContainer: Color get() = currentGymBroPalette.secondaryContainer
val ElectricIndigo: Color get() = currentGymBroPalette.tertiary
val ElectricIndigoContainer: Color get() = currentGymBroPalette.tertiaryContainer

// Dynamic Overload & Safety Semantic Colors
val HotCrimson: Color get() = currentGymBroPalette.danger
val HotCrimsonContainer: Color get() = currentGymBroPalette.dangerContainer
val SolarAmber: Color get() = currentGymBroPalette.warning
val SolarAmberContainer: Color get() = currentGymBroPalette.warningContainer
val SafeEmerald: Color get() = currentGymBroPalette.safe
val SafeEmeraldContainer: Color get() = currentGymBroPalette.safeContainer

// Dynamic Typography & Glass Borders
val PureWhite: Color get() = currentGymBroPalette.onSurface
val CoolSilver: Color get() = currentGymBroPalette.onSurfaceVariant
val MutedSlate: Color get() = currentGymBroPalette.mutedText
val GlassBorderBright: Color get() = currentGymBroPalette.glassBorderBright
val GlassBorderSubtle: Color get() = currentGymBroPalette.glassBorderSubtle
