package com.app.sakinah

import android.content.Context
import com.app.sakinah.core.ui.theme.SakinahReadingSurface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * UI-only preferences stored locally inside `app` (leaving `core/database` untouched per Section 0).
 * Holds:
 * - Dedicated reading surface theme (paper / sepia / night / black, or null = follow app theme)
 * - Arabic-Indic numeral preference (٠١٢٣ vs 0123)
 * - Optional glass chrome flag when base theme is AMOLED
 */
data class SakinahUiExtras(
    val readingSurfaceOverride: SakinahReadingSurface? = null,
    val useArabicIndicNumerals: Boolean = true,
    val amoledGlassEffects: Boolean = false,
)

class SakinahUiExtraPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(readSnapshot())
    val state: StateFlow<SakinahUiExtras> = _state.asStateFlow()

    private fun readSnapshot(): SakinahUiExtras {
        val rawSurface = prefs.getString(KEY_READING_SURFACE, null)
        val surface = rawSurface?.let { runCatching { SakinahReadingSurface.valueOf(it) }.getOrNull() }
        return SakinahUiExtras(
            readingSurfaceOverride = surface,
            useArabicIndicNumerals = prefs.getBoolean(KEY_ARABIC_INDIC, true),
            amoledGlassEffects = prefs.getBoolean(KEY_AMOLED_GLASS, false),
        )
    }

    fun setReadingSurface(surface: SakinahReadingSurface?) {
        prefs.edit().apply {
            if (surface == null) remove(KEY_READING_SURFACE) else putString(KEY_READING_SURFACE, surface.name)
        }.apply()
        _state.value = _state.value.copy(readingSurfaceOverride = surface)
    }

    fun setUseArabicIndicNumerals(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ARABIC_INDIC, enabled).apply()
        _state.value = _state.value.copy(useArabicIndicNumerals = enabled)
    }

    fun setAmoledGlassEffects(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AMOLED_GLASS, enabled).apply()
        _state.value = _state.value.copy(amoledGlassEffects = enabled)
    }

    companion object {
        private const val PREFS_NAME = "sakinah_ui_extras_v1"
        private const val KEY_READING_SURFACE = "reading_surface"
        private const val KEY_ARABIC_INDIC = "arabic_indic_numerals"
        private const val KEY_AMOLED_GLASS = "amoled_glass_effects"
    }
}
