package app.arclight.core.theme

/**
 * Arclight-native theme format (v1). JSON-importable/exportable.
 * Arclight format only; other ecosystems not claimed compatible until tested.
 */
data class ArclightThemeSpec(
    val schema: String = "arclight.theme.v1",
    val id: String,
    val name: String,
    val author: String = "Unknown",
    val version: String = "1.0.0",
    val description: String = "",
    val colors: ThemeColors = ThemeColors(),
    val typography: ThemeTypography = ThemeTypography(),
    val layout: ThemeLayout = ThemeLayout(),
) {
    fun toJson(): String = buildString {
        append("{\n")
        append("  \"schema\": ${q(schema)},\n")
        append("  \"id\": ${q(id)},\n")
        append("  \"name\": ${q(name)},\n")
        append("  \"author\": ${q(author)},\n")
        append("  \"version\": ${q(version)},\n")
        append("  \"description\": ${q(description)},\n")
        append("  \"colors\": {\n")
        colors.toMap().entries.forEachIndexed { i, (k, v) ->
            append("    ${q(k)}: ${q(v)}${if (i < colors.toMap().size - 1) "," else ""}\n")
        }
        append("  },\n")
        append("  \"typography\": {\n")
        append("    \"fontScale\": ${typography.fontScale},\n")
        append("    \"titleWeight\": ${typography.titleWeight},\n")
        append("    \"bodyWeight\": ${typography.bodyWeight},\n")
        append("    \"labelTracking\": ${typography.labelTracking},\n")
        append("    \"useMonospaceForCode\": ${typography.useMonospaceForCode},\n")
        append("    \"fontFamily\": ${q(typography.fontFamily)}\n")
        append("  },\n")
        append("  \"layout\": {\n")
        append("    \"cornerRadius\": ${layout.cornerRadius},\n")
        append("    \"messageDensity\": ${q(layout.messageDensity)},\n")
        append("    \"navStyle\": ${q(layout.navStyle)},\n")
        append("    \"showAvatars\": ${layout.showAvatars},\n")
        append("    \"bubbleStyle\": ${q(layout.bubbleStyle)}\n")
        append("  }\n")
        append("}")
    }

    companion object {
        fun fromJson(json: String): ArclightThemeSpec {
            val obj = MiniJson.parseObject(json)
            val colorsObj = (obj["colors"] as? Map<*, *>)?.mapKeys { it.key.toString() }?.mapValues { it.value.toString() } ?: emptyMap()
            val typoObj = (obj["typography"] as? Map<*, *>)?.mapKeys { it.key.toString() } ?: emptyMap()
            val layoutObj = (obj["layout"] as? Map<*, *>)?.mapKeys { it.key.toString() } ?: emptyMap()
            val base = ThemeColors()
            val baseMap = base.toMap()
            val merged = baseMap.toMutableMap()
            colorsObj.forEach { (k, v) -> if (k in baseMap) merged[k] = v }
            return ArclightThemeSpec(
                schema = obj.str("schema", "arclight.theme.v1"),
                id = obj.str("id", "imported.${kotlin.random.Random.nextInt(100000)}"),
                name = obj.str("name", "Imported Theme"),
                author = obj.str("author", "Unknown"),
                version = obj.str("version", "1.0.0"),
                description = obj.str("description", ""),
                colors = ThemeColors.fromMap(merged),
                typography = ThemeTypography(
                    fontScale = (typoObj["fontScale"]?.toString()?.toFloatOrNull() ?: 1.0f).coerceIn(0.75f, 1.5f),
                    titleWeight = (typoObj["titleWeight"]?.toString()?.toIntOrNull() ?: 700).coerceIn(400, 900),
                    bodyWeight = (typoObj["bodyWeight"]?.toString()?.toIntOrNull() ?: 400).coerceIn(300, 700),
                    labelTracking = (typoObj["labelTracking"]?.toString()?.toFloatOrNull() ?: 0.5f),
                    useMonospaceForCode = typoObj["useMonospaceForCode"]?.toString()?.toBooleanStrictOrNull() ?: true,
                    fontFamily = typoObj["fontFamily"]?.toString() ?: "system",
                ),
                layout = ThemeLayout(
                    cornerRadius = (layoutObj["cornerRadius"]?.toString()?.toIntOrNull() ?: 18).coerceIn(4, 32),
                    messageDensity = layoutObj["messageDensity"]?.toString() ?: "comfortable",
                    navStyle = layoutObj["navStyle"]?.toString() ?: "dock",
                    showAvatars = layoutObj["showAvatars"]?.toString()?.toBooleanStrictOrNull() ?: true,
                    bubbleStyle = layoutObj["bubbleStyle"]?.toString() ?: "soft",
                )
            )
        }
        private fun q(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""
        private fun Map<String, Any?>.str(key: String, default: String) = this[key]?.toString() ?: default
    }
}

data class ThemeColors(
    val bgPrimary: String = "#0B0A0D",
    val bgSecondary: String = "#131117",
    val bgSurface: String = "#17141B",
    val bgSurfaceRaised: String = "#1E1923",
    val bgOverlay: String = "#100D14",
    val accentPrimary: String = "#D84B84",
    val accentSecondary: String = "#8E224A",
    val accentTertiary: String = "#FF7A6A",
    val highlight: String = "#FF4FA0",
    val textPrimary: String = "#F5ECF1",
    val textSecondary: String = "#C8B7C2",
    val textMuted: String = "#8C7D87",
    val borderSubtle: String = "#2D2430",
    val success: String = "#7ED9A6",
    val danger: String = "#FF6B7A",
) {
    fun toMap() = linkedMapOf(
        "bgPrimary" to bgPrimary, "bgSecondary" to bgSecondary, "bgSurface" to bgSurface,
        "bgSurfaceRaised" to bgSurfaceRaised, "bgOverlay" to bgOverlay,
        "accentPrimary" to accentPrimary, "accentSecondary" to accentSecondary,
        "accentTertiary" to accentTertiary, "highlight" to highlight,
        "textPrimary" to textPrimary, "textSecondary" to textSecondary, "textMuted" to textMuted,
        "borderSubtle" to borderSubtle, "success" to success, "danger" to danger,
    )
    companion object {
        fun fromMap(m: Map<String, String>) = ThemeColors(
            bgPrimary = m["bgPrimary"] ?: "#0B0A0D",
            bgSecondary = m["bgSecondary"] ?: "#131117",
            bgSurface = m["bgSurface"] ?: "#17141B",
            bgSurfaceRaised = m["bgSurfaceRaised"] ?: "#1E1923",
            bgOverlay = m["bgOverlay"] ?: "#100D14",
            accentPrimary = m["accentPrimary"] ?: "#D84B84",
            accentSecondary = m["accentSecondary"] ?: "#8E224A",
            accentTertiary = m["accentTertiary"] ?: "#FF7A6A",
            highlight = m["highlight"] ?: "#FF4FA0",
            textPrimary = m["textPrimary"] ?: "#F5ECF1",
            textSecondary = m["textSecondary"] ?: "#C8B7C2",
            textMuted = m["textMuted"] ?: "#8C7D87",
            borderSubtle = m["borderSubtle"] ?: "#2D2430",
            success = m["success"] ?: "#7ED9A6",
            danger = m["danger"] ?: "#FF6B7A",
        )
    }
}

data class ThemeTypography(
    val fontScale: Float = 1.0f,
    val titleWeight: Int = 700,
    val bodyWeight: Int = 400,
    val labelTracking: Float = 0.5f,
    val useMonospaceForCode: Boolean = true,
    val fontFamily: String = "system",
)

data class ThemeLayout(
    val cornerRadius: Int = 18,
    val messageDensity: String = "comfortable",
    val navStyle: String = "dock",
    val showAvatars: Boolean = true,
    val bubbleStyle: String = "soft",
)

object BuiltInThemes {
    val CrimsonNoir = ArclightThemeSpec(
        id = "arclight.crimson_noir",
        name = "Crimson Noir",
        author = "Arclight",
        description = "Deep black with dark crimson and bright pink accents. The default Arclight look.",
    )
    val MidnightRose = ArclightThemeSpec(
        id = "arclight.midnight_rose",
        name = "Midnight Rose",
        author = "Arclight",
        description = "Softer rose accents on charcoal surfaces.",
        colors = ThemeColors(
            bgPrimary = "#0A090C", bgSecondary = "#141218", bgSurface = "#1A1720", bgSurfaceRaised = "#221E29",
            accentPrimary = "#E06A9A", accentSecondary = "#7A2D50", accentTertiary = "#FF9A8B",
            highlight = "#FF7AB8", borderSubtle = "#332B3A",
        )
    )
    val OledVoid = ArclightThemeSpec(
        id = "arclight.oled_void",
        name = "OLED Void",
        author = "Arclight",
        description = "Pure black for OLED, with restrained crimson highlights.",
        colors = ThemeColors(
            bgPrimary = "#000000", bgSecondary = "#09090B", bgSurface = "#101012", bgSurfaceRaised = "#161618",
            bgOverlay = "#000000", accentPrimary = "#C43B72", accentSecondary = "#6E1A3C",
            highlight = "#FF3D8A", borderSubtle = "#242428",
        )
    )
    val all = listOf(CrimsonNoir, MidnightRose, OledVoid)
}

/** Tiny JSON parser sufficient for Arclight theme/plugin manifests (no external deps). */
object MiniJson {
    fun parseObject(s: String): Map<String, Any?> {
        val p = Parser(s.trim())
        val v = p.parseValue()
        return v as? Map<String, Any?> ?: emptyMap()
    }

    private class Parser(val s: String) {
        var i = 0
        fun parseValue(): Any? {
            skipWs()
            return when (s.getOrNull(i)) {
                '{' -> parseObj()
                '[' -> parseArr()
                '"' -> parseStr()
                't' -> { i += 4; true }
                'f' -> { i += 5; false }
                'n' -> { i += 4; null }
                else -> parseNum()
            }
        }
        private fun parseObj(): Map<String, Any?> {
            val m = linkedMapOf<String, Any?>(); i++ // {
            skipWs(); if (peek('}')) { i++; return m }
            while (i < s.length) {
                skipWs(); val k = parseStr(); skipWs(); expect(':'); val v = parseValue(); m[k] = v
                skipWs(); if (peek('}')) { i++; break }; if (peek(',')) i++
            }; return m
        }
        private fun parseArr(): List<Any?> {
            val a = mutableListOf<Any?>(); i++; skipWs()
            if (peek(']')) { i++; return a }
            while (i < s.length) { a.add(parseValue()); skipWs(); if (peek(']')) { i++; break }; if (peek(',')) i++ }
            return a
        }
        private fun parseStr(): String {
            expect('"'); val sb = StringBuilder()
            while (i < s.length) {
                val c = s[i++]
                if (c == '"') break
                if (c == '\\') {
                    when (val n = s[i++]) {
                        '"','\\','/' -> sb.append(n); 'n' -> sb.append('\n'); 't' -> sb.append('\t'); 'r' -> sb.append('\r')
                        'u' -> { sb.append(s.substring(i, i + 4).toInt(16).toChar()); i += 4 }
                        else -> sb.append(n)
                    }
                } else sb.append(c)
            }
            return sb.toString()
        }
        private fun parseNum(): Any {
            val start = i
            while (i < s.length && s[i] in "-+0123456789.eE") i++
            val raw = s.substring(start, i)
            return raw.toLongOrNull() ?: raw.toDoubleOrNull() ?: 0.0
        }
        private fun skipWs() { while (i < s.length && s[i].isWhitespace()) i++ }
        private fun peek(c: Char): Boolean = i < s.length && s[i] == c
        private fun expect(c: Char) { skipWs(); if (i < s.length && s[i] == c) i++ }
    }
}
