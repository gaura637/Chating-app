package com.gauravraj.gapb.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val GapbBgDark = Color(0xFF071418)
val GapbSurface = Color(0xFF0E2127)
val GapbCard = Color(0xFF132C33)
val GapbEmerald = Color(0xFF00E5A3)
val GapbCyan = Color(0xFF00B8D9)
val GapbTextPrimary = Color(0xFFF1F7F9)
val GapbTextSecondary = Color(0xFF8CA6B0)

private val GapbColorScheme = darkColorScheme(
    primary = GapbEmerald,
    secondary = GapbCyan,
    background = GapbBgDark,
    surface = GapbSurface,
    surfaceVariant = GapbCard,
    onPrimary = Color(0xFF042219),
    onBackground = GapbTextPrimary,
    onSurface = GapbTextPrimary
)

@Composable
fun GAPBTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GapbColorScheme,
        content = content
    )
}
