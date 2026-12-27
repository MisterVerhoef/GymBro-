package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb

data class GymBroPalette(
    val background: Color,
    val backgroundElevated: Color,
    val glassSurfaceDark: Color,
    val glassSurfaceElevated: Color,
    val glassSurfaceHighlight: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val secondaryContainer: Color,
    val tertiary: Color,
    val tertiaryContainer: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val mutedText: Color,
    val glassBorderBright: Color,
    val glassBorderSubtle: Color,
    val danger: Color,
    val dangerContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val safe: Color,
    val safeContainer: Color,
    val isLight: Boolean = false
)

enum class CustomThemeBase(
    val displayName: String,
    val isLight: Boolean,
    val background: Color,
    val backgroundElevated: Color,
    val surfaceDark: Color,
    val surfaceElevated: Color,
    val surfaceHighlight: Color
) {
    OLED_BLACK(
        displayName = "OLED Zwart",
        isLight = false,
        background = Color(0xFF000000),
        backgroundElevated = Color(0xFF080A10),
        surfaceDark = Color(0xFF10141E),
        surfaceElevated = Color(0xFF181E2C),
        surfaceHighlight = Color(0xFF232C3F)
    ),
    DEEP_MIDNIGHT(
        displayName = "Diepblauw",
        isLight = false,
        background = Color(0xFF030816),
        backgroundElevated = Color(0xFF081226),
        surfaceDark = Color(0xFF0E1C36),
        surfaceElevated = Color(0xFF15294C),
        surfaceHighlight = Color(0xFF1E3966)
    ),
    SMOKED_OBSIDIAN(
        displayName = "Obsidiaan",
        isLight = false,
        background = Color(0xFF0B0B10),
        backgroundElevated = Color(0xFF13131C),
        surfaceDark = Color(0xFF1B1B26),
        surfaceElevated = Color(0xFF252534),
        surfaceHighlight = Color(0xFF323245)
    ),
    LIGHT_FROST(
        displayName = "Licht Glas",
        isLight = true,
        background = Color(0xFFF1F5FB),
        backgroundElevated = Color(0xFFE6EDF7),
        surfaceDark = Color(0xFFFFFFFF),
        surfaceElevated = Color(0xFFF8FAFE),
        surfaceHighlight = Color(0xFFE3ECF8)
    );

    companion object {
        fun fromCode(code: String?): CustomThemeBase =
            entries.firstOrNull { it.name == code } ?: OLED_BLACK
    }
}

