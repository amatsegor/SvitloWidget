package app.svitlograf.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Renders the selected address's home-screen widget. The app provides it; previews and platforms
 * without widgets get a same-size placeholder.
 */
val LocalWidgetPreview =
    staticCompositionLocalOf<@Composable (WidgetPreviewState, Modifier) -> Unit> {
        { _, modifier ->
            Box(
                modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(24.dp),
                    )
            )
        }
    }
