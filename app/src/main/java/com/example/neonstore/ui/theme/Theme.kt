package com.example.neonstore.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object Neon {
    val Background = Color(0xFF0B0B1A)
    val BackgroundTop = Color(0xFF161338)
    val Surface = Color(0xFF16162B)
    val Surface2 = Color(0xFF22213F)
    val Stroke = Color(0x22FFFFFF)
    val Pink = Color(0xFFFF4E9A)
    val Violet = Color(0xFF8B5CF6)
    val Cyan = Color(0xFF22D3EE)
    val Lime = Color(0xFFA3E635)
    val Gold = Color(0xFFFACC15)
    val Danger = Color(0xFFF43F5E)
    val TextPrimary = Color.White
    val TextSecondary = Color(0xA6FFFFFF)
    val TextMuted = Color(0x66FFFFFF)

    val accent = Brush.linearGradient(listOf(Violet, Pink))
    val rainbow = Brush.linearGradient(listOf(Cyan, Violet, Pink))
    val screen = Brush.verticalGradient(listOf(BackgroundTop, Background, Background))
}

@Composable
fun NeonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Neon.Violet,
            secondary = Neon.Pink,
            tertiary = Neon.Cyan,
            background = Neon.Background,
            surface = Neon.Surface,
            surfaceContainerLow = Neon.Surface,
            surfaceContainer = Neon.Surface,
            surfaceContainerHigh = Neon.Surface2,
            onPrimary = Color.White,
            onSurface = Color.White,
            onBackground = Color.White,
        ),
        content = content,
    )
}
