package app.svitlograf.ui.main

import app.svitlograf.localization.AppLanguage
import app.svitlograf.ui.system.AppPermission

/** Routes screen actions to the view model, or to the host for what needs the system. */
class MainActionRouter(
    private val viewModel: MainViewModel,
    private val host: MainHost,
) : MainActions {
    override fun selectPlace(placeId: Int) = viewModel.selectPlace(placeId)
    override fun addPlace() = viewModel.addPlace()
    override fun rename(placeId: Int, text: String) = viewModel.rename(placeId, text)
    override fun setRegion(regionId: String) = viewModel.setRegion(regionId)
    override fun setGroup(group: String?) = viewModel.setGroup(group)
    override fun addWidget() = host.pinWidget(viewModel.state.value.place.id)
    override fun deletePlace(placeId: Int) = viewModel.deletePlace(placeId)
    override fun attachChannel(text: String) = viewModel.attachChannel(text)
    override fun checkChannel(text: String) = viewModel.checkChannel(text)
    override fun pickChannelOnMap() = host.openMap()
    override fun removeChannel() = viewModel.removeChannel()

    override fun setNotifyChanges(enabled: Boolean) = viewModel.setNotifyChanges(enabled)
    override fun setNotifyBefore(enabled: Boolean) = viewModel.setNotifyBefore(enabled)
    override fun setReminderMinutes(minutes: Int) = viewModel.setReminderMinutes(minutes)
    override fun setLanguage(language: AppLanguage) = viewModel.setLanguage(language)
    override fun allow(permission: AppPermission) = host.allow(permission)

    override fun refreshNow() = viewModel.refreshNow()
    override fun checkUpdates() = viewModel.checkUpdates(manual = true)
    override fun startUpdate() = viewModel.startUpdate()
    override fun openPrivacy() = host.openPrivacy()
}
