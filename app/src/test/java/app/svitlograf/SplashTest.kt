package app.svitlograf

import android.content.ComponentName
import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.util.TypedValue
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.splashscreen.R as SplashR
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.hypot

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class SplashTest {
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    private fun theme(style: Int) = ctx.resources.newTheme().apply { applyStyle(style, true) }

    private fun Resources.Theme.value(attr: Int) = TypedValue().also { assertTrue(resolveAttribute(attr, it, true)) }

    @Test fun splashIconFitsTheVisibleCircle() {
        val size = 432
        val unit = size / 108f
        val drawable = AppCompatResources.getDrawable(ctx, R.drawable.ic_splash)!!
        drawable.setBounds(0, 0, size, size)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        drawable.draw(Canvas(bmp))
        val pixels = IntArray(size * size)
        bmp.getPixels(pixels, 0, size, 0, 0, size, size)
        var maxR = 0f
        val opaque = HashSet<Int>()
        for (y in 0 until size) for (x in 0 until size) {
            val p = pixels[y * size + x]
            if ((p ushr 24) == 0) continue
            maxR = maxOf(maxR, hypot((x + 0.5f) / unit - 54f, (y + 0.5f) / unit - 54f))
            if ((p ushr 24) == 255) opaque += p
        }
        assertTrue("maxR=$maxR", maxR <= 34f)
        assertTrue("maxR=$maxR", maxR >= 31f)
        assertTrue(opaque.containsAll(listOf(0xFF2E9E5B.toInt(), 0xFFE0473F.toInt(), 0xFFF2B705.toInt())))

        val review = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(review)
        canvas.drawColor(ctx.getColor(R.color.icon_bg))
        drawable.draw(canvas)
        val stroke = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
            color = 0xFFFFFFFF.toInt()
        }
        canvas.drawCircle(size / 2f, size / 2f, 36f * unit, stroke)
        val out = File(System.getProperty("user.dir"), "build/renders/${BuildConfig.FLAVOR}").apply { mkdirs() }
        File(out, "splash_icon.png").outputStream().use { review.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun startingThemeUsesIconBackgroundAndSplashIcon() {
        val t = theme(R.style.Theme_Svitlograf_Starting)
        assertEquals(ctx.getColor(R.color.icon_bg), t.value(SplashR.attr.windowSplashScreenBackground).data)
        assertEquals(R.drawable.ic_splash, t.value(SplashR.attr.windowSplashScreenAnimatedIcon).resourceId)
        assertEquals(R.style.Theme_Svitlograf, t.value(SplashR.attr.postSplashScreenTheme).resourceId)
        assertEquals(ctx.getColor(R.color.icon_bg), t.value(android.R.attr.windowSplashScreenBackground).data)
    }

    @Test fun configThemeHasNoSplashIcon() {
        val t = theme(R.style.Theme_Svitlograf_Config)
        assertEquals(android.R.color.transparent, t.value(android.R.attr.windowSplashScreenAnimatedIcon).resourceId)
        assertEquals(ctx.getColor(R.color.window_bg), t.value(android.R.attr.windowSplashScreenBackground).data)
    }

    @Test fun manifestThemes() {
        val pm = ctx.packageManager
        assertEquals(R.style.Theme_Svitlograf_Starting, pm.getActivityInfo(ComponentName(ctx, MainActivity::class.java), 0).theme)
        assertEquals(R.style.Theme_Svitlograf_Config, pm.getActivityInfo(ComponentName(ctx, WidgetConfigActivity::class.java), 0).theme)
    }

    private fun swapsToAppTheme() {
        WorkManagerTestInitHelper.initializeTestWorkManager(ctx)
        val act = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        assertEquals(act.getColor(R.color.window_bg), act.theme.value(android.R.attr.windowBackground).data)
    }

    @Test @Config(sdk = [30]) fun mainActivitySwapsToAppThemeSdk30() = swapsToAppTheme()

    @Test @Config(sdk = [34]) fun mainActivitySwapsToAppThemeSdk34() = swapsToAppTheme()
}
