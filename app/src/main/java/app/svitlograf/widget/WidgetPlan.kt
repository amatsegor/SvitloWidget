package app.svitlograf.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.os.Bundle
import android.text.StaticLayout
import android.text.TextPaint
import app.svitlograf.R
import app.svitlograf.model.Power
import app.svitlograf.model.PowerSnapshot
import app.svitlograf.schedule.ScheduleCalculator
import app.svitlograf.widget.layout.WidgetContent
import app.svitlograf.widget.layout.WidgetLayout
import app.svitlograf.widget.layout.WidgetLayoutPlanner
import app.svitlograf.widget.layout.WidgetSize
import app.svitlograf.widget.timeline.TimelineContent
import java.time.LocalDateTime

/**
 * One render worked out: the power state, the texts and rows to show, and the layout that fits
 * the widget.
 */
class WidgetPlan private constructor(
    private val data: WidgetData,
    private val snapshot: PowerSnapshot,
    val texts: WidgetTexts,
    val upcomingRows: List<UpcomingRow>,
    /** Widget width inside its padding, dp. */
    val contentWidthDp: Int,
    val layout: WidgetLayout,
) {
    companion object {
        // Fallback size before the launcher reports one, dp.
        private const val DEFAULT_WIDTH_DP = 340
        private const val DEFAULT_HEIGHT_DP = 260

        /**
         * [ctx] is already localized; [options] are the launcher's widget options (null: default
         * size).
         */
        fun create(ctx: Context, data: WidgetData, options: Bundle?): WidgetPlan {
            val snapshot = PowerSnapshot.build(data.region, data.place?.group, data.now)
            val texts = WidgetTexts(ctx, data, snapshot)
            val upcomingRows =
                if (data.configured) UpcomingRow.listFor(ctx, snapshot, data.now) else emptyList()

            val size = WidgetSize(
                widthDp = options.sizeDp(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
                    ?: DEFAULT_WIDTH_DP,
                heightDp = options.sizeDp(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT)
                    ?: DEFAULT_HEIGHT_DP,
                fontScale = ctx.resources.configuration.fontScale,
            )
            val layout = WidgetLayoutPlanner.choose(
                size,
                content(ctx, size.contentWidthDp, texts, upcomingRows),
            )

            return WidgetPlan(data, snapshot, texts, upcomingRows, size.contentWidthDp, layout)
        }

        /** What there is to show, with the screen lines each text takes at this width. */
        private fun content(
            ctx: Context,
            contentWidthDp: Int,
            texts: WidgetTexts,
            upcomingRows: List<UpcomingRow>,
        ): WidgetContent {
            val counter = TextLineCounter(ctx, contentWidthDp)

            return WidgetContent(
                intervalLines = texts.intervalLines.map(counter::lineCount),
                alertLines = texts.emergencyBanner?.let(counter::lineCount) ?: 0,
                upcomingCount = upcomingRows.size,
            )
        }

        private fun Bundle?.sizeDp(key: String): Int? = this?.getInt(key, 0)?.takeIf { it > 0 }
    }

    val configured: Boolean
        get() = data.configured

    val power: Power
        get() = snapshot.power

    /** When the power switches next; null when there's no countdown to show. */
    val nextChange: LocalDateTime?
        get() = snapshot.nextChange.takeIf { configured && power != Power.UNKNOWN }

    /** An emergency is on for the schedule shown: the banner, or on a tiny widget a note. */
    val emergency: Boolean
        get() = texts.emergencyBanner != null

    /**
     * The countdown chronometer's base: [android.os.SystemClock.elapsedRealtime] at the [next]
     * switch.
     */
    fun countdownEnd(next: LocalDateTime): Long =
        data.elapsedNow + ScheduleCalculator.millisBetween(data.now, next)

    /**
     * Both days' slots and the current moment for the timeline, with its labels from the
     * localized [ctx].
     */
    fun timelineContent(ctx: Context) = TimelineContent(
        today = snapshot.today,
        tomorrow = snapshot.tomorrow,
        now = data.now,
        todayLabel = ctx.getString(R.string.today),
        tomorrowLabel = ctx.getString(R.string.tomorrow),
        noScheduleLabel = ctx.getString(R.string.no_schedule_yet),
    )

    /**
     * Narrow widgets wrap the interval text and the emergency banner; this counts the lines a text
     * really takes.
     */
    private class TextLineCounter(ctx: Context, contentWidthDp: Int) {
        companion object {
            /** Text size of the interval lines and the emergency banner, sp. */
            private const val LINE_TEXT_SP = 12.5f
        }

        fun lineCount(text: String): Int =
            StaticLayout.Builder
                .obtain(text, 0, text.length, paint, textWidthPx)
                .build()
                .lineCount

        private val density = ctx.resources.displayMetrics.density
        // `also`, not `apply`: inside `apply`, `density` would be TextPaint's own field.
        private val paint = TextPaint(TextPaint.ANTI_ALIAS_FLAG).also {
            it.textSize = LINE_TEXT_SP * density * ctx.resources.configuration.fontScale
        }
        private val textWidthPx = (contentWidthDp * density).toInt().coerceAtLeast(1)
    }
}
