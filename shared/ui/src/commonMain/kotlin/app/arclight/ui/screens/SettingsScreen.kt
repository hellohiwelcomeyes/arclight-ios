package app.arclight.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import app.arclight.core.plugins.PluginState
import app.arclight.core.settings.ArclightRuntime
import app.arclight.core.settings.ArclightSettings
import app.arclight.ui.components.AccentPill
import app.arclight.ui.components.ArclightCard
import app.arclight.ui.components.SectionHeader
import app.arclight.ui.theme.ArclightColors

@Composable
fun SettingsScreen(runtime: ArclightRuntime, settings: ArclightSettings, onMutate: ((ArclightRuntime) -> Unit) -> Unit) {
    var themeJson by remember { mutableStateOf("") }
    var pluginJson by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Ready. Arclight-native theme/plugin system active.") }
    var exportText by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Customization Hub", "Themes, plugins, fonts, layout. You control the client.")

        ArclightCard {
            Text("Status", color = ArclightColors.Highlight, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(status, color = ArclightColors.TextSecondary, fontSize = 13.sp)
        }

        // --- THEMES ---
        ArclightCard {
            Text("Themes", color = ArclightColors.AccentPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text("Real Arclight theme format (arclight.theme.v1). Switch, import, export.", color = ArclightColors.TextMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            runtime.allThemes().forEach { theme ->
                val active = theme.id == settings.activeThemeId
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(theme.name + if (active) " (active)" else "", color = if (active) ArclightColors.Highlight else ArclightColors.TextPrimary, fontWeight = FontWeight.Medium)
                        Text("${theme.author} • ${theme.description}", color = ArclightColors.TextMuted, fontSize = 12.sp)
                    }
                    TextButton(onClick = { onMutate { it.setActiveTheme(theme.id) }; status = "Theme applied: ${theme.name}" }) {
                        Text(if (active) "Active" else "Apply", color = if (active) ArclightColors.TextMuted else ArclightColors.AccentPrimary)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = themeJson, onValueChange = { themeJson = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Paste theme JSON to import") }, minLines = 2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = {
                    val r = runtime.installThemeFromJson(themeJson)
                    status = r.fold({ "Imported theme: ${it.name}" }, { "Theme import failed: ${it.message}" })
                    if (r.isSuccess) { themeJson = ""; onMutate { } }
                }) { Text("Import Theme", color = ArclightColors.AccentPrimary) }
                TextButton(onClick = { exportText = runtime.exportActiveThemeJson(); status = "Exported active theme JSON below." }) { Text("Export Active", color = ArclightColors.TextSecondary) }
            }
        }

        // --- PLUGINS ---
        ArclightCard {
            Text("Plugins / Mods", color = ArclightColors.AccentTertiary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text("Real manifest/registry/lifecycle. Arclight-native plugins run here; Discord-JS-runtime plugins are detected but require a Discord host runtime (not present in this build).", color = ArclightColors.TextMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            runtime.pluginRegistry.plugins.forEach { p ->
                val st = p.state
                Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(p.manifest.name, color = ArclightColors.TextPrimary, fontWeight = FontWeight.Medium)
                            Text("${p.manifest.id} v${p.manifest.version} • ${p.manifest.author}", color = ArclightColors.TextMuted, fontSize = 11.sp)
                        }
                        AccentPill(
                            when (st) { PluginState.ENABLED -> "Enabled"; PluginState.DISABLED -> "Disabled"; PluginState.INCOMPATIBLE -> "Incompatible"; PluginState.ERROR -> "Error"; PluginState.INSTALLED -> "Installed" },
                            when (st) { PluginState.ENABLED -> ArclightColors.Success; PluginState.INCOMPATIBLE -> ArclightColors.Danger; else -> ArclightColors.AccentSecondary }
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(p.manifest.description, color = ArclightColors.TextSecondary, fontSize = 12.sp)
                    Text("Target: ${p.manifest.target} • Perms: ${if (p.manifest.permissions.isEmpty()) "none" else p.manifest.permissions.joinToString(", ")}", color = ArclightColors.TextMuted, fontSize = 11.sp)
                    if (p.error != null) Text("Error: ${p.error}", color = ArclightColors.Danger, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (st != PluginState.ENABLED && st != PluginState.INCOMPATIBLE) TextButton(onClick = { val r = runtime.pluginRegistry.enable(p.manifest.id); status = r.message; onMutate { } }) { Text("Enable", color = ArclightColors.AccentPrimary) }
                        if (st == PluginState.ENABLED) TextButton(onClick = { val r = runtime.pluginRegistry.disable(p.manifest.id); status = r.message; onMutate { } }) { Text("Disable", color = ArclightColors.TextSecondary) }
                        TextButton(onClick = { val r = runtime.pluginRegistry.uninstall(p.manifest.id); status = r.message; onMutate { } }) { Text("Remove", color = ArclightColors.Danger) }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = pluginJson, onValueChange = { pluginJson = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Paste plugin manifest JSON to install") }, minLines = 2)
            TextButton(onClick = {
                val r = runtime.installPluginFromJson(pluginJson)
                status = r.fold({ "Installed plugin: ${it.manifest.name}" }, { "Plugin install failed: ${it.message}" })
                if (r.isSuccess) { pluginJson = ""; onMutate { } }
            }) { Text("Install Plugin Manifest", color = ArclightColors.AccentPrimary) }
        }

        // --- LAYOUT / FONT / ICON ---
        ArclightCard {
            Text("Layout, Font & Icons", color = ArclightColors.Highlight, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Font scale: ${settings.fontScale}", color = ArclightColors.TextSecondary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onMutate { it.updateSettings { s -> s.copy(fontScale = (s.fontScale - 0.05f).coerceIn(0.8f, 1.4f)) } }; status = "Font scale updated" }) { Text("A-", color = ArclightColors.TextSecondary) }
                TextButton(onClick = { onMutate { it.updateSettings { s -> s.copy(fontScale = (s.fontScale + 0.05f).coerceIn(0.8f, 1.4f)) } }; status = "Font scale updated" }) { Text("A+", color = ArclightColors.AccentPrimary) }
                TextButton(onClick = { onMutate { it.updateSettings { s -> s.copy(fontScale = 1.0f) } }; status = "Font scale reset" }) { Text("Reset", color = ArclightColors.TextMuted) }
            }
            Spacer(Modifier.height(6.dp))
            Text("Icon style: ${settings.iconStyle}", color = ArclightColors.TextSecondary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("default","minimal","outline").forEach { style ->
                    TextButton(onClick = { onMutate { it.updateSettings { s -> s.copy(iconStyle = style) } }; status = "Icon style: $style" }) {
                        Text(style, color = if (settings.iconStyle == style) ArclightColors.AccentPrimary else ArclightColors.TextMuted)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("Message density: ${settings.messageDensity}", color = ArclightColors.TextSecondary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("compact","comfortable","spacious").forEach { d ->
                    TextButton(onClick = { onMutate { it.updateSettings { s -> s.copy(messageDensity = d) } }; status = "Density: $d" }) {
                        Text(d, color = if (settings.messageDensity == d) ArclightColors.AccentPrimary else ArclightColors.TextMuted)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("Bubble style: ${settings.bubbleStyle}", color = ArclightColors.TextSecondary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("soft","flat","outlined").forEach { b ->
                    TextButton(onClick = { onMutate { it.updateSettings { s -> s.copy(bubbleStyle = b) } }; status = "Bubble style: $b" }) {
                        Text(b, color = if (settings.bubbleStyle == b) ArclightColors.AccentPrimary else ArclightColors.TextMuted)
                    }
                }
            }
        }

        // --- EXPORT / IMPORT / RESET ---
        ArclightCard {
            Text("Backup / Restore", color = ArclightColors.TextPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { exportText = runtime.exportSettingsJson(); status = "Settings/config exported below." }) { Text("Export Config", color = ArclightColors.AccentPrimary) }
                TextButton(onClick = {
                    val r = runtime.importSettingsJson(exportText)
                    status = r.fold({ "Config imported." }, { "Import failed: ${it.message}" })
                    onMutate { }
                }) { Text("Import Config", color = ArclightColors.TextSecondary) }
                TextButton(onClick = {
                    onMutate { rt -> rt.updateSettings { ArclightSettings() }; rt.setActiveTheme(app.arclight.core.theme.BuiltInThemes.CrimsonNoir.id) }
                    status = "Defaults restored."
                }) { Text("Restore Defaults", color = ArclightColors.Danger) }
            }
            if (exportText.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = exportText, onValueChange = { exportText = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Export / Import JSON") }, minLines = 4)
            }
        }

        ArclightCard {
            Text("Discord IPA findings (static inspection)", color = ArclightColors.AccentTertiary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Inspected (static only): /Downloads/com.hammerandchisel.discord-356.0-Decrypted.ipa (Discord 356.0 / 125033, com.hammerandchisel.discord, min iOS 16.0, Xcode 27A9275). " +
                "Main binary + 9 frameworks + 4 app extensions are decrypted (cryptid=0): Discord, hermesvm, DiscordExtensionShared, DiscordMediaEngine, Lottie, MuxCore, PhoenixFatClient, RiveRuntime, YbridOgg, YbridOpus; extensions: BroadcastUpload, LockscreenWidget, NotificationService, Share. " +
                "App is React Native + Hermes (main.jsbundle ~37.2 MB). Permissions include camera/mic/photos/contacts/location/bluetooth/local-network/tracking. No embedded mobileprovision. " +
                "Network/domain strings observed: discord.com/api, gateway.discord.gg, cdn.discordapp.com, Sentry, AppsFlyer, Amplitude, Firebase/Google services (expected for official client). No obvious malware/C2 indicators in static scan (not a full security guarantee).",
                color = ArclightColors.TextMuted, fontSize = 12.sp
            )
        }
        ArclightCard {
            Text("Integration reality (current milestone)", color = ArclightColors.Highlight, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Arclight UI is the only interface (no dual-mode product UI). " +
                "A hidden Discord compatibility runtime (WKWebView) can hold a real Discord web session started by the user on Discord's official login page (no credential/token interception). " +
                "This is a foundation for bridging real session state into Arclight UI. " +
                "Full native parity (DMs/history/realtime/voice/full guild management) is NOT yet wired into Arclight-native screens: official public APIs are limited, and private user-token/endpoint automation is unauthorized and not implemented. " +
                "No DRM/auth/platform-security bypass; no proprietary code/assets copied.",
                color = ArclightColors.TextMuted, fontSize = 12.sp
            )
        }
    }
}
