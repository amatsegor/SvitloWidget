package app.svitlograf.ui.system

import android.annotation.SuppressLint
import android.app.Activity
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.net.toUri
import app.svitlograf.BuildConfig
import app.svitlograf.R
import app.svitlograf.Widget

fun Activity.openNotificationSettings() {
    tryStartActivity(
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    )
}

fun Activity.openExactAlarmSettings() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        tryStartActivity(
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:$packageName".toUri())
        )
    }
}

// BatteryLife: the direct exemption dialog is only allowed outside Google Play; the Play build
// opens the system list.
@SuppressLint("BatteryLife")
fun Activity.requestBatteryExemption() {
    val directRequest = Intent(
        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        "package:$packageName".toUri()
    )
    if (BuildConfig.DIRECT_BATTERY_REQUEST && tryStartActivity(directRequest)) return

    tryStartActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
}

fun Activity.openPrivacy() {
    tryStartActivity(Intent(Intent.ACTION_VIEW, PRIVACY_URL.toUri()))
}

fun Activity.pinWidget(placeId: Int) {
    val widgetManager = getSystemService(AppWidgetManager::class.java)
    if (!widgetManager.isRequestPinAppWidgetSupported) {
        Toast.makeText(this, R.string.add_widget_manual, Toast.LENGTH_LONG).show()
        return
    }

    widgetManager.requestPinAppWidget(
        ComponentName(this, Widget::class.java),
        null,
        pinnedWidgetCallback(placeId)
    )
}

private const val PRIVACY_URL = "https://beta.decadance.me/svitlograf/privacy.html"

/** Starts [intent]; false when no app handles it or the system refuses to start it. */
private fun Activity.tryStartActivity(intent: Intent): Boolean =
    try {
        startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }

/** The system adds the new widget id to this broadcast, so it must be mutable. */
private fun Activity.pinnedWidgetCallback(placeId: Int): PendingIntent {
    val intent = Intent(this, Widget::class.java)
        .setAction(Widget.ACTION_PINNED)
        .putExtra(Widget.EXTRA_PLACE, placeId)
    val mutableFlag =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0

    return PendingIntent.getBroadcast(
        this,
        placeId,
        intent,
        mutableFlag or PendingIntent.FLAG_UPDATE_CURRENT
    )
}
