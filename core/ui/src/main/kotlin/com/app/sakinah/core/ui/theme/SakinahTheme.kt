package com.app.sakinah.core.ui.theme

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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

/**
 * Sakinah Typography — Three Distinct Arabic Roles (letterSpacing = 0.sp everywhere).
 * 1) UI body/controls: IBM Plex Sans Arabic (OFL-1.1)
 * 2) Short display titles: Readex Pro (OFL-1.1)
 * 3) Sacred & heritage texts: Amiri Quran (Uthmani script, OFL-1.1) & Amiri (Hadith/Books, OFL-1.1)
 */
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

val SakinahQuranFont = FontFamily(
    Font(R.font.amiri_quran_regular, FontWeight.Normal),
)

val SakinahScriptureFont = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

fun sakinahQuranTextStyle(
    fontSizeSp: Float,
    lineHeightMultiplier: Float = 2.1f,
): TextStyle {
    val safeMult = lineHeightMultiplier.coerceIn(1.9f, 2.35f)
    return TextStyle(
        fontFamily = SakinahQuranFont,
        fontWeight = FontWeight.Normal,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * safeMult).sp,
        letterSpacing = 0.sp,
    )
}

fun sakinahScriptureTextStyle(
    fontSizeSp: Float,
    lineHeightMultiplier: Float = 1.9f,
    fontWeight: FontWeight = FontWeight.Normal,
): TextStyle {
    val safeMult = lineHeightMultiplier.coerceIn(1.5f, 2.25f)
    return TextStyle(
        fontFamily = SakinahScriptureFont,
        fontWeight = fontWeight,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * safeMult).sp,
        letterSpacing = 0.sp,
    )
}

/**
 * Sakinah Shapes — Calm Manuscript Geometry.
 * card: 16dp · chip: 10dp · sheet: 24dp · capsule: 999dp
 */
object SakinahShapes {
    val Card = RoundedCornerShape(16.dp)
    val Chip = RoundedCornerShape(10.dp)
    val Sheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val Capsule = RoundedCornerShape(999.dp)
}

private val SakinahMaterialShapes = Shapes(
    small = SakinahShapes.Chip,
    medium = SakinahShapes.Card,
    large = RoundedCornerShape(24.dp),
)

/**
 * Mapping Layer inside core/ui — preserves all persisted [SakinahThemeMode] enum values untouched.
 * Old LIQUID_GLASS_DARK / LIQUID_GLASS_LIGHT map automatically to MIHRAB / PARCHMENT with glass effects enabled.
 */
enum class SakinahBaseTheme(val arabicLabel: String) {
    PARCHMENT("رقّ"),
    MIHRAB("محراب"),
    AMOLED("AMOLED"),
}

@Immutable
data class SakinahResolvedTheme(
    val baseTheme: SakinahBaseTheme,
    val glassEffectsEnabled: Boolean,
)

fun resolveSakinahTheme(
    persisted: SakinahThemeMode,
    amoledGlassOverride: Boolean = false,
): SakinahResolvedTheme = when (persisted) {
    SakinahThemeMode.LIGHT -> SakinahResolvedTheme(SakinahBaseTheme.PARCHMENT, glassEffectsEnabled = false)
    SakinahThemeMode.LIQUID_GLASS_LIGHT -> SakinahResolvedTheme(SakinahBaseTheme.PARCHMENT, glassEffectsEnabled = true)
    SakinahThemeMode.DARK -> SakinahResolvedTheme(SakinahBaseTheme.MIHRAB, glassEffectsEnabled = false)
    SakinahThemeMode.LIQUID_GLASS_DARK -> SakinahResolvedTheme(SakinahBaseTheme.MIHRAB, glassEffectsEnabled = true)
    SakinahThemeMode.AMOLED -> SakinahResolvedTheme(SakinahBaseTheme.AMOLED, glassEffectsEnabled = amoledGlassOverride)
}

fun toPersistedThemeMode(
    baseTheme: SakinahBaseTheme,
    glassEffectsEnabled: Boolean,
): SakinahThemeMode = when (baseTheme) {
    SakinahBaseTheme.PARCHMENT -> if (glassEffectsEnabled) SakinahThemeMode.LIQUID_GLASS_LIGHT else SakinahThemeMode.LIGHT
    SakinahBaseTheme.MIHRAB -> if (glassEffectsEnabled) SakinahThemeMode.LIQUID_GLASS_DARK else SakinahThemeMode.DARK
    SakinahBaseTheme.AMOLED -> SakinahThemeMode.AMOLED
}

