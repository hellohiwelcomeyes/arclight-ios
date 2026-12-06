package app.arclight.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import app.arclight.core.theme.ArclightThemeSpec
import app.arclight.core.theme.BuiltInThemes

fun arclightColorScheme(p: ArclightPalette): ColorScheme = darkColorScheme(
    primary = p.accentPrimary,
    onPrimary = p.textPrimary,
    primaryContainer = p.accentSecondary,
    onPrimaryContainer = p.textPrimary,
    secondary = p.accentTertiary,
    onSecondary = p.bgPrimary,
    background = p.bgPrimary,
    onBackground = p.textPrimary,
    surface = p.bgSurface,
    onSurface = p.textPrimary,
    surfaceVariant = p.bgSurfaceRaised,
    onSurfaceVariant = p.textSecondary,
    outline = p.borderSubtle,
    error = p.danger,
    onError = p.textPrimary,
)

@Composable
fun ArclightTheme(spec: ArclightThemeSpec = BuiltInThemes.CrimsonNoir, content: @Composable () -> Unit) {
    val palette = spec.colors.toPalette()
    CompositionLocalProvider(
        LocalArclightPalette provides palette,
        LocalArclightThemeSpec provides spec,
    ) {
        MaterialTheme(
            colorScheme = arclightColorScheme(palette),
            content = content
        )
    }
}
