package com.icestream.iptv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val IceColorScheme = darkColorScheme(
    primary = IceBright,
    onPrimary = IceDeep,
    secondary = IceCyan,
    onSecondary = IceDeep,
    background = IceDeep,
    onBackground = Frost,
    surface = IceDark,
    onSurface = Frost,
    surfaceVariant = IceMid,
    onSurfaceVariant = FrostDim,
    error = Color(0xFFFF8A9B),
    outline = GlassBorder
)

@Composable
fun IceStreamTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = IceColorScheme, content = content)
}
