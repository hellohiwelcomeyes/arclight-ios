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
fun SpacesScreen() {
    val spaces = listOf(
        "Arclight Lab" to "Design, plugins, and experiments",
        "Community" to "Announcements and discussion",
        "Voice Lounge" to "Calls and hangouts (Phase 4+)"
    )
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader("Spaces", "Communities, reimagined.")
        spaces.forEach { (name, desc) ->
            ArclightCard {
                Text(name, color = ArclightColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(desc, color = ArclightColors.TextSecondary, fontSize = 14.sp)
            }
        }
        ArclightCard {
            Text("No server rail. No channel sidebar default.", color = ArclightColors.Highlight, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text("Users will be able to customize layout, grouping, and navigation in the Layout Editor.", color = ArclightColors.TextSecondary, fontSize = 14.sp)
        }
    }
}
