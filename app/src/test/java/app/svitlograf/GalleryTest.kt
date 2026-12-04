package app.svitlograf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.FrameLayout
import androidx.test.core.app.ApplicationProvider
import app.svitlograf.localization.LanguageManager
import app.svitlograf.model.DaySlots
import app.svitlograf.model.Place
import app.svitlograf.model.Region
import app.svitlograf.schedule.FeedParser
import app.svitlograf.storage.PreferenceStorage
import app.svitlograf.widget.WidgetData
import app.svitlograf.widget.WidgetOptions
import app.svitlograf.widget.WidgetRenderer
import java.io.File
import java.time.LocalDateTime
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The widget at typical launcher sizes, for visual review (build/renders/gallery_*.png). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class GalleryTest {
    companion object {
        private const val LIGHT_WALLPAPER = 0xFFB9C7DE.toInt()
        private const val DARK_WALLPAPER = 0xFF20242E.toInt()
        private const val WALLPAPER_MARGIN_PX = 24
    }

    @Test
    @Config(qualifiers = "uk-w411dp-h891dp-notnight-xxhdpi")
    fun lightUk() = sizes.forEach { (widthDp, heightDp) ->
        render("gallery_light_${widthDp}x$heightDp", widthDp, heightDp, LIGHT_WALLPAPER)
    }

    @Test
    @Config(qualifiers = "uk-w411dp-h891dp-night-xxhdpi")
    fun darkUk() = sizes.forEach { (widthDp, heightDp) ->
        render("gallery_dark_${widthDp}x$heightDp", widthDp, heightDp, DARK_WALLPAPER)
    }

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val rendersDir = File(System.getProperty("user.dir"), "build/renders")
        .apply { mkdirs() }
    private val sampleJson = javaClass.getResource("/sample.json")!!.readText()
    private val sampleRegion = FeedParser.parse(sampleJson).region("odeska-oblast")!!
    private val region = Region(
        id = sampleRegion.id,
        nameUk = sampleRegion.nameUk,
        nameEn = sampleRegion.nameEn,
        emergency = false,
        groups = sampleRegion.groups.mapValues { (_, days) ->
            days + days.map { day -> DaySlots(day.date.plusDays(1), day.off.reversedArray()) }
        },
    )
    private val sizes = listOf(
        180 to 100,
        180 to 210,
        250 to 140,
        340 to 205,
        340 to 320,
        340 to 430,
        420 to 520,
    )

    private fun render(name: String, widthDp: Int, heightDp: Int, wallpaper: Int) {
        val prefs = PreferenceStorage(ctx)
        prefs.fetchedAt = System.currentTimeMillis() - 3 * 60_000

        val place = Place(id = 1, name = "", region = region.id, group = "2.1")
        val now = LocalDateTime.of(2026, 11, 4, 13, 10)
        val data = WidgetData.from(prefs, place, region, LanguageManager.selected(ctx), now)
        val remoteViews = WidgetRenderer.build(
            ctx,
            data,
            WidgetOptions.forSize(widthDp, heightDp),
            clicks = null,
        )
        val view = remoteViews.apply(ctx, FrameLayout(ctx))

        val density = ctx.resources.displayMetrics.density
        val widthPx = (widthDp * density).toInt()
        val heightPx = (heightDp * density).toInt()
        view.measure(
            View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(heightPx, View.MeasureSpec.EXACTLY),
        )
        view.layout(0, 0, widthPx, heightPx)

        val bitmap = Bitmap.createBitmap(
            widthPx + 2 * WALLPAPER_MARGIN_PX,
            heightPx + 2 * WALLPAPER_MARGIN_PX,
            Bitmap.Config.ARGB_8888,
        )
        val canvas = Canvas(bitmap)
        canvas.drawColor(wallpaper)
        canvas.translate(WALLPAPER_MARGIN_PX.toFloat(), WALLPAPER_MARGIN_PX.toFloat())
        view.draw(canvas)

        File(rendersDir, "$name.png").outputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
    }
}
