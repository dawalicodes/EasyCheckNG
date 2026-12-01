package com.dawalisoftwares.easycheck

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

object ThemeManager {
    private const val PREFS_NAME = "easycheck_prefs"
    private const val KEY_THEME_MODE = "key_theme_mode"

    const val MODE_SYSTEM = 0
    const val MODE_LIGHT = 1
    const val MODE_DARK = 2

    var hasThemeChanged = false

    fun getSavedThemeMode(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_THEME_MODE, MODE_SYSTEM)
    }

    fun applyTheme(context: Context, mode: Int): Boolean {
        val currentMode = getSavedThemeMode(context)
        if (currentMode == mode) return false

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putInt(KEY_THEME_MODE, mode) }

        hasThemeChanged = true
        applyNightMode(context, mode)
        return true
    }

    fun initTheme(context: Context) {
        val savedMode = getSavedThemeMode(context)
        applyNightMode(context, savedMode)
    }

    private fun applyNightMode(context: Context, mode: Int) {
        val appCompatMode = when (mode) {
            MODE_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            MODE_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(appCompatMode)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
            val uiNightMode = when (mode) {
                MODE_LIGHT -> UiModeManager.MODE_NIGHT_NO
                MODE_DARK -> UiModeManager.MODE_NIGHT_YES
                else -> UiModeManager.MODE_NIGHT_AUTO
            }
            uiModeManager?.setApplicationNightMode(uiNightMode)
        }
    }
}
