package app.svitlograf.ui.main

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeUIViewController
import app.svitlograf.ui.component.LocalWidgetPreview
import app.svitlograf.ui.component.WidgetPreviewState
import app.svitlograf.ui.island.LocalNativeComponents
import app.svitlograf.ui.island.NativeComponents
import app.svitlograf.ui.island.NativeIsland
import app.svitlograf.ui.status.StatusInput
import app.svitlograf.ui.status.StatusState
import app.svitlograf.ui.theme.SvitlografTheme
import platform.UIKit.UIViewController

/** The settings screen for the Swift app; [components] is its SwiftUI factory. */
fun mainViewController(
    components: NativeComponents,
    shell: AppShell,
    inbox: AppInbox,
): UIViewController = ComposeUIViewController {
    AppLocaleContent {
        SvitlografTheme {
            CompositionLocalProvider(
                LocalNativeComponents provides components,
                LocalAppShell provides shell,
                LocalWidgetPreview provides { preview, modifier ->
                    StatusIsland(preview, modifier)
                },
            ) {
                MainScreen(remember { IosMainHost(shell, inbox) })
            }
        }
    }
}

@Composable
private fun StatusIsland(preview: WidgetPreviewState, modifier: Modifier) {
    val state = StatusState.create(StatusInput.from(preview))

    NativeIsland(
        spec = state,
        make = { components, sizing -> components.statusCard(state, sizing) },
        modifier = modifier.fillMaxWidth(),
    )
}
