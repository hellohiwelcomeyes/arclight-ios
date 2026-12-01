package app.arclight.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.arclight.ui.components.AccentPill
import app.arclight.ui.components.SectionHeader
import app.arclight.ui.theme.ArclightColors

private data class DemoMessage(val author: String, val body: String, val mine: Boolean)

@Composable
fun ConversationScreen() {
    val messages = listOf(
        DemoMessage("Arclight", "This is the Conversation Canvas. It is intentionally not Discord's message layout.", false),
        DemoMessage("You", "I want full control over how my client looks and behaves.", true),
        DemoMessage("Arclight", "Customization, plugins, themes, and marketplace are planned as first-class features.", false)
    )
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        SectionHeader("Conversation Canvas", "Original message experience.")
        Spacer(Modifier.height(12.dp))
        AccentPill("Preview data - no live Discord connection yet")
        Spacer(Modifier.height(16.dp))
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(messages) { msg ->
                val align = if (msg.mine) Alignment.End else Alignment.Start
                Column(Modifier.fillMaxWidth(), horizontalAlignment = align) {
                    Text(msg.author, color = ArclightColors.TextMuted, fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .widthIn(max = 300.dp)
                            .background(
                                if (msg.mine) ArclightColors.AccentPrimary.copy(alpha = 0.35f) else ArclightColors.BgSurface,
                                RoundedCornerShape(18.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(msg.body, color = ArclightColors.TextPrimary, fontSize = 14.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.fillMaxWidth().background(ArclightColors.BgSurface, RoundedCornerShape(16.dp)).padding(14.dp)
        ) {
            Text("Message composer will connect to supported Discord integration in Priority 2.", color = ArclightColors.TextMuted, fontSize = 13.sp)
        }
    }
}
