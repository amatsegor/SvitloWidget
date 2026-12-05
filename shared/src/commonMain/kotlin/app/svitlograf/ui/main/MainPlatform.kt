package app.svitlograf.ui.main

import app.svitlograf.localization.AppLanguage
import app.svitlograf.model.Release

/** What [MainViewModel] needs from the platform: system state, background work and app updates. */
interface MainPlatform {
    /** "1.2.1" */
    val appVersion: String

    /** The language picked in the app by tag: "uk", "en", or "" for the system one. */
    val languageTag: String

    val notificationsAllowed: Boolean

    val canScheduleExactAlarms: Boolean

    val ignoresBatteryOptimizations: Boolean

    val updatesEnabled: Boolean

    fun selectLanguage(language: AppLanguage)

    fun syncNow()

    fun updateWidgets()

    fun rescheduleAlarms()

    // App updates: blocking network and disk calls, which the ViewModel runs on Dispatchers.IO

    fun availableUpdate(): Release?

    fun updateCheckDue(): Boolean

    fun checkForUpdate(): Release?

    fun canInstallUpdates(): Boolean

    /** Downloads and verifies [release]; returns the APK's path. */
    fun downloadUpdate(release: Release, onProgress: (Float) -> Unit): String
}
