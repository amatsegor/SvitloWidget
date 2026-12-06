package app.svitlograf.ui.main

import androidx.compose.runtime.staticCompositionLocalOf

/** What only the Swift app can do: notifications, widgets, sync, and native screens. */
interface AppShell {
    val notificationsAllowed: Boolean

    fun requestNotifications(onResult: () -> Unit)

    fun openNotificationSettings()

    fun syncNow()

    fun reloadWidgets()

    fun rescheduleReminders()

    fun languageChanged()

    fun openMap()

    fun openPrivacy()

    fun showAddWidgetHelp()

    fun showBadChannelLink()
}

val LocalAppShell = staticCompositionLocalOf<AppShell> {
    error("MainViewController provides the shell")
}
