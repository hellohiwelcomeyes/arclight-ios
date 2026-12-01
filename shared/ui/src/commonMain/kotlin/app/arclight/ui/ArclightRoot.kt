package app.arclight.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.arclight.ui.components.ArclightBackground
import app.arclight.ui.components.ArclightNavDock
import app.arclight.ui.screens.*
import app.arclight.ui.theme.ArclightColors
import app.arclight.ui.theme.ArclightTheme

private enum class ArclightDestination(val id: String, val label: String, val title: String) {
    HOME("home", "Home", "Home"),
    SPACES("spaces", "Spaces", "Spaces"),
    MESSAGES("messages", "Msgs", "Messages"),
    SEARCH("search", "Search", "Search"),
    SETTINGS("settings", "Settings", "Settings")
}

@Composable
fun ArclightRoot() {
    ArclightTheme {
        var selected by remember { mutableStateOf(ArclightDestination.HOME) }
        ArclightBackground {
            Column(Modifier.fillMaxSize()) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Text("ARCLIGHT", color = ArclightColors.Highlight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
                    Text(selected.title, color = ArclightColors.TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (selected) {
                        ArclightDestination.HOME -> HomeScreen(onOpenConversation = { selected = ArclightDestination.MESSAGES })
                        ArclightDestination.SPACES -> SpacesScreen()
                        ArclightDestination.MESSAGES -> ConversationScreen()
                        ArclightDestination.SEARCH -> SearchScreen()
                        ArclightDestination.SETTINGS -> SettingsScreen()
                    }
                }
                ArclightNavDock(
                    items = ArclightDestination.entries.map { it.id to it.label },
                    selected = selected.id,
                    onSelect = { id -> selected = ArclightDestination.entries.first { it.id == id } },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
    }
}
