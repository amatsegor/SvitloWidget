package app.svitlograf.ui.preview

import app.svitlograf.localization.AppLanguage
import app.svitlograf.model.DaySlots
import app.svitlograf.model.Place
import app.svitlograf.model.Region
import app.svitlograf.model.Release
import app.svitlograf.schedule.ScheduleCalculator
import app.svitlograf.schedule.ScheduleFormatter
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.plus

/** Realistic domain data shared by the @Previews: Odesa addresses seen on 1 Nov 2025, 14:26. */
object PreviewFakes {
    const val APP_VERSION = "1.2.1"

    const val FETCH_ERROR = "Unable to resolve host \"svitlograf.app\""

    /** The reminder lead time picked, minutes: the app's default. */
    const val REMINDER_MINUTES = 15

    val now: LocalDateTime = LocalDateTime(year = 2025, month = 11, day = 1, hour = 14, minute = 26)

    /** [now] as epoch ms, the moment the schedule was last fetched. */
    val fetchedAtMillis: Long = ScheduleCalculator.epochMillis(now)

    /** [now] as the footer shows it, "01.11 14:26". */
    val fetchedAt: String = ScheduleFormatter.dateTime(now)

    /** The day after [now]. */
    val tomorrow: LocalDate = now.date.plus(1, DateTimeUnit.DAY)

    /** Outages 04:00–08:00 and 16:00–20:00 today and tomorrow. */
    val days: List<DaySlots> = listOf(
        day(now.date, 8 until 16, 32 until 40),
        day(tomorrow, 8 until 16, 32 until 40),
    )

    val region: Region = odesaRegion(
        groups = mapOf(
            "1.1" to days,
            "2.1" to days,
            "2.2" to days,
            "2.3" to days,
            "2.4" to days,
            "2.5" to days,
            "2.6" to days,
            "2.7" to days
        ),
    )

    val regions: List<Region> = listOf(
        region,
        Region(
            id = "kyivska-oblast",
            nameUk = "Київська область",
            nameEn = "Kyiv Region",
            emergency = false,
            groups = emptyMap(),
        ),
        Region(
            id = "lvivska-oblast",
            nameUk = "Львівська область",
            nameEn = "Lviv Region",
            emergency = false,
            groups = emptyMap(),
        ),
    )

    /** Every outage group of a region: six queues of two subqueues, "1.1" to "6.2". */
    val groups: List<String> = (1..6).flatMap { queue -> listOf("$queue.1", "$queue.2") }

    val unnamedPlace = Place(id = 1, name = "", region = "odeska-oblast", group = "2.1")

    val homePlace = Place(id = 1, name = "Дім", region = "odeska-oblast", group = "2.1")

    val workPlace = Place(id = 2, name = "Робота", region = "odeska-oblast", group = "1.1")

    val cottagePlace = Place(id = 3, name = "Дача", region = "kyivska-oblast", group = "4.2")

    /** A named address whose region and group are not chosen yet. */
    val momPlace = Place(id = 3, name = "Мама", region = null, group = null)

    /** An address just added: no name, region or group yet. */
    val notSetPlace = Place(id = 3, name = "", region = null, group = null)

    val places: List<Place> = listOf(unnamedPlace, workPlace, cottagePlace)

    /** As many addresses as the app allows, so no more can be added. */
    val fullPlaces: List<Place> = (1..Place.MAX).map { id -> unnamedPlace.copy(id = id) }

    val placeNames: List<String> = listOf(homePlace.name, workPlace.name, momPlace.name)

    /** Reminder lead times to pick from, minutes, as the app offers them. */
    val reminderChoices: List<Int> = listOf(5, 10, 15, 30, 60)

    val languages: List<AppLanguage> = AppLanguage.entries

    val release = Release(
        versionCode = 13,
        versionName = "1.3.0",
        file = "svitlograf-1.3.0.apk",
        bytes = 4_200_000,
        sha256 = "00",
        notes = mapOf(
            "en" to "Reminders for every address and a clearer widget.",
            "uk" to "Нагадування для кожної адреси та зрозуміліший віджет.",
        ),
    )

    /** A day of [DaySlots] with power off in the [outages] slot ranges. */
    fun day(date: LocalDate, vararg outages: IntRange): DaySlots =
        DaySlots(date, BooleanArray(DaySlots.SLOTS) { slot -> outages.any { slot in it } })

    /** The Odesa region with the given outage [groups]. */
    fun odesaRegion(groups: Map<String, List<DaySlots>>): Region = Region(
        id = "odeska-oblast",
        nameUk = "Одеська область",
        nameEn = "Odesa Region",
        emergency = false,
        groups = groups,
    )
}
