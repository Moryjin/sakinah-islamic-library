package com.app.sakinah

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import com.app.sakinah.core.model.SakinahThemeMode
import com.app.sakinah.core.ui.theme.sakinahColorsFor

/**
 * Lightweight synchronous mirror of the saved [SakinahThemeMode] inside `app` (leaving `core/database` untouched).
 * Enables MainActivity to set the exact window background and system bar polarity before the first Compose frame.
 */
object SakinahLaunchThemeCache {
    private const val PREFS_NAME = "sakinah_launch_theme_cache"
    private const val KEY_THEME_MODE = "theme_mode"

    fun readThemeMode(context: Context): SakinahThemeMode {
        val raw = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_THEME_MODE, null)
        return runCatching {
            if (raw.isNullOrBlank()) SakinahThemeMode.LIQUID_GLASS_DARK
            else SakinahThemeMode.valueOf(raw)
        }.getOrDefault(SakinahThemeMode.LIQUID_GLASS_DARK)
    }

    fun writeThemeMode(context: Context, mode: SakinahThemeMode) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_MODE, mode.name)
            .apply()
    }

    fun isDarkTheme(mode: SakinahThemeMode): Boolean =
        mode != SakinahThemeMode.LIGHT && mode != SakinahThemeMode.LIQUID_GLASS_LIGHT

    fun windowBackgroundArgb(mode: SakinahThemeMode): Int =
        sakinahColorsFor(mode).background.toArgb()
}
