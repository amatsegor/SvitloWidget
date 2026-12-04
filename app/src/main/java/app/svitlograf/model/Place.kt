package app.svitlograf.model

import android.content.Context
import app.svitlograf.R
import org.json.JSONArray
import org.json.JSONObject

/** One address the user follows: a region + outage group, shown by one or more widgets. */
data class Place(
    val id: Int,
    val name: String,
    val region: String?,
    val group: String?,
    val notifyChanges: Boolean = true,
    val notifyBefore: Boolean = true,
) {
    companion object {
        const val MAX = 6

        /** Longest name the user can give a place, characters. */
        const val MAX_NAME_LENGTH = 24

        fun fromJson(json: JSONObject) = Place(
            id = json.getInt("id"),
            name = json.optString("name", ""),
            region = json.optString("region").takeIf { !json.isNull("region") && it.isNotEmpty() },
            group = json.optString("group").takeIf { !json.isNull("group") && it.isNotEmpty() },
            notifyChanges = json.optBoolean("notifyChanges", true),
            notifyBefore = json.optBoolean("notifyBefore", true),
        )

        fun listToJson(places: List<Place>): String = JSONArray()
            .apply { places.forEach { put(it.toJson()) } }
            .toString()

        fun listFromJson(raw: String?): List<Place> = runCatching {
            val array = JSONArray(raw ?: return emptyList())
            (0 until array.length()).map { fromJson(array.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }

    val configured: Boolean get() = region != null && group != null

    /** Places sharing region and group get one set of notifications and reminders. */
    val scheduleKey: String? get() = if (configured) "${region}_$group" else null

    fun displayName(ctx: Context): String =
        name.ifBlank { ctx.getString(R.string.place_default, id) }

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("region", region ?: JSONObject.NULL)
        .put("group", group ?: JSONObject.NULL)
        .put("notifyChanges", notifyChanges)
        .put("notifyBefore", notifyBefore)
}
