package app.svitlograf

import android.app.Activity
import android.app.NotificationManager
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.test.core.app.ApplicationProvider
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "uk")
class WidgetConfigActivityTest {
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @Before fun setup() {
        WorkManagerTestInitHelper.initializeTestWorkManager(ctx)
    }

    @After fun resetLocales() {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
    }

    private fun configure(id: Int? = null) = Intent(ctx, WidgetConfigActivity::class.java).apply {
        action = AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
        if (id != null) putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
    }

    @Test fun showsPickerAndCancelsByDefault() {
        val act = Robolectric.buildActivity(WidgetConfigActivity::class.java, configure(7)).setup().get()
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(Activity.RESULT_CANCELED, shadowOf(act).resultCode)
        assertEquals(7, shadowOf(act).resultIntent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1))
        assertFalse(act.isFinishing)
        assertNull(shadowOf(act).lastRequestedPermission)
        assertTrue(texts(act).contains(act.getString(R.string.widget_config_title)))
    }

    @Test fun withoutIdFinishes() {
        val act = Robolectric.buildActivity(WidgetConfigActivity::class.java, configure()).setup().get()
        assertTrue(act.isFinishing)
    }

    @Test fun runsNoMainAppSideEffects() {
        Robolectric.buildActivity(WidgetConfigActivity::class.java, configure(7)).setup()
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(ctx.getSystemService(NotificationManager::class.java).notificationChannels.isEmpty())
        val work = WorkManager.getInstance(ctx)
        assertTrue(work.getWorkInfosForUniqueWork("sync").get().isEmpty())
        assertTrue(work.getWorkInfosForUniqueWork("sync_now").get().isEmpty())
    }

    @Test @Config(sdk = [30]) fun usesInAppLanguageBelow33() {
        AppLanguage.set(ctx, "en")
        val act = Robolectric.buildActivity(WidgetConfigActivity::class.java, configure(7)).setup().get()
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(texts(act).contains("Which address should this widget show?"))
    }
}
