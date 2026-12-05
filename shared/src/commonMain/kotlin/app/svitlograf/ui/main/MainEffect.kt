package app.svitlograf.ui.main

/** One-off events for the platform: things the view model can't do without it. */
sealed interface MainEffect {
    /** A manual update check found nothing newer. */
    data object UpToDate : MainEffect

    /** Installing needs "install unknown apps": explain it, then open that screen. */
    data object AskInstallPermission : MainEffect

    data class UpdateFailed(val reason: String) : MainEffect

    data class Install(val apkPath: String) : MainEffect
}
