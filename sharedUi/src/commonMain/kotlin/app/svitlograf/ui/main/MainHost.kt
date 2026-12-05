package app.svitlograf.ui.main

import app.svitlograf.ui.system.AppPermission

/** What the main screen needs from the app around it. */
interface MainHost {
    fun createViewModel(): MainViewModel

    /** Carries out what the ViewModel can't do itself: messages and the APK installer. */
    fun handle(effect: MainEffect)

    fun pinWidget(placeId: Int)

    /** Opens the system screen that grants [permission]. */
    fun allow(permission: AppPermission)

    fun openPrivacy()
}
