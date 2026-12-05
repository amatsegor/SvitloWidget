package app.svitlograf.ui.main

import androidx.appcompat.app.AppCompatActivity
import app.svitlograf.storage.FeedStorage
import app.svitlograf.storage.PreferenceStorage
import app.svitlograf.ui.system.AppPermission
import app.svitlograf.ui.system.openExactAlarmSettings
import app.svitlograf.ui.system.openNotificationSettings
import app.svitlograf.ui.system.openPrivacy
import app.svitlograf.ui.system.pinWidget
import app.svitlograf.ui.system.requestBatteryExemption

/** [MainHost] on Android: the activity opens the system screens, the application backs the data. */
class AndroidMainHost(private val activity: AppCompatActivity) : MainHost {
    override fun createViewModel(): MainViewModel {
        val app = activity.application

        return MainViewModel(PreferenceStorage(app), FeedStorage(app), AndroidMainPlatform(app))
    }

    override fun handle(effect: MainEffect) = MainEffectHandler(activity).handle(effect)

    override fun pinWidget(placeId: Int) = activity.pinWidget(placeId)

    override fun allow(permission: AppPermission) = when (permission) {
        AppPermission.NOTIFICATIONS -> activity.openNotificationSettings()
        AppPermission.EXACT_ALARMS -> activity.openExactAlarmSettings()
        AppPermission.BATTERY_EXEMPTION -> activity.requestBatteryExemption()
    }

    override fun openPrivacy() = activity.openPrivacy()
}
