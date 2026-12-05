package app.svitlograf.widget

import android.content.Context
import android.view.View
import android.widget.FrameLayout
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import app.svitlograf.widget.ui.WidgetScreen
import kotlinx.coroutines.runBlocking

/** Renders the Glance widget the way a launcher would, for Robolectric tests. */
@OptIn(ExperimentalGlanceRemoteViewsApi::class)
object WidgetRender {
    /**
     * The widget for [data] at [widthDp]×[heightDp], without taps, applied into a host view. Not
     * measured yet: callers measure it EXACTLY to draw it, or with an unspecified height to get the
     * height its content needs.
     */
    fun inflate(ctx: Context, data: WidgetData, widthDp: Int, heightDp: Int): View {
        val remoteViews = runBlocking {
            GlanceRemoteViews()
                .compose(ctx, DpSize(widthDp.dp, heightDp.dp)) { WidgetScreen(data, clicks = null) }
                .remoteViews
        }

        return remoteViews.apply(ctx, FrameLayout(ctx))
    }
}
