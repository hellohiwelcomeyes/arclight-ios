package app.arclight.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.arclight.core.settings.ArclightRuntime
import app.arclight.ui.components.ArclightBackground
import app.arclight.ui.components.ArclightNavDock
import app.arclight.ui.screens.*
import app.arclight.ui.theme.ArclightColors
import app.arclight.ui.theme.ArclightTheme

enum class ArclightDestination(val id: String, val label: String, val title: String) {
    HOME("home", "Home", "Home Deck"),
    SPACES("spaces", "Spaces", "Spaces"),
    MESSAGES("messages", "Msgs", "Conversation"),
    SEARCH("search", "Search", "Command"),
    SETTINGS("settings", "Settings", "Customization"),
}

@Composable
fun ArclightRoot() {
    val runtime = remember { ArclightRuntime() }
    var settings by remember { mutableStateOf(runtime.settings) }
    var themeVersion by remember { mutableStateOf(0) }
    val activeTheme = remember(settings.activeThemeId, settings.customThemes.size, themeVersion) { runtime.activeTheme() }
    val discord = DiscordUiState.snapshot

    LaunchedEffect(Unit) { DiscordUiState.install() }

    fun mutate(block: (ArclightRuntime) -> Unit) {
        block(runtime)
        settings = runtime.settings
        themeVersion++
    }

    ArclightTheme(spec = activeTheme) {
        var selected by remember { mutableStateOf(ArclightDestination.HOME) }
        ArclightBackground {
            Column(Modifier.fillMaxSize()) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Text("ARCLIGHT", color = ArclightColors.Highlight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
                    Text(selected.title, color = ArclightColors.TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text(
                        when (selected) {
                            ArclightDestination.HOME -> "Your space, your signal."
                            ArclightDestination.SPACES -> "Custom navigation, owned by you."
                            ArclightDestination.MESSAGES -> "An original conversation canvas."
                            ArclightDestination.SEARCH -> "Find anything. Run anything."
                            ArclightDestination.SETTINGS -> "Themes, plugins, fonts, layout."
                        },
                        color = ArclightColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (selected) {
                        ArclightDestination.HOME -> HomeScreen(discord = discord, onOpenConversation = { selected = ArclightDestination.MESSAGES }, onOpenSpaces = { selected = ArclightDestination.SPACES })
                        ArclightDestination.SPACES -> SpacesScreen(discord = discord)
                        ArclightDestination.MESSAGES -> ConversationScreen(discord = discord)
                        ArclightDestination.SEARCH -> SearchScreen(onNavigate = { selected = it }, discord = discord)
                        ArclightDestination.SETTINGS -> SettingsScreen(runtime = runtime, settings = settings, onMutate = { mutate(it) })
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
