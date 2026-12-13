package com.app.sakinah.core.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sakinah.core.model.SakinahThemeMode
import com.app.sakinah.core.ui.R

val SakinahArabicBodyFont = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

val SakinahArabicDisplayFont = FontFamily(
    Font(R.font.readex_pro_semibold, FontWeight.SemiBold),
    Font(R.font.readex_pro_bold, FontWeight.Bold),
)

@Immutable
data class SakinahExtendedColors(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceTint: Color,
    val primary: Color,
    val onPrimary: Color,
    val gold: Color,
    val goldSoft: Color,
    val foreground: Color,
    val muted: Color,
    val border: Color,
    val borderInteractive: Color = border,
    val goldDecorative: Color = Color(0xFFC3944B),
    val success: Color,
    val warning: Color,
    val error: Color,
    val isDark: Boolean,
    val isLiquidGlass: Boolean = false,
    val glassRimTop: Color = border,
    val glassRimBottom: Color = border,
    val orbPrimary: Color = primary.copy(alpha = 0.14f),
    val orbGold: Color = gold.copy(alpha = 0.12f),
)

/**
 * Sakinah v4.0 Liquid Glass Dark — Apple iOS 26 / VisionOS inspired frosted emerald-obsidian glass
 * with luminous top specular refraction rim and WCAG AAA legibility.
 */
private val LiquidGlassDarkExtended = SakinahExtendedColors(
    background = Color(0xFF070F12),
    surface = Color(0xB812232A),
    surfaceElevated = Color(0xCC193039),
    surfaceTint = Color(0xC215363B),
    primary = Color(0xFF6FE4CC),
    onPrimary = Color(0xFF072324),
    gold = Color(0xFFEAC278),
    goldSoft = Color(0xB02B2415),
    foreground = Color(0xFFF6F9F8),
    muted = Color(0xFFB5C7C4),
    border = Color(0x4777E8D0),
    borderInteractive = Color(0xFF5E8790),
    goldDecorative = Color(0xFFC3944B),
    success = Color(0xFF7BE8C4),
    warning = Color(0xFFEAC278),
    error = Color(0xFFFF9E9E),
    isDark = true,
    isLiquidGlass = true,
    glassRimTop = Color(0x66FFFFFF),
    glassRimBottom = Color(0x246FE4CC),
    orbPrimary = Color(0x384FD1B8),
    orbGold = Color(0x30E8B861),
)

/**
 * Sakinah v4.0 Liquid Glass Light — Crystal pearl frosted glass with bright specular rim,
 * soft turquoise-gold ambient depth, and high-contrast Andalusian ink typography.
 */
private val LiquidGlassLightExtended = SakinahExtendedColors(
    background = Color(0xFFECF2F0),
    surface = Color(0xCCFFFFFF),
    surfaceElevated = Color(0xE0F6FAF9),
    surfaceTint = Color(0xC8DDF0EC),
    primary = Color(0xFF105455),
    onPrimary = Color(0xFFFFFFFF),
    gold = Color(0xFF8A5A14),
    goldSoft = Color(0xCCF6E8CD),
    foreground = Color(0xFF101C1B),
    muted = Color(0xFF475B58),
    border = Color(0x70FFFFFF),
    borderInteractive = Color(0xFF728480),
    goldDecorative = Color(0xFFC3944B),
    success = Color(0xFF156B54),
    warning = Color(0xFF8A5A14),
    error = Color(0xFFB53434),
    isDark = false,
    isLiquidGlass = true,
    glassRimTop = Color(0xF5FFFFFF),
    glassRimBottom = Color(0x55174E4F),
    orbPrimary = Color(0x3326A69A),
    orbGold = Color(0x2ED49B38),
)

/**
 * Sakinah Classic Light Identity — "رقّ الأندلس" (Andalusian Parchment & Peacock-Teal Ink).
 */
private val LightExtended = SakinahExtendedColors(
    background = Color(0xFFF5EFE4),
    surface = Color(0xFFFCF9F2),
    surfaceElevated = Color(0xFFEDE4D3),
    surfaceTint = Color(0xFFE3F0EE),
    primary = Color(0xFF174E4F),
    onPrimary = Color(0xFFFCF9F2),
    gold = Color(0xFF8A5A14),
    goldSoft = Color(0xFFF4E8D1),
    foreground = Color(0xFF171F1E),
    muted = Color(0xFF515E5B),
    border = Color(0xFFDDD2BE),
    borderInteractive = Color(0xFF847967),
    goldDecorative = Color(0xFFC3944B),
    success = Color(0xFF1B6652),
    warning = Color(0xFF8A5A14),
    error = Color(0xFFB33636),
    isDark = false,
)

