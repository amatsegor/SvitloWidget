package app.svitlograf.localization

import androidx.annotation.StringRes
import app.svitlograf.R
import java.util.Locale

/**
 * A language the user can pick in the app, in picker order; [tag] is what gets stored ("" follows
 * the system).
 */
enum class AppLanguage(val tag: String, @param:StringRes val label: Int) {
    SYSTEM("", R.string.lang_system),
    UKRAINIAN("uk", R.string.lang_uk),
    ENGLISH("en", R.string.lang_en),
    ;

    companion object {
        /** The language stored as [tag]; a tag the app has no texts for follows the system. */
        fun fromTag(tag: String): AppLanguage = entries.firstOrNull { it.tag == tag } ?: SYSTEM

        /**
         * The language the app's texts are shown in for [locale]: Ukrainian, or English for
         * everything else.
         */
        fun ofTexts(locale: Locale): AppLanguage =
            if (locale.language == UKRAINIAN.tag) UKRAINIAN else ENGLISH
    }
}
