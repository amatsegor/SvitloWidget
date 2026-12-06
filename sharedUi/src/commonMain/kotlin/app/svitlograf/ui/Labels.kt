package app.svitlograf.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalLocale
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
import app.svitlograf.sharedui.resources.sb_checking
import app.svitlograf.sharedui.resources.sb_failed
import app.svitlograf.sharedui.resources.sb_group_found
import app.svitlograf.sharedui.resources.sb_group_label
import app.svitlograf.sharedui.resources.sb_group_many
import app.svitlograf.sharedui.resources.sb_group_other
import app.svitlograf.sharedui.resources.sb_group_same
import app.svitlograf.sharedui.resources.sb_group_unknown
import app.svitlograf.sharedui.resources.sb_hint
import app.svitlograf.sharedui.resources.sb_last_error
import app.svitlograf.sharedui.resources.sb_no_posts
import app.svitlograf.sharedui.resources.sb_now_off
import app.svitlograf.sharedui.resources.sb_now_on
import app.svitlograf.ui.component.ChannelGroup
import app.svitlograf.ui.component.ChannelStatus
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

/** The permissions card's subtitle: it names the platform whose settings the buttons open. */
expect val permissionsHint: StringResource

val AppPermission.label: StringResource
    get() = when (this) {
        AppPermission.NOTIFICATIONS -> Res.string.allow_notifications
        AppPermission.EXACT_ALARMS -> Res.string.allow_exact
        AppPermission.BATTERY_EXEMPTION -> Res.string.allow_background
    }

/** What the SvitloBot segment says, one fact per line. */
@Composable
fun ChannelStatus.text(): String = when (this) {
    ChannelStatus.NotSet -> stringResource(Res.string.sb_hint)
    ChannelStatus.Checking -> stringResource(Res.string.sb_checking)
    is ChannelStatus.Failed -> stringResource(Res.string.sb_failed, reason)
    is ChannelStatus.NoPosts -> stringResource(Res.string.sb_no_posts, title)
    is ChannelStatus.Known -> listOfNotNull(
        title,
        lastSwitch?.text(),
        schedule.text(),
        lastError?.let { error -> stringResource(Res.string.sb_last_error, error) },
    ).joinToString("\n")
}

/**
 * The in-app language where the platform's locale doesn't follow it (iOS); null follows
 * [LocalLocale], which is what Android's per-app language already changes.
 */
val LocalAppLanguage = compositionLocalOf<AppLanguage?> { null }

/** The language the app's texts are in: Ukrainian, or English for everything else. */
@Composable
fun textLanguage(): AppLanguage =
    LocalAppLanguage.current ?: AppLanguage.ofTexts(LocalLocale.current.language)

/** "Region, Group 2.1": the region in the app language. */
@Composable
fun ChannelGroup.label(): String {
    val language = textLanguage().tag

    return stringResource(Res.string.sb_group_label, regionName(language), group)
}

@Composable
private fun ChannelStatus.LastSwitch.text(): String {
    val label = if (on) Res.string.sb_now_on else Res.string.sb_now_off

    return stringResource(label, since)
}

@Composable
private fun ChannelStatus.Schedule.text(): String = when (this) {
    is ChannelStatus.Schedule.Same -> stringResource(Res.string.sb_group_same, group.label())
    is ChannelStatus.Schedule.Other -> stringResource(Res.string.sb_group_other, group.label())
    is ChannelStatus.Schedule.Found -> stringResource(Res.string.sb_group_found, group.label())
    is ChannelStatus.Schedule.Several -> stringResource(
        Res.string.sb_group_many,
        groups.map { group -> group.label() }.joinToString(", "),
    )
    ChannelStatus.Schedule.Unknown -> stringResource(Res.string.sb_group_unknown)
}
