package app.svitlograf.model

import org.json.JSONObject

/** One published app version from the update feed (`latest.json`). */
data class Release(
    val versionCode: Int,
    val versionName: String,
    val file: String,
    val bytes: Long,
    val sha256: String,
    val notes: Map<String, String>,
) {
    companion object {
        fun parse(json: String): Release {
            val root = JSONObject(json)
            val file = root.getString("file")
            require(file.matches(APK_FILE_NAME)) { "bad file name" }

            val notes = root.optJSONObject("notes")
            return Release(
                versionCode = root.getInt("versionCode"),
                versionName = root.getString("versionName"),
                file = file,
                bytes = root.getLong("bytes"),
                sha256 = root.getString("sha256").lowercase(),
                notes = notes
                    ?.keys()
                    ?.asSequence()
                    ?.associateWith { notes.getString(it) }
                    .orEmpty(),
            )
        }

        /**
         * A plain file name, so a tampered feed can't point the download outside the updates
         * directory.
         */
        private val APK_FILE_NAME = Regex("[A-Za-z0-9._-]+\\.apk")
    }

    fun notes(language: String): String? = notes[language] ?: notes["en"]

    fun toJson(): String = JSONObject()
        .put("versionCode", versionCode)
        .put("versionName", versionName)
        .put("file", file)
        .put("bytes", bytes)
        .put("sha256", sha256)
        .put("notes", JSONObject(notes))
        .toString()
}
