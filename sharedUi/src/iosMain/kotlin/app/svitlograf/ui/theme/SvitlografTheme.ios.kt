package app.svitlograf.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable

@Composable
internal actual fun colorScheme(dark: Boolean): ColorScheme =
    if (dark) darkColorScheme() else expressiveLightColorScheme()

@Composable
internal actual fun powerColors(dark: Boolean): PowerColors =
    if (dark) PowerColors.dark else PowerColors.light
