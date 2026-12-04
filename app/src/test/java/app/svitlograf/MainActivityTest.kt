package app.svitlograf

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.Assert.assertEquals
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
class MainActivityTest {
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @Before fun setup() {
        WorkManagerTestInitHelper.initializeTestWorkManager(ctx)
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
