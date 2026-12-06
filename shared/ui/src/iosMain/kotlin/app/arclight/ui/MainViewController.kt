package app.arclight.ui

import androidx.compose.ui.window.ComposeUIViewController
import kotlin.experimental.ExperimentalNativeApi

@OptIn(ExperimentalNativeApi::class)
fun MainViewController() = ComposeUIViewController {
    setUnhandledExceptionHook { throwable ->
        println("ARCLIGHT_UNHANDLED_EXCEPTION: ${throwable::class.simpleName}: ${throwable.message}")
        println(throwable.stackTraceToString())
    }
    ArclightRoot()
}
