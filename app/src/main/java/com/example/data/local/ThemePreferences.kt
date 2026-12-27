package com.example.data.local

import android.content.Context
import com.example.ui.theme.CustomThemeBase
import com.example.ui.theme.CustomThemeColors
import com.example.ui.theme.GymBroThemePreset
import com.example.ui.theme.GymBroThemeState

class ThemePreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadThemeState(): GymBroThemeState {
        val preset = GymBroThemePreset.fromCode(
            prefs.getString(KEY_THEME_PRESET, GymBroThemePreset.CYBER_VOLT.name)
        )
        val defaults = CustomThemeColors()
        val customColors = CustomThemeColors(
            baseStyle = CustomThemeBase.fromCode(
                prefs.getString(KEY_CUSTOM_BASE, defaults.baseStyle.name)
            ),
            primaryArgb = prefs.getInt(KEY_CUSTOM_PRIMARY, defaults.primaryArgb),
            secondaryArgb = prefs.getInt(KEY_CUSTOM_SECONDARY, defaults.secondaryArgb),
            tertiaryArgb = prefs.getInt(KEY_CUSTOM_TERTIARY, defaults.tertiaryArgb)
        )
        return GymBroThemeState(preset = preset, customColors = customColors)
    }

    fun saveThemePreset(preset: GymBroThemePreset) {
        prefs.edit().putString(KEY_THEME_PRESET, preset.name).apply()
    }

    fun saveCustomTheme(colors: CustomThemeColors, activate: Boolean = true) {
        prefs.edit().apply {
            putString(KEY_CUSTOM_BASE, colors.baseStyle.name)
            putInt(KEY_CUSTOM_PRIMARY, colors.primaryArgb)
            putInt(KEY_CUSTOM_SECONDARY, colors.secondaryArgb)
            putInt(KEY_CUSTOM_TERTIARY, colors.tertiaryArgb)
            if (activate) {
                putString(KEY_THEME_PRESET, GymBroThemePreset.CUSTOM.name)
            }
            apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "gymbro_theme_prefs"
        private const val KEY_THEME_PRESET = "selected_theme_preset"
        private const val KEY_CUSTOM_BASE = "custom_theme_base"
        private const val KEY_CUSTOM_PRIMARY = "custom_theme_primary"
        private const val KEY_CUSTOM_SECONDARY = "custom_theme_secondary"
        private const val KEY_CUSTOM_TERTIARY = "custom_theme_tertiary"
    }
}
