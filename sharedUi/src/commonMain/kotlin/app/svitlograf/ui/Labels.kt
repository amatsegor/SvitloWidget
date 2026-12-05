package app.svitlograf.ui

import androidx.compose.runtime.Composable
import app.svitlograf.localization.AppLanguage
import app.svitlograf.model.Place
import app.svitlograf.sharedui.resources.Res
import app.svitlograf.sharedui.resources.allow_background
import app.svitlograf.sharedui.resources.allow_exact
import app.svitlograf.sharedui.resources.allow_notifications
import app.svitlograf.sharedui.resources.lang_en
import app.svitlograf.sharedui.resources.lang_system
import app.svitlograf.sharedui.resources.lang_uk
import app.svitlograf.sharedui.resources.place_default
import app.svitlograf.ui.system.AppPermission
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The place's name, or "Address N" while it has none. Reads the string in composition, so it
 * follows the in-app language switch, which the activity applies as a configuration change
 * without recreating.
 */
@Composable
fun Place.label(): String = name.ifBlank { stringResource(Res.string.place_default, id) }

val AppLanguage.label: StringResource
    get() = when (this) {
        AppLanguage.SYSTEM -> Res.string.lang_system
        AppLanguage.UKRAINIAN -> Res.string.lang_uk
        AppLanguage.ENGLISH -> Res.string.lang_en
    }

val AppPermission.label: StringResource
    get() = when (this) {
        AppPermission.NOTIFICATIONS -> Res.string.allow_notifications
        AppPermission.EXACT_ALARMS -> Res.string.allow_exact
        AppPermission.BATTERY_EXEMPTION -> Res.string.allow_background
    }
