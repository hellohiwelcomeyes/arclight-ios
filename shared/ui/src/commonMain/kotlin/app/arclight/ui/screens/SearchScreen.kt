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
import app.arclight.ui.components.ArclightCard
import app.arclight.ui.components.SectionHeader
import app.arclight.ui.theme.ArclightColors

@Composable
fun SearchScreen() {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader("Command & Search", "Find, jump, and act.")
        ArclightCard {
            Text("Search field (placeholder)", color = ArclightColors.TextMuted, fontSize = 14.sp)
            Spacer(Modifier.height(12.dp))
            Text("Search will cover messages, spaces, people, commands, and extensions when integration/data layers are connected.", color = ArclightColors.TextSecondary, fontSize = 14.sp)
        }
        ArclightCard {
            Text("Quick Commands", color = ArclightColors.TextPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            listOf("Open Settings", "Switch Theme", "Open Marketplace", "Toggle Safe Mode").forEach {
                Text("• $it", color = ArclightColors.TextSecondary, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}
