package com.app.sakinah.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import com.app.sakinah.core.model.SakinahThemeMode
import com.app.sakinah.core.security.SakinahSecurityPolicy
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
}