data class CustomThemeColors(
    val baseStyle: CustomThemeBase = CustomThemeBase.OLED_BLACK,
    val primaryArgb: Int = 0xFF00FF9D.toInt(),
    val secondaryArgb: Int = 0xFF38BDF8.toInt(),
    val tertiaryArgb: Int = 0xFFA855F7.toInt()
) {
    val primaryColor: Color get() = Color(primaryArgb)
    val secondaryColor: Color get() = Color(secondaryArgb)
    val tertiaryColor: Color get() = Color(tertiaryArgb)

    fun toPalette(): GymBroPalette {
        val primary = primaryColor
        val secondary = secondaryColor
        val tertiary = tertiaryColor
        val onPrimary = if (primary.luminance() > 0.42f) Color(0xFF080A00) else Color(0xFFFFFFFF)

        return if (baseStyle.isLight) {
            GymBroPalette(
                background = baseStyle.background,
                backgroundElevated = baseStyle.backgroundElevated,
                glassSurfaceDark = baseStyle.surfaceDark,
                glassSurfaceElevated = baseStyle.surfaceElevated,
                glassSurfaceHighlight = lerp(baseStyle.surfaceHighlight, primary, 0.12f),
                primary = primary,
                onPrimary = onPrimary,
                secondary = secondary,
                secondaryContainer = lerp(Color.White, secondary, 0.18f),
                tertiary = tertiary,
                tertiaryContainer = lerp(Color.White, tertiary, 0.18f),
                onSurface = Color(0xFF0D1422),
                onSurfaceVariant = Color(0xFF475569),
                mutedText = Color(0xFF64748B),
                glassBorderBright = Color(0x380D1422),
                glassBorderSubtle = Color(0x180D1422),
                danger = Color(0xFFD91E48),
                dangerContainer = Color(0xFFFFE4EA),
                warning = Color(0xFFD97706),
                warningContainer = Color(0xFFFEF3C7),
                safe = Color(0xFF059669),
                safeContainer = Color(0xFFD1FAE5),
                isLight = true
            )
        } else {
            val tintedDark = lerp(baseStyle.surfaceDark, primary, 0.05f)
            val tintedElevated = lerp(baseStyle.surfaceElevated, primary, 0.07f)
            val tintedHighlight = lerp(baseStyle.surfaceHighlight, primary, 0.12f)
            GymBroPalette(
                background = baseStyle.background,
                backgroundElevated = baseStyle.backgroundElevated,
                glassSurfaceDark = tintedDark,
                glassSurfaceElevated = tintedElevated,
                glassSurfaceHighlight = tintedHighlight,
                primary = primary,
                onPrimary = onPrimary,
                secondary = secondary,
                secondaryContainer = lerp(baseStyle.background, secondary, 0.24f),
                tertiary = tertiary,
                tertiaryContainer = lerp(baseStyle.background, tertiary, 0.24f),
                onSurface = Color(0xFFFFFFFF),
                onSurfaceVariant = Color(0xFFB6C0D2),
                mutedText = Color(0xFF758096),
                glassBorderBright = Color(0x42FFFFFF),
                glassBorderSubtle = Color(0x16FFFFFF),
                danger = Color(0xFFFF2E63),
                dangerContainer = Color(0xFF3E0A19),
                warning = Color(0xFFFF9F1C),
                warningContainer = Color(0xFF3D2404),
                safe = Color(0xFF00E676),
                safeContainer = Color(0xFF05331C),
                isLight = false
            )
        }
    }

    companion object {
        fun fromPreset(preset: GymBroThemePreset): CustomThemeColors {
            val p = preset.palette
            return CustomThemeColors(
                baseStyle = if (p.isLight) CustomThemeBase.LIGHT_FROST else CustomThemeBase.OLED_BLACK,
                primaryArgb = p.primary.toArgb(),
                secondaryArgb = p.secondary.toArgb(),
                tertiaryArgb = p.tertiary.toArgb()
            )
        }
    }
}

data class GymBroThemeState(
    val preset: GymBroThemePreset = GymBroThemePreset.CYBER_VOLT,
    val customColors: CustomThemeColors = CustomThemeColors()
) {
    val activePalette: GymBroPalette
        get() = if (preset == GymBroThemePreset.CUSTOM) {
            customColors.toPalette()
        } else {
            preset.palette
        }

    val activeDisplayName: String
        get() = preset.displayName
}

