package app.svitlograf.ui.component

import android.content.res.Configuration
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import app.svitlograf.localization.AppLanguage
import app.svitlograf.ui.preview.WidgetDataFakes
import app.svitlograf.ui.theme.SvitlografTheme
import app.svitlograf.widget.WidgetClicks
import app.svitlograf.widget.WidgetData
import app.svitlograf.widget.WidgetOptions
import app.svitlograf.widget.WidgetRenderer

/**
 * The home-screen widget showing [data], at full width and a launcher cell's height. Its
 * RemoteViews are built from launcher-style widget options for the measured size and rebuilt when
 * [data], the width or the app language changes. Taps open the app or refresh, as on the home
 * screen.
 */
@Composable
fun WidgetPreview(data: WidgetData, modifier: Modifier = Modifier) {
    // The application context, as the home-screen widget is built from.
    val ctx = LocalContext.current.applicationContext
    val language = AppLanguage.ofTexts(LocalLocale.current.platformLocale)
    // Android Studio previews can't create PendingIntents, so the widget there ignores taps.
    val clickable = !LocalInspectionMode.current

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(HEIGHT_DP.dp)
    ) {
        val widthDp = maxWidth.value.toInt()
        val views = remember(data, widthDp, language) {
            val clicks = if (clickable) {
                WidgetClicks.create(ctx, data.place?.id, clickCode = 0)
            } else {
                null
            }

            WidgetRenderer.build(ctx, data, WidgetOptions.forSize(widthDp, HEIGHT_DP), clicks)
        }

        WidgetPreviewContent(views, Modifier.fillMaxSize())
    }
}

/** Hosts [views], inflating them again only when they change. */
@Composable
private fun WidgetPreviewContent(views: RemoteViews, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { FrameLayout(it) },
        update = { frame ->
            // The application context: an activity's AppCompat inflater would swap in views
            // RemoteViews cannot drive.
            val inflationContext = frame.context.applicationContext

            // Skip a re-inflation when only unrelated state (e.g. download progress) changed.
            if (frame.tag !== views) {
                frame.tag = views
                frame.removeAllViews()
                frame.addView(views.apply(inflationContext, frame))
            }
        },
        modifier = modifier,
    )
}

/** Height of the preview; the widget is laid out as on a launcher cell this tall. */
private const val HEIGHT_DP = 260

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WidgetPreviewConfiguredPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            WidgetPreviewContent(
                views = WidgetDataFakes.views(
                    context = LocalContext.current,
                    data = WidgetDataFakes.configured,
                    heightDp = HEIGHT_DP,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(HEIGHT_DP.dp),
            )
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WidgetPreviewNotSetPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            WidgetPreviewContent(
                views = WidgetDataFakes.views(
                    context = LocalContext.current,
                    data = WidgetDataFakes.notSet,
                    heightDp = HEIGHT_DP,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(HEIGHT_DP.dp),
            )
        }
    }
}
