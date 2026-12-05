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
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast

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
        assertTrue(texts(activity).contains("Розташування"))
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

    @Test fun sharedTextWithoutChannelLinkIsReported() {
        launchWithSharedText("привіт")

        assertEquals(
            "Це не схоже на посилання на канал Telegram",
            ShadowToast.getTextOfLatestToast(),
        )
    }

    @Test fun recreationDoesNotReapplySharedText() {
        val controller = launchWithSharedText("привіт")
        val shown = ShadowToast.shownToastCount()

        controller.recreate()
        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(shown, ShadowToast.shownToastCount())
    }

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    private fun launchWithSharedText(text: String): ActivityController<MainActivity> {
        val intent = Intent(ctx, MainActivity::class.java)
            .setAction(Intent.ACTION_SEND)
            .putExtra(Intent.EXTRA_TEXT, text)
        val controller = Robolectric.buildActivity(MainActivity::class.java, intent).setup()

        shadowOf(Looper.getMainLooper()).idle()

        return controller
    }
}
