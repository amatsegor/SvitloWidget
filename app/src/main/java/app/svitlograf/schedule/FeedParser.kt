package app.svitlograf.schedule

import app.svitlograf.model.DaySlots
import app.svitlograf.model.Feed
import app.svitlograf.model.Region
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Parses the source feed: `regions[].schedule[group][date]["HH:MM"]`, where 1 means power on. */
object FeedParser {
    fun parse(json: String): Feed {
        val regions = JSONObject(json).getJSONArray("regions")

        return Feed((0 until regions.length()).map { parseRegion(regions.getJSONObject(it)) })
    }

    private const val POWER_ON = 1

    private val SLOT_KEY_FORMAT = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

    /** "00:00", "00:30" … "23:30": the feed's key for each slot. */
    private val slotKeys = Array(DaySlots.SLOTS) { slot ->
        LocalTime.MIDNIGHT
            .plusMinutes(slot.toLong() * DaySlots.SLOT_MINUTES)
            .format(SLOT_KEY_FORMAT)
    }

    private fun parseRegion(json: JSONObject): Region {
        val id = json.optString("cpu")
        val schedule = json.optJSONObject("schedule") ?: JSONObject()
        val groups = schedule
            .keys()
            .asSequence()
            .mapNotNull { group -> schedule.optJSONObject(group)?.let { group to parseDays(it) } }
            .toMap()

        return Region(
            id = id,
            nameUk = json.optString("name_ua", id),
            nameEn = json.optString("name_en", id),
            emergency = json.optBoolean("emergency", false),
            groups = groups,
        )
    }

    private fun parseDays(byDate: JSONObject): List<DaySlots> =
        byDate
            .keys()
            .asSequence()
            .mapNotNull { key ->
                val date = runCatching { LocalDate.parse(key) }.getOrNull()
                val slots = byDate.optJSONObject(key)

                if (date == null || slots == null) null
                else DaySlots(
                    date,
                    BooleanArray(DaySlots.SLOTS) { slot ->
                        slots.optInt(slotKeys[slot], POWER_ON) != POWER_ON
                    },
                )
            }
            .sortedBy { it.date }
            .toList()
}
