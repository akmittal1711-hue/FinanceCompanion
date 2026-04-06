package com.financecompanion.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object ThemePreferenceManager {

    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_THEME  = "selected_theme"

    const val THEME_LIGHT  = "light"
    const val THEME_DARK   = "dark"
    const val THEME_SYSTEM = "system"

    fun saveTheme(context: Context, theme: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_THEME, theme).apply()
    }

    fun getSavedTheme(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_THEME, THEME_SYSTEM) ?: THEME_SYSTEM

    fun applyTheme(theme: String) {
        AppCompatDelegate.setDefaultNightMode(
            when (theme) {
                THEME_LIGHT  -> AppCompatDelegate.MODE_NIGHT_NO
                THEME_DARK   -> AppCompatDelegate.MODE_NIGHT_YES
                else         -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
    }

    fun applyStoredTheme(context: Context) = applyTheme(getSavedTheme(context))
}