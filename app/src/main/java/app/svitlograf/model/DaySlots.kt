package app.svitlograf.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoField

/** One day of a group's schedule: off[slot] == true means no power in that half-hour slot. */
class DaySlots(val date: LocalDate, val off: BooleanArray) {
    companion object {
        const val SLOTS = 48
        const val SLOT_MINUTES = 30

        fun slotIndex(time: LocalDateTime): Int = time.get(ChronoField.MINUTE_OF_DAY) / SLOT_MINUTES

        fun slotStart(date: LocalDate, slot: Int): LocalDateTime =
            date.atStartOfDay().plusMinutes(slot.toLong() * SLOT_MINUTES)
    }

    /** "0101…" over all slots; equal signatures mean an unchanged day. */
    val signature: String by lazy {
        CharArray(off.size) { slot -> if (off[slot]) '1' else '0' }.concatToString()
    }
}
