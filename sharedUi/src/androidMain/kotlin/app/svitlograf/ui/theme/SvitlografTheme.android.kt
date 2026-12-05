package app.svitlograf.ui.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource

@Composable
internal actual fun colorScheme(dark: Boolean): ColorScheme {
    val ctx = LocalContext.current

    return when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        dark -> darkColorScheme()
        else -> expressiveLightColorScheme()
    }
}

/** The "unknown" pair follows the wallpaper palette on Android 12+, as the widget's colours do. */
@Composable
internal actual fun powerColors(dark: Boolean): PowerColors {
    val static = if (dark) PowerColors.dark else PowerColors.light
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return static

    return PowerColors(
        onContainer = static.onContainer,
        onOnContainer = static.onOnContainer,
        offContainer = static.offContainer,
        offOnContainer = static.offOnContainer,
        unknownContainer = colorResource(
            if (dark) android.R.color.system_neutral2_800 else android.R.color.system_neutral2_100,
        ),
        unknownOnContainer = colorResource(
            if (dark) android.R.color.system_neutral2_200 else android.R.color.system_neutral2_700,
        ),
    )
}
