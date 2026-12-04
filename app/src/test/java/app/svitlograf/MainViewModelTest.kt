package app.svitlograf

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import app.svitlograf.ui.MainViewModel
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "uk")
class MainViewModelTest {
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private lateinit var prefs: Prefs
    private lateinit var vm: MainViewModel

    @Before fun setup() {
        File(ctx.filesDir, "feed.json").writeText(javaClass.getResource("/sample.json")!!.readText())
        WorkManagerTestInitHelper.initializeTestWorkManager(ctx)
        prefs = Prefs(ctx)
        prefs.updatePlace(prefs.places.first().copy(region = "odeska-oblast", group = "2.1"))
        vm = MainViewModel(ctx as Application)
        idle()
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()
    private val place get() = prefs.place(prefs.selectedPlace)!!

    @Test fun regionChangeKeepsGroupThatExistsThere() {
        vm.setRegion("kyiv")
        idle()
        assertEquals("kyiv", place.region)
        assertEquals("2.1", place.group)
        assertEquals("kyiv", vm.state.value.place.region)
    }

    @Test fun regionChangeDropsMissingGroup() {
        vm.setGroup("2.2")
        vm.setRegion("kyiv")
        idle()
        assertEquals("kyiv", place.region)
        assertNull(place.group)
    }

    @Test fun tappingSelectedGroupClearsIt() {
        vm.setGroup(null)
        idle()
        assertNull(place.group)
        assertNull(vm.state.value.place.group)
    }

    @Test fun renameTrimsAndSkipsUnchanged() {
        val id = place.id
        vm.rename(id, "  Дім ")
        idle()
        assertEquals("Дім", place.name)
        val before = ctx.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE).getString("places", null)
        vm.rename(id, "Дім")
        idle()
        assertEquals(before, ctx.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE).getString("places", null))
    }

    @Test fun renameTargetsGivenPlaceAfterSelectionMoved() {
        val old = place.id
        vm.addPlace()
        idle()
        val new = prefs.selectedPlace
        assertTrue(new != old)
        vm.rename(old, "Стара")
        idle()
        assertEquals("Стара", prefs.place(old)!!.name)
        assertEquals("", prefs.place(new)!!.name)
    }

    @Test fun addPlaceStopsAtMax() {
        repeat(Place.MAX + 1) { vm.addPlace() }
        idle()
        assertEquals(Place.MAX, prefs.places.size)
        assertFalse(vm.state.value.canAdd)
        assertEquals(Place.MAX, vm.state.value.places.size)
    }

    @Test fun deleteSelectsRemainingPlace() {
        vm.addPlace()
        idle()
        val added = prefs.selectedPlace
        vm.deletePlace(added)
        idle()
        assertEquals(1, prefs.places.size)
        assertEquals(prefs.places.single().id, prefs.selectedPlace)
        assertEquals(prefs.selectedPlace, vm.state.value.place.id)
    }

    @Test fun minutesPersist() {
        vm.setMinutes(30)
        idle()
        assertEquals(30, prefs.minutesBefore)
        assertEquals(30, vm.state.value.minutes)
    }

    @Test fun prefsListenerRefreshesState() {
        Prefs(ctx).lastError = "boom"
        idle()
        assertEquals("boom", vm.state.value.lastError)
    }
}
