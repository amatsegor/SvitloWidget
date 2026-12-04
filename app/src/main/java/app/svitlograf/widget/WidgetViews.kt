package app.svitlograf.widget

import android.content.Context
import android.graphics.Bitmap
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import app.svitlograf.R
import app.svitlograf.model.Power
import app.svitlograf.widget.timeline.TimelinePainter
import app.svitlograf.widget.timeline.TimelineStyle
import java.time.LocalDateTime

/** Fills the widget's RemoteViews from a [WidgetPlan], one part of the widget at a time. */
class WidgetViews(private val ctx: Context, private val plan: WidgetPlan) {
    companion object {
        private const val LARGE_STATUS_SP = 30f
        private const val LARGE_NEXT_SP = 16f
        private const val ROW_PADDING_DP = 6
        private const val ROW_SIDE_PADDING_DP = 12
    }

    /** Binds every part; without [clicks] the widget doesn't react to taps. */
    fun bind(clicks: WidgetClicks?): RemoteViews {
        bindStatus()
        bindNextChange()
        bindHeader()
        bindEmergency()
        bindTimeline()
        bindIntervals()
        bindUpcoming()
        if (clicks != null) bindClicks(clicks)

        return views
    }

    private val views = RemoteViews(ctx.packageName, R.layout.widget)
    private val layout = plan.layout
    private val texts = plan.texts
    private val density = ctx.resources.displayMetrics.density

    private fun bindStatus() {
        val (status, badge) = when {
            !plan.configured -> R.string.power_setup to R.drawable.badge_unknown
            plan.power == Power.ON -> R.string.power_on to R.drawable.badge_on
            plan.power == Power.OFF -> R.string.power_off to R.drawable.badge_off
            else -> R.string.power_unknown to R.drawable.badge_unknown
        }

        views.setTextViewText(R.id.status, ctx.getString(status))
        views.setImageViewResource(R.id.badge, badge)
    }

    /**
     * Next change: a pill with a live countdown, or a plain line under the status when there's no
     * room.
     */
    private fun bindNextChange() {
        val next = plan.nextChange
        if (next == null) bindIdle() else bindCountdown(next)
    }

    private fun bindIdle() {
        val idle = texts.idleText()

        views.setViewVisibility(R.id.countdown, View.GONE)
        views.setTextViewText(R.id.next_label, idle)
        views.setTextViewText(
            R.id.subtitle,
            if (layout.showCountdownPill || !plan.configured) texts.subtitle() else idle,
        )
    }

    private fun bindCountdown(next: LocalDateTime) {
        views.setTextViewText(
            R.id.next_label,
            texts.countdownLabel(next, layout.shortCountdownLabel),
        )
        views.setChronometer(R.id.countdown, plan.countdownEnd(next), null, true)
        views.setChronometerCountDown(R.id.countdown, true)
        views.setViewVisibility(R.id.countdown, View.VISIBLE)

        views.setTextViewText(
            R.id.subtitle,
            if (layout.showCountdownPill) texts.subtitle() else texts.nextChangeLine(next),
        )
    }

    private fun bindHeader() {
        views.setViewVisibility(R.id.pill, visibleIf(layout.showCountdownPill))
        views.setViewVisibility(R.id.refresh, visibleIf(layout.showRefreshButton))
        views.setViewVisibility(R.id.badge, visibleIf(layout.showBadge))

        if (layout.largeStatus) {
            views.setTextViewTextSize(R.id.status, TypedValue.COMPLEX_UNIT_SP, LARGE_STATUS_SP)
            views.setTextViewTextSize(R.id.next_label, TypedValue.COMPLEX_UNIT_SP, LARGE_NEXT_SP)
            views.setTextViewTextSize(R.id.countdown, TypedValue.COMPLEX_UNIT_SP, LARGE_NEXT_SP)
        }
    }