/**
 * Sakinah Classic Dark Identity — "سكون المحراب" (Midnight Sanctuary & Moonlit Turquoise).
 */
private val DarkExtended = SakinahExtendedColors(
    background = Color(0xFF0B1114),
    surface = Color(0xFF131D22),
    surfaceElevated = Color(0xFF1B2930),
    surfaceTint = Color(0xFF163235),
    primary = Color(0xFF6FE0C8),
    onPrimary = Color(0xFF0A2627),
    gold = Color(0xFFE7BD72),
    goldSoft = Color(0xFF282217),
    foreground = Color(0xFFF5F2EA),
    muted = Color(0xFFB8C5C2),
    border = Color(0xFF263B42),
    borderInteractive = Color(0xFF5D7B85),
    goldDecorative = Color(0xFFC3944B),
    success = Color(0xFF7BE3BF),
    warning = Color(0xFFE7BD72),
    error = Color(0xFFFF9E9E),
    isDark = true,
)

/**
 * Sakinah Obsidian Night (AMOLED) — Deep Off-Black Sanctuary.
 */
private val AmoledExtended = DarkExtended.copy(
    background = Color(0xFF050708),
    surface = Color(0xFF0D1418),
    surfaceElevated = Color(0xFF152026),
    surfaceTint = Color(0xFF12292C),
    border = Color(0xFF22363C),
    borderInteractive = Color(0xFF5B7983),
)

fun sakinahColorsFor(themeMode: SakinahThemeMode): SakinahExtendedColors = when (themeMode) {
    SakinahThemeMode.LIQUID_GLASS_DARK -> LiquidGlassDarkExtended
    SakinahThemeMode.LIQUID_GLASS_LIGHT -> LiquidGlassLightExtended
    SakinahThemeMode.LIGHT -> LightExtended
    SakinahThemeMode.DARK -> DarkExtended
    SakinahThemeMode.AMOLED -> AmoledExtended
}

val LocalSakinahColors = staticCompositionLocalOf { LiquidGlassDarkExtended }

/**
 * Dynamic bottom content clearance (floating bottom bar + optional audio mini-bar + system navigation bar + breathing room).
 */
val LocalSakinahBottomInset = compositionLocalOf<Dp> { 16.dp }

object SakinahTheme {
    val colors: SakinahExtendedColors
        @Composable get() = LocalSakinahColors.current
}

private val SakinahTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = SakinahArabicDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 36.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = SakinahArabicDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 32.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = SakinahArabicDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = SakinahArabicDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 21.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 27.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
    ),
)

@Composable
fun SakinahAppTheme(
    themeMode: SakinahThemeMode = SakinahThemeMode.LIQUID_GLASS_DARK,
    content: @Composable () -> Unit,
) {
    val target = sakinahColorsFor(themeMode)

    val animBg by animateColorAsState(target.background, tween(260), label = "skBg")
    val animSurface by animateColorAsState(target.surface, tween(260), label = "skSurf")
    val animPrimary by animateColorAsState(target.primary, tween(260), label = "skPri")
    val animFg by animateColorAsState(target.foreground, tween(260), label = "skFg")
    val extended = target.copy(
        background = animBg,
        surface = animSurface,
        primary = animPrimary,
        foreground = animFg,
    )

    val colorScheme = if (extended.isDark) {
        darkColorScheme(
            primary = extended.primary,
            onPrimary = extended.onPrimary,
            secondary = extended.gold,
            onSecondary = Color(0xFF1F1606),
            background = extended.background,
            onBackground = extended.foreground,
            surface = extended.surface,
            onSurface = extended.foreground,
            surfaceVariant = extended.surfaceElevated,
            onSurfaceVariant = extended.muted,
            outline = extended.borderInteractive,
            outlineVariant = extended.border,
            error = extended.error,
        )
    } else {
        lightColorScheme(
            primary = extended.primary,
            onPrimary = extended.onPrimary,
            secondary = extended.gold,
            onSecondary = Color(0xFFFFFFFF),
            background = extended.background,
            onBackground = extended.foreground,
            surface = extended.surface,
            onSurface = extended.foreground,
            surfaceVariant = extended.surfaceElevated,
            onSurfaceVariant = extended.muted,
            outline = extended.borderInteractive,
            outlineVariant = extended.border,
            error = extended.error,
        )
    }

    CompositionLocalProvider(
        LocalSakinahColors provides extended,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SakinahTypography,
            content = content,
        )
    }
}

fun parseSectionColor(hex: String, fallback: Color): Color {
    val clean = hex.trim().removePrefix("#")
    val parsed = clean.toLongOrNull(16) ?: return fallback
    return when (clean.length) {
        6 -> Color(0xFF000000L or parsed)
        8 -> Color(parsed)
        else -> fallback
    }
}
