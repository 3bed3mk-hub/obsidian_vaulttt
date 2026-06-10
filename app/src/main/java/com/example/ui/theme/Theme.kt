package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ObsidianColorScheme = darkColorScheme(
    primary = PrimPurple,
    onPrimary = Color.White,
    secondary = AccentPurple,
    onSecondary = Color.Black,
    tertiary = SparkPurple,
    onTertiary = Color.Black,
    background = ObsidianBg,
    onBackground = WhiteSelected,
    surface = VaultCardBg,
    onSurface = WhiteSelected,
    surfaceVariant = Color(0xFF18181C),
    onSurfaceVariant = WhiteSelected,
    error = ObsidianRed,
    onError = Color.White,
    outline = GlassBorder
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ObsidianColorScheme,
        typography = Typography,
        content = content
    )
}
