package app.svitlograf.ui.system

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * Shows the system notification-permission dialog once, when the screen first appears and [needed]
 * is true. The "asked" flag survives configuration changes, so a rotation does not ask again.
 * [onResult] runs after the user answers.
 */
@Composable
fun NotificationPermissionRequest(needed: Boolean, onResult: () -> Unit) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        onResult()
    }
    var asked by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // The permission exists from Android 13; [needed] is already false below it.
        if (!asked && needed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            asked = true
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
