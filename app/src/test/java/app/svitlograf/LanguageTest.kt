package app.svitlograf

import android.app.LocaleManager
import android.content.Context
import android.os.Bundle
import android.os.LocaleList
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import app.svitlograf.localization.LanguageManager
import app.svitlograf.localization.localized
import app.svitlograf.model.Place
import app.svitlograf.schedule.FeedParser
import app.svitlograf.storage.PreferenceStorage
import app.svitlograf.widget.WidgetData
import app.svitlograf.widget.WidgetRenderer
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * System in English, app set to Ukrainian: the widget built from a background context must stay
 * Ukrainian.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en")
class LanguageTest {
    @Test @Config(sdk = [34]) fun widgetFollowsAppLanguageOnAndroid13Plus() {
        assertEquals("Power is off", status())

        ctx.getSystemService(LocaleManager::class.java).applicationLocales =
            LocaleList.forLanguageTags("uk")

        assertEquals("Світла немає", status())
        assertEquals("Світла немає", ctx.localized().getString(R.string.power_off))
    }

    @Test @Config(sdk = [30]) fun widgetFollowsAppLanguageBeforeAndroid13() {
        saveLanguage("uk")

        assertEquals("Світла немає", status())

        saveLanguage("")

        assertEquals("Power is off", status())
    }

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val region = FeedParser.parse(javaClass.getResource("/sample.json")!!.readText())
        .region("odeska-oblast")!!

    private fun status(): String {
        val now = LocalDateTime.of(2026, 11, 4, 15, 0)
        val place = Place(id = 1, name = "", region = region.id, group = "2.1")
        val data = WidgetData.from(
            PreferenceStorage(ctx),
            place,
            region,
            LanguageManager.selected(ctx),
            now,
        )

        val views = WidgetRenderer.build(ctx, data, Bundle(), clicks = null)

        return views
            .apply(ctx, FrameLayout(ctx))
            .findViewById<TextView>(R.id.status)
            .text
            .toString()
    }

    private fun saveLanguage(tag: String) {
        ctx.getSharedPreferences(PreferenceStorage.NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("language", tag)
            .commit()
    }
}
