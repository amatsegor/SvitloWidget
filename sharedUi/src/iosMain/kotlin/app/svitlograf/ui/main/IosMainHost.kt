package app.svitlograf.ui.main

import app.svitlograf.apple.AppGroup
import app.svitlograf.model.WidgetSizeClass
import app.svitlograf.ui.system.AppPermission
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** [MainHost] on iOS: the screen's effects and system screens go to the Swift [AppShell]. */
internal class IosMainHost(private val shell: AppShell, private val inbox: AppInbox) : MainHost {
    override val channelLinks: Flow<String>
        get() = inbox.channelLinks

    override val shortcuts: Flow<AppShortcut> = emptyFlow()

    override val usesSnackbars: Boolean = false

    override fun createViewModel(): MainViewModel =
        MainViewModel(
            AppGroup.prefs,
            AppGroup.feedStorage,
            IosMainPlatform(shell),
            AppGroup.channelChecker,
        ).also { inbox.viewModel = it }

    override fun handle(effect: MainEffect) = when (effect) {
        MainEffect.BadChannelLink -> shell.showBadChannelLink()
        // App updates and the live countdown are off on iOS, so the other effects never come.
        MainEffect.UpToDate,
        MainEffect.AskInstallPermission,
        MainEffect.OpenPromotionSettings,
        is MainEffect.UpdateFailed,
        is MainEffect.Install -> Unit
    }

    /** iOS has no pinning: the help says how to add the widget, so this never fails. */
    override fun pinWidget(placeId: Int, size: WidgetSizeClass?, lookIndex: Int?): Boolean {
        shell.showAddWidgetHelp()

        return true
    }

    override fun allow(permission: AppPermission) = when (permission) {
        AppPermission.NOTIFICATIONS -> shell.openNotificationSettings()
        AppPermission.EXACT_ALARMS,
        AppPermission.BATTERY_EXEMPTION -> Unit
    }

    override fun openPrivacy() = shell.openPrivacy()

    override fun openMap() = shell.openMap()
}
