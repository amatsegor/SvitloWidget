package app.svitlograf.ui.preview

import app.svitlograf.localization.AppLanguage
import app.svitlograf.model.Region
import app.svitlograf.schedule.ScheduleCalculator.KYIV
import app.svitlograf.ui.preview.PreviewFakes.day
import app.svitlograf.ui.preview.PreviewFakes.now
import app.svitlograf.widget.WidgetData

/** What the widget previews render: a home address with today's and tomorrow's outages. */
object WidgetDataFakes {
    /** How long ago the fakes' schedule was fetched, minutes. */
    private const val FETCHED_MINUTES_AGO = 12L

    /** Group 2.1 only; off 08:00–12:00 and 16:00–20:00 today, 06:00–10:00 tomorrow. */
    val region: Region = PreviewFakes.odesaRegion(
        groups = mapOf(
            "2.1" to listOf(
                day(now.toLocalDate(), 16 until 24, 32 until 40),
                day(now.toLocalDate().plusDays(1), 12 until 20),
            ),
        ),
    )

    val configured = home(region)

    /** Off now (12:00–16:00), then four more outages today and tomorrow. */
    val outageNow = home(
        region = PreviewFakes.odesaRegion(
            groups = mapOf(
                "2.1" to listOf(
                    day(now.toLocalDate(), 24 until 32, 40 until 44),
                    day(now.toLocalDate().plusDays(1), 4 until 12, 20 until 28, 36 until 44),
                ),
            ),
        ),
    )

    /** One more outage today (16:00–20:00); tomorrow's schedule isn't published yet. */
    val tomorrowUnknown = home(
        region = PreviewFakes.odesaRegion(
            groups = mapOf("2.1" to listOf(day(now.toLocalDate(), 32 until 40))),
        ),
    )

    /** [configured] while the region runs emergency outages instead of its schedule. */
    val emergency = home(
        region = Region(
            id = region.id,
            nameUk = region.nameUk,
            nameEn = region.nameEn,
            emergency = true,
            groups = region.groups,
        ),
    )

    val notSet = WidgetData(
        place = PreviewFakes.notSetPlace,
        region = null,
        manyPlaces = false,
        fetchedAt = 0,
        language = AppLanguage.SYSTEM,
        now = now,
    )

    /** The home address in [region], fetched [FETCHED_MINUTES_AGO] minutes ago. */
    private fun home(region: Region) = WidgetData(
        place = PreviewFakes.homePlace,
        region = region,
        manyPlaces = false,
        fetchedAt = now.minusMinutes(FETCHED_MINUTES_AGO).atZone(KYIV).toInstant().toEpochMilli(),
        language = AppLanguage.SYSTEM,
        now = now,
    )
}
