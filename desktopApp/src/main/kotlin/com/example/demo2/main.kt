package com.example.demo2

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.awt.Dimension

fun main() = application {
    val windowState = rememberWindowState(
        width = 1100.dp,
        height = 720.dp,
    )
    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "demo2 — Posts",
    ) {
        window.minimumSize = Dimension(420, 600)
        App()
    }
}
