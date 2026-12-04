package app.svitlograf.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import app.svitlograf.Widget
import app.svitlograf.localization.LanguageManager
import app.svitlograf.storage.FeedStorage
import app.svitlograf.storage.PreferenceStorage

/** Pushes fresh RemoteViews to placed widgets. */
object WidgetUpdater {
    fun update(ctx: Context, manager: AppWidgetManager, widgetId: Int) =
        update(ctx, manager, intArrayOf(widgetId))

    /** Updates [widgetIds], loading the settings, the feed and the language once for them all. */
    fun update(ctx: Context, manager: AppWidgetManager, widgetIds: IntArray) {
        if (widgetIds.isEmpty()) return

        val prefs = PreferenceStorage(ctx)
        val feed = FeedStorage.load(ctx)
        val language = LanguageManager.selected(ctx)

        widgetIds.forEach { widgetId ->
            val place = prefs.placeForWidget(widgetId)
            val data = WidgetData.from(prefs, place, feed?.region(place?.region), language)
            val clicks = WidgetClicks.create(ctx, place?.id, clickCode = widgetId)
            val views = WidgetRenderer.build(
                ctx,
                data,
                manager.getAppWidgetOptions(widgetId),
                clicks,
            )

            manager.updateAppWidget(widgetId, views)
        }
    }

    fun updateAll(ctx: Context) {
        val manager = AppWidgetManager.getInstance(ctx)
        update(ctx, manager, manager.getAppWidgetIds(ComponentName(ctx, Widget::class.java)))
    }
}
