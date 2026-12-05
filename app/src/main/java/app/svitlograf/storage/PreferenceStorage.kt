package app.svitlograf.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import app.svitlograf.model.Place
import org.json.JSONObject
import java.time.LocalDate

/**
 * Everything the app keeps in SharedPreferences: addresses, widget bindings, settings and
 * notification state.
 */
class PreferenceStorage private constructor(private val preferences: SharedPreferences) {
    companion object {
        const val NAME = "svitlograf"

        /** Reminder lead times the user can pick for [minutesBefore], minutes. */
        val MINUTES_BEFORE_CHOICES = listOf(5, 10, 15, 30, 60)
        const val DEFAULT_MINUTES_BEFORE = 15

        private const val PLACES = "places"
        private const val NEXT_PLACE_ID = "next_place_id"
        private const val SELECTED_PLACE = "selected_place"
        private const val LANGUAGE = "language"
        private const val WIDGET_PREFIX = "widget_"

        private const val FIRST_PLACE_ID = 1

        /** Read default for a widget binding that is missing; never a real place id. */
        private const val NO_PLACE = -1

        private val LEGACY_KEYS = listOf(
            "region",
            "group",
            "notify_changes",
            "notify_before",
            "emergency_seen",
            "last_reminded",
        )
    }

    init {
        migrate()
    }

