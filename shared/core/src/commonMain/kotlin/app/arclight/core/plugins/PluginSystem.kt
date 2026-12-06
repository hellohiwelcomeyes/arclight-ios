package app.arclight.core.plugins

import app.arclight.core.theme.ArclightThemeSpec
import app.arclight.core.theme.MiniJson

/** Arclight plugin manifest (v1). Real format; install/import/enable/disable supported. */
data class PluginManifest(
    val schema: String = "arclight.plugin.v1",
    val id: String,
    val name: String,
    val version: String = "1.0.0",
    val author: String = "Unknown",
    val description: String = "",
    val homepage: String = "",
    val permissions: List<String> = emptyList(), // e.g. theme, commands, network, messages(read)
    val entrypoints: List<String> = emptyList(),  // e.g. "theme.json", "commands.json"
    val minArclight: String = "0.1.0",
    val target: String = "arclight-native", // arclight-native | discord-js-runtime (requires host)
) {
    fun toJson(): String = buildString {
        append("{\n")
        fun q(s:String)="\""+s.replace("\\","\\\\").replace("\"","\\\"")+"\""
        append("  \"schema\": ${q(schema)},\n")
        append("  \"id\": ${q(id)},\n")
        append("  \"name\": ${q(name)},\n")
        append("  \"version\": ${q(version)},\n")
        append("  \"author\": ${q(author)},\n")
        append("  \"description\": ${q(description)},\n")
        append("  \"homepage\": ${q(homepage)},\n")
        append("  \"permissions\": [${permissions.joinToString(",") { q(it) }}],\n")
        append("  \"entrypoints\": [${entrypoints.joinToString(",") { q(it) }}],\n")
        append("  \"minArclight\": ${q(minArclight)},\n")
        append("  \"target\": ${q(target)}\n")
        append("}")
    }

    companion object {
        fun fromJson(json: String): PluginManifest {
            val o = MiniJson.parseObject(json)
            fun str(k:String,d:String="") = o[k]?.toString() ?: d
            fun list(k:String) = (o[k] as? List<*>)?.map { it.toString() } ?: emptyList()
            return PluginManifest(
                schema = str("schema", "arclight.plugin.v1"),
                id = str("id", "plugin.unknown"),
                name = str("name", "Unnamed Plugin"),
                version = str("version", "1.0.0"),
                author = str("author", "Unknown"),
                description = str("description"),
                homepage = str("homepage"),
                permissions = list("permissions"),
                entrypoints = list("entrypoints"),
                minArclight = str("minArclight", "0.1.0"),
                target = str("target", "arclight-native"),
            )
        }
    }
}

enum class PluginState { INSTALLED, ENABLED, DISABLED, ERROR, INCOMPATIBLE }

data class InstalledPlugin(
    val manifest: PluginManifest,
    val state: PluginState = PluginState.INSTALLED,
    val source: String = "local", // local | imported | marketplace
    val error: String? = null,
    val hasSettings: Boolean = false,
)

/** Result of a loader action - real, not fake. */
data class PluginActionResult(val ok: Boolean, val message: String)

class PluginRegistry {
    private val _plugins = linkedMapOf<String, InstalledPlugin>()
    val plugins: List<InstalledPlugin> get() = _plugins.values.toList()

    fun install(manifest: PluginManifest, source: String = "imported"): PluginActionResult {
        if (manifest.id.isBlank()) return PluginActionResult(false, "Manifest missing id")
        if (manifest.name.isBlank()) return PluginActionResult(false, "Manifest missing name")
        val existing = _plugins[manifest.id]
        if (existing != null) {
            _plugins[manifest.id] = existing.copy(manifest = manifest, source = source, error = null)
            return PluginActionResult(true, "Updated ${manifest.name} (${manifest.id})")
        }
        val state = compatibilityState(manifest)
        _plugins[manifest.id] = InstalledPlugin(manifest = manifest, state = state, source = source)
        return PluginActionResult(true, "Installed ${manifest.name}")
    }

    fun uninstall(id: String): PluginActionResult {
        val p = _plugins.remove(id) ?: return PluginActionResult(false, "Plugin not found")
        return PluginActionResult(true, "Uninstalled ${p.manifest.name}")
    }

    fun enable(id: String): PluginActionResult {
        val p = _plugins[id] ?: return PluginActionResult(false, "Plugin not found")
        val compat = compatibilityState(p.manifest)
        if (compat == PluginState.INCOMPATIBLE) {
            val reason = when (p.manifest.target) {
                "discord-js-runtime" -> "Requires Discord RN/Hermes JS host (not present in Arclight native shell). Inspected Discord 356.0 uses Hermes main.jsbundle; no JS injection runtime is bundled."
                else -> "Requires ${p.manifest.target} host / min ${p.manifest.minArclight}"
            }
            _plugins[id] = p.copy(state = PluginState.INCOMPATIBLE, error = reason)
            return PluginActionResult(false, "Incompatible: ${p.manifest.name} targets ${p.manifest.target}")
        }
        _plugins[id] = p.copy(state = PluginState.ENABLED, error = null)
        return PluginActionResult(true, "Enabled ${p.manifest.name}")
    }

    fun disable(id: String): PluginActionResult {
        val p = _plugins[id] ?: return PluginActionResult(false, "Plugin not found")
        _plugins[id] = p.copy(state = PluginState.DISABLED, error = null)
        return PluginActionResult(true, "Disabled ${p.manifest.name}")
    }

    fun get(id: String): InstalledPlugin? = _plugins[id]

    private fun compatibilityState(manifest: PluginManifest): PluginState {
        // Real check: only arclight-native plugins can run in this shell.
        // discord-js-runtime plugins are recognized but marked incompatible until a Discord JS host exists.
        return if (manifest.target == "arclight-native") PluginState.DISABLED else PluginState.INCOMPATIBLE
    }
}

object SamplePlugins {
    val all = listOf(
        PluginManifest(
            id = "arclight.plugin.quick-replies",
            name = "Quick Replies",
            version = "1.0.0",
            author = "Arclight",
            description = "Adds quick-reply shortcuts to the message composer. (Arclight-native demo plugin)",
            permissions = listOf("messages.compose", "commands"),
            entrypoints = listOf("commands.json"),
            target = "arclight-native",
        ),
        PluginManifest(
            id = "arclight.plugin.accent-randomizer",
            name = "Accent Randomizer",
            version = "1.0.0",
            author = "Arclight",
            description = "Rotates accent color presets on demand. Demonstrates theme-token plugin capability.",
            permissions = listOf("theme"),
            entrypoints = listOf("theme.json"),
            target = "arclight-native",
        ),
        PluginManifest(
            id = "example.discordjs.placeholder",
            name = "Discord JS Plugin (host required)",
            version = "0.0.0",
            author = "Example",
            description = "Represents a Discord-JS-runtime plugin. Recognized by Arclight but cannot run without a Discord JS host/injection runtime. Not claimed compatible.",
            permissions = listOf("network", "messages.read"),
            target = "discord-js-runtime",
        ),
    )
}
