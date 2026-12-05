package app.svitlograf.ui.main

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import app.svitlograf.model.Place
import app.svitlograf.storage.FeedStorage
import app.svitlograf.storage.PreferenceStorage
import java.io.File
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
class MainViewModelTest {
    @Before fun setup() {
        val sampleJson = javaClass.getResource("/sample.json")!!.readText()
        File(ctx.filesDir, "feed.json").writeText(sampleJson)
        WorkManagerTestInitHelper.initializeTestWorkManager(ctx)

        prefs = PreferenceStorage(ctx)
        prefs.updatePlace(prefs.places.first().copy(region = "odeska-oblast", group = "2.1"))

        viewModel = MainViewModel(
            prefs = PreferenceStorage(ctx),
            feedStorage = FeedStorage(ctx),
            platform = AndroidMainPlatform(ctx as Application),
        )
        idle()
    }

    @Test fun regionChangeKeepsGroupThatExistsThere() {
        viewModel.setRegion("kyiv")
        idle()

        assertEquals("kyiv", place.region)
        assertEquals("2.1", place.group)
        assertEquals("kyiv", viewModel.state.value.place.region)
    }

    @Test fun regionChangeDropsMissingGroup() {
        viewModel.setGroup("2.2")
        viewModel.setRegion("kyiv")
        idle()

        assertEquals("kyiv", place.region)
        assertNull(place.group)
    }

    @Test fun tappingSelectedGroupClearsIt() {
        viewModel.setGroup(null)
        idle()

        assertNull(place.group)
        assertNull(viewModel.state.value.place.group)
    }

    @Test fun renameTrimsAndSkipsUnchanged() {
        val placeId = place.id

        viewModel.rename(placeId, "  Дім ")
        idle()

        assertEquals("Дім", place.name)

        val storedBefore = storedPlaces()
        viewModel.rename(placeId, "Дім")
        idle()

        assertEquals(storedBefore, storedPlaces())
    }

    @Test fun renameTargetsGivenPlaceAfterSelectionMoved() {
        val oldId = place.id

        viewModel.addPlace()
        idle()

        val newId = prefs.selectedPlace
        assertTrue(newId != oldId)

        viewModel.rename(oldId, "Стара")
        idle()

        assertEquals("Стара", prefs.place(oldId)!!.name)
        assertEquals("", prefs.place(newId)!!.name)
    }

    @Test fun addPlaceStopsAtMax() {
        repeat(Place.MAX + 1) { viewModel.addPlace() }
        idle()

        assertEquals(Place.MAX, prefs.places.size)
        assertFalse(viewModel.state.value.canAdd)
        assertEquals(Place.MAX, viewModel.state.value.places.size)
    }

    @Test fun deleteSelectsRemainingPlace() {
        viewModel.addPlace()
        idle()
        val addedId = prefs.selectedPlace

        viewModel.deletePlace(addedId)
        idle()

        assertEquals(1, prefs.places.size)
        assertEquals(prefs.places.single().id, prefs.selectedPlace)
        assertEquals(prefs.selectedPlace, viewModel.state.value.place.id)
    }

    @Test fun minutesPersist() {
        viewModel.setReminderMinutes(30)
        idle()

        assertEquals(30, prefs.minutesBefore)
        assertEquals(30, viewModel.state.value.reminderMinutes)
    }

    @Test fun prefsListenerRefreshesState() {
        PreferenceStorage(ctx).lastError = "boom"
        idle()

        assertEquals("boom", viewModel.state.value.lastError)
    }

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private lateinit var prefs: PreferenceStorage
    private lateinit var viewModel: MainViewModel
    private val place get() = prefs.place(prefs.selectedPlace)!!

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun storedPlaces(): String? = ctx
        .getSharedPreferences(PreferenceStorage.NAME, Context.MODE_PRIVATE)
        .getString("places", null)
}
