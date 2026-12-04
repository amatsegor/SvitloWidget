package app.svitlograf.schedule

import android.content.Context
import app.svitlograf.R
import app.svitlograf.localization.locale
import app.svitlograf.localization.localized
import app.svitlograf.model.DaySlots
import app.svitlograf.schedule.ScheduleCalculator.KYIV
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object ScheduleFormatter {
    /** "14:30"; the midnight that ends [day] is "24:00". */
    fun time(moment: LocalDateTime, day: LocalDate): String {
        val endOfDay = moment.toLocalDate() != day && moment.hour == 0 && moment.minute == 0

        return if (endOfDay) END_OF_DAY else moment.format(TIME_FORMAT)
    }

    /** "01.11 14:26": day, month and time, as in "Updated …". */
    fun dateTime(moment: LocalDateTime): String = moment.format(DATE_TIME_FORMAT)

    /**
     * "03:30–10:30, 14:00–18:00"; no outages → null so callers can pick the "no outages" wording.
     */
    fun formatDay(day: DaySlots): String? {
        val outages = ScheduleCalculator.intervals(listOf(day))
        if (outages.isEmpty()) return null

        return outages.joinToString(", ") {
            "${time(it.start, day.date)}–${time(it.end, day.date)}"
        }
    }

    fun dayLabel(
        context: Context,
        date: LocalDate,
        today: LocalDate = LocalDateTime.now(KYIV).toLocalDate(),
    ): String {
        val ctx = context.localized()
        val format = DateTimeFormatter.ofPattern("d MMMM", ctx.locale())

        return when (date) {
            today -> ctx.getString(R.string.day_today)
            today.plusDays(1) -> ctx.getString(R.string.day_tomorrow, date.format(format))
            else -> date.format(format)
        }
    }

    fun describe(ctx: Context, day: DaySlots?): String =
        day?.let { formatDay(it) } ?: ctx.localized().getString(R.string.no_outages)

    /**
     * java.time has no "24:00", but an outage running until midnight reads better as ending at
     * 24:00 than at 00:00.
     */
    private const val END_OF_DAY = "24:00"

    private val TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
    private val DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM HH:mm", Locale.US)
}
