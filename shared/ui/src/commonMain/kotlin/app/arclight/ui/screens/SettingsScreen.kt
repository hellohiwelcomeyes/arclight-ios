package app.arclight.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
fun SettingsScreen() {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader("Customization Hub", "You have full control.")
        SettingsGroup("ARCLIGHT", listOf("Arclight Core", "Extensions", "Appearance", "Marketplace", "Updates"))
        SettingsGroup("ACCOUNT", listOf("Account", "Privacy", "Notifications", "Devices", "Connections"))
        SettingsGroup("CUSTOMIZATION", listOf("Themes", "Icons", "Fonts", "Layout Editor", "Plugin Permissions"))
        ArclightCard {
            Text("Compatibility Priority", color = ArclightColors.Highlight, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("1. Arclight-native\n2. Unbound themes/icons/fonts\n3. Revenge\n4. Bunny\n5. Raincord", color = ArclightColors.TextSecondary, fontSize = 14.sp)
        }
    }
}

@Composable
private fun SettingsGroup(title: String, items: List<String>) {
    ArclightCard {
        Text(title, color = ArclightColors.Highlight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(10.dp))
        items.forEachIndexed { index, item ->
            Text(item, color = ArclightColors.TextPrimary, fontSize = 15.sp)
            if (index != items.lastIndex) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = ArclightColors.BorderSubtle)
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}
