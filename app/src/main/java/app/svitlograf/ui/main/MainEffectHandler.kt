package app.svitlograf.ui.main

import android.app.Activity
import android.widget.Toast
import app.svitlograf.update.ApkInstaller

/** Carries out the view model's [MainEffect]s: the things it can't do without the activity. */
class MainEffectHandler(private val activity: Activity) {
    fun handle(effect: MainEffect) {
        when (effect) {
            is MainEffect.Toast -> showToast(effect)
            MainEffect.OpenInstallPermission -> ApkInstaller.openInstallPermission(activity)
            is MainEffect.Install -> ApkInstaller.install(activity, effect.apk)
        }
    }

    private fun showToast(toast: MainEffect.Toast) {
        val text = if (toast.formatArg == null) {
            activity.getString(toast.message)
        } else {
            activity.getString(toast.message, toast.formatArg)
        }
        val duration = if (toast.longDuration) Toast.LENGTH_LONG else Toast.LENGTH_SHORT

        Toast.makeText(activity, text, duration).show()
    }
}