enum class GymBroThemePreset(
    val displayName: String,
    val subtitle: String,
    val badgeLabel: String,
    val palette: GymBroPalette
) {
    CYBER_VOLT(
        displayName = "Cyber Volt",
        subtitle = "OLED Zwart • Volt Lime & Cyaan",
        badgeLabel = "OLED",
        palette = GymBroPalette(
            background = Color(0xFF000000),
            backgroundElevated = Color(0xFF07090E),
            glassSurfaceDark = Color(0xFF0F131C),
            glassSurfaceElevated = Color(0xFF171D2A),
            glassSurfaceHighlight = Color(0xFF20283A),
            primary = Color(0xFFCCFF00),
            onPrimary = Color(0xFF080A00),
            secondary = Color(0xFF00F5D4),
            secondaryContainer = Color(0xFF003831),
            tertiary = Color(0xFF7B61FF),
            tertiaryContainer = Color(0xFF1E1645),
            onSurface = Color(0xFFFFFFFF),
            onSurfaceVariant = Color(0xFFB0B8C9),
            mutedText = Color(0xFF6E778B),
            glassBorderBright = Color(0x40FFFFFF),
            glassBorderSubtle = Color(0x14FFFFFF),
            danger = Color(0xFFFF2E63),
            dangerContainer = Color(0xFF3E0A19),
            warning = Color(0xFFFF9F1C),
            warningContainer = Color(0xFF3D2404),
            safe = Color(0xFF00E676),
            safeContainer = Color(0xFF05331C),
            isLight = false
        )
    ),

    CRIMSON_IRON(
        displayName = "Crimson Iron",
        subtitle = "OLED Zwart • Magma Rood & Oranje",
        badgeLabel = "OLED",
        palette = GymBroPalette(
            background = Color(0xFF000000),
            backgroundElevated = Color(0xFF0B0507),
            glassSurfaceDark = Color(0xFF170C10),
            glassSurfaceElevated = Color(0xFF241218),
            glassSurfaceHighlight = Color(0xFF331822),
            primary = Color(0xFFFF3358),
            onPrimary = Color(0xFFFFFFFF),
            secondary = Color(0xFFFF8C24),
            secondaryContainer = Color(0xFF3E1E04),
            tertiary = Color(0xFFE040FB),
            tertiaryContainer = Color(0xFF360B3E),
            onSurface = Color(0xFFFFFFFF),
            onSurfaceVariant = Color(0xFFCBB8BE),
            mutedText = Color(0xFF8C737B),
            glassBorderBright = Color(0x44FFCBD6),
            glassBorderSubtle = Color(0x18FFFFFF),
            danger = Color(0xFFFF1744),
            dangerContainer = Color(0xFF420612),
            warning = Color(0xFFFFB300),
            warningContainer = Color(0xFF3D2800),
            safe = Color(0xFF00E676),
            safeContainer = Color(0xFF05331C),
            isLight = false
        )
    ),

    OCEAN_PULSE(
        displayName = "Ocean Pulse",
        subtitle = "Diepzee • Elektrisch Aqua & Azuur",
        badgeLabel = "DONKER",
        palette = GymBroPalette(
            background = Color(0xFF020712),
            backgroundElevated = Color(0xFF061022),
            glassSurfaceDark = Color(0xFF0B1930),
            glassSurfaceElevated = Color(0xFF122645),
            glassSurfaceHighlight = Color(0xFF1A355E),
            primary = Color(0xFF00E5FF),
            onPrimary = Color(0xFF00141A),
            secondary = Color(0xFF5B9BFF),
            secondaryContainer = Color(0xFF0F264A),
            tertiary = Color(0xFF2DD4BF),
            tertiaryContainer = Color(0xFF083430),
            onSurface = Color(0xFFF5FAFF),
            onSurfaceVariant = Color(0xFFA8C1DE),
            mutedText = Color(0xFF6B86A8),
            glassBorderBright = Color(0x45B2ECFF),
            glassBorderSubtle = Color(0x18B2ECFF),
            danger = Color(0xFFFF406E),
            dangerContainer = Color(0xFF3E0B1B),
            warning = Color(0xFFFFB02E),
            warningContainer = Color(0xFF3D2705),
            safe = Color(0xFF10E88A),
            safeContainer = Color(0xFF053320),
            isLight = false
        )
    ),

    TITAN_GOLD(
        displayName = "Titan Gold",
        subtitle = "OLED Zwart • Goud & Warm Amber",
        badgeLabel = "OLED",
        palette = GymBroPalette(
            background = Color(0xFF000000),
            backgroundElevated = Color(0xFF0B0905),
            glassSurfaceDark = Color(0xFF16130B),
            glassSurfaceElevated = Color(0xFF221D11),
            glassSurfaceHighlight = Color(0xFF302917),
            primary = Color(0xFFFFD12A),
            onPrimary = Color(0xFF120E00),
            secondary = Color(0xFFFF9A2E),
            secondaryContainer = Color(0xFF3D2205),
            tertiary = Color(0xFF00E5C4),
            tertiaryContainer = Color(0xFF05332C),
            onSurface = Color(0xFFFFFDF7),
            onSurfaceVariant = Color(0xFFC9C0AB),
            mutedText = Color(0xFF8A806B),
            glassBorderBright = Color(0x45FFE694),
            glassBorderSubtle = Color(0x18FFE694),
            danger = Color(0xFFFF385C),
            dangerContainer = Color(0xFF3E0A16),
            warning = Color(0xFFFFA726),
            warningContainer = Color(0xFF3D2404),
            safe = Color(0xFF00E676),
            safeContainer = Color(0xFF05331C),
            isLight = false
        )
    ),

    HYPER_AMETHYST(
        displayName = "Hyper Amethyst",
        subtitle = "Obsidiaan • Neon Orchidee & Violet",
        badgeLabel = "SYNTH",
        palette = GymBroPalette(
            background = Color(0xFF05020C),
            backgroundElevated = Color(0xFF0C061B),
            glassSurfaceDark = Color(0xFF150C2B),
            glassSurfaceElevated = Color(0xFF211440),
            glassSurfaceHighlight = Color(0xFF2E1D57),
            primary = Color(0xFFE040FB),
            onPrimary = Color(0xFF14001A),
            secondary = Color(0xFF00F0FF),
            secondaryContainer = Color(0xFF03353B),
            tertiary = Color(0xFFFF4D94),
            tertiaryContainer = Color(0xFF3E0C22),
            onSurface = Color(0xFFFDF7FF),
            onSurfaceVariant = Color(0xFFC2B4DC),
            mutedText = Color(0xFF8472A6),
            glassBorderBright = Color(0x45E5B8FF),
            glassBorderSubtle = Color(0x18E5B8FF),
            danger = Color(0xFFFF3366),
            dangerContainer = Color(0xFF3E0A19),
            warning = Color(0xFFFFB03A),
            warningContainer = Color(0xFF3D2605),
            safe = Color(0xFF00E68A),
            safeContainer = Color(0xFF053320),
            isLight = false
        )
    ),

    ARCTIC_FROST(
        displayName = "Arctic Frost",
        subtitle = "Licht Glas • Kobaltblauw & Teal",
        badgeLabel = "LICHT",
        palette = GymBroPalette(
            background = Color(0xFFF1F5FB),
            backgroundElevated = Color(0xFFE7EEF8),
            glassSurfaceDark = Color(0xFFFFFFFF),
            glassSurfaceElevated = Color(0xFFF8FAFE),
            glassSurfaceHighlight = Color(0xFFE2EBF8),
            primary = Color(0xFF0057FF),
            onPrimary = Color(0xFFFFFFFF),
            secondary = Color(0xFF009688),
            secondaryContainer = Color(0xFFD6F5F0),
            tertiary = Color(0xFF6C3BFF),
            tertiaryContainer = Color(0xFFE8E0FF),
            onSurface = Color(0xFF0D1422),
            onSurfaceVariant = Color(0xFF475569),
            mutedText = Color(0xFF64748B),
            glassBorderBright = Color(0x380D1422),
            glassBorderSubtle = Color(0x180D1422),
            danger = Color(0xFFD91E48),
            dangerContainer = Color(0xFFFFE4EA),
            warning = Color(0xFFD97706),
            warningContainer = Color(0xFFFEF3C7),
            safe = Color(0xFF059669),
            safeContainer = Color(0xFFD1FAE5),
            isLight = true
        )
    ),

    CUSTOM(
        displayName = "Eigen palet",
        subtitle = "Jouw zelfgekozen kleurencombinatie",
        badgeLabel = "EIGEN",
        palette = CustomThemeColors().toPalette()
    );

    companion object {
        val builtInPresets: List<GymBroThemePreset>
            get() = entries.filter { it != CUSTOM }

        fun fromCode(code: String?): GymBroThemePreset =
            entries.firstOrNull { it.name == code } ?: CYBER_VOLT
    }
}