/**
 * Dedicated Reading Surfaces for Mushaf, Hadith, and Shamela Reader (zero glass/translucency behind prose).
 */
enum class SakinahReadingSurface(val arabicLabel: String) {
    PAPER("ورق"),
    SEPIA("سيبيا"),
    NIGHT("ليل"),
    BLACK("أسود"),
}

@Immutable
data class SakinahReadingPalette(
    val background: Color,
    val pageSurface: Color,
    val ink: Color,
    val muted: Color,
    val primary: Color,
    val gold: Color,
    val goldSoft: Color,
    val border: Color,
    val borderInteractive: Color,
    val isDark: Boolean,
)

fun readingPaletteFor(surface: SakinahReadingSurface): SakinahReadingPalette = when (surface) {
    SakinahReadingSurface.PAPER -> SakinahReadingPalette(
        background = Color(0xFFF5EFE4),
        pageSurface = Color(0xFFFCF9F2),
        ink = Color(0xFF171F1E),
        muted = Color(0xFF515E5B),
        primary = Color(0xFF174E4F),
        gold = Color(0xFF8A5A14),
        goldSoft = Color(0xFFF4E8D1),
        border = Color(0xFFDDD2BE),
        borderInteractive = Color(0xFF847967),
        isDark = false,
    )
    SakinahReadingSurface.SEPIA -> SakinahReadingPalette(
        background = Color(0xFFE3D5BA),
        pageSurface = Color(0xFFEADFC8),
        ink = Color(0xFF1E1A14),
        muted = Color(0xFF4D4538),
        primary = Color(0xFF144647),
        gold = Color(0xFF7A4E0E),
        goldSoft = Color(0xFFDFD1B4),
        border = Color(0xFFCBBBA0),
        borderInteractive = Color(0xFF7C705B),
        isDark = false,
    )
    SakinahReadingSurface.NIGHT -> SakinahReadingPalette(
        background = Color(0xFF0B1114),
        pageSurface = Color(0xFF131D22),
        ink = Color(0xFFF5F2EA),
        muted = Color(0xFFB8C5C2),
        primary = Color(0xFF6FE0C8),
        gold = Color(0xFFE7BD72),
        goldSoft = Color(0xFF282217),
        border = Color(0xFF263B42),
        borderInteractive = Color(0xFF5D7B85),
        isDark = true,
    )
    SakinahReadingSurface.BLACK -> SakinahReadingPalette(
        background = Color(0xFF050708),
        pageSurface = Color(0xFF0D1418),
        ink = Color(0xFFF5F2EA),
        muted = Color(0xFFB8C5C2),
        primary = Color(0xFF6FE0C8),
        gold = Color(0xFFE7BD72),
        goldSoft = Color(0xFF241E14),
        border = Color(0xFF22363C),
        borderInteractive = Color(0xFF5B7983),
        isDark = true,
    )
}

fun defaultReadingSurfaceFor(baseTheme: SakinahBaseTheme): SakinahReadingSurface = when (baseTheme) {
    SakinahBaseTheme.PARCHMENT -> SakinahReadingSurface.PAPER
    SakinahBaseTheme.MIHRAB -> SakinahReadingSurface.NIGHT
    SakinahBaseTheme.AMOLED -> SakinahReadingSurface.BLACK
}

/**
 * Semantic Color Palette — «حبر وسكون» (Ink & Stillness).
 * - `primary` (Emerald): actions & navigation.
 * - `gold`: EXCLUSIVELY citations, sources, and isnad verification proofs.
 * - `goldDecorative`: non-text decorative borders/ornaments only (#C3944B).
 * - `isLiquidGlass`: applies subtle translucent chrome ONLY to bottom bar, navigation rail, mini-player, and modal sheets.
 */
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
    val chromeSurface: Color = surface,
    val glassRimTop: Color = border,
    val glassRimBottom: Color = border,
    val orbPrimary: Color = Color.Transparent,
    val orbGold: Color = Color.Transparent,
)

/**
 * «رقّ» (Parchment Light) — Warm paper, deep ink, generous breathing space.
 */
