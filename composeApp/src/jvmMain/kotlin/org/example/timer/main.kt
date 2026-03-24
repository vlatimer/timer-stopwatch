package org.example.timer

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.feature.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "intern-assignment-04",
    ) {
        App()
    }
}

