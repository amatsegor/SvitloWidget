package app.svitlograf.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun SvitlografTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialExpressiveTheme(colorScheme = colorScheme(dark)) {
        CompositionLocalProvider(LocalPowerColors provides powerColors(dark), content = content)
    }
}

/** Material You on Android 12+, otherwise the static expressive schemes. */
@Composable
internal expect fun colorScheme(dark: Boolean): ColorScheme

@Composable
internal expect fun powerColors(dark: Boolean): PowerColors
