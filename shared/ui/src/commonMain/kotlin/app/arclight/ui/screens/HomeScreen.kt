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
fun HomeScreen(onOpenConversation: () -> Unit, onOpenSpaces: () -> Unit = {}) {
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
            Text("Discord session runtime: use "Connect Discord" above.", color = ArclightColors.TextPrimary, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                "Arclight uses its own UI. Discord sign-in happens on Discord's official page; Arclight does not read or store credentials. " +
                "Live Discord data bridging into native Arclight screens is an in-progress compatibility layer (not fake data).",
                color = ArclightColors.TextSecondary, fontSize = 13.sp
            )
        }

        ArclightCard(onClick = onOpenConversation) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Recent Conversations", color = ArclightColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                AccentPill("Open")
            }
            Spacer(Modifier.height(8.dp))
            Text("@nova — \"ship the crimson pass tonight\"", color = ArclightColors.TextSecondary, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("#design-lab — \"icon pass looks sharp\"", color = ArclightColors.TextMuted, fontSize = 13.sp)
        }

        ArclightCard(onClick = onOpenSpaces) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Pinned Spaces", color = ArclightColors.AccentTertiary, fontWeight = FontWeight.SemiBold)
                AccentPill("Spaces")
            }
            Spacer(Modifier.height(8.dp))
            Text("Core Team • Design Lab • Build Logs", color = ArclightColors.TextSecondary, fontSize = 14.sp)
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
