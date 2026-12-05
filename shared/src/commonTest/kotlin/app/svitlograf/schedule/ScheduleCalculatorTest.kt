package app.svitlograf.schedule

import app.svitlograf.model.DaySlots
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

class ScheduleCalculatorTest {
    private companion object {
        const val HOUR_MS = 3_600_000L
    }

    @Test fun millisBetweenCountsTheDstGap() {
        val from = LocalDateTime(2026, 3, 29, 2, 0)
        val to = LocalDateTime(2026, 3, 29, 5, 0)

        assertEquals(2 * HOUR_MS, ScheduleCalculator.millisBetween(from, to))
    }

    @Test fun millisBetweenCountsTheRepeatedHour() {
        val from = LocalDateTime(2026, 10, 25, 2, 0)
        val to = LocalDateTime(2026, 10, 25, 5, 0)

        assertEquals(4 * HOUR_MS, ScheduleCalculator.millisBetween(from, to))
    }

    @Test fun slotAfterTheLastOneStartsTheNextDay() {
        val start = DaySlots.slotStart(LocalDate(2026, 11, 4), DaySlots.SLOTS)

        assertEquals(LocalDateTime(2026, 11, 5, 0, 0), start)
    }

    @Test fun slotIndexAndStartAgree() {
        val start = DaySlots.slotStart(LocalDate(2026, 11, 4), slot = 29)

        assertEquals(LocalDateTime(2026, 11, 4, 14, 30), start)
        assertEquals(29, DaySlots.slotIndex(start))
    }

    @Test fun epochMillisRoundTrips() {
        val kyivTime = LocalDateTime(2026, 11, 4, 13, 22)

        val epochMs = ScheduleCalculator.epochMillis(kyivTime)

        assertEquals(kyivTime, ScheduleCalculator.fromEpochMillis(epochMs))
    }

    @Test fun outageUntilMidnightPrintsAsTwentyFourHundred() {
        val day = LocalDate(2026, 11, 4)
        val off = BooleanArray(DaySlots.SLOTS) { it >= 44 }

        assertEquals("22:00–24:00", ScheduleFormatter.formatDay(DaySlots(day, off)))
    }

    @Test fun dayWithoutOutagesFormatsAsNull() {
        val day = DaySlots(LocalDate(2026, 11, 4), BooleanArray(DaySlots.SLOTS))

        assertNull(ScheduleFormatter.formatDay(day))
    }

    @Test fun dateTimeIsDayMonthAndTime() {
        val moment = LocalDateTime(2025, 11, 1, 14, 26)

        assertEquals("01.11 14:26", ScheduleFormatter.dateTime(moment))
    }
}
