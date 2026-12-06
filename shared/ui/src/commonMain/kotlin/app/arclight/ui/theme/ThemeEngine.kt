package app.arclight.ui.theme

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import app.arclight.core.theme.ArclightThemeSpec
import app.arclight.core.theme.BuiltInThemes
import app.arclight.core.theme.ThemeColors

data class ArclightPalette(
    val bgPrimary: Color,
    val bgSecondary: Color,
    val bgSurface: Color,
    val bgSurfaceRaised: Color,
    val bgOverlay: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentTertiary: Color,
    val highlight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val borderSubtle: Color,
    val success: Color,
    val danger: Color,
)

fun ThemeColors.toPalette(): ArclightPalette = ArclightPalette(
    bgPrimary = parseHexColor(bgPrimary),
    bgSecondary = parseHexColor(bgSecondary),
    bgSurface = parseHexColor(bgSurface),
    bgSurfaceRaised = parseHexColor(bgSurfaceRaised),
    bgOverlay = parseHexColor(bgOverlay),
    accentPrimary = parseHexColor(accentPrimary),
    accentSecondary = parseHexColor(accentSecondary),
    accentTertiary = parseHexColor(accentTertiary),
    highlight = parseHexColor(highlight),
    textPrimary = parseHexColor(textPrimary),
    textSecondary = parseHexColor(textSecondary),
    textMuted = parseHexColor(textMuted),
    borderSubtle = parseHexColor(borderSubtle),
    success = parseHexColor(success),
    danger = parseHexColor(danger),
)

fun parseHexColor(hex: String): Color {
    val clean = hex.removePrefix("#").trim()
    return try {
        when (clean.length) {
            6 -> Color(("FF$clean").toLong(16))
            8 -> Color(clean.toLong(16))
            else -> Color(0xFFD84B84)
        }
    } catch (_: Throwable) { Color(0xFFD84B84) }
}

val LocalArclightPalette = staticCompositionLocalOf { BuiltInThemes.CrimsonNoir.colors.toPalette() }
val LocalArclightThemeSpec = staticCompositionLocalOf { BuiltInThemes.CrimsonNoir }

object ArclightColors {
    val BgPrimary: Color @Composable get() = LocalArclightPalette.current.bgPrimary
    val BgSecondary: Color @Composable get() = LocalArclightPalette.current.bgSecondary
    val BgSurface: Color @Composable get() = LocalArclightPalette.current.bgSurface
    val BgSurfaceRaised: Color @Composable get() = LocalArclightPalette.current.bgSurfaceRaised
    val BgOverlay: Color @Composable get() = LocalArclightPalette.current.bgOverlay
    val AccentPrimary: Color @Composable get() = LocalArclightPalette.current.accentPrimary
    val AccentSecondary: Color @Composable get() = LocalArclightPalette.current.accentSecondary
    val AccentTertiary: Color @Composable get() = LocalArclightPalette.current.accentTertiary
    val Highlight: Color @Composable get() = LocalArclightPalette.current.highlight
    val TextPrimary: Color @Composable get() = LocalArclightPalette.current.textPrimary
    val TextSecondary: Color @Composable get() = LocalArclightPalette.current.textSecondary
    val TextMuted: Color @Composable get() = LocalArclightPalette.current.textMuted
    val BorderSubtle: Color @Composable get() = LocalArclightPalette.current.borderSubtle
    val Success: Color @Composable get() = LocalArclightPalette.current.success
    val Danger: Color @Composable get() = LocalArclightPalette.current.danger
}
