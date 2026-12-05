package app.svitlograf.ui.main

import app.svitlograf.ui.system.AppPermission
import kotlinx.coroutines.flow.Flow

/** What the main screen needs from the app around it. */
interface MainHost {
    /** Channel links from outside the screen: picked on the SvitloBot map or shared to the app. */
    val channelLinks: Flow<String>

    fun createViewModel(): MainViewModel

    /** Carries out what the ViewModel can't do itself: messages and the APK installer. */
    fun handle(effect: MainEffect)

    fun pinWidget(placeId: Int)

    /** Opens the system screen that grants [permission]. */
    fun allow(permission: AppPermission)

    fun openPrivacy()

    /** Opens the SvitloBot map, where the user picks a channel for the selected address. */
    fun openMap()
}
