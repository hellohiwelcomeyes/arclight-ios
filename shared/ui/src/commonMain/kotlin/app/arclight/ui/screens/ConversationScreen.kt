package app.arclight.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
fun ConversationScreen(discord: DiscordSnapshotModel = DiscordSnapshotModel()) {
    var draft by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Conversation Canvas", "Original message layout. Built for clarity.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccentPill("#design-lab")
            AccentPill("Pinned", ArclightColors.AccentSecondary)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (discord.messages.isNotEmpty()) {
                discord.messages.forEach { msg ->
                    val align = if (msg.isMine) Alignment.End else Alignment.Start
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = align) {
                        Text(msg.author, color = if (msg.isMine) ArclightColors.Highlight else ArclightColors.AccentTertiary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        ArclightCard(modifier = Modifier.fillMaxWidth(0.88f)) {
                            Text(msg.content, color = ArclightColors.TextPrimary, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                ArclightCard {
                    Text("No bridged messages yet", color = ArclightColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(if (discord.connected) "Connected. Open a channel in Discord session and refresh to load visible messages." else "Connect Discord to bridge real session messages into Arclight.", color = ArclightColors.TextMuted, fontSize = 12.sp)
                }
            }
        }
        ArclightCard {
            Text(if (discord.connected) "Composer (sends via Discord session runtime)" else "Composer (connect Discord first)", color = ArclightColors.TextMuted, fontSize = 11.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Message") }, minLines = 1)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = {
                    val text = draft.trim()
                    if (text.isNotBlank()) {
                        DiscordUiState.actions()?.sendMessage(text)
                        draft = ""
                    }
                }) { Text("Send", color = ArclightColors.AccentPrimary) }
            }
        }
    }
}
