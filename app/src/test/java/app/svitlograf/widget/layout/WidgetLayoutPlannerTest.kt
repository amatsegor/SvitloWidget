package app.svitlograf.widget.layout

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import app.svitlograf.R
import app.svitlograf.localization.LanguageManager
import app.svitlograf.model.DaySlots
import app.svitlograf.model.Place
import app.svitlograf.model.Region
import app.svitlograf.schedule.FeedParser
import app.svitlograf.storage.PreferenceStorage
import app.svitlograf.widget.WidgetData
import app.svitlograf.widget.WidgetOptions
import app.svitlograf.widget.WidgetRenderer
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lays the real widget out at every launcher size and checks that what WidgetLayoutPlanner picks
 * actually fits.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "uk-w411dp-h891dp-xxhdpi")
class WidgetLayoutPlannerTest {
    @Test fun fitsAtEverySize() {
        sweep(odesa, "today only")
        sweep(withTomorrow(odesa), "today+tomorrow")
        sweep(
            Region(odesa.id, odesa.nameUk, odesa.nameEn, emergency = true, groups = odesa.groups),
            "emergency",
        )
    }

    @Test fun fitsWithLargerFont() {
        RuntimeEnvironment.setFontScale(1.3f)

        sweep(odesa, "today only")
        sweep(withTomorrow(odesa), "today+tomorrow")
    }

    @Test fun twoCellWidgetKeepsBothBarsAndTheTodayLine() {
        val chosen = WidgetLayoutPlanner.choose(
            size = WidgetSize(widthDp = 340, heightDp = 205, fontScale = 1f),
            content = WidgetContent(intervalLines = listOf(1), alertLines = 0, upcomingCount = 0),
        )

        assertEquals(
            WidgetLayout(
                showTomorrow = true,
                showBarLabels = true,
                showHourScale = false,
                intervalTextCount = 1,
            ),
            chosen,
        )

        val measured = measure(odesa, heightDp = 205)

        assertEquals(1, measured.lines)
        assertEquals(0, measured.listRows)
    }

    @Test fun tallWidgetShowsUpcomingOutagesInsteadOfEmptySpace() {
        val tall = measure(withTomorrow(odesa), heightDp = 420)

        assertTrue("list rows: ${tall.listRows}", tall.listRows >= 3)
        assertEquals(0, tall.lines)

        // Whatever is left after the list makes the bars thicker, not blank space.
        val huge = WidgetLayoutPlanner.choose(
            size = WidgetSize(widthDp = 340, heightDp = 600, fontScale = 1f),
            content = WidgetContent(
                intervalLines = listOf(1, 1),
                alertLines = 0,
                upcomingCount = 4,
            ),
        )

        assertEquals(4, huge.upcomingRowCount)
        assertEquals(26f, huge.barHeightDp)
        assertTrue(huge.largeStatus)
    }

    @Test fun shortWidgetDropsTimelineThenPill() {
        val noTimeline = measure(odesa, heightDp = 130)

        assertTrue(noTimeline.pill)
        assertFalse(noTimeline.timeline)

        val mini = measure(odesa, heightDp = 90)

        assertFalse(mini.pill)
    }

    @Test fun narrowWidgetUsesShortCountdownLabel() {
        assertEquals("до 10:30 · ", measure(odesa, heightDp = 260, widthDp = 200).label)
        assertEquals(
            "Увімкнуть о 10:30 · через ",
            measure(odesa, heightDp = 260, widthDp = 340).label,
        )
    }

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val feed = FeedParser.parse(javaClass.getResource("/sample.json")!!.readText())
    private val odesa = feed.region("odeska-oblast")!!
    private val morning = LocalDateTime.of(2026, 11, 4, 9, 12)

    private fun withTomorrow(region: Region) = Region(
        region.id,
        region.nameUk,
        region.nameEn,
        region.emergency,
        region.groups.mapValues { (_, days) ->
            days + days.map { DaySlots(it.date.plusDays(1), it.off.reversedArray()) }
        },
    )

    private fun measure(
        region: Region,
        heightDp: Int,
        widthDp: Int = 340,
        now: LocalDateTime = morning,
    ): Measured {
        val place = Place(id = 1, name = "", region = region.id, group = "2.1")
        val data = WidgetData.from(
            PreferenceStorage(ctx),
            place,
            region,
            LanguageManager.selected(ctx),
            now,
        )
        val root = WidgetRenderer
            .build(ctx, data, WidgetOptions.forSize(widthDp, heightDp), clicks = null)
            .apply(ctx, FrameLayout(ctx)) as ViewGroup
        val density = ctx.resources.displayMetrics.density

        root.measure(
            View.MeasureSpec.makeMeasureSpec((widthDp * density).toInt(), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
        )

        val intervals = root.findViewById<TextView>(R.id.intervals)
        val list = root.findViewById<ViewGroup>(R.id.upcoming)

        val intervalLines = intervals.text.split('\n').size

        return Measured(
            heightDp = root.measuredHeight / density,
            lines = if (intervals.visibility == View.VISIBLE) intervalLines else 0,
            listRows = if (list.visibility == View.VISIBLE) list.childCount else 0,
            pill = root.findViewById<View>(R.id.pill).visibility == View.VISIBLE,
            timeline = root.findViewById<View>(R.id.timeline).visibility == View.VISIBLE,
            label = root.findViewById<TextView>(R.id.next_label).text.toString(),
        )
    }

    private fun sweep(region: Region, name: String) {
        // Below the header itself (~80dp) there's nothing left to drop.
        val minimum = measure(region, heightDp = 40).heightDp

        for (widthDp in listOf(180, 250, 340, 420)) {
            for (heightDp in 80..520 step 10) {
                val measured = measure(region, heightDp, widthDp)
                if (heightDp >= minimum) {
                    assertTrue(
                        "$name w=$widthDp h=$heightDp uses ${measured.heightDp}dp",
                        measured.heightDp <= heightDp + 0.5f,
                    )
                }
            }
        }
    }

    private class Measured(
        val heightDp: Float,
        val lines: Int,
        val listRows: Int,
        val pill: Boolean,
        val timeline: Boolean,
        val label: String,
    )
}
