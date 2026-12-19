package com.tallyon.app

import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.tallyon.app.app.App
import com.tallyon.app.app.di.initKoin
import javax.imageio.ImageIO

fun main(args: Array<String>) {
    initKoin()
    val windowIcon = object {}.javaClass
        .getResourceAsStream("/icons/app_icon.png")
        ?.use(ImageIO::read)
        ?.toComposeImageBitmap()
        ?.let(::BitmapPainter)

    application {
        val width = args.getOrNull(0)?.toIntOrNull() ?: 1080
        val height = args.getOrNull(1)?.toIntOrNull() ?: 2400
        val windowState = rememberWindowState(
            size = DpSize(width.dp, height.dp),
            position = WindowPosition.Aligned(Alignment.CenterEnd),
        )
        Window(
            onCloseRequest = ::exitApplication,
            title = "Tallyon",
            icon = windowIcon,
            state = windowState,
            alwaysOnTop = true
        ) {
            App()
        }
    }
}
