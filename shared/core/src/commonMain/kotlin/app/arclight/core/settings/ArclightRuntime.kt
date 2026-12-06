package app.arclight.core.settings

import app.arclight.core.plugins.InstalledPlugin
import app.arclight.core.plugins.PluginManifest
import app.arclight.core.plugins.PluginRegistry
import app.arclight.core.plugins.PluginState
import app.arclight.core.plugins.SamplePlugins
import app.arclight.core.theme.ArclightThemeSpec
import app.arclight.core.theme.BuiltInThemes
import app.arclight.core.theme.MiniJson

data class ArclightSettings(
    val activeThemeId: String = BuiltInThemes.CrimsonNoir.id,
    val customThemes: List<ArclightThemeSpec> = emptyList(),
    val fontScale: Float = 1.0f,
    val useSystemFont: Boolean = true,
    val iconStyle: String = "default", // default | minimal | outline
    val navStyle: String = "dock", // dock | rail | minimal
    val bubbleStyle: String = "soft",
    val messageDensity: String = "comfortable",
    val showAvatars: Boolean = true,
    val reduceMotion: Boolean = false,
    val compactMode: Boolean = false,
    val developerMode: Boolean = false,
)

class ArclightRuntime {
    val pluginRegistry = PluginRegistry()
    var settings: ArclightSettings = ArclightSettings()
        private set

    init {
        // Seed with sample Arclight-native plugins so the system is demonstrably real.
        SamplePlugins.all.forEach { pluginRegistry.install(it, source = "bundled") }
        // Enable the native demo plugins by default; incompatible ones remain marked.
        pluginRegistry.enable("arclight.plugin.quick-replies")
        pluginRegistry.enable("arclight.plugin.accent-randomizer")
    }

    fun allThemes(): List<ArclightThemeSpec> = BuiltInThemes.all + settings.customThemes

    fun activeTheme(): ArclightThemeSpec = allThemes().find { it.id == settings.activeThemeId } ?: BuiltInThemes.CrimsonNoir

    fun setActiveTheme(id: String) {
        if (allThemes().any { it.id == id }) settings = settings.copy(activeThemeId = id)
    }

    fun installThemeFromJson(json: String): Result<ArclightThemeSpec> = runCatching {
        val theme = ArclightThemeSpec.fromJson(json)
        require(theme.name.isNotBlank()) { "Theme name is required" }
        val existing = settings.customThemes.filterNot { it.id == theme.id }
        settings = settings.copy(customThemes = existing + theme, activeThemeId = theme.id)
        theme
    }

    fun removeCustomTheme(id: String) {
        settings = settings.copy(
            customThemes = settings.customThemes.filterNot { it.id == id },
            activeThemeId = if (settings.activeThemeId == id) BuiltInThemes.CrimsonNoir.id else settings.activeThemeId
        )
    }

    fun exportActiveThemeJson(): String = activeTheme().toJson()

    fun installPluginFromJson(json: String): Result<InstalledPlugin> = runCatching {
        val manifest = PluginManifest.fromJson(json)
        val result = pluginRegistry.install(manifest, source = "imported")
        if (!result.ok) error(result.message)
        pluginRegistry.get(manifest.id) ?: error("Plugin install failed")
    }

    fun exportSettingsJson(): String = buildString {
        val t = activeTheme()
        append("{\n")
        fun q(s:String)="\""+s.replace("\\","\\\\").replace("\"","\\\"")+"\""
        append("  \"schema\": \"arclight.settings.v1\",\n")
        append("  \"activeThemeId\": ${q(settings.activeThemeId)},\n")
        append("  \"fontScale\": ${settings.fontScale},\n")
        append("  \"useSystemFont\": ${settings.useSystemFont},\n")
        append("  \"iconStyle\": ${q(settings.iconStyle)},\n")
        append("  \"navStyle\": ${q(settings.navStyle)},\n")
        append("  \"bubbleStyle\": ${q(settings.bubbleStyle)},\n")
        append("  \"messageDensity\": ${q(settings.messageDensity)},\n")
        append("  \"showAvatars\": ${settings.showAvatars},\n")
        append("  \"reduceMotion\": ${settings.reduceMotion},\n")
        append("  \"compactMode\": ${settings.compactMode},\n")
        append("  \"customThemes\": [${settings.customThemes.joinToString(",") { it.toJson() }}],\n")
        append("  \"enabledPlugins\": [${pluginRegistry.plugins.filter { it.state == PluginState.ENABLED }.joinToString(",") { q(it.manifest.id) }}],\n")
        append("  \"activeTheme\": ${t.toJson()}\n")
        append("}")
    }

    fun importSettingsJson(json: String): Result<Unit> = runCatching {
        val o = MiniJson.parseObject(json)
        fun str(k:String,d:String="") = o[k]?.toString() ?: d
        fun bool(k:String,d:Boolean) = o[k]?.toString()?.toBooleanStrictOrNull() ?: d
        fun float(k:String,d:Float) = o[k]?.toString()?.toFloatOrNull() ?: d
        // import custom themes if embedded
        val custom = (o["customThemes"] as? List<*>)?.mapNotNull { item ->
            (item as? Map<*, *>)?.let { runCatching { ArclightThemeSpec.fromJson(mapToJson(it)) }.getOrNull() }
        } ?: emptyList()
        val activeThemeObj = (o["activeTheme"] as? Map<*, *>)
        val importedActive = activeThemeObj?.let { runCatching { ArclightThemeSpec.fromJson(mapToJson(it)) }.getOrNull() }
        val mergedCustom = (settings.customThemes + custom + listOfNotNull(importedActive)).distinctBy { it.id }
        settings = settings.copy(
            activeThemeId = str("activeThemeId", settings.activeThemeId),
            fontScale = float("fontScale", settings.fontScale),
            useSystemFont = bool("useSystemFont", settings.useSystemFont),
            iconStyle = str("iconStyle", settings.iconStyle),
            navStyle = str("navStyle", settings.navStyle),
            bubbleStyle = str("bubbleStyle", settings.bubbleStyle),
            messageDensity = str("messageDensity", settings.messageDensity),
            showAvatars = bool("showAvatars", settings.showAvatars),
            reduceMotion = bool("reduceMotion", settings.reduceMotion),
            compactMode = bool("compactMode", settings.compactMode),
            customThemes = mergedCustom,
        )
        // enable listed plugins if installed
        ((o["enabledPlugins"] as? List<*>)?.map { it.toString() } ?: emptyList()).forEach { pluginRegistry.enable(it) }
        Unit
    }

    fun updateSettings(transform: (ArclightSettings) -> ArclightSettings) { settings = transform(settings) }

    private fun mapToJson(m: Map<*, *>): String {
        // minimal re-serialization for nested parsed objects
        fun v(x: Any?): String = when (x) {
            null -> "null"
            is Map<*, *> -> "{" + x.entries.joinToString(",") { "\"${it.key}\":${v(it.value)}" } + "}"
            is List<*> -> "[" + x.joinToString(",") { v(it) } + "]"
            is Boolean -> x.toString()
            is Number -> x.toString()
            else -> "\"" + x.toString().replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""
        }
        return v(m)
    }
}
