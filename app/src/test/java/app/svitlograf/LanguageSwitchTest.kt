package app.svitlograf

import android.os.Looper
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Below Android 13 the switch must update Compose text in place, without recreating the activity. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [30], qualifiers = "uk-w411dp-h891dp")
class LanguageSwitchTest {
    @After fun resetLocales() {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
    }

    @Test fun switchingLanguageKeepsActivityAndUpdatesText() {
        WorkManagerTestInitHelper.initializeTestWorkManager(ApplicationProvider.getApplicationContext())
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val act = controller.get()
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(texts(act).any { it == "Мова" })

        AppLanguage.set(act, "en")
        shadowOf(Looper.getMainLooper()).idle()

        assertSame(act, controller.get())
        assertFalse(act.isDestroyed)
        val after = texts(act)
        assertTrue(after.any { it == "Language" })
        assertFalse(after.any { it == "Мова" })
    }
}
