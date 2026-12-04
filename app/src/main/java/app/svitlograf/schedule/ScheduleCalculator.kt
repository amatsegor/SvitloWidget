package app.svitlograf.schedule

import app.svitlograf.model.DaySlots
import app.svitlograf.model.Interval
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId

/** Schedule math. All of it runs on Kyiv wall-clock time. */
object ScheduleCalculator {
    val KYIV: ZoneId = ZoneId.of("Europe/Kiev")

    /** Real time between two Kyiv wall-clock moments, correct across the DST switch. */
    fun millisBetween(from: LocalDateTime, to: LocalDateTime): Long =
        Duration.between(from.atZone(KYIV), to.atZone(KYIV)).toMillis()

    /** Outage intervals, merged across midnight when consecutive days touch. */
    fun intervals(days: List<DaySlots>): List<Interval> {
        val outages = mutableListOf<Interval>()
        var previousDay: DaySlots? = null

        for (day in days) {
            val followsPreviousDay = previousDay != null && day.date == previousDay.date.plusDays(1)

            for (outage in dayOutages(day)) {
                val last = outages.lastOrNull()
                // An outage from midnight continues yesterday's one that ran until midnight.
                if (last != null && followsPreviousDay && last.end == outage.start) {
                    outages[outages.lastIndex] = Interval(last.start, outage.end)
                } else {
                    outages += outage
                }
            }

            previousDay = day
        }

        return outages
    }

    /** One interval per run of consecutive off slots. */
    private fun dayOutages(day: DaySlots): List<Interval> {
        val outages = mutableListOf<Interval>()
        var slot = 0

        while (slot < DaySlots.SLOTS) {
            if (day.off[slot]) {
                val end = (slot until DaySlots.SLOTS).firstOrNull { !day.off[it] } ?: DaySlots.SLOTS
                outages += Interval(
                    DaySlots.slotStart(day.date, slot),
                    DaySlots.slotStart(day.date, end),
                )
                slot = end
            } else {
                slot++
            }
        }

        return outages
    }
}