    constructor(ctx: Context) : this(ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE))

    // Addresses

    val places: List<Place>
        get() = Place.listFromJson(preferences.getString(PLACES, null)).ifEmpty {
            // Unreadable or empty list: start over with one empty address rather than crash.
            listOf(appendPlace(emptyList(), name = ""))
        }

    var selectedPlace: Int
        get() = if (preferences.contains(SELECTED_PLACE)) {
            preferences.getInt(SELECTED_PLACE, FIRST_PLACE_ID)
        } else {
            places.firstOrNull()?.id ?: FIRST_PLACE_ID
        }
        set(value) = preferences.edit { putInt(SELECTED_PLACE, value) }

    // Settings and sync state

    /**
     * The language picked in the app before Android 13 ("uk", "en", or "" for the system one);
     * see LanguageManager.
     */
    var language: String
        get() = preferences.getString(LANGUAGE, "").orEmpty()
        set(value) = preferences.edit { putString(LANGUAGE, value) }

    /**
     * What the widget picker's generated previews were last published for (app version and
     * language, see WidgetPreviewPublisher); null before the first publication.
     */
    var widgetPreviewKey: String?
        get() = preferences.getString("preview_key", null)
        set(value) = preferences.edit { putString("preview_key", value) }

    var minutesBefore: Int
        get() = preferences.getInt("minutes_before", DEFAULT_MINUTES_BEFORE)
        set(value) = preferences.edit { putInt("minutes_before", value) }

    var fetchedAt: Long
        get() = preferences.getLong("fetched_at", 0)
        set(value) = preferences.edit { putLong("fetched_at", value) }

    var lastError: String?
        get() = preferences.getString("last_error", null)
        set(value) = preferences.edit { putString("last_error", value) }

    var etag: String?
        get() = preferences.getString("etag", null)
        set(value) = preferences.edit { putString("etag", value) }

    /**
     * Request codes of reminder alarms that may be pending, so removed places' alarms get
     * cancelled.
     */
    var reminderCodes: Set<Int>
        get() = preferences
            .getStringSet("reminder_codes", emptySet())!!
            .mapNotNull { it.toIntOrNull() }
            .toSet()
        set(value) = preferences.edit {
            putStringSet("reminder_codes", value.map { it.toString() }.toSet())
        }

    // App updates (GitHub build only)

    var updateCheckedAt: Long
        get() = preferences.getLong("update_checked_at", 0)
        set(value) = preferences.edit { putLong("update_checked_at", value) }

    var availableUpdate: String?
        get() = preferences.getString("update_available", null)
        set(value) = preferences.edit { putString("update_available", value) }

    var updateNotified: Int
        get() = preferences.getInt("update_notified", 0)
        set(value) = preferences.edit { putInt("update_notified", value) }

    fun place(id: Int): Place? = places.firstOrNull { it.id == id }

    fun addPlace(name: String = ""): Place = appendPlace(places, name)

    fun updatePlace(place: Place) = savePlaces(places.map { if (it.id == place.id) place else it })

    /**
     * Removes a place; widgets showing it fall back to the first remaining one. Keeps at least one
     * place.
     */
    fun deletePlace(id: Int) {
        val rest = places.filter { it.id != id }
        if (rest.isEmpty()) return

        preferences.edit {
            putString(PLACES, Place.listToJson(rest))
            widgetKeys().filter { preferences.getInt(it, NO_PLACE) == id }.forEach { remove(it) }
            if (selectedPlace == id) putInt(SELECTED_PLACE, rest.first().id)
        }
    }

    fun bindWidget(widgetId: Int, placeId: Int) =
        preferences.edit { putInt(widgetKey(widgetId), placeId) }

    fun unbindWidget(widgetId: Int) = preferences.edit { remove(widgetKey(widgetId)) }

    fun isBound(widgetId: Int) = preferences.contains(widgetKey(widgetId))

    /** The place a widget shows; unbound widgets (e.g. placed before 1.1) show the first place. */
    fun placeForWidget(widgetId: Int): Place? {
        val all = places
        val placeId = preferences.getInt(widgetKey(widgetId), NO_PLACE)

        return all.firstOrNull { it.id == placeId } ?: all.firstOrNull()
    }

    fun widgetsFor(placeId: Int): List<Int> = widgetKeys()
        .filter { preferences.getInt(it, NO_PLACE) == placeId }
        .mapNotNull { it.removePrefix(WIDGET_PREFIX).toIntOrNull() }

    fun recordFetch(newEtag: String?, nowMs: Long) = preferences.edit {
        putString("etag", newEtag)
        putLong("fetched_at", nowMs)
        putString("last_error", null)
    }

    fun recordNotModified(nowMs: Long) = preferences.edit {
        putLong("fetched_at", nowMs)
        putString("last_error", null)
    }

    fun lastReminded(scheduleKey: String): Long = preferences.getLong(remindedKey(scheduleKey), 0)

    fun setLastReminded(scheduleKey: String, startMs: Long) =
        preferences.edit { putLong(remindedKey(scheduleKey), startMs) }

    fun emergencySeen(region: String): Boolean = preferences.getBoolean(emergencyKey(region), false)

    fun setEmergencySeen(region: String, emergency: Boolean) =
        preferences.edit { putBoolean(emergencyKey(region), emergency) }

    /** Day signatures already announced for a schedule. */
    fun seen(region: String, group: String): Map<LocalDate, String>? = runCatching {
        val raw = preferences.getString(seenKey(region, group), null) ?: return null
        val json = JSONObject(raw)

        json.keys().asSequence().associate { LocalDate.parse(it) to json.getString(it) }
    }.getOrNull()

    fun setSeen(region: String, group: String, signatures: Map<LocalDate, String>) {
        val json = JSONObject()
        signatures.forEach { (date, signature) -> json.put(date.toString(), signature) }

        preferences.edit { putString(seenKey(region, group), json.toString()) }
    }

    private fun widgetKey(widgetId: Int) = "$WIDGET_PREFIX$widgetId"

    private fun widgetKeys() = preferences.all.keys.filter { it.startsWith(WIDGET_PREFIX) }

    private fun seenKey(region: String, group: String) = "seen_${region}_$group"

    private fun remindedKey(scheduleKey: String) = "reminded_$scheduleKey"

    private fun emergencyKey(region: String) = "emergency_$region"

    private fun savePlaces(places: List<Place>) =
        preferences.edit { putString(PLACES, Place.listToJson(places)) }

    /** Saves [existing] plus a new, unconfigured place that takes the next free id. */
    private fun appendPlace(existing: List<Place>, name: String): Place {
        val nextId = preferences.getInt(NEXT_PLACE_ID, FIRST_PLACE_ID)
        val place = Place(id = nextId, name = name, region = null, group = null)

        preferences.edit {
            putString(PLACES, Place.listToJson(existing + place))
            putInt(NEXT_PLACE_ID, nextId + 1)
        }

        return place
    }

    /** 1.0 kept a single region/group; turn it into the first place. Runs once. */
    private fun migrate() {
        if (preferences.contains(PLACES) || !preferences.contains("region")) return

        val first = Place(
            id = FIRST_PLACE_ID,
            name = "",
            region = preferences.getString("region", null),
            group = preferences.getString("group", null),
            notifyChanges = preferences.getBoolean("notify_changes", true),
            notifyBefore = preferences.getBoolean("notify_before", true),
        )

        preferences.edit {
            putString(PLACES, Place.listToJson(listOf(first)))
            putInt(NEXT_PLACE_ID, FIRST_PLACE_ID + 1)
            first.region?.let {
                putBoolean(emergencyKey(it), preferences.getBoolean("emergency_seen", false))
            }
            first.scheduleKey?.let {
                putLong(remindedKey(it), preferences.getLong("last_reminded", 0))
            }
            LEGACY_KEYS.forEach { remove(it) }
        }
    }
}
