package app.svitlograf.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.net.toUri
import app.svitlograf.BuildConfig
import app.svitlograf.R
import app.svitlograf.Widget

const val PRIVACY_URL = "https://beta.decadance.me/svitlograf/privacy.html"

fun Activity.openNotificationSettings() {
    runCatching {
        startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
    }
}

fun Activity.openExactAlarmSettings() {
    if (Build.VERSION.SDK_INT >= 31) {
        runCatching { startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:$packageName".toUri())) }
    }
}

@SuppressLint("BatteryLife")
fun Activity.askBattery() {
    // The direct exemption dialog is only allowed outside Google Play; the Play build opens the system list.
    if (BuildConfig.DIRECT_BATTERY_REQUEST) {
        val ok = runCatching {
            startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, "package:$packageName".toUri()))
        }.isSuccess
        if (ok) return
    }
    runCatching { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
}

fun Activity.openPrivacy() {
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, PRIVACY_URL.toUri())) }
}

fun Activity.pinWidget(placeId: Int) {
    val mgr = getSystemService(AppWidgetManager::class.java)
    if (!mgr.isRequestPinAppWidgetSupported) {
        Toast.makeText(this, R.string.add_widget_manual, Toast.LENGTH_LONG).show()
        return
    }
    // The system adds the new widget id to this broadcast, so it must be mutable.
    val callback = PendingIntent.getBroadcast(
        this, placeId,
        Intent(this, Widget::class.java).setAction(Widget.ACTION_PINNED).putExtra(Widget.EXTRA_PLACE, placeId),
        (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0) or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    mgr.requestPinAppWidget(ComponentName(this, Widget::class.java), null, callback)
}
