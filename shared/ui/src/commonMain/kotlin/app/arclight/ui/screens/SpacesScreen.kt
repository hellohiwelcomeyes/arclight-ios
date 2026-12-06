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
import app.arclight.core.discord.DiscordSnapshotModel
import app.arclight.ui.DiscordUiState
import app.arclight.ui.components.AccentPill
import app.arclight.ui.components.ArclightCard
import app.arclight.ui.components.SectionHeader
import app.arclight.ui.theme.ArclightColors

@Composable
fun SpacesScreen(discord: DiscordSnapshotModel = DiscordSnapshotModel()) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Spaces", "A customizable alternative to the server rail.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccentPill("All")
            AccentPill("Pinned", ArclightColors.AccentSecondary)
            AccentPill("Muted", ArclightColors.TextMuted)
        }
        if (discord.guilds.isNotEmpty()) {
            discord.guilds.forEach { g ->
                ArclightCard(onClick = { DiscordUiState.actions()?.openGuild(g.id) }) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(g.name, color = ArclightColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                        AccentPill("Live")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Guild ID: ${g.id}", color = ArclightColors.TextMuted, fontSize = 12.sp)
                }
            }
        } else {
            ArclightCard {
                Text("No servers bridged yet", color = ArclightColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Connect Discord and open the server list, then tap Refresh/Live. Real guilds will appear here.", color = ArclightColors.TextMuted, fontSize = 12.sp)
            }
        }

        if (discord.channels.isNotEmpty()) {
            SectionHeader("Visible Channels", "From the active Discord session")
            discord.channels.forEach { c ->
                ArclightCard(onClick = { DiscordUiState.actions()?.openChannel(c.id) }) {
                    Text("# ${c.name}", color = ArclightColors.TextPrimary, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    Text("Channel ID: ${c.id}", color = ArclightColors.TextMuted, fontSize = 12.sp)
                }
            }
        }

        ArclightCard {
            Text("User-owned navigation", color = ArclightColors.Highlight, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text("Spaces are Arclight's custom organization layer. Bridged Discord data appears here when available; no fake data is shown.", color = ArclightColors.TextMuted, fontSize = 12.sp)
        }
    }
}
