package app.svitlograf

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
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
class MainActivityModeTest {
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @Before fun setup() {
        WorkManagerTestInitHelper.initializeTestWorkManager(ctx)
    }

    private fun configure(id: Int? = null) = Intent(ctx, MainActivity::class.java).apply {
        action = AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
        if (id != null) putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
    }

    @Test fun configureModeShowsPickerAndCancelsByDefault() {
        val act = Robolectric.buildActivity(MainActivity::class.java, configure(7)).setup().get()
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(Activity.RESULT_CANCELED, shadowOf(act).resultCode)
        assertEquals(7, shadowOf(act).resultIntent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1))
        assertFalse(act.isFinishing)
        assertNull(shadowOf(act).lastRequestedPermission)
        assertTrue(texts(act).contains(act.getString(R.string.widget_config_title)))
    }

    @Test fun configureWithoutIdFinishes() {
        val act = Robolectric.buildActivity(MainActivity::class.java, configure()).setup().get()
        assertTrue(act.isFinishing)
    }

    @Test fun plainLaunchShowsSettingsAndAsksForNotifications() {
        val act = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(shadowOf(act).lastRequestedPermission.requestedPermissions.contains(Manifest.permission.POST_NOTIFICATIONS))
        assertTrue(texts(act).contains(act.getString(R.string.section_location)))
    }

    @Test fun recreationKeepsLaterSelectionOverLaunchIntent() {
        val prefs = Prefs(ctx)
        val first = prefs.places.first().id
        val second = prefs.addPlace("B").id
        val intent = Intent(ctx, MainActivity::class.java).putExtra(MainActivity.EXTRA_PLACE, second)
        val controller = Robolectric.buildActivity(MainActivity::class.java, intent).setup()
        assertEquals(second, prefs.selectedPlace)
        prefs.selectedPlace = first
        controller.recreate()
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(first, prefs.selectedPlace)
    }
}
