package app.svitlograf.ui.main

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import app.svitlograf.BuildConfig
import app.svitlograf.R
import app.svitlograf.alarm.AlarmScheduler
import app.svitlograf.localization.AppLanguage
import app.svitlograf.localization.LanguageManager
import app.svitlograf.model.Feed
import app.svitlograf.model.Place
import app.svitlograf.model.Release
import app.svitlograf.schedule.ScheduleCalculator.KYIV
import app.svitlograf.schedule.ScheduleFormatter
import app.svitlograf.storage.FeedStorage
import app.svitlograf.storage.PreferenceStorage
import app.svitlograf.sync.FeedSynchronizer
import app.svitlograf.sync.SyncScheduler
import app.svitlograf.ui.UiClock
import app.svitlograf.ui.system.AppPermission
import app.svitlograf.update.ApkInstaller
import app.svitlograf.update.UpdateManager
import app.svitlograf.widget.WidgetData
import app.svitlograf.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDateTime

class MainViewModel(app: Application) : AndroidViewModel(app) {
    companion object {
        /**
         * Preference keys written by background sync and update checks; the screen refreshes when
         * they change.
         */
        private val WATCHED_KEYS = setOf("fetched_at", "last_error", "update_available")
        private const val PERCENT = 100
    }

    val state: StateFlow<MainUiState> by lazy { mutableState.asStateFlow() }
    val effects: Flow<MainEffect> by lazy { effectChannel.receiveAsFlow() }

    fun onResume() {
        refresh()

        if (UpdateManager.dueForCheck(application)) checkUpdates(manual = false)

        if (installWhenAllowed && ApkInstaller.canInstall(application)) {
            installWhenAllowed = false
            startUpdate()
        }
    }

    /** Reloads everything the screen shows from storage and the system. */
    fun refresh() {
        val loadedFeed = FeedStorage.load(application)
        feed = loadedFeed
        val places = prefs.places
        val place = current
        val region = loadedFeed?.region(place.region)
        val language = LanguageManager.selected(application)
        val update = if (UpdateManager.enabled) UpdateManager.available(application) else null

        mutableState.update {
            it.copy(
                places = places,
                place = place,
                regions = loadedFeed?.regions.orEmpty(),
                region = region,
                hasFeed = loadedFeed != null,
                reminderChoices = PreferenceStorage.MINUTES_BEFORE_CHOICES,
                reminderMinutes = reminderMinutes(),
                languages = LanguageManager.supported,
                language = language,
                missingPermissions = missingPermissions(places),
                update = update,
                updatesEnabled = UpdateManager.enabled,
                appVersion = BuildConfig.VERSION_NAME,
                fetchedAt = fetchedAt(),
                lastError = prefs.lastError,
                widget = WidgetData.from(prefs, place, region, language, UiClock.now()),
            )
        }
    }

    /** Fetches the schedule now. */
    fun refreshNow() = SyncScheduler.now(application)

    // Addresses

    fun selectPlace(placeId: Int) {
        if (placeId == prefs.selectedPlace) return

        prefs.selectedPlace = placeId
        refresh()
    }

    fun addPlace() {
        if (prefs.places.size >= Place.MAX) return

        prefs.selectedPlace = prefs.addPlace().id
        refresh()
    }

    /**
     * Takes the place id so a save on focus loss after the selection moved still hits the right
     * place.
     */
    fun rename(placeId: Int, text: String) {
        val place = prefs.place(placeId) ?: return
        val name = text.trim()
        if (name != place.name) placeChanged(place.copy(name = name))
    }

    /** Keeps the group if the new region has one with the same name. */
    fun setRegion(regionId: String) {
        val region = feed?.region(regionId) ?: return
        val place = current
        if (region.id == place.region) return

        placeChanged(
            place.copy(
                region = region.id,
                group = place.group?.takeIf { it in region.groups.keys })
        )
    }

    fun setGroup(group: String?) {
        if (group != current.group) placeChanged(current.copy(group = group))
    }

    fun deletePlace(placeId: Int) {
        prefs.deletePlace(placeId)
        WidgetUpdater.updateAll(application)
        AlarmScheduler.reschedule(application)
        refresh()
    }

    // Notifications and settings

    fun setNotifyChanges(enabled: Boolean) {
        if (enabled == current.notifyChanges) return

        prefs.updatePlace(current.copy(notifyChanges = enabled))
        refresh()
    }

    fun setNotifyBefore(enabled: Boolean) {
        if (enabled == current.notifyBefore) return

        prefs.updatePlace(current.copy(notifyBefore = enabled))
        AlarmScheduler.reschedule(application)
        refresh()
    }

    fun setReminderMinutes(minutes: Int) {
        if (minutes == prefs.minutesBefore) return

        prefs.minutesBefore = minutes
        AlarmScheduler.reschedule(application)
        refresh()
    }

    fun setLanguage(language: AppLanguage) {
        if (language.tag == LanguageManager.selectedTag(application)) return

        LanguageManager.select(application, language)
        refresh()
    }

    // App updates

    /** A [manual] check says so when the app is already up to date. */
    fun checkUpdates(manual: Boolean) {
        if (checkingUpdates) return

        checkingUpdates = true
        viewModelScope.launch {
            val release = withContext(Dispatchers.IO) { UpdateManager.check(application) }
            checkingUpdates = false
            refresh()
            if (manual && release == null) effectChannel.send(MainEffect.Toast(R.string.up_to_date))
        }
    }

    fun startUpdate() {
        val release = UpdateManager.available(application) ?: return
        if (mutableState.value.downloading) return
        if (!ApkInstaller.canInstall(application)) {
            askForInstallPermission()
            return
        }

        mutableState.update { it.copy(downloading = true, progress = 0) }
        viewModelScope.launch { downloadAndInstall(release) }
    }

    override fun onCleared() {
        sharedPreferences.unregisterOnSharedPreferenceChangeListener(preferenceListener)
    }

    private val prefs = PreferenceStorage(app)
    private val sharedPreferences: SharedPreferences =
        app.getSharedPreferences(PreferenceStorage.NAME, Context.MODE_PRIVATE)
    private val mutableState = MutableStateFlow(MainUiState())
    private val effectChannel = Channel<MainEffect>(Channel.BUFFERED)
    private var feed: Feed? = null
    private var checkingUpdates = false
    private var installWhenAllowed = false

    // SharedPreferences keeps listeners weakly, so this must stay a field.
    private val preferenceListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key in WATCHED_KEYS) refresh()
    }

    /** The address being edited; always one of prefs.places. */
    private val current: Place
        get() = prefs.place(prefs.selectedPlace) ?: prefs.places.first()
            .also { prefs.selectedPlace = it.id }

    // Runs after the fields above are set: init blocks and property initializers run in source
    // order.
    init {
        sharedPreferences.registerOnSharedPreferenceChangeListener(preferenceListener)
        refresh()
    }

    private fun placeChanged(place: Place) {
        prefs.updatePlace(place)
        FeedSynchronizer.reseed(application, place)
        WidgetUpdater.updateAll(application)
        AlarmScheduler.reschedule(application)
        refresh()
    }

    /** The stored lead time, or the default if it is not one of the choices. */
    private fun reminderMinutes(): Int =
        prefs.minutesBefore.takeIf { it in PreferenceStorage.MINUTES_BEFORE_CHOICES }
            ?: PreferenceStorage.DEFAULT_MINUTES_BEFORE

    /** Kyiv time of the last fetch, formatted, or null if there was none. */
    private fun fetchedAt(): String? =
        prefs.fetchedAt.takeIf { it != 0L }
            ?.let { LocalDateTime.ofInstant(Instant.ofEpochMilli(it), KYIV) }
            ?.let(ScheduleFormatter::dateTime)

    /** The permissions the app still lacks, in the order their buttons appear. */
    private fun missingPermissions(places: List<Place>): List<AppPermission> = buildList {
        if (needsNotificationPermission()) add(AppPermission.NOTIFICATIONS)
        if (needsExactAlarms(places)) add(AppPermission.EXACT_ALARMS)
        if (needsBatteryExemption()) add(AppPermission.BATTERY_EXEMPTION)
    }

    private fun needsNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            application.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED

    /** Reminders need exact alarms to fire on time. */
    private fun needsExactAlarms(places: List<Place>): Boolean =
        places.any { it.notifyBefore } && !AlarmScheduler.canScheduleExact(application)

    private fun needsBatteryExemption(): Boolean =
        !application.getSystemService(PowerManager::class.java)
            .isIgnoringBatteryOptimizations(application.packageName)

    /**
     * Installing needs the "install unknown apps" permission; the update starts once the user is
     * back with it.
     */
    private fun askForInstallPermission() {
        installWhenAllowed = true
        effectChannel.trySend(MainEffect.Toast(R.string.update_allow, longDuration = true))
        effectChannel.trySend(MainEffect.OpenInstallPermission)
    }

    private suspend fun downloadAndInstall(release: Release) {
        val result = withContext(Dispatchers.IO) {
            runCatching { UpdateManager.download(application, release, ::showProgress) }
        }
        mutableState.update { it.copy(downloading = false, progress = 0) }

        result.onSuccess { effectChannel.send(MainEffect.Install(it)) }
        result.onFailure { error ->
            effectChannel.send(
                MainEffect.Toast(
                    R.string.update_failed,
                    error.message ?: error.javaClass.simpleName,
                    longDuration = true
                )
            )
        }
    }

    private fun showProgress(fraction: Float) {
        mutableState.update { it.copy(progress = (fraction * PERCENT).toInt()) }
    }
}
