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
import app.arclight.ui.components.AccentPill
import app.arclight.ui.components.ArclightCard
import app.arclight.ui.components.SectionHeader
import app.arclight.ui.theme.ArclightColors

private data class Msg(val author: String, val body: String, val mine: Boolean = false)

@Composable
fun ConversationScreen() {
    var draft by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf(
        Msg("nova", "Ship the crimson pass tonight?"),
        Msg("you", "Yes. Home Deck is first, then Conversation Canvas.", mine = true),
        Msg("nova", "Keep it original — no Discord layout clone."),
        Msg("system", "Arclight note: real Discord messages will appear here only when connected via a supported Discord host/integration."),
    )) }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Conversation Canvas", "Original message layout. Built for clarity.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccentPill("#design-lab")
            AccentPill("Pinned", ArclightColors.AccentSecondary)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            messages.forEach { msg ->
                val align = if (msg.mine) Alignment.End else Alignment.Start
                Column(Modifier.fillMaxWidth(), horizontalAlignment = align) {
                    Text(msg.author, color = if (msg.mine) ArclightColors.Highlight else ArclightColors.AccentTertiary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    ArclightCard(modifier = Modifier.fillMaxWidth(0.88f)) {
                        Text(msg.body, color = ArclightColors.TextPrimary, fontSize = 14.sp)
                    }
                }
            }
        }
        ArclightCard {
            Text("Composer (local preview)", color = ArclightColors.TextMuted, fontSize = 11.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Message") }, minLines = 1)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = {
                    if (draft.isNotBlank()) {
                        messages = messages + Msg("you", draft.trim(), mine = true)
                        draft = ""
                    }
                }) { Text("Send", color = ArclightColors.AccentPrimary) }
            }
        }
    }
}
