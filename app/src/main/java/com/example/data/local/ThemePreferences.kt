package com.example.data.local

import android.content.Context
import com.example.ui.theme.GymBroThemePreset

class ThemePreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadTheme(): GymBroThemePreset {
        val code = prefs.getString(KEY_THEME_PRESET, GymBroThemePreset.CYBER_VOLT.name)
        return GymBroThemePreset.fromCode(code)
    }

    fun saveTheme(preset: GymBroThemePreset) {
        prefs.edit().putString(KEY_THEME_PRESET, preset.name).apply()
    }

    companion object {
        private const val PREFS_NAME = "gymbro_theme_prefs"
        private const val KEY_THEME_PRESET = "selected_theme_preset"
    }
}
