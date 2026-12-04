package app.svitlograf

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import app.svitlograf.storage.PreferenceStorage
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
    @Before fun setup() {
        WorkManagerTestInitHelper.initializeTestWorkManager(ctx)
    }

    @Test fun plainLaunchShowsSettingsAndAsksForNotifications() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        shadowOf(Looper.getMainLooper()).idle()

        val requested = shadowOf(activity).lastRequestedPermission.requestedPermissions
        assertTrue(requested.contains(Manifest.permission.POST_NOTIFICATIONS))
        assertTrue(texts(activity).contains(activity.getString(R.string.section_location)))
    }

    @Test fun recreationKeepsLaterSelectionOverLaunchIntent() {
        val prefs = PreferenceStorage(ctx)
        val firstId = prefs.places.first().id
        val secondId = prefs.addPlace(name = "B").id
        val intent = Intent(ctx, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_PLACE, secondId)

        val controller = Robolectric.buildActivity(MainActivity::class.java, intent).setup()

        assertEquals(secondId, prefs.selectedPlace)

        prefs.selectedPlace = firstId
        controller.recreate()
        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(firstId, prefs.selectedPlace)
    }

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
}
