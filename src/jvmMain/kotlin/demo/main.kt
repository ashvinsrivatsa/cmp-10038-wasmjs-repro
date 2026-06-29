package demo

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "DatePicker TZ demo — Desktop (JVM)",
        state = rememberWindowState(width = 560.dp, height = 900.dp),
    ) {
        DemoApp()
    }
}
