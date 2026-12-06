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
import app.arclight.ui.components.AccentPill
import app.arclight.ui.components.ArclightCard
import app.arclight.ui.components.SectionHeader
import app.arclight.ui.theme.ArclightColors

@Composable
fun HomeScreen(discord: DiscordSnapshotModel = DiscordSnapshotModel(), onOpenConversation: () -> Unit, onOpenSpaces: () -> Unit = {}) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader("Home Deck", "Your space, your signal. No Discord layout.")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AccentPill("Active Now")
            AccentPill("Pinned", ArclightColors.AccentSecondary)
            AccentPill("Recent", ArclightColors.AccentTertiary)
        }

        ArclightCard {
            Text("Active Now", color = ArclightColors.Highlight, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            if (discord.connected) {
                Text("Connected${if (discord.username.isNotBlank()) " as ${discord.username}" else ""}", color = ArclightColors.TextPrimary, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text("${discord.guilds.size} servers • ${discord.channels.size} visible channels • ${discord.messages.size} recent messages bridged", color = ArclightColors.TextSecondary, fontSize = 13.sp)
            } else {
                Text("No live Discord session connected yet.", color = ArclightColors.TextPrimary, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text("Use \"Connect Discord\" above. Sign-in happens on Discord's official page; Arclight does not read/store credentials.", color = ArclightColors.TextSecondary, fontSize = 13.sp)
            }
        }

        ArclightCard(onClick = onOpenConversation) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Recent Conversations", color = ArclightColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                AccentPill("Open")
            }
            Spacer(Modifier.height(8.dp))
            if (discord.messages.isNotEmpty()) {
                discord.messages.takeLast(3).reversed().forEach { m ->
                    Text("${m.author} — \"${m.content.take(60)}\"", color = ArclightColors.TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                }
            } else {
                Text("No bridged messages yet.", color = ArclightColors.TextSecondary, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text("Open a channel in the connected Discord session, then refresh.", color = ArclightColors.TextMuted, fontSize = 13.sp)
            }
        }

        ArclightCard(onClick = onOpenSpaces) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Pinned Spaces", color = ArclightColors.AccentTertiary, fontWeight = FontWeight.SemiBold)
                AccentPill("Spaces")
            }
            Spacer(Modifier.height(8.dp))
            if (discord.guilds.isNotEmpty()) {
                Text(discord.guilds.take(5).joinToString(" • ") { it.name }, color = ArclightColors.TextSecondary, fontSize = 14.sp)
            } else {
                Text("No servers bridged yet.", color = ArclightColors.TextSecondary, fontSize = 14.sp)
            }
            Spacer(Modifier.height(4.dp))
            Text("Spaces replace the traditional server rail with customizable, user-owned navigation.", color = ArclightColors.TextMuted, fontSize = 13.sp)
        }

        ArclightCard {
            Text("Account / Session", color = ArclightColors.TextPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("No Discord account connected.", color = ArclightColors.TextSecondary, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("Arclight keeps Discord auth/network behavior inside the Discord host when integrated. This build does not log in or collect credentials.", color = ArclightColors.TextMuted, fontSize = 12.sp)
        }
    }
}
