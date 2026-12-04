package app.svitlograf.ui.main

import androidx.annotation.StringRes
import java.io.File

/** One-off events for the activity: things the view model can't do without it. */
sealed interface MainEffect {
    /**
     * A toast with the [message], formatted with [formatArg] if given; [longDuration] shows it
     * for longer.
     */
    data class Toast(
        @param:StringRes val message: Int,
        val formatArg: String? = null,
        val longDuration: Boolean = false,
    ) : MainEffect
    data object OpenInstallPermission : MainEffect
    data class Install(val apk: File) : MainEffect
}
