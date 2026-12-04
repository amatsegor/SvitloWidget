package app.svitlograf.widget

import android.appwidget.AppWidgetManager
import android.os.Bundle

/** The widget options a launcher reports, as [WidgetPlan] reads them. */
object WidgetOptions {
    /** What a launcher reports for a widget [widthDp] wide and [heightDp] tall. */
    fun forSize(widthDp: Int, heightDp: Int): Bundle = Bundle().apply {
        putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDp)
        putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, heightDp)
    }
}
