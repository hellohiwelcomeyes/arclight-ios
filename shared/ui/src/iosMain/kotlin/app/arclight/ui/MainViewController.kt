package app.arclight.ui

import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.NSLog
import kotlin.experimental.ExperimentalNativeApi

@OptIn(ExperimentalNativeApi::class)
fun MainViewController() = ComposeUIViewController {
    setUnhandledExceptionHook { throwable ->
        val msg = "ARCLIGHT_UNHANDLED_EXCEPTION: ${throwable::class.simpleName}: ${throwable.message}\n${throwable.stackTraceToString()}"
        println(msg)
        NSLog("%@", msg)
    }
    ArclightRoot()
}
