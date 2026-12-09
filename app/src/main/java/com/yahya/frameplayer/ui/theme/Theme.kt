package com.yahya.frameplayer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FrameColors = darkColorScheme(
    primary = Color(0xFF9BA8FF),
    secondary = Color(0xFF67D7C0),
    background = Color(0xFF090B10),
    surface = Color(0xFF151A25),
    onPrimary = Color(0xFF101322),
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun FramePlayerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = FrameColors, content = content)
}
