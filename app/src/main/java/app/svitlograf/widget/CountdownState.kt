package app.svitlograf.widget

/** The countdown pill: a label, then a live countdown to the next switch when one is known. */
class CountdownState(
    /** "Back at 14:30 · in ", or the idle text when no switch time is known. */
    val label: String,
    /**
     * The chronometer's base, [android.os.SystemClock.elapsedRealtime] at the switch; null: no
     * chronometer.
     */
    val endElapsed: Long?,
    /** The label's and the countdown's text size, sp: bigger on tall widgets. */
    val textSizeSp: Float,
)
