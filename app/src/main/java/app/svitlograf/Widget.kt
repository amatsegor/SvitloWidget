package app.svitlograf

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import app.svitlograf.alarm.AlarmScheduler
import app.svitlograf.storage.PreferenceStorage
import app.svitlograf.sync.SyncScheduler
import app.svitlograf.widget.SvitlografWidget
import app.svitlograf.widget.WidgetPreviewPublisher
import app.svitlograf.widget.WidgetUpdater

/** The home-screen widget's receiver; Glance renders [SvitlografWidget] for it. */
class Widget : GlanceAppWidgetReceiver() {
    companion object {
        const val ACTION_REFRESH = "app.svitlograf.REFRESH"
        const val ACTION_PINNED = "app.svitlograf.PINNED"
        const val EXTRA_PLACE = "place"
    }

    override val glanceAppWidget = SvitlografWidget()

    override fun onUpdate(ctx: Context, widgetManager: AppWidgetManager, widgetIds: IntArray) {
        super.onUpdate(ctx, widgetManager, widgetIds)

        // Super alone would recompose a running session with stale data: only the revision bump
        // makes SvitlografWidget reload. Super already holds goAsync(), so there's none to pass.
        WidgetUpdater.update(ctx, widgetIds)
        SyncScheduler.schedulePeriodic(ctx)
        AlarmScheduler.reschedule(ctx)
    }

    override fun onDeleted(ctx: Context, widgetIds: IntArray) {
        super.onDeleted(ctx, widgetIds)

        val prefs = PreferenceStorage(ctx)
        widgetIds.forEach { prefs.unbindWidget(it) }
    }

    override fun onEnabled(ctx: Context) {
        super.onEnabled(ctx)

        SyncScheduler.schedulePeriodic(ctx)
        SyncScheduler.now(ctx)
    }

    override fun onReceive(ctx: Context, intent: Intent) {
        when (intent.action) {
            ACTION_REFRESH -> {
                SyncScheduler.now(ctx)
                WidgetUpdater.updateAll(ctx, goAsync())
            }
            ACTION_PINNED -> bindPinnedWidget(ctx, intent)
            // The picker's previews are made for one app version and language.
            Intent.ACTION_MY_PACKAGE_REPLACED -> WidgetPreviewPublisher.refresh(ctx, goAsync())
            Intent.ACTION_LOCALE_CHANGED -> {
                WidgetUpdater.updateAll(ctx, goAsync())
                WidgetPreviewPublisher.refresh(ctx)
            }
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
            WidgetUpdater.update(ctx, widgetId, goAsync())
        }
    }
}
