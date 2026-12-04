package app.svitlograf.ui

import androidx.annotation.VisibleForTesting
import app.svitlograf.KYIV
import java.time.LocalDateTime

object UiClock {
    /** Tests pin the schedule clock for deterministic renders. */
    @VisibleForTesting
    internal var fixed: LocalDateTime? = null

    fun now(): LocalDateTime = fixed ?: LocalDateTime.now(KYIV)
}
