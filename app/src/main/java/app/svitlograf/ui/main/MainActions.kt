package app.svitlograf.ui.main

import app.svitlograf.localization.AppLanguage
import app.svitlograf.ui.component.PlaceEditorActions
import app.svitlograf.ui.system.AppPermission

/**
 * Everything the main screen can do, the addresses and the selected one's settings included;
 * every member is a no-op by default, so previews override none.
 */
interface MainActions : PlaceEditorActions {
    // Settings
    fun setReminderMinutes(minutes: Int) {}
    fun setLanguage(language: AppLanguage) {}
    /** Opens the system screen that grants [permission]. */
    fun allow(permission: AppPermission) {}

    // Sync and app updates
    fun refreshNow() {}
    fun checkUpdates() {}
    fun startUpdate() {}
    fun openPrivacy() {}
}
