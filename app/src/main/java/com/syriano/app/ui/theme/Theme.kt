package com.syriano.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SyrianoDarkColors = darkColorScheme(
    primary = Cyan,
    secondary = Purple,
    background = Navy,
    surface = DarkBlue,
    onPrimary = Navy,
    onSecondary = Navy,
    onBackground = White,
    onSurface = White
)

@Composable
fun SyrianoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SyrianoDarkColors,
        content = content
    )
}
