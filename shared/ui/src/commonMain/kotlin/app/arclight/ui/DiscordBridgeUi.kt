package app.arclight.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.arclight.core.discord.DiscordBridgeState
import app.arclight.core.discord.DiscordRuntimeActions
import app.arclight.core.discord.DiscordSnapshotModel

object DiscordUiState {
    var snapshot by mutableStateOf(DiscordSnapshotModel())
        private set

    fun install() {
        snapshot = DiscordBridgeState.snapshot
        DiscordBridgeState.listen { snapshot = DiscordBridgeState.snapshot }
    }

    fun update(snapshot: DiscordSnapshotModel) {
        DiscordBridgeState.update(snapshot)
        this.snapshot = snapshot
    }

    fun actions(): DiscordRuntimeActions? = DiscordBridgeState.actions
    fun setActions(a: DiscordRuntimeActions?) { DiscordBridgeState.actions = a }
}
