package app.arclight.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.arclight.ui.theme.ArclightColors
import app.arclight.ui.theme.ArclightDimens

@Composable
fun ArclightBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(ArclightColors.BgPrimary, ArclightColors.BgSecondary, ArclightColors.BgOverlay)
                )
            )
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 70.dp, y = (-90).dp)
                .size(240.dp)
                .background(ArclightColors.AccentPrimary.copy(alpha = 0.18f), RoundedCornerShape(999.dp))
        )
        content()
    }
}

@Composable
fun ArclightCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(ArclightDimens.radiusLg)
    val base = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(ArclightColors.BgSurface)
        .border(1.dp, ArclightColors.BorderSubtle, shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(16.dp)
    Column(modifier = base, content = content)
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(title, color = ArclightColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = ArclightColors.TextSecondary, fontSize = 14.sp)
        }
    }
}

@Composable
fun AccentPill(text: String, color: Color = ArclightColors.AccentPrimary, modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(color.copy(alpha = 0.22f), RoundedCornerShape(999.dp))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text, color = ArclightColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ArclightNavDock(
    items: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ArclightColors.BgSurfaceRaised.copy(alpha = 0.96f), RoundedCornerShape(22.dp))
            .border(1.dp, ArclightColors.BorderSubtle, RoundedCornerShape(22.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.forEach { (id, label) ->
            val active = id == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (active) ArclightColors.AccentPrimary.copy(alpha = 0.35f) else Color.Transparent)
                    .clickable { onSelect(id) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (active) ArclightColors.TextPrimary else ArclightColors.TextMuted,
                    fontSize = 11.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}
