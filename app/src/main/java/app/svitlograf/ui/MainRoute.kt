package app.svitlograf.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.svitlograf.Installer

@Composable
fun MainRoute() {
    val activity = LocalActivity.current as AppCompatActivity
    val app = activity.application
    val vm: MainViewModel = viewModel { MainViewModel(app) }
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(vm) {
        vm.effects.collect { e ->
            when (e) {
                is MainEffect.Toast -> Toast.makeText(
                    activity,
                    if (e.arg == null) activity.getString(e.res) else activity.getString(e.res, e.arg),
                    if (e.long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT,
                ).show()
                MainEffect.OpenInstallPermission -> Installer.openInstallPermission(activity)
                is MainEffect.Install -> Installer.install(activity, e.apk)
            }
        }
    }

    LifecycleResumeEffect(vm) {
        vm.onResume()
        onPauseOrDispose { }
    }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { vm.refresh() }
    var asked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!asked && Build.VERSION.SDK_INT >= 33 &&
            activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            asked = true
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val actions = remember(vm, activity) {
        object : MainActions {
            override fun selectPlace(id: Int) = vm.selectPlace(id)
            override fun addPlace() = vm.addPlace()
            override fun rename(placeId: Int, text: String) = vm.rename(placeId, text)
            override fun setRegion(id: String) = vm.setRegion(id)
            override fun setGroup(g: String?) = vm.setGroup(g)
            override fun setNotifyChanges(b: Boolean) = vm.setNotifyChanges(b)
            override fun setNotifyBefore(b: Boolean) = vm.setNotifyBefore(b)
            override fun setMinutes(m: Int) = vm.setMinutes(m)
            override fun setLanguage(tag: String) = vm.setLanguage(tag)
            override fun addWidget() = activity.pinWidget(vm.state.value.place.id)
            override fun deletePlace(id: Int) = vm.deletePlace(id)
            override fun allowNotifications() = activity.openNotificationSettings()
            override fun allowExact() = activity.openExactAlarmSettings()
            override fun allowBattery() = activity.askBattery()
            override fun refreshNow() = vm.refreshNow()
            override fun checkUpdates() = vm.checkUpdates(manual = true)
            override fun startUpdate() = vm.startUpdate()
            override fun openPrivacy() = activity.openPrivacy()
        }
    }

    MainScreen(state, actions) { m -> WidgetPreview(state, vm, m) }
}

@Composable
private fun WidgetPreview(state: MainUiState, vm: MainViewModel, modifier: Modifier) {
    BoxWithConstraints(modifier) {
        val w = maxWidth.value.toInt()
        val lang = appLang()
        val views = remember(state.revision, w, lang) { vm.preview(w) }
        AndroidView(
            factory = { FrameLayout(it) },
            modifier = Modifier.fillMaxSize(),
            // Plain application context: the AppCompat inflater would swap in views RemoteViews cannot drive.
            update = { f ->
                // Skip a re-inflation when only unrelated state (e.g. download progress) changed.
                if (f.tag !== views) {
                    f.tag = views
                    f.removeAllViews()
                    f.addView(views.apply(f.context.applicationContext, f))
                }
            },
        )
    }
}
