package app.arclight.ui

import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSTemporaryDirectory
import platform.posix.fclose
import platform.posix.fopen
import platform.posix.fputs
import kotlin.experimental.ExperimentalNativeApi

@OptIn(ExperimentalNativeApi::class, ExperimentalForeignApi::class)
fun MainViewController() = ComposeUIViewController {
    setUnhandledExceptionHook { throwable ->
        val msg = buildString {
            appendLine("ARCLIGHT_UNHANDLED_EXCEPTION")
            appendLine("${throwable::class.simpleName}: ${throwable.message}")
            appendLine(throwable.stackTraceToString())
        }
        println(msg)
        try {
            val dir = NSTemporaryDirectory() ?: "/tmp/"
            val path = dir + "arclight-crash.txt"
            val f = fopen(path, "w")
            if (f != null) {
                fputs(msg, f)
                fclose(f)
            }
        } catch (_: Throwable) {
        }
    }
    ArclightRoot()
}
