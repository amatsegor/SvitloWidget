package app.svitlograf.ui.widgetconfig

import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.glance.appwidget.R as GlanceR
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import app.svitlograf.Widget
import app.svitlograf.model.Place
import app.svitlograf.model.Power
import app.svitlograf.storage.FeedStorage
import app.svitlograf.storage.PreferenceStorage
import app.svitlograf.ui.UiClock
import app.svitlograf.widget.WidgetUpdater
import java.io.File
import kotlinx.datetime.LocalDateTime
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "uk")
class WidgetConfigViewModelTest {
    @Before fun setup() {
        val sampleJson = javaClass.getResource("/sample.json")!!.readText()
        File(ctx.filesDir, "feed.json").writeText(sampleJson)
        UiClock.fixed = LocalDateTime(2026, 11, 4, 13, 22)
        WorkManagerTestInitHelper.initializeTestWorkManager(ctx)

        prefs = PreferenceStorage(ctx)
        val widgetManager = shadowOf(AppWidgetManager.getInstance(ctx))
        widgetId = widgetManager.createWidget(
            Widget::class.java,
            GlanceR.layout.glance_default_loading_layout,
        )
    }

    @After fun reset() {
        UiClock.fixed = null
    }

    @Test fun itemsCarryPowerAndConfiguredState() {
        configureFirstPlace()
        prefs.addPlace(name = "Мама")

        val items = createViewModel().state.value.items

        assertEquals(Power.ON, items[0].power)
        assertTrue(items[0].place.configured)
        assertFalse(items[1].place.configured)
        assertNull(items[1].region)
    }

    @Test fun currentIsBoundPlace() {
        prefs.addPlace(name = "Мама")

        assertNull(createViewModel().state.value.current)

        prefs.bindWidget(widgetId, prefs.places[1].id)

        assertEquals(prefs.places[1].id, createViewModel().state.value.current)
    }

    @Test fun chooseConfiguredBindsWithoutOpeningApp() {
        configureFirstPlace()
        val other = prefs.addPlace(name = "Мама")
        val firstId = prefs.places.first().id
        prefs.selectedPlace = other.id

        val result = createViewModel().choose(firstId)

        assertEquals(firstId, result.placeId)
        assertFalse(result.openApp)
        assertEquals(firstId, prefs.placeForWidget(widgetId)?.id)
        assertEquals(other.id, prefs.selectedPlace)
    }

    @Test fun chooseUnconfiguredOpensApp() {
        configureFirstPlace()
        val empty = prefs.addPlace(name = "Мама")

        val result = createViewModel().choose(empty.id)

        assertTrue(result.openApp)
        assertEquals(empty.id, prefs.selectedPlace)
        assertTrue(prefs.isBound(widgetId))
    }

    @Test fun newAddressReusesSingleEmptyPlace() {
        val onlyId = prefs.places.single().id

        val result = createViewModel().newAddress()!!

        assertEquals(onlyId, result.placeId)
        assertTrue(result.openApp)
        assertEquals(1, prefs.places.size)
    }

    @Test fun newAddressAddsWhenFirstIsConfigured() {
        configureFirstPlace()

        val result = createViewModel().newAddress()!!

        assertEquals(2, prefs.places.size)
        assertEquals(prefs.places[1].id, result.placeId)
    }

    @Test fun newAddressAtMaxIsNull() {
        repeat(Place.MAX - 1) { prefs.addPlace() }

        val viewModel = createViewModel()

        assertFalse(viewModel.state.value.canAdd)
        assertNull(viewModel.newAddress())
        assertEquals(Place.MAX, prefs.places.size)
    }

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private lateinit var prefs: PreferenceStorage
    private var widgetId = 0

    private fun createViewModel() = WidgetConfigViewModel(
        prefs = PreferenceStorage(ctx),
        feedStorage = FeedStorage(ctx),
        widgetId = widgetId,
        onBound = { WidgetUpdater.update(ctx as Application, it) },
    )

    private fun configureFirstPlace() {
        prefs.updatePlace(prefs.places.first().copy(region = "odeska-oblast", group = "2.1"))
    }
}
