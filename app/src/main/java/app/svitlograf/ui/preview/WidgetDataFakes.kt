package app.svitlograf.ui.preview

import android.content.Context
import android.widget.RemoteViews
import app.svitlograf.localization.AppLanguage
import app.svitlograf.model.Region
import app.svitlograf.schedule.ScheduleCalculator.KYIV
import app.svitlograf.ui.preview.PreviewFakes.day
import app.svitlograf.ui.preview.PreviewFakes.now
import app.svitlograf.widget.WidgetData
import app.svitlograf.widget.WidgetOptions
import app.svitlograf.widget.WidgetRenderer

/** What the widget previews render: a home address with today's and tomorrow's outages. */
object WidgetDataFakes {
    /** A phone's width minus the preview's padding. */
    private const val WIDTH_DP = 328

    /** Group 2.1 only; off 08:00–12:00 and 16:00–20:00 today, 06:00–10:00 tomorrow. */
    val region: Region = PreviewFakes.odesaRegion(
        groups = mapOf(
            "2.1" to listOf(
                day(now.toLocalDate(), 16 until 24, 32 until 40),
                day(now.toLocalDate().plusDays(1), 12 until 20),
            ),
        ),
    )

    val configured = WidgetData(
        place = PreviewFakes.homePlace,
        region = region,
        manyPlaces = false,
        fetchedAt = now.minusMinutes(12).atZone(KYIV).toInstant().toEpochMilli(),
        language = AppLanguage.SYSTEM,
        now = now,
    )

    val notSet = WidgetData(
        place = PreviewFakes.notSetPlace,
        region = null,
        manyPlaces = false,
        fetchedAt = 0,
        language = AppLanguage.SYSTEM,
        now = now,
    )

    /**
     * The widget for [data] at a phone's width and [heightDp], without taps: previews can't send
     * them.
     */
    fun views(context: Context, data: WidgetData, heightDp: Int): RemoteViews =
        WidgetRenderer.build(
            context = context,
            data = data,
            options = WidgetOptions.forSize(WIDTH_DP, heightDp),
            clicks = null,
        )
}
