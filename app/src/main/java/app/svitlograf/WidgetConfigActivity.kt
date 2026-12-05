package app.svitlograf

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import app.svitlograf.localization.LanguageManager
import app.svitlograf.storage.FeedStorage
import app.svitlograf.storage.PreferenceStorage
import app.svitlograf.ui.theme.SvitlografTheme
import app.svitlograf.ui.widgetconfig.WidgetConfigResult
import app.svitlograf.ui.widgetconfig.WidgetConfigScreen
import app.svitlograf.ui.widgetconfig.WidgetConfigViewModel
import app.svitlograf.widget.WidgetUpdater

/**
 * Widget address picker, started with APPWIDGET_CONFIGURE (widget_info.xml); its theme has no
 * splash.
 */
class WidgetConfigActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        LanguageManager.applyDefault(resources.configuration)

        widgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(RESULT_CANCELED, resultIntent())
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        // Not the activity: the ViewModel outlives it on rotation.
        val app = application

        setContent {
            SvitlografTheme {
                WidgetConfigScreen(
                    createViewModel = {
                        WidgetConfigViewModel(
                            prefs = PreferenceStorage(app),
                            feedStorage = FeedStorage(app),
                            widgetId = widgetId,
                            onBound = { WidgetUpdater.update(app, it) },
                        )
                    },
                    onDone = ::finishConfig,
                )
            }
        }
    }

    private var widgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    private fun finishConfig(configResult: WidgetConfigResult) {
        setResult(RESULT_OK, resultIntent())
        // Some launchers root the configure activity in its own task.
        if (!configResult.openApp && isTaskRoot) finishAndRemoveTask() else finish()

        if (configResult.openApp) openApp(configResult.placeId)
    }

    private fun openApp(placeId: Int) {
        startActivity(
            Intent(this, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_PLACE, placeId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        )
    }

    private fun resultIntent() = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
}
