package app.svitlograf.widget

import android.content.Context
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import app.svitlograf.R

/**
 * The countdown Chronometer as RemoteViews for Glance's `AndroidRemoteViews`: Glance has no
 * chronometer, and this one ticks on the launcher without updates.
 */
object CountdownViews {
    /**
     * The [state]'s countdown; null when it has no switch time to count down to. Its colour is the
     * layout's `@color/w_on_pill`, resolved by the launcher; [color] only replaces it in previews.
     */
    fun create(ctx: Context, state: CountdownState, color: WidgetColor): RemoteViews? {
        val endElapsed = state.endElapsed ?: return null
        val views = RemoteViews(ctx.packageName, R.layout.widget_countdown)

        views.setChronometer(R.id.countdown, endElapsed, null, true)
        views.setChronometerCountDown(R.id.countdown, true)
        views.setTextViewTextSize(R.id.countdown, TypedValue.COMPLEX_UNIT_SP, state.textSizeSp)
        color.fixed?.let { fixed -> views.setTextColor(R.id.countdown, fixed.toArgb()) }

        return views
    }
}
