package org.eu.mumulhl.ciyue.next

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Platform.current = getPlatform()
    Window(
        onCloseRequest = ::exitApplication,
        title = "Ciyue",
    ) {
        App()
    }
}