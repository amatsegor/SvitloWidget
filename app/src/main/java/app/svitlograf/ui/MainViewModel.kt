package app.svitlograf.ui

import android.Manifest
import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.widget.RemoteViews
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.svitlograf.Alarms
import app.svitlograf.AppLanguage
import app.svitlograf.Feed
import app.svitlograf.Installer
import app.svitlograf.Place
import app.svitlograf.Prefs
import app.svitlograf.R
import app.svitlograf.RegionData
import app.svitlograf.Release
import app.svitlograf.Store
import app.svitlograf.Sync
import app.svitlograf.Updates
import app.svitlograf.Widget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

val MINUTES = listOf(5, 10, 15, 30, 60)

data class MainUiState(
    val places: List<Place> = emptyList(),
    /** The selected address. */
    val place: Place = Place(1, "", null, null),
    /** feed?.regions, unsorted. */
    val regions: List<RegionData> = emptyList(),
    val region: RegionData? = null,
    val hasFeed: Boolean = false,
    val minutes: Int = 15,
    /** "", "uk" or "en". */
    val language: String = "",
    val needNotif: Boolean = false,
    val needExact: Boolean = false,
    val needBattery: Boolean = false,
    val update: Release? = null,
    val downloading: Boolean = false,
    val progress: Int = 0,
    val updatesEnabled: Boolean = false,
    val fetchedAt: Long = 0L,
    val lastError: String? = null,
    /** Bumped on every refresh(); rebuilds the widget preview. */
    val revision: Int = 0,
) {
    val multi: Boolean get() = places.size > 1
    val canAdd: Boolean get() = places.size < Place.MAX
}

sealed interface MainEffect {
    data class Toast(@param:StringRes val res: Int, val arg: String? = null, val long: Boolean = false) : MainEffect
    data object OpenInstallPermission : MainEffect
    data class Install(val apk: File) : MainEffect
}

class MainViewModel(private val app: Application) : ViewModel() {
    private val prefs = Prefs(app)
    private val sp: SharedPreferences = app.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE)
    private var feed: Feed? = null

    private val _state = MutableStateFlow(MainUiState())
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    private val _effects = Channel<MainEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var checking = false
    private var installWhenAllowed = false

    // SharedPreferences keeps listeners weakly, so this must stay a field.
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key in WATCHED) refresh()
    }

    init {
        sp.registerOnSharedPreferenceChangeListener(listener)
        refresh()
    }

    override fun onCleared() {
        sp.unregisterOnSharedPreferenceChangeListener(listener)
    }

    /** The address being edited; always one of prefs.places. */
    private val current: Place
        get() = prefs.place(prefs.selectedPlace) ?: prefs.places.first().also { prefs.selectedPlace = it.id }

    fun refresh() {
        val f = Store.load(app)
        feed = f
        val places = prefs.places
        val p = current
        val notif = Build.VERSION.SDK_INT >= 33 &&
            app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        val exact = places.any { it.notifyBefore } && !Alarms.canExact(app)
        val battery = !app.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(app.packageName)
        val update = if (Updates.enabled) Updates.available(app) else null
        val minutes = prefs.minutesBefore.takeIf { it in MINUTES } ?: 15
        _state.update {
            it.copy(
                places = places,
                place = p,
                regions = f?.regions.orEmpty(),
                region = f?.region(p.region),
                hasFeed = f != null,
                minutes = minutes,
                language = AppLanguage.get(app),
                needNotif = notif,
                needExact = exact,
                needBattery = battery,
                update = update,
                updatesEnabled = Updates.enabled,
                fetchedAt = prefs.fetchedAt,
                lastError = prefs.lastError,
                revision = it.revision + 1,
            )
        }
    }

    private fun placeChanged(p: Place) {
        prefs.updatePlace(p)
        Store.reseed(app, p)
        Widget.updateAll(app)
        Alarms.reschedule(app)
        refresh()
    }

    fun selectPlace(id: Int) {
        if (id != prefs.selectedPlace) {
            prefs.selectedPlace = id
            refresh()
        }
    }

    fun addPlace() {
        if (prefs.places.size >= Place.MAX) return
        prefs.selectedPlace = prefs.addPlace().id
        refresh()
    }

    /** Takes the place id so a save on focus loss after the selection moved still hits the right place. */
    fun rename(placeId: Int, raw: String) {
        val p = prefs.place(placeId) ?: return
        val n = raw.trim()
        if (n != p.name) placeChanged(p.copy(name = n))
    }

    fun setRegion(id: String) {
        val r = feed?.region(id) ?: return
        val p = current
        if (r.id == p.region) return
        placeChanged(p.copy(region = r.id, group = p.group?.takeIf { it in r.groups.keys }))
    }

    fun setGroup(g: String?) {
        if (g != current.group) placeChanged(current.copy(group = g))
    }

    fun setNotifyChanges(c: Boolean) {
        if (c != current.notifyChanges) {
            prefs.updatePlace(current.copy(notifyChanges = c))
            refresh()
        }
    }

    fun setNotifyBefore(c: Boolean) {
        if (c != current.notifyBefore) {
            prefs.updatePlace(current.copy(notifyBefore = c))
            Alarms.reschedule(app)
            refresh()
        }
    }

    fun setMinutes(m: Int) {
        if (m == prefs.minutesBefore) return
        prefs.minutesBefore = m
        Alarms.reschedule(app)
        refresh()
    }

    fun setLanguage(tag: String) {
        if (tag == AppLanguage.get(app)) return
        AppLanguage.set(app, tag)
        refresh()
    }

    fun deletePlace(id: Int) {
        prefs.deletePlace(id)
        Widget.updateAll(app)
        Alarms.reschedule(app)
        refresh()
    }

    fun refreshNow() = Sync.now(app)

    fun onResume() {
        refresh()
        if (Updates.dueForCheck(app)) checkUpdates(false)
        if (installWhenAllowed && Installer.canInstall(app)) {
            installWhenAllowed = false
            startUpdate()
        }
    }

    fun checkUpdates(manual: Boolean) {
        if (checking) return
        checking = true
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) { Updates.check(app) }
            checking = false
            refresh()
            if (manual && r == null) _effects.send(MainEffect.Toast(R.string.up_to_date))
        }
    }

    fun startUpdate() {
        val r = Updates.available(app) ?: return
        if (_state.value.downloading) return
        if (!Installer.canInstall(app)) {
            installWhenAllowed = true
            _effects.trySend(MainEffect.Toast(R.string.update_allow, long = true))
            _effects.trySend(MainEffect.OpenInstallPermission)
            return
        }
        _state.update { it.copy(downloading = true, progress = 0) }
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                runCatching {
                    Updates.download(app, r) { s -> _state.update { it.copy(progress = (s * 100).toInt()) } }
                }
            }
            _state.update { it.copy(downloading = false, progress = 0) }
            res.onSuccess { _effects.send(MainEffect.Install(it)) }
            res.onFailure { e ->
                _effects.send(MainEffect.Toast(R.string.update_failed, e.message ?: e.javaClass.simpleName, long = true))
            }
        }
    }

    /** The preview is the same RemoteViews as the home-screen widget; the width is only known at layout time. */
    fun preview(widthDp: Int): RemoteViews {
        val opts = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 260)
        }
        val p = current
        return Widget.build(app, p, opts, now = UiClock.now(), region = feed?.region(p.region), prefs = prefs)
    }

    private companion object {
        val WATCHED = setOf("fetched_at", "last_error", "update_available")
    }
}
