package app.svitlograf.widget

import android.content.Context
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import app.svitlograf.localization.LanguageManager
import app.svitlograf.widget.ui.WidgetScreen

/** The home-screen widget, composed once for every size the launcher reports. */
class SvitlografWidget : GlanceAppWidget() {
    companion object {
        /** The picker's preview sizes: the widget's minimum (4×3 cells) and a wider 5×3. */
        private val PREVIEW_SIZES = setOf(
            DpSize(250.dp, 160.dp),
            DpSize(340.dp, 205.dp),
        )
    }

    override val sizeMode: SizeMode = SizeMode.Exact

    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(PREVIEW_SIZES)

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)

        provideContent {
            // An update during a running session only recomposes, without calling provideGlance
            // again, so the data is reloaded whenever WidgetUpdater bumps the revision.
            val revision = currentState(WidgetUpdater.REVISION)
            val data = remember(revision) { WidgetData.load(context, widgetId) }
            val clicks = remember(data) { WidgetClicks.create(context, data.place?.id, widgetId) }

            WidgetScreen(data, clicks)
        }
    }

    /**
     * The widget picker's generated preview (Android 15+, published by WidgetPreviewPublisher):
     * the demo in the app's language, with the launcher's colours.
     */
    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val data = WidgetData.demo(LanguageManager.selected(context))

        provideContent { WidgetScreen(data, clicks = null) }
    }
}
