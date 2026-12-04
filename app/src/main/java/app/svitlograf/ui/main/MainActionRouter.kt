package app.svitlograf.ui.main

import android.app.Activity
import app.svitlograf.localization.AppLanguage
import app.svitlograf.ui.system.AppPermission
import app.svitlograf.ui.system.openExactAlarmSettings
import app.svitlograf.ui.system.openNotificationSettings
import app.svitlograf.ui.system.openPrivacy
import app.svitlograf.ui.system.pinWidget
import app.svitlograf.ui.system.requestBatteryExemption

/** Routes screen actions to the view model, or to system screens that need the activity. */
class MainActionRouter(
    private val viewModel: MainViewModel,
    private val activity: Activity,
) : MainActions {
    override fun selectPlace(placeId: Int) = viewModel.selectPlace(placeId)
    override fun addPlace() = viewModel.addPlace()
    override fun rename(placeId: Int, text: String) = viewModel.rename(placeId, text)
    override fun setRegion(regionId: String) = viewModel.setRegion(regionId)
    override fun setGroup(group: String?) = viewModel.setGroup(group)
    override fun addWidget() = activity.pinWidget(viewModel.state.value.place.id)
    override fun deletePlace(placeId: Int) = viewModel.deletePlace(placeId)

    override fun setNotifyChanges(enabled: Boolean) = viewModel.setNotifyChanges(enabled)
    override fun setNotifyBefore(enabled: Boolean) = viewModel.setNotifyBefore(enabled)
    override fun setReminderMinutes(minutes: Int) = viewModel.setReminderMinutes(minutes)
    override fun setLanguage(language: AppLanguage) = viewModel.setLanguage(language)
    override fun allow(permission: AppPermission) = when (permission) {
        AppPermission.NOTIFICATIONS -> activity.openNotificationSettings()
        AppPermission.EXACT_ALARMS -> activity.openExactAlarmSettings()
        AppPermission.BATTERY_EXEMPTION -> activity.requestBatteryExemption()
    }

    override fun refreshNow() = viewModel.refreshNow()
    override fun checkUpdates() = viewModel.checkUpdates(manual = true)
    override fun startUpdate() = viewModel.startUpdate()
    override fun openPrivacy() = activity.openPrivacy()
}
