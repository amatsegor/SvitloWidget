package app.svitlograf

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import app.svitlograf.alarm.AlarmScheduler
import app.svitlograf.storage.PreferenceStorage
import app.svitlograf.sync.SyncScheduler
import app.svitlograf.widget.WidgetUpdater

class Widget : AppWidgetProvider() {
    companion object {
        const val ACTION_REFRESH = "app.svitlograf.REFRESH"
        const val ACTION_PINNED = "app.svitlograf.PINNED"
        const val EXTRA_PLACE = "place"
    }

    override fun onUpdate(ctx: Context, widgetManager: AppWidgetManager, widgetIds: IntArray) {
        WidgetUpdater.update(ctx, widgetManager, widgetIds)
        SyncScheduler.schedulePeriodic(ctx)
        AlarmScheduler.reschedule(ctx)
    }

    override fun onAppWidgetOptionsChanged(
        ctx: Context,
        widgetManager: AppWidgetManager,
        widgetId: Int,
        options: Bundle,
    ) {
        WidgetUpdater.update(ctx, widgetManager, widgetId)
    }

    override fun onDeleted(ctx: Context, widgetIds: IntArray) {
        val prefs = PreferenceStorage(ctx)
        widgetIds.forEach { prefs.unbindWidget(it) }
    }

    override fun onEnabled(ctx: Context) {
        SyncScheduler.schedulePeriodic(ctx)
        SyncScheduler.now(ctx)
    }

    override fun onReceive(ctx: Context, intent: Intent) {
        when (intent.action) {
            ACTION_REFRESH -> {
                SyncScheduler.now(ctx)
                WidgetUpdater.updateAll(ctx)
            }
            ACTION_PINNED -> bindPinnedWidget(ctx, intent)
            else -> super.onReceive(ctx, intent)
        }
    }

    /** Result of requestPinAppWidget from the app: binds the new widget to the chosen address. */
    private fun bindPinnedWidget(ctx: Context, intent: Intent) {
        val widgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        )
        val placeId = intent.getIntExtra(EXTRA_PLACE, -1)
        val prefs = PreferenceStorage(ctx)

        // The launcher may also show the config screen; whatever was picked there wins.
        if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID &&
            placeId > 0 &&
            !prefs.isBound(widgetId)
        ) {
            prefs.bindWidget(widgetId, placeId)
            WidgetUpdater.update(ctx, AppWidgetManager.getInstance(ctx), widgetId)
        }
    }
}
