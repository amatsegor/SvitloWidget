package app.svitlograf.ui.main

import app.svitlograf.apple.AppGroup
import app.svitlograf.ui.system.AppPermission
import kotlinx.coroutines.flow.Flow

/** [MainHost] on iOS: the screen's effects and system screens go to the Swift [AppShell]. */
internal class IosMainHost(private val shell: AppShell, private val inbox: AppInbox) : MainHost {
    override val channelLinks: Flow<String>
        get() = inbox.channelLinks

    override fun createViewModel(): MainViewModel =
        MainViewModel(
            AppGroup.prefs,
            AppGroup.feedStorage,
            IosMainPlatform(shell),
            AppGroup.channelChecker,
        ).also { inbox.viewModel = it }

    override fun handle(effect: MainEffect) = when (effect) {
        MainEffect.BadChannelLink -> shell.showBadChannelLink()
        // App updates are off on iOS, so the other effects never come.
        MainEffect.UpToDate,
        MainEffect.AskInstallPermission,
        is MainEffect.UpdateFailed,
        is MainEffect.Install -> Unit
    }

    override fun pinWidget(placeId: Int) = shell.showAddWidgetHelp()

    override fun allow(permission: AppPermission) = when (permission) {
        AppPermission.NOTIFICATIONS -> shell.openNotificationSettings()
        AppPermission.EXACT_ALARMS,
        AppPermission.BATTERY_EXEMPTION -> Unit
    }

    override fun openPrivacy() = shell.openPrivacy()

    override fun openMap() = shell.openMap()
}
