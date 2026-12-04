package app.svitlograf.ui.system

import androidx.annotation.StringRes
import app.svitlograf.R

/** A permission the app may lack, with the [label] of the button that asks for it. */
enum class AppPermission(@StringRes val label: Int) {
    NOTIFICATIONS(R.string.allow_notifications),

    /** Reminders need exact alarms to fire on time. */
    EXACT_ALARMS(R.string.allow_exact),
    BATTERY_EXEMPTION(R.string.allow_background),
}
