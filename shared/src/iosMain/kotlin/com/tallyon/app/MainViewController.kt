package com.tallyon.app

import androidx.compose.ui.window.ComposeUIViewController
import com.tallyon.app.app.App
import com.tallyon.app.app.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = { initKoin() }
) { App() }
