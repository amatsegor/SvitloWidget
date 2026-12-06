package app.svitlograf.ui.island

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitViewController
import platform.UIKit.UIViewController

/** One standard row; the height an island has until its view reports its own. */
private const val PLACEHOLDER_HEIGHT = 44.0

/**
 * Embeds a native view made by [make] over the Compose canvas, at the full width and the height
 * its content reports. [spec] is pushed to the view whenever it changes.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun NativeIsland(
    spec: Any,
    make: (NativeComponents, IslandSizing) -> UIViewController,
    modifier: Modifier = Modifier,
) {
    val components = LocalNativeComponents.current
    val sizing = remember { IslandSizing() }

    UIKitViewController(
        factory = { make(components, sizing) },
        update = { controller -> components.update(controller, spec) },
        properties = UIKitInteropProperties(
            interactionMode = UIKitInteropInteractionMode.Cooperative(),
            isNativeAccessibilityEnabled = true,
            placedAsOverlay = true,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height((sizing.reportedHeight ?: PLACEHOLDER_HEIGHT).dp),
    )
}
