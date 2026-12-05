package com.example.ui.theme

import androidx.compose.ui.graphics.Color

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
    );

    companion object {
        fun fromCode(code: String?): GymBroThemePreset =
            entries.firstOrNull { it.name == code } ?: CYBER_VOLT
    }
}
