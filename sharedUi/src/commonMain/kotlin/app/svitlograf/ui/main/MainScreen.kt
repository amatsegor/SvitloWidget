package app.svitlograf.ui.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Devices.FOLDABLE
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.svitlograf.sharedui.resources.Res
import app.svitlograf.sharedui.resources.app_name
import app.svitlograf.sharedui.resources.app_subtitle
import app.svitlograf.ui.component.LanguageSection
import app.svitlograf.ui.component.MainFooter
import app.svitlograf.ui.component.PermissionsCard
import app.svitlograf.ui.component.PlaceEditor
import app.svitlograf.ui.component.RefreshButton
import app.svitlograf.ui.component.ReminderSection
import app.svitlograf.ui.component.UpdateCard
import app.svitlograf.ui.preview.MainScreenFakes
import app.svitlograf.ui.system.NotificationPermissionRequest
import app.svitlograf.ui.theme.SvitlografTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainScreen(host: MainHost) {
    val viewModel = viewModel { host.createViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect -> host.handle(effect) }
    }

    LaunchedEffect(viewModel, host) {
        host.channelLinks.collect(viewModel::attachChannel)
    }

    LifecycleResumeEffect(viewModel) {
        viewModel.onResume()
        onPauseOrDispose { }
    }

    NotificationPermissionRequest(state.needsNotificationPermission, onResult = viewModel::refresh)

    val actions = remember(viewModel, host) { MainActionRouter(viewModel, host) }

    MainScreenContent(state, actions)
}

@Composable
private fun MainScreenContent(state: MainUiState, actions: MainActions) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(Res.string.app_name)) },
                scrollBehavior = scrollBehavior
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
        ) {
            Text(
                stringResource(Res.string.app_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            state.update?.let {
                UpdateCard(
                    it,
                    state.downloading,
                    state.progress,
                    actions::startUpdate
                )
            }

            PlaceEditor(state.placeEditor, actions)

            ReminderSection(
                state.reminderChoices,
                state.reminderMinutes,
                actions::setReminderMinutes
            )

            LanguageSection(state.languages, state.language, actions::setLanguage)

            if (state.missingPermissions.isNotEmpty()) {
                PermissionsCard(state.missingPermissions, actions::allow)
            }

            RefreshButton(actions::refreshNow, Modifier.padding(top = 24.dp))

            MainFooter(
                state.fetchedAt,
                state.lastError,
                state.appVersion,
                onCheckUpdates = actions::checkUpdates.takeIf { state.updatesEnabled },
                onOpenPrivacy = actions::openPrivacy,
            )
        }
    }
}

@Preview(name = "Light", heightDp = 2100)
@Preview(name = "Light Fold", device = FOLDABLE)
@Preview(name = "Dark", heightDp = 2100, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun MainScreenSinglePlacePreview() = SvitlografTheme {
    MainScreenContent(MainScreenFakes.singlePlace, MainScreenFakes.actions)
}

@Preview(name = "Light", heightDp = 2100)
@Preview(name = "Dark", heightDp = 2100, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun MainScreenManyPlacesPreview() = SvitlografTheme {
    MainScreenContent(MainScreenFakes.manyPlaces, MainScreenFakes.actions)
}

@Preview(name = "Light", heightDp = 2300)
@Preview(name = "Dark", heightDp = 2300, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun MainScreenUpdateAndPermissionsPreview() = SvitlografTheme {
    MainScreenContent(MainScreenFakes.updateAndPermissions, MainScreenFakes.actions)
}
