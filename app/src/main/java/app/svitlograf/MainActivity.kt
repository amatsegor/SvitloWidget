package app.svitlograf

import android.animation.ValueAnimator
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.animation.doOnEnd
import androidx.core.graphics.drawable.toDrawable
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.drawToBitmap
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import app.svitlograf.ui.Main
import app.svitlograf.ui.MainRoute
import app.svitlograf.ui.SvitlografTheme

/** The app's Compose host (settings screen). The widget address picker is [WidgetConfigActivity]. */
class MainActivity : AppCompatActivity() {
    private lateinit var locales: LocaleList

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        locales = resources.configuration.locales
        Notifier.createChannels(this)
        Sync.schedulePeriodic(this)
        if (Store.load(this) == null) Sync.now(this)
        // A recreation reuses the last delivered intent; its address must not override the user's later choice.
        if (savedInstanceState == null) selectFromIntent(intent)

        setContent {
            SvitlografTheme {
                val backStack = rememberNavBackStack(Main)
                NavDisplay(
                    backStack = backStack,
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                    entryProvider = entryProvider {
                        entry<Main> { MainRoute() }
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        selectFromIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        // Language may have changed: refresh channel names and the home-screen widgets.
        Notifier.createChannels(this)
        Widget.updateAll(this)
        Alarms.reschedule(this)
    }

    private fun selectFromIntent(i: Intent?) {
        val id = i?.getIntExtra(EXTRA_PLACE, -1) ?: -1
        if (id > 0) Prefs(this).let { if (it.place(id) != null) it.selectedPlace = id }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        val changed = newConfig.locales != locales
        val decor = window.decorView
        // Taken before recomposition: it still shows the old language.
        val snapshot = if (changed && decor.isLaidOut && decor.width > 0 && decor.height > 0) {
            decor.drawToBitmap().toDrawable(resources)
        } else null
        super.onConfigurationChanged(newConfig)
        // Below 33 AppCompat calls this directly, without dispatching to the views; Compose needs it.
        if (Build.VERSION.SDK_INT < 33) decor.dispatchConfigurationChanged(newConfig)
        if (!changed) return
        locales = newConfig.locales
        Notifier.createChannels(this)
        Widget.updateAll(this)
        snapshot ?: return
        snapshot.setBounds(0, 0, decor.width, decor.height)
        decor.overlay.add(snapshot)
        ValueAnimator.ofInt(255, 0).apply {
            duration = 180
            addUpdateListener { snapshot.alpha = it.animatedValue as Int }
            doOnEnd {
                decor.overlay.remove(snapshot)
                snapshot.bitmap.recycle()
            }
            start()
        }
    }

    companion object {
        const val EXTRA_PLACE = "place"
    }
}
