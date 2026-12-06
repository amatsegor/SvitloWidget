package app.svitlograf.ui.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.svitlograf.apple.AppGroup
import app.svitlograf.localization.AppLanguage
import app.svitlograf.ui.LocalAppLanguage
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

/**
 * The in-app language for Compose: written to AppleLanguages, which Compose resources read, and
 * the content rebuilt on a change (so the scroll position resets on a language switch).
 */
internal object AppLocale {
    var tag: String? by mutableStateOf(AppGroup.prefs.language.ifEmpty { null })
        private set

    fun select(language: AppLanguage) {
        if (language.tag.isEmpty()) {
            NSUserDefaults.standardUserDefaults.removeObjectForKey(APPLE_LANGUAGES)
        } else {
            NSUserDefaults.standardUserDefaults.setObject(listOf(language.tag), APPLE_LANGUAGES)
        }

        tag = language.tag.ifEmpty { null }
    }

    private const val APPLE_LANGUAGES = "AppleLanguages"
}

/**
 * Rebuilds [content] when the language changes and always provides [LocalAppLanguage] (the system
 * one for "System"), so what reads the language (region names) switches at once, not at the next
 * launch.
 */
@Composable
internal fun AppLocaleContent(content: @Composable () -> Unit) = key(AppLocale.tag) {
    val language = AppLanguage.ofTexts(AppLocale.tag ?: systemLanguageCode())

    CompositionLocalProvider(LocalAppLanguage provides language, content = content)
}

/** The language code Compose resources resolve to once `AppleLanguages` is removed. */
private fun systemLanguageCode(): String =
    (NSLocale.preferredLanguages.firstOrNull() as? String)?.substringBefore('-').orEmpty()
