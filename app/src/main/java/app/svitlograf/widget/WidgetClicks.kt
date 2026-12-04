package app.svitlograf.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import app.svitlograf.MainActivity
import app.svitlograf.Widget

/**
 * What tapping the widget does: [open] opens the app, [refresh] reloads the schedule. Created apart
 * from the views because a PendingIntent needs the system's activity manager, which Android Studio
 * previews don't have.
 */
class WidgetClicks(val open: PendingIntent, val refresh: PendingIntent) {
    companion object {
        private const val REFRESH_REQUEST_CODE = 1
        private const val PENDING_INTENT_FLAGS =
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT

        /**
         * A tap opens the app on [placeId] (null: on no particular address); [clickCode] keeps each
         * widget's "open the app" intent distinct.
         */
        fun create(ctx: Context, placeId: Int?, clickCode: Int): WidgetClicks {
            val openIntent = Intent(ctx, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .apply { placeId?.let { putExtra(MainActivity.EXTRA_PLACE, it) } }
            val refreshIntent = Intent(ctx, Widget::class.java).setAction(Widget.ACTION_REFRESH)

            return WidgetClicks(
                open = PendingIntent.getActivity(
                    ctx,
                    clickCode,
                    openIntent,
                    PENDING_INTENT_FLAGS,
                ),
                refresh = PendingIntent.getBroadcast(
                    ctx,
                    REFRESH_REQUEST_CODE,
                    refreshIntent,
                    PENDING_INTENT_FLAGS,
                ),
            )
        }
    }
}
