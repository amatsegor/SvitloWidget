package app.svitlograf.ui.main

import android.app.Activity
import android.widget.Toast
import androidx.annotation.StringRes
import app.svitlograf.R
import app.svitlograf.update.ApkInstaller
import java.io.File

/** Carries out the view model's [MainEffect]s: the things it can't do without the activity. */
class MainEffectHandler(private val activity: Activity) {
    fun handle(effect: MainEffect) {
        when (effect) {
            MainEffect.UpToDate -> showToast(R.string.up_to_date)
            MainEffect.BadChannelLink -> showToast(R.string.sb_bad_link, longDuration = true)
            MainEffect.AskInstallPermission -> {
                showToast(R.string.update_allow, longDuration = true)
                ApkInstaller.openInstallPermission(activity)
            }
            is MainEffect.UpdateFailed ->
                showToast(R.string.update_failed, effect.reason, longDuration = true)
            is MainEffect.Install -> ApkInstaller.install(activity, File(effect.apkPath))
        }
    }

    private fun showToast(
        @StringRes message: Int,
        formatArg: String? = null,
        longDuration: Boolean = false,
    ) {
        val text = if (formatArg == null) {
            activity.getString(message)
        } else {
            activity.getString(message, formatArg)
        }
        val duration = if (longDuration) Toast.LENGTH_LONG else Toast.LENGTH_SHORT

        Toast.makeText(activity, text, duration).show()
    }
}
