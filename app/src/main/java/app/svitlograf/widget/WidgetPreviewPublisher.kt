package app.svitlograf.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.glance.appwidget.GlanceAppWidgetManager
import app.svitlograf.BuildConfig
import app.svitlograf.Widget
import app.svitlograf.localization.LanguageManager
import app.svitlograf.localization.language
import app.svitlograf.localization.withLanguage
import app.svitlograf.storage.PreferenceStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Keeps the widget picker's generated previews (Android 15+) current: Glance renders
 * [SvitlografWidget.providePreview], the demo in the app's language with the launcher's colours.
 *
 * The system takes about two publications an hour, so the previews are published only when there
 * are none or they were made for another [key]; a rate-limited attempt is retried on the next
 * trigger. Below Android 15 the picker shows `widget_info`'s previewLayout or previewImage.
 */
object WidgetPreviewPublisher {
    /**
     * Publishes the previews in the background when they're missing or stale. A receiver passes
     * its [pending] result (`goAsync()`), finished when done; null when it has none.
     */
    fun refresh(ctx: Context, pending: BroadcastReceiver.PendingResult? = null) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            pending?.finish()
            return
        }

        val appCtx = ctx.applicationContext
        scope.launch {
            try {
                mutex.withLock { refreshNow(appCtx) }
            } finally {
                pending?.finish()
            }
        }
    }

    /** What the previews depend on: the app version and the language of their texts. */
    fun key(ctx: Context): String {
        val language = ctx.withLanguage(LanguageManager.selected(ctx)).language()

        return "${BuildConfig.VERSION_CODE}:$language"
    }

    /** The previews need publishing: the launcher has none, or they were made for another key. */
    fun isStale(publishedKey: String?, currentKey: String, hasPreviews: Boolean): Boolean =
        !hasPreviews || publishedKey != currentKey

    private const val TAG = "WidgetPreviewPublisher"

    // Outlives the screen or receiver that starts a refresh, so leaving it doesn't cancel it.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // One publication at a time: a second trigger then sees the first one's stored key.
    private val mutex = Mutex()

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    private suspend fun refreshNow(ctx: Context) {
        // Missing when the provider isn't installed (e.g. in unit tests): nothing to publish for.
        val info = providerInfo(ctx) ?: return
        val prefs = PreferenceStorage(ctx)
        val key = key(ctx)
        if (!isStale(prefs.widgetPreviewKey, key, info.generatedPreviewCategories != 0)) return

        val result = GlanceAppWidgetManager(ctx).setWidgetPreviews(Widget::class)

        if (result == GlanceAppWidgetManager.SET_WIDGET_PREVIEWS_RESULT_SUCCESS) {
            prefs.widgetPreviewKey = key
        } else {
            Log.i(TAG, "Widget previews rate-limited; retrying on the next trigger")
        }
    }

    private fun providerInfo(ctx: Context): AppWidgetProviderInfo? = AppWidgetManager
        .getInstance(ctx)
        .getInstalledProvidersForPackage(ctx.packageName, null)
        .firstOrNull { it.provider.className == Widget::class.java.name }
}
