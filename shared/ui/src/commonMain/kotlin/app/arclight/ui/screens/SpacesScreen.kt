package app.arclight.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.arclight.ui.components.AccentPill
import app.arclight.ui.components.ArclightCard
import app.arclight.ui.components.SectionHeader
import app.arclight.ui.theme.ArclightColors

@Composable
fun SpacesScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Spaces", "A customizable alternative to the server rail.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccentPill("All")
            AccentPill("Pinned", ArclightColors.AccentSecondary)
            AccentPill("Muted", ArclightColors.TextMuted)
        }
        listOf(
            Triple("Core Team", "3 channels • 2 mentions", "Pinned"),
            Triple("Design Lab", "wireframes, tokens, critique", "Active"),
            Triple("Build Logs", "CI, releases, crash reports", "Live"),
            Triple("Music", "listening sessions", "Custom group"),
        ).forEach { (name, desc, tag) ->
            ArclightCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(name, color = ArclightColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    AccentPill(tag)
                }
                Spacer(Modifier.height(6.dp))
                Text(desc, color = ArclightColors.TextSecondary, fontSize = 13.sp)
            }
        }
        ArclightCard {
            Text("User-owned navigation", color = ArclightColors.Highlight, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text("Spaces are Arclight's custom organization layer. Real Discord guild/channel data will map here when a supported Discord session host is connected.", color = ArclightColors.TextMuted, fontSize = 12.sp)
        }
    }
}
