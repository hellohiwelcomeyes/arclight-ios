package app.arclight.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.arclight.ui.ArclightDestination
import app.arclight.ui.components.AccentPill
import app.arclight.ui.components.ArclightCard
import app.arclight.ui.components.SectionHeader
import app.arclight.core.discord.DiscordSnapshotModel
import app.arclight.ui.theme.ArclightColors

private data class CommandItem(val name: String, val hint: String, val dest: ArclightDestination?)


@Composable
fun SearchScreen(onNavigate: (ArclightDestination) -> Unit = {}, discord: DiscordSnapshotModel = DiscordSnapshotModel()) {
    var query by remember { mutableStateOf("") }
    val commands = listOf(
        CommandItem("Go to Home Deck", "Active now, recents, pinned spaces", ArclightDestination.HOME),
        CommandItem("Open Spaces", "Custom server/space navigation", ArclightDestination.SPACES),
        CommandItem("Open Conversation", "Jump to message canvas", ArclightDestination.MESSAGES),
        CommandItem("Open Customization", "Themes, plugins, fonts, layout", ArclightDestination.SETTINGS),
        CommandItem("Import Theme JSON", "Customization > Themes", ArclightDestination.SETTINGS),
        CommandItem("Install Plugin Manifest", "Customization > Plugins", ArclightDestination.SETTINGS),
    )
    val filtered = commands.filter { query.isBlank() || it.name.contains(query, true) || it.hint.contains(query, true) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Command", "Search and navigation. Quick actions.")
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search or run a command") },
            singleLine = true
        )
        ArclightCard {
            Text("Quick Actions", color = ArclightColors.Highlight, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccentPill("Jump")
                AccentPill("Theme", ArclightColors.AccentSecondary)
                AccentPill("Plugin", ArclightColors.AccentTertiary)
            }
        }
        filtered.forEach { cmd ->
            ArclightCard(onClick = { cmd.dest?.let(onNavigate) }) {
                Text(cmd.name, color = ArclightColors.TextPrimary, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(4.dp))
                Text(cmd.hint, color = ArclightColors.TextMuted, fontSize = 12.sp)
            }
        }
        if (filtered.isEmpty()) {
            Text("No commands match \"$query\".", color = ArclightColors.TextMuted, fontSize = 13.sp)
        }
    }
}
