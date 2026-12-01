package app.arclight.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object ArclightColors {
    val BgPrimary = Color(0xFF07070A)
    val BgSecondary = Color(0xFF0E0B10)
    val BgSurface = Color(0xFF151118)
    val BgSurfaceRaised = Color(0xFF1C1620)
    val BgOverlay = Color(0xCC241C29)
    val AccentPrimary = Color(0xFF8F1533)
    val AccentMuted = Color(0xFF6E1028)
    val AccentSecondary = Color(0xFFB61C4E)
    val AccentTertiary = Color(0xFFD83A72)
    val Highlight = Color(0xFFFF4F8B)
    val TextPrimary = Color(0xFFF5EEF2)
    val TextSecondary = Color(0xFFC9BCC3)
    val TextMuted = Color(0xFF8E828A)
    val BorderSubtle = Color(0x14FFFFFF)
    val BorderDefault = Color(0x24FFFFFF)
    val Danger = Color(0xFFFF5C7A)
    val Success = Color(0xFF6FD6A3)
}

object ArclightDimens {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val radiusSm = 10.dp
    val radiusMd = 14.dp
    val radiusLg = 20.dp
    val radiusXl = 28.dp
}

private val ArclightScheme = darkColorScheme(
    primary = ArclightColors.Highlight,
    secondary = ArclightColors.AccentSecondary,
    tertiary = ArclightColors.AccentTertiary,
    background = ArclightColors.BgPrimary,
    surface = ArclightColors.BgSurface,
    onPrimary = ArclightColors.TextPrimary,
    onSecondary = ArclightColors.TextPrimary,
    onBackground = ArclightColors.TextPrimary,
    onSurface = ArclightColors.TextPrimary,
    error = ArclightColors.Danger
)

data class ArclightPalette(
    val bgPrimary: Color = ArclightColors.BgPrimary,
    val bgSecondary: Color = ArclightColors.BgSecondary,
    val bgSurface: Color = ArclightColors.BgSurface,
    val bgSurfaceRaised: Color = ArclightColors.BgSurfaceRaised,
    val accentPrimary: Color = ArclightColors.AccentPrimary,
    val accentSecondary: Color = ArclightColors.AccentSecondary,
    val accentTertiary: Color = ArclightColors.AccentTertiary,
    val highlight: Color = ArclightColors.Highlight,
    val textPrimary: Color = ArclightColors.TextPrimary,
    val textSecondary: Color = ArclightColors.TextSecondary,
    val textMuted: Color = ArclightColors.TextMuted,
    val borderSubtle: Color = ArclightColors.BorderSubtle,
    val danger: Color = ArclightColors.Danger,
    val success: Color = ArclightColors.Success
)

val LocalArclightPalette = staticCompositionLocalOf { ArclightPalette() }

@Composable
fun ArclightTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalArclightPalette provides ArclightPalette()) {
        MaterialTheme(colorScheme = ArclightScheme, content = content)
    }
}