private val ParchmentExtended = SakinahExtendedColors(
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
    isLiquidGlass = false,
    chromeSurface = Color(0xFFFCF9F2),
    glassRimTop = Color(0xD9FFFFFF),
    glassRimBottom = Color(0x40174E4F),
)

/**
 * «محراب» (Mihrab Dark) — Calm sanctuary slate with warm off-white ink (#F5F2EA).
 */
private val MihrabExtended = SakinahExtendedColors(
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
    isLiquidGlass = false,
    chromeSurface = Color(0xFF131D22),
    glassRimTop = Color(0x47FFFFFF),
    glassRimBottom = Color(0x336FE0C8),
)

/**
 * «AMOLED» — Deep off-black sanctuary (#050708) with warm ink (#F5F2EA).
 */
private val AmoledExtended = MihrabExtended.copy(
    background = Color(0xFF050708),
    surface = Color(0xFF0D1418),
    surfaceElevated = Color(0xFF152026),
    surfaceTint = Color(0xFF12292C),
    border = Color(0xFF22363C),
    borderInteractive = Color(0xFF5B7983),
    chromeSurface = Color(0xFF0D1418),
)

fun sakinahColorsFor(
    themeMode: SakinahThemeMode,
    amoledGlassOverride: Boolean = false,
): SakinahExtendedColors {
    val resolved = resolveSakinahTheme(themeMode, amoledGlassOverride)
    val base = when (resolved.baseTheme) {
        SakinahBaseTheme.PARCHMENT -> ParchmentExtended
        SakinahBaseTheme.MIHRAB -> MihrabExtended
        SakinahBaseTheme.AMOLED -> AmoledExtended
    }
    if (!resolved.glassEffectsEnabled) return base
    return base.copy(
        isLiquidGlass = true,
        chromeSurface = if (base.isDark) base.surface.copy(alpha = 0.88f) else base.surface.copy(alpha = 0.90f),
    )
}

val LocalSakinahColors = staticCompositionLocalOf { MihrabExtended }

/**
 * Dynamic bottom content clearance (floating bottom bar + optional audio mini-bar + system navigation bar + breathing room).
 */
val LocalSakinahBottomInset = compositionLocalOf<Dp> { 16.dp }

/**
 * True when Android system animations are disabled (Animator Duration Scale == 0f).
 */
val LocalReducedMotion = staticCompositionLocalOf { false }

/**
 * Controls Arabic-Indic (٠١٢٣) vs Western (0123) digit rendering in UI and readers.
 */
val LocalArabicIndicNumerals = compositionLocalOf { true }

fun String.formatSakinahDigits(useArabicIndic: Boolean): String {
    if (isEmpty()) return this
    val out = StringBuilder(length)
    for (ch in this) {
        val mapped = if (useArabicIndic) {
            if (ch in '0'..'9') ('\u0660'.code + (ch - '0')).toChar() else ch
        } else {
            if (ch in '\u0660'..'\u0669') ('0'.code + (ch - '\u0660')).toChar() else ch
        }
        out.append(mapped)
    }
    return out.toString()
}

@Composable
fun Int.toSakinahDigits(): String = toString().formatSakinahDigits(LocalArabicIndicNumerals.current)

@Composable
fun String.toSakinahDigits(): String = formatSakinahDigits(LocalArabicIndicNumerals.current)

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
        letterSpacing = 0.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = SakinahArabicDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = SakinahArabicDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = SakinahArabicDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = SakinahArabicBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
    ),
)

@Composable
fun SakinahAppTheme(
    themeMode: SakinahThemeMode = SakinahThemeMode.LIQUID_GLASS_DARK,
    amoledGlassOverride: Boolean = false,
    useArabicIndicNumerals: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val reducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }

    val target = sakinahColorsFor(themeMode, amoledGlassOverride)
    val durationMs = if (reducedMotion) 0 else 200

    val animBg by animateColorAsState(target.background, tween(durationMs), label = "skBg")
    val animSurface by animateColorAsState(target.surface, tween(durationMs), label = "skSurf")
    val animPrimary by animateColorAsState(target.primary, tween(durationMs), label = "skPri")
    val animFg by animateColorAsState(target.foreground, tween(durationMs), label = "skFg")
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
        LocalReducedMotion provides reducedMotion,
        LocalArabicIndicNumerals provides useArabicIndicNumerals,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SakinahTypography,
            shapes = SakinahMaterialShapes,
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
