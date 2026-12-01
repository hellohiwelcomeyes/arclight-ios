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
fun HomeScreen(onOpenConversation: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader("Home Deck", "Your space, your signal. No Discord layout.")
        ArclightCard {
            Text("Active Now", color = ArclightColors.Highlight, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Live conversations, mentions, and voice activity will appear here once Discord integration is connected.",
                color = ArclightColors.TextSecondary, fontSize = 14.sp
            )
        }
        ArclightCard(onClick = onOpenConversation) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Recent Conversation", color = ArclightColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                AccentPill("Preview")
            }
            Spacer(Modifier.height(8.dp))
            Text("Open the Conversation Canvas to see Arclight's original message layout.", color = ArclightColors.TextSecondary, fontSize = 14.sp)
        }
        ArclightCard {
            Text("Pinned Spaces", color = ArclightColors.AccentTertiary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Spaces replace the traditional server rail with customizable, user-owned navigation.", color = ArclightColors.TextSecondary, fontSize = 14.sp)
        }
    }
}
