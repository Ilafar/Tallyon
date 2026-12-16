package com.tallyon.app.core.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun TallyonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TallyonDarkColorScheme,
        typography = tallyonTypography(),
        shapes = TallyonShapes,
        content = content,
    )
}
