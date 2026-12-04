package app.svitlograf.widget

import android.content.Context
import android.os.Bundle
import android.widget.RemoteViews
import app.svitlograf.localization.withLanguage

/** Builds the home-screen widget's RemoteViews; the app's preview uses the same views. */
object WidgetRenderer {
    /**
     * [options] are the launcher's widget options (they carry the size; null means a default size).
     * [clicks] are the widget's tap actions; null leaves it untappable, as in Android Studio
     * previews, which can't create them.
     */
    fun build(
        context: Context,
        data: WidgetData,
        options: Bundle?,
        clicks: WidgetClicks?,
    ): RemoteViews {
        val ctx = context.withLanguage(data.language)
        val plan = WidgetPlan.create(ctx, data, options)

        return WidgetViews(ctx, plan).bind(clicks)
    }
}
