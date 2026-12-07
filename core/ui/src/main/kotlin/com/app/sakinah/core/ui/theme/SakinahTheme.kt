package com.app.sakinah.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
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
    val success: Color,
    val warning: Color,
    val error: Color,
    val isDark: Boolean,
)

private val LightExtended = SakinahExtendedColors(
    background = Color(0xFFFAF7F0),
    surface = Color(0xFFFFFCF7),
    surfaceElevated = Color(0xFFF3EEE2),
    surfaceTint = Color(0xFFEAF3EE),
    primary = Color(0xFF0F5B4C),
    onPrimary = Color(0xFFFFFFFF),
    gold = Color(0xFFB37A2F),
    goldSoft = Color(0xFFF8EEDB),
    foreground = Color(0xFF1D2B2A),
    muted = Color(0xFF56655F),
    border = Color(0xFFDDE5DD),
    success = Color(0xFF1D6B4A),
    warning = Color(0xFFB37A2F),
    error = Color(0xFFB93838),
    isDark = false,
)

private val DarkExtended = SakinahExtendedColors(
    background = Color(0xFF071511),
    surface = Color(0xFF102720),
    surfaceElevated = Color(0xFF16342B),
    surfaceTint = Color(0xFF1B3F34),
    primary = Color(0xFFA7EED0),
    onPrimary = Color(0xFF0A2B21),
    gold = Color(0xFFFFE0A3),
    goldSoft = Color(0xFF2C2617),
    foreground = Color(0xFFFCFFFC),
    muted = Color(0xFFD4E2DA),
    border = Color(0xFF3E685B),
    success = Color(0xFF8BE5BE),
    warning = Color(0xFFFFE0A3),
    error = Color(0xFFFFA3A3),
    isDark = true,
)

private val AmoledExtended = DarkExtended.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF0A1612),
    surfaceElevated = Color(0xFF12261F),
    surfaceTint = Color(0xFF163228),
    border = Color(0xFF2D5348),
)

val LocalSakinahColors = staticCompositionLocalOf { LightExtended }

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
    themeMode: SakinahThemeMode = SakinahThemeMode.LIGHT,
    content: @Composable () -> Unit,
) {
    val extended = when (themeMode) {
        SakinahThemeMode.LIGHT -> LightExtended
        SakinahThemeMode.DARK -> DarkExtended
        SakinahThemeMode.AMOLED -> AmoledExtended
    }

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
            outline = extended.border,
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
            outline = extended.border,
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
