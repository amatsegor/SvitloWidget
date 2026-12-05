package app.svitlograf.widget

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList
import androidx.test.core.app.ApplicationProvider
import app.svitlograf.localization.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The widget picker's generated previews: when they're published again, and what they show. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en")
class WidgetPreviewPublisherTest {
    @Test fun publishesWhenTheLauncherHasNone() {
        val key = WidgetPreviewPublisher.key(ctx)

        assertTrue(WidgetPreviewPublisher.isStale(key, key, hasPreviews = false))
    }

    @Test fun publishesTheFirstTime() {
        val key = WidgetPreviewPublisher.key(ctx)

        assertTrue(WidgetPreviewPublisher.isStale(null, key, hasPreviews = true))
    }

    @Test fun keepsCurrentPreviews() {
        val key = WidgetPreviewPublisher.key(ctx)

        assertFalse(WidgetPreviewPublisher.isStale(key, key, hasPreviews = true))
    }

    @Test fun publishesAfterAnUpdate() {
        val key = WidgetPreviewPublisher.key(ctx)

        assertTrue(WidgetPreviewPublisher.isStale("0:en", key, hasPreviews = true))
    }

    @Test fun keyFollowsTheAppLanguage() {
        val english = WidgetPreviewPublisher.key(ctx)

        ctx.getSystemService(LocaleManager::class.java).applicationLocales =
            LocaleList.forLanguageTags("uk")

        assertNotEquals(english, WidgetPreviewPublisher.key(ctx))
    }

    @Test @Config(qualifiers = "uk") fun keyFollowsTheSystemLanguage() {
        assertTrue(WidgetPreviewPublisher.key(ctx).endsWith(":uk"))
    }

    @Test fun demoShowsNoClock() {
        val state = WidgetState.create(
            ctx,
            WidgetData.demo(AppLanguage.ENGLISH),
            widthDp = 250,
            heightDp = 160,
        )
        val countdown = state.countdown!!

        assertEquals("Group 2.1", state.header.subtitle)
        assertEquals("Off at 14:00", countdown.label)
        assertNull(countdown.endElapsed)
    }

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
}
