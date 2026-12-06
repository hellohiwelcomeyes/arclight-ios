package app.arclight.core.discord

/** Non-secret Discord session snapshot bridged from the authorized runtime. */
data class DiscordGuildModel(val id: String, val name: String)
data class DiscordChannelModel(val id: String, val name: String)
data class DiscordMessageModel(val id: String, val author: String, val content: String, val isMine: Boolean = false)

data class DiscordSnapshotModel(
    val connected: Boolean = false,
    val status: String = "Not connected",
    val username: String = "",
    val guilds: List<DiscordGuildModel> = emptyList(),
    val channels: List<DiscordChannelModel> = emptyList(),
    val messages: List<DiscordMessageModel> = emptyList(),
    val currentUrl: String = "",
)

/** Actions the native UI can request from the runtime adapter. */
interface DiscordRuntimeActions {
    fun connect()
    fun refresh()
    fun openGuild(guildId: String)
    fun openChannel(channelId: String)
    fun sendMessage(text: String)
}

/** Simple observable holder (polled/read by Compose via state updates). */
object DiscordBridgeState {
    var snapshot: DiscordSnapshotModel = DiscordSnapshotModel()
    var actions: DiscordRuntimeActions? = null
    private val listeners = mutableListOf<() -> Unit>()

    fun update(s: DiscordSnapshotModel) {
        snapshot = s
        listeners.toList().forEach { it() }
    }
    fun listen(listener: () -> Unit): () -> Unit {
        listeners.add(listener)
        return { listeners.remove(listener) }
    }
}
