package app.svitlograf

import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import app.svitlograf.ui.UiClock
import app.svitlograf.ui.WidgetConfigViewModel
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
import java.io.File
import java.time.LocalDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "uk")
class WidgetConfigViewModelTest {
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private lateinit var prefs: Prefs
    private var widgetId = 0

    @Before fun setup() {
        File(ctx.filesDir, "feed.json").writeText(javaClass.getResource("/sample.json")!!.readText())
        UiClock.fixed = LocalDateTime.of(2026, 11, 4, 13, 22)
        WorkManagerTestInitHelper.initializeTestWorkManager(ctx)
        prefs = Prefs(ctx)
        widgetId = shadowOf(AppWidgetManager.getInstance(ctx)).createWidget(Widget::class.java, R.layout.widget)
    }

    @After fun reset() {
        UiClock.fixed = null
    }

    private fun vm() = WidgetConfigViewModel(ctx as Application, widgetId)

    @Test fun itemsCarryPowerAndConfiguredState() {
        prefs.updatePlace(prefs.places.first().copy(region = "odeska-oblast", group = "2.1"))
        prefs.addPlace("Мама")
        val items = vm().state.value.items
        assertEquals(Power.ON, items[0].power)
        assertTrue(items[0].place.configured)
        assertFalse(items[1].place.configured)
        assertNull(items[1].region)
    }

    @Test fun currentIsBoundPlace() {
        prefs.addPlace("Мама")
        assertNull(vm().state.value.current)
        prefs.bindWidget(widgetId, prefs.places[1].id)
        assertEquals(prefs.places[1].id, vm().state.value.current)
    }

    @Test fun chooseConfiguredBindsWithoutOpeningApp() {
        prefs.updatePlace(prefs.places.first().copy(region = "odeska-oblast", group = "2.1"))
        val other = prefs.addPlace("Мама")
        val first = prefs.places.first().id
        prefs.selectedPlace = other.id
        val r = vm().choose(first)
        assertEquals(first, r.placeId)
        assertFalse(r.openApp)
        assertEquals(first, prefs.placeForWidget(widgetId)?.id)
        assertEquals(other.id, prefs.selectedPlace)
    }

    @Test fun chooseUnconfiguredOpensApp() {
        prefs.updatePlace(prefs.places.first().copy(region = "odeska-oblast", group = "2.1"))
        val empty = prefs.addPlace("Мама")
        val r = vm().choose(empty.id)
        assertTrue(r.openApp)
        assertEquals(empty.id, prefs.selectedPlace)
        assertTrue(prefs.isBound(widgetId))
    }

    @Test fun newAddressReusesSingleEmptyPlace() {
        val only = prefs.places.single().id
        val r = vm().newAddress()!!
        assertEquals(only, r.placeId)
        assertTrue(r.openApp)
        assertEquals(1, prefs.places.size)
    }

    @Test fun newAddressAddsWhenFirstIsConfigured() {
        prefs.updatePlace(prefs.places.first().copy(region = "odeska-oblast", group = "2.1"))
        val r = vm().newAddress()!!
        assertEquals(2, prefs.places.size)
        assertEquals(prefs.places[1].id, r.placeId)
    }

    @Test fun newAddressAtMaxIsNull() {
        repeat(Place.MAX - 1) { prefs.addPlace() }
        val vm = vm()
        assertFalse(vm.state.value.canAdd)
        assertNull(vm.newAddress())
        assertEquals(Place.MAX, prefs.places.size)
    }
}
