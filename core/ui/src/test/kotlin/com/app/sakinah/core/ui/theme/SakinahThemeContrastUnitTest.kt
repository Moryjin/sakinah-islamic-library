package com.app.sakinah.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import com.app.sakinah.core.model.SakinahThemeMode
import com.app.sakinah.core.security.SakinahSecurityPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SakinahThemeContrastUnitTest {

    private fun contrast(fg: Color, bg: Color, parentBg: Color): Double {
        val opaqueBg = if (bg.alpha < 1f) bg.compositeOver(parentBg) else bg
        val opaqueFg = if (fg.alpha < 1f) fg.compositeOver(opaqueBg) else fg
        return SakinahSecurityPolicy.contrastRatio(
            opaqueFg.toArgb().toLong() and 0xFFFFFFFFL,
            opaqueBg.toArgb().toLong() and 0xFFFFFFFFL,
        )
    }

    @Test
    fun persistedThemeModesMapCleanlyToBaseThemesAndGlassToggle() {
        assertEquals(SakinahResolvedTheme(SakinahBaseTheme.PARCHMENT, false), resolveSakinahTheme(SakinahThemeMode.LIGHT))
        assertEquals(SakinahResolvedTheme(SakinahBaseTheme.PARCHMENT, true), resolveSakinahTheme(SakinahThemeMode.LIQUID_GLASS_LIGHT))
        assertEquals(SakinahResolvedTheme(SakinahBaseTheme.MIHRAB, false), resolveSakinahTheme(SakinahThemeMode.DARK))
        assertEquals(SakinahResolvedTheme(SakinahBaseTheme.MIHRAB, true), resolveSakinahTheme(SakinahThemeMode.LIQUID_GLASS_DARK))
        assertEquals(SakinahResolvedTheme(SakinahBaseTheme.AMOLED, false), resolveSakinahTheme(SakinahThemeMode.AMOLED))
        assertEquals(SakinahResolvedTheme(SakinahBaseTheme.AMOLED, true), resolveSakinahTheme(SakinahThemeMode.AMOLED, amoledGlassOverride = true))

        assertEquals(SakinahThemeMode.LIGHT, toPersistedThemeMode(SakinahBaseTheme.PARCHMENT, false))
        assertEquals(SakinahThemeMode.LIQUID_GLASS_LIGHT, toPersistedThemeMode(SakinahBaseTheme.PARCHMENT, true))
        assertEquals(SakinahThemeMode.DARK, toPersistedThemeMode(SakinahBaseTheme.MIHRAB, false))
        assertEquals(SakinahThemeMode.LIQUID_GLASS_DARK, toPersistedThemeMode(SakinahBaseTheme.MIHRAB, true))
        assertEquals(SakinahThemeMode.AMOLED, toPersistedThemeMode(SakinahBaseTheme.AMOLED, false))

        // Reading surfaces are ALWAYS opaque regardless of glass effects
        SakinahThemeMode.entries.forEach { mode ->
            val c = sakinahColorsFor(mode)
            assertEquals("Background must stay opaque for $mode", 1f, c.background.alpha, 0.001f)
            assertEquals("Content surface must stay opaque for $mode", 1f, c.surface.alpha, 0.001f)
            assertEquals("Elevated surface must stay opaque for $mode", 1f, c.surfaceElevated.alpha, 0.001f)
        }
    }

    @Test
    fun allThemeTextPairsMeetWcagAaAndInteractiveBordersMeetThreeToOne() {
        SakinahThemeMode.entries.forEach { mode ->
            val c = sakinahColorsFor(mode)
            val bg = c.background

            val textPairs = listOf(
                "foreground/background" to (c.foreground to c.background),
                "foreground/surface" to (c.foreground to c.surface),
                "foreground/surfaceElevated" to (c.foreground to c.surfaceElevated),
                "muted/background" to (c.muted to c.background),
                "muted/surface" to (c.muted to c.surface),
                "muted/surfaceElevated" to (c.muted to c.surfaceElevated),
                "primary/background" to (c.primary to c.background),
                "primary/surface" to (c.primary to c.surface),
                "primary/surfaceTint" to (c.primary to c.surfaceTint),
                "onPrimary/primary" to (c.onPrimary to c.primary),
                "gold/background" to (c.gold to c.background),
                "gold/surface" to (c.gold to c.surface),
                "gold/surfaceElevated" to (c.gold to c.surfaceElevated),
                "gold/goldSoft" to (c.gold to c.goldSoft),
                "success/background" to (c.success to c.background),
                "success/surface" to (c.success to c.surface),
                "warning/background" to (c.warning to c.background),
                "warning/surface" to (c.warning to c.surface),
                "error/background" to (c.error to c.background),
                "error/surface" to (c.error to c.surface),
            )
            textPairs.forEach { (label, pair) ->
                val ratio = contrast(pair.first, pair.second, bg)
                assertTrue(
                    "$mode: $label contrast was ${"%.2f".format(ratio)}:1 (< 4.5:1)",
                    ratio >= 4.5,
                )
            }

            val interactiveBorderPairs = listOf(
                "borderInteractive/background" to (c.borderInteractive to c.background),
                "borderInteractive/surface" to (c.borderInteractive to c.surface),
                "borderInteractive/surfaceElevated" to (c.borderInteractive to c.surfaceElevated),
            )
            interactiveBorderPairs.forEach { (label, pair) ->
                val ratio = contrast(pair.first, pair.second, bg)
                assertTrue(
                    "$mode: $label contrast was ${"%.2f".format(ratio)}:1 (< 3.0:1)",
                    ratio >= 3.0,
                )
            }
        }
    }

    @Test
    fun allReadingSurfacesIncludingSepiaMeetWcagAa() {
        SakinahReadingSurface.entries.forEach { surface ->
            val p = readingPaletteFor(surface)
            assertTrue("$surface ink/pageSurface", contrast(p.ink, p.pageSurface, p.background) >= 12.0)
            assertTrue("$surface muted/pageSurface", contrast(p.muted, p.pageSurface, p.background) >= 4.5)
            assertTrue("$surface primary/pageSurface", contrast(p.primary, p.pageSurface, p.background) >= 4.5)
            assertTrue("$surface gold/pageSurface", contrast(p.gold, p.pageSurface, p.background) >= 4.5)
            assertTrue("$surface gold/goldSoft", contrast(p.gold, p.goldSoft, p.background) >= 4.5)
            assertTrue("$surface borderInteractive/pageSurface", contrast(p.borderInteractive, p.pageSurface, p.background) >= 3.0)
        }
    }

    @Test
    fun arabicIndicDigitFormatterConvertsBidirectionally() {
        assertEquals("صفحة ١٢٣ من ٦٠٤", "صفحة 123 من 604".formatSakinahDigits(useArabicIndic = true))
        assertEquals("صفحة 123 من 604", "صفحة ١٢٣ من ٦٠٤".formatSakinahDigits(useArabicIndic = false))
        assertFalse(resolveSakinahTheme(SakinahThemeMode.LIGHT).glassEffectsEnabled)
        assertTrue(resolveSakinahTheme(SakinahThemeMode.LIQUID_GLASS_DARK).glassEffectsEnabled)
    }
}
