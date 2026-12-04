package app.svitlograf

import android.animation.ValueAnimator
import android.appwidget.AppWidgetManager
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
import androidx.core.view.drawToBitmap
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import app.svitlograf.ui.ConfigResult
import app.svitlograf.ui.Main
import app.svitlograf.ui.MainRoute
import app.svitlograf.ui.SvitlografTheme
import app.svitlograf.ui.WidgetConfig
import app.svitlograf.ui.WidgetConfigRoute

/**
 * The only activity: hosts the settings screen, and the widget address picker when started with
 * APPWIDGET_CONFIGURE (the `.WidgetConfigActivity` manifest alias).
 */
class MainActivity : AppCompatActivity() {
    /** Non-null in config mode. */
    private var widgetId: Int? = null
    private lateinit var locales: LocaleList

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        locales = resources.configuration.locales

        if (intent?.action == AppWidgetManager.ACTION_APPWIDGET_CONFIGURE) {
            val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
            if (id == AppWidgetManager.INVALID_APPWIDGET_ID) {
                finish()
                return
            }
            widgetId = id
        } else {
            Notifier.createChannels(this)
            Sync.schedulePeriodic(this)
            if (Store.load(this) == null) Sync.now(this)
            // A recreation reuses the last delivered intent; its address must not override the user's later choice.
            if (savedInstanceState == null) selectFromIntent(intent)
        }

        val initial: NavKey = widgetId?.let { WidgetConfig(it) } ?: Main
        setContent {
            SvitlografTheme {
                val backStack = rememberNavBackStack(initial)
                NavDisplay(
                    backStack = backStack,
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                    entryProvider = entryProvider {
                        entry<Main> { MainRoute() }
                        entry<WidgetConfig> { key -> WidgetConfigRoute(key.widgetId, ::finishConfig) }
                    },
                )
            }
        }
    }

    private fun finishConfig(r: ConfigResult) {
        val id = widgetId ?: return
        setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
        // Some launchers root the configure activity in its own task.
        if (!r.openApp && isTaskRoot) finishAndRemoveTask() else finish()
        // After finish(): a live instance of this class on top would get the start delivered to itself (singleTop).
        if (r.openApp) {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .putExtra(EXTRA_PLACE, r.placeId)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // A CONFIGURE intent reaching a main instance is ignored: the launcher's for-result start is already cancelled.
        if (widgetId == null && intent.action != AppWidgetManager.ACTION_APPWIDGET_CONFIGURE) selectFromIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        if (widgetId == null) {
            // Language may have changed: refresh channel names and the home-screen widgets.
            Notifier.createChannels(this)
            Widget.updateAll(this)
            Alarms.reschedule(this)
        }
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
        if (widgetId == null) {
            Notifier.createChannels(this)
            Widget.updateAll(this)
        }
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
