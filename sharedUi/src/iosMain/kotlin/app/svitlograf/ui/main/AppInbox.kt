package app.svitlograf.ui.main

import app.svitlograf.apple.AppGroup
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/** Events Swift hands to the screen: channel links from the map, widget taps, refreshes. */
class AppInbox {
    internal val channelLinks: Flow<String>
        get() = links.receiveAsFlow()

    internal var viewModel: MainViewModel? = null

    fun channelLink(text: String) {
        links.trySend(text)
    }

    /** Selects the address a notification or widget opened; unknown ones are ignored. */
    fun openPlace(placeId: Int) {
        if (AppGroup.prefs.place(placeId) == null) return

        viewModel?.selectPlace(placeId) ?: run { AppGroup.prefs.selectedPlace = placeId }
    }

    fun refresh() {
        viewModel?.refresh()
    }

    private val links = Channel<String>(Channel.UNLIMITED)
}
