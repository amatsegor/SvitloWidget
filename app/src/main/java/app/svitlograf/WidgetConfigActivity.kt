package app.svitlograf

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import app.svitlograf.ui.ConfigResult
import app.svitlograf.ui.SvitlografTheme
import app.svitlograf.ui.WidgetConfigRoute

/** Widget address picker, started with APPWIDGET_CONFIGURE (widget_info.xml); its theme has no splash. */
class WidgetConfigActivity : AppCompatActivity() {
    private var widgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        widgetId = intent?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
        setResult(RESULT_CANCELED, result())
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        setContent { SvitlografTheme { WidgetConfigRoute(widgetId, ::finishConfig) } }
    }

    private fun finishConfig(r: ConfigResult) {
        setResult(RESULT_OK, result())
        // Some launchers root the configure activity in its own task.
        if (!r.openApp && isTaskRoot) finishAndRemoveTask() else finish()
        if (r.openApp) {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .putExtra(MainActivity.EXTRA_PLACE, r.placeId)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            )
        }
    }

    private fun result() = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
}