    /**
     * The emergency banner, or on a tiny widget a short note in place of the subtitle. Runs after
     * [bindNextChange], so the note overrides the subtitle set there.
     */
    private fun bindEmergency() {
        views.setViewVisibility(R.id.alert, visibleIf(plan.emergency && layout.showEmergencyBanner))

        if (plan.emergency && !layout.showEmergencyBanner) {
            views.setTextViewText(R.id.subtitle, ctx.getString(R.string.notif_emergency_on))
        }
    }

    private fun bindTimeline() {
        if (!plan.configured || !layout.showTimeline) {
            views.setViewVisibility(R.id.timeline, View.GONE)
            return
        }

        val layers = TimelinePainter(plan.timelineContent(ctx), timelineStyle()).paint()

        bindTimelineLayer(R.id.tl_track, layers.track)
        bindTimelineLayer(R.id.tl_on, layers.on)
        bindTimelineLayer(R.id.tl_off, layers.off)
        bindTimelineLayer(R.id.tl_text, layers.text)
        bindTimelineLayer(R.id.tl_marker, layers.marker)
        views.setViewVisibility(R.id.timeline, View.VISIBLE)
    }

    private fun timelineStyle() = TimelineStyle(
        widthPx = (plan.contentWidthDp * density).toInt(),
        density = density,
        showTomorrow = layout.showTomorrow,
        showBarLabels = layout.showBarLabels,
        showHourScale = layout.showHourScale,
        barHeightDp = layout.barHeightDp,
    )

    private fun bindTimelineLayer(viewId: Int, bitmap: Bitmap?) {
        if (bitmap != null) {
            views.setImageViewBitmap(viewId, bitmap)
            views.setViewVisibility(viewId, View.VISIBLE)
        } else {
            views.setViewVisibility(viewId, View.GONE)
        }
    }

    private fun bindIntervals() {
        views.setTextViewText(
            R.id.intervals,
            texts.intervalLines.take(layout.intervalTextCount).joinToString("\n"),
        )
        views.setViewVisibility(
            R.id.intervals,
            visibleIf(layout.intervalTextCount > 0 && plan.configured),
        )
    }

    /** On tall widgets the upcoming outages fill the space under the timeline as a list. */
    private fun bindUpcoming() {
        views.removeAllViews(R.id.upcoming)
        plan.upcomingRows
            .take(layout.upcomingRowCount)
            .forEach { views.addView(R.id.upcoming, upcomingRowViews(it)) }

        val showList = layout.upcomingRowCount > 0 && plan.configured
        views.setViewVisibility(R.id.upcoming_title, visibleIf(showList))
        views.setViewVisibility(R.id.upcoming, visibleIf(showList))
        views.setViewVisibility(R.id.spacer, visibleIf(showList))
    }

    private fun upcomingRowViews(row: UpcomingRow): RemoteViews {
        val rowViews = RemoteViews(ctx.packageName, R.layout.widget_row)

        if (layout.extraRowPaddingDp > 0) {
            val vertical = ((ROW_PADDING_DP + layout.extraRowPaddingDp / 2) * density).toInt()
            val side = (ROW_SIDE_PADDING_DP * density).toInt()
            rowViews.setViewPadding(R.id.row_root, side, vertical, side, vertical)
        }

        rowViews.setTextViewText(R.id.row_day, row.day)
        rowViews.setTextViewText(R.id.row_time, row.time)
        rowViews.setTextViewText(R.id.row_duration, row.duration)
        rowViews.setViewVisibility(R.id.row_dot, if (row.outage) View.VISIBLE else View.INVISIBLE)
        if (!row.outage) {
            rowViews.setTextColor(R.id.row_time, ctx.getColor(R.color.w_on_surface_variant))
        }

        return rowViews
    }

    private fun bindClicks(clicks: WidgetClicks) {
        views.setOnClickPendingIntent(R.id.root, clicks.open)
        views.setOnClickPendingIntent(R.id.refresh, clicks.refresh)
    }

    private fun visibleIf(visible: Boolean) = if (visible) View.VISIBLE else View.GONE
}
