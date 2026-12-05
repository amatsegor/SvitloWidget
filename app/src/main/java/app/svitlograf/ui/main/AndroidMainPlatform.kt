package app.svitlograf.ui.main

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import app.svitlograf.BuildConfig
import app.svitlograf.alarm.AlarmScheduler
import app.svitlograf.localization.AppLanguage
import app.svitlograf.localization.LanguageManager
import app.svitlograf.model.Release
import app.svitlograf.sync.SyncScheduler
import app.svitlograf.update.ApkInstaller
import app.svitlograf.update.UpdateManager
import app.svitlograf.widget.WidgetUpdater

/** [MainPlatform] on Android. Holds the application only, never an activity. */
class AndroidMainPlatform(private val app: Application) : MainPlatform {
    override val appVersion: String get() = BuildConfig.VERSION_NAME

    override val languageTag: String get() = LanguageManager.selectedTag(app)

    override val notificationsAllowed: Boolean
        get() = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    override val canScheduleExactAlarms: Boolean get() = AlarmScheduler.canScheduleExact(app)

    override val ignoresBatteryOptimizations: Boolean
        get() = app
            .getSystemService(PowerManager::class.java)
            .isIgnoringBatteryOptimizations(app.packageName)

    override val updatesEnabled: Boolean get() = UpdateManager.enabled

    override fun selectLanguage(language: AppLanguage) = LanguageManager.select(app, language)

    override fun syncNow() = SyncScheduler.now(app)

    override fun updateWidgets() = WidgetUpdater.updateAll(app)

    override fun rescheduleAlarms() = AlarmScheduler.reschedule(app)

    override fun availableUpdate(): Release? = UpdateManager.available(app)

    override fun updateCheckDue(): Boolean = UpdateManager.dueForCheck(app)

    override fun checkForUpdate(): Release? = UpdateManager.check(app)

    override fun canInstallUpdates(): Boolean = ApkInstaller.canInstall(app)

    override fun downloadUpdate(release: Release, onProgress: (Float) -> Unit): String =
        UpdateManager.download(app, release, onProgress).path
}
