package app.svitlograf.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.BuildConfig
import app.svitlograf.KYIV
import app.svitlograf.Place
import app.svitlograf.R
import app.svitlograf.RegionData
import app.svitlograf.Release
import java.text.Collator
import java.time.Instant
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Everything the main screen can do; every member is a no-op by default so previews can use `object : MainActions {}`. */
interface MainActions {
    fun selectPlace(id: Int) {}
    fun addPlace() {}
    fun rename(placeId: Int, text: String) {}
    fun setRegion(id: String) {}
    fun setGroup(g: String?) {}
    fun setNotifyChanges(b: Boolean) {}
    fun setNotifyBefore(b: Boolean) {}
    fun setMinutes(m: Int) {}
    fun setLanguage(tag: String) {}
    fun addWidget() {}
    fun deletePlace(id: Int) {}
    fun allowNotifications() {}
    fun allowExact() {}
    fun allowBattery() {}
    fun refreshNow() {}
    fun checkUpdates() {}
    fun startUpdate() {}
    fun openPrivacy() {}
}

private val LANGS = listOf("", "uk", "en")
private val footerFmt = DateTimeFormatter.ofPattern("dd.MM HH:mm", Locale.US)

fun sortedRegions(list: List<RegionData>, locale: Locale, lang: String): List<RegionData> =
    list.sortedWith(compareBy(Collator.getInstance(locale)) { it.name(lang) })

@Composable
fun MainScreen(state: MainUiState, actions: MainActions, widgetPreview: @Composable (Modifier) -> Unit) {
    val sb = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val focusManager = LocalFocusManager.current
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var focusName by remember { mutableStateOf(false) }
    val lang = appLang()
    val colors = MaterialTheme.colorScheme

    Scaffold(
        Modifier.nestedScroll(sb.nestedScrollConnection),
        topBar = { LargeFlexibleTopAppBar(title = { Text(stringResource(R.string.app_name)) }, scrollBehavior = sb) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { inner ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(inner)
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
        ) {
            Text(
                stringResource(R.string.app_subtitle),
                Modifier.padding(horizontal = 4.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )

            state.update?.let { update ->
                SegCard(Modifier.padding(top = 16.dp), color = colors.primaryContainer) {
                    Text(
                        stringResource(R.string.update_title, update.versionName),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onPrimaryContainer,
                    )
                    val notes = update.notes(lang).orEmpty()
                    if (notes.isNotBlank()) {
                        Text(
                            notes,
                            Modifier.padding(top = 4.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onPrimaryContainer,
                        )
                    }
                    if (state.downloading) {
                        LinearProgressIndicator(progress = { state.progress / 100f }, Modifier.fillMaxWidth().padding(top = 12.dp))
                    }
                    Button(onClick = actions::startUpdate, enabled = !state.downloading, modifier = Modifier.padding(top = 12.dp)) {
                        Text(
                            if (state.downloading) stringResource(R.string.update_downloading, state.progress)
                            else stringResource(R.string.update_install),
                        )
                    }
                }
            }

            Row(
                Modifier.padding(top = 16.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.places.forEach { pl ->
                    val selected = pl.id == state.place.id
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (!selected) {
                                // Saves the name field for the old address first.
                                focusManager.clearFocus()
                                actions.selectPlace(pl.id)
                            }
                        },
                        label = { Text(pl.label()) },
                        leadingIcon = if (selected) {
                            { Icon(painterResource(R.drawable.ic_check), null, Modifier.size(FilterChipDefaults.IconSize)) }
                        } else null,
                    )
                }
                if (state.canAdd) {
                    AssistChip(
                        onClick = {
                            focusManager.clearFocus()
                            actions.addPlace()
                            focusName = true
                        },
                        label = { Text(stringResource(R.string.add_place)) },
                        leadingIcon = {
                            Icon(painterResource(R.drawable.ic_add), null, Modifier.size(AssistChipDefaults.IconSize), tint = colors.primary)
                        },
                    )
                }
            }

            widgetPreview(Modifier.padding(top = 12.dp).fillMaxWidth().height(260.dp))

            SectionTitle(if (state.multi) state.place.label() else stringResource(R.string.section_location))

            SegCard(shape = SegTop) { NameField(state.place, actions, focusName) { focusName = false } }
            Spacer(Modifier.height(2.dp))

            SegCard(shape = SegMid) { RegionField(state, actions, lang) }
            Spacer(Modifier.height(2.dp))

            SegCard(shape = SegMid) {
                RowTitle(stringResource(R.string.group))
                RowSub(stringResource(R.string.group_hint))
                FlowRow(
                    Modifier.padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    state.region?.sortedGroups.orEmpty().forEach { g ->
                        val selected = g == state.place.group
                        FilterChip(
                            selected = selected,
                            onClick = { actions.setGroup(if (selected) null else g) },
                            modifier = Modifier.defaultMinSize(minWidth = 56.dp),
                            label = { Text(g, textAlign = TextAlign.Center) },
                            leadingIcon = if (selected) {
                                { Icon(painterResource(R.drawable.ic_check), null, Modifier.size(FilterChipDefaults.IconSize)) }
                            } else null,
                        )
                    }
                }
            }
            Spacer(Modifier.height(2.dp))

            SegCard(shape = SegMid) {
                SwitchRow(R.string.notify_changes, R.string.notify_changes_sub, state.place.notifyChanges, actions::setNotifyChanges)
            }
            Spacer(Modifier.height(2.dp))

            SegCard(shape = SegBottom) {
                SwitchRow(R.string.notify_before, R.string.notify_before_sub, state.place.notifyBefore, actions::setNotifyBefore)
            }

            Row(Modifier.padding(top = 8.dp).fillMaxWidth()) {
                FilledTonalButton(actions::addWidget, Modifier.weight(1f).height(52.dp).padding(end = 6.dp)) {
                    Icon(painterResource(R.drawable.ic_add), null, Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(stringResource(R.string.add_widget))
                }
                if (state.multi) {
                    TextButton(
                        onClick = { confirmDelete = true },
                        modifier = Modifier.weight(1f).height(52.dp).padding(start = 6.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.error),
                    ) { Text(stringResource(R.string.delete_place)) }
                } else {
                    // Keeps "Add widget" at half width, as the old INVISIBLE button did.
                    Spacer(Modifier.weight(1f))
                }
            }

            SectionTitle(stringResource(R.string.section_reminders))
            SegCard {
                RowTitle(stringResource(R.string.minutes_before))
                ConnectedToggleRow(
                    Modifier.padding(top = 10.dp),
                    labels = MINUTES.map { stringResource(R.string.minutes_fmt, it) },
                    selected = MINUTES.indexOf(state.minutes),
                ) { actions.setMinutes(MINUTES[it]) }
            }

            SectionTitle(stringResource(R.string.section_language))
            SegCard {
                ConnectedToggleRow(
                    Modifier,
                    labels = listOf(R.string.lang_system, R.string.lang_uk, R.string.lang_en).map { stringResource(it) },
                    selected = LANGS.indexOf(state.language).coerceAtLeast(0),
                ) { actions.setLanguage(LANGS[it]) }
            }

            if (state.needNotif || state.needExact || state.needBattery) {
                SegCard(Modifier.padding(top = 24.dp), color = colors.tertiaryContainer) {
                    Text(
                        stringResource(R.string.section_permissions),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onTertiaryContainer,
                    )
                    Text(
                        stringResource(R.string.permissions_sub),
                        Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onTertiaryContainer,
                    )
                    val rows = buildList {
                        if (state.needNotif) add(R.string.allow_notifications to actions::allowNotifications)
                        if (state.needExact) add(R.string.allow_exact to actions::allowExact)
                        if (state.needBattery) add(R.string.allow_background to actions::allowBattery)
                    }
                    rows.forEachIndexed { i, (label, onClick) ->
                        Button(
                            onClick = onClick,
                            modifier = Modifier.padding(top = if (i == 0) 12.dp else 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.tertiary, contentColor = colors.onTertiary),
                        ) { Text(stringResource(label)) }
                    }
                }
            }

            Button(actions::refreshNow, Modifier.padding(top = 24.dp).fillMaxWidth().height(56.dp)) {
                Icon(painterResource(R.drawable.ic_sync), null, Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.refresh_now))
            }

            val time = if (state.fetchedAt == 0L) stringResource(R.string.footer_never)
            else LocalDateTime.ofInstant(Instant.ofEpochMilli(state.fetchedAt), KYIV).format(footerFmt)
            val footer = buildList {
                add(stringResource(R.string.footer_updated, time))
                state.lastError?.let { add(stringResource(R.string.footer_error, it)) }
                add(stringResource(R.string.footer_source))
                add(stringResource(R.string.footer_version, BuildConfig.VERSION_NAME))
            }
            Text(
                footer.joinToString("\n"),
                Modifier.fillMaxWidth().padding(top = 20.dp, start = 4.dp, end = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            Row(Modifier.padding(top = 4.dp)) {
                if (state.updatesEnabled) TextButton(actions::checkUpdates) { Text(stringResource(R.string.check_updates)) }
                TextButton(actions::openPrivacy) { Text(stringResource(R.string.privacy_policy)) }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            text = { Text(stringResource(R.string.delete_place_confirm, state.place.label())) },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) } },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    actions.deletePlace(state.place.id)
                }) { Text(stringResource(R.string.delete)) }
            },
        )
    }
}

@Composable
private fun NameField(place: Place, actions: MainActions, focusRequested: Boolean, onFocusHandled: () -> Unit) {
    val focusManager = LocalFocusManager.current
    val nameFocus = remember { FocusRequester() }
    var text by rememberSaveable(place.id) { mutableStateOf(place.name) }
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(place.id, place.name) { if (!focused) text = place.name }
    LaunchedEffect(place.id) {
        if (focusRequested) {
            nameFocus.requestFocus()
            onFocusHandled()
        }
    }
    OutlinedTextField(
        value = text,
        onValueChange = { text = it.take(24) },
        label = { Text(stringResource(R.string.place_name)) },
        placeholder = { Text(stringResource(R.string.place_name_hint)) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = {
            actions.rename(place.id, text)
            focusManager.clearFocus()
        }),
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(nameFocus)
            .onFocusChanged { f ->
                if (focused && !f.isFocused) actions.rename(place.id, text)
                focused = f.isFocused
            },
    )
}

@Composable
private fun RegionField(state: MainUiState, actions: MainActions, lang: String) {
    var expanded by remember { mutableStateOf(false) }
    val locale = LocalConfiguration.current.locales[0]
    val sorted = remember(state.regions, locale, lang) { sortedRegions(state.regions, locale, lang) }
    ExposedDropdownMenuBox(expanded, onExpandedChange = { if (state.hasFeed) expanded = it }) {
        OutlinedTextField(
            value = if (!state.hasFeed) stringResource(R.string.no_data_yet) else state.region?.name(lang).orEmpty(),
            onValueChange = {},
            readOnly = true,
            enabled = state.hasFeed,
            label = { Text(stringResource(R.string.region)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            sorted.forEach { r ->
                DropdownMenuItem(
                    text = { Text(r.name(lang)) },
                    onClick = {
                        actions.setRegion(r.id)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun SwitchRow(@androidx.annotation.StringRes title: Int, @androidx.annotation.StringRes sub: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            RowTitle(stringResource(title))
            RowSub(stringResource(sub))
        }
        Switch(checked, onChange, Modifier.padding(start = 12.dp))
    }
}

@Composable
private fun ConnectedToggleRow(modifier: Modifier, labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
        labels.forEachIndexed { i, label ->
            val shapes = when (i) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                labels.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            FilledTonalToggleButton(
                checked = i == selected,
                onCheckedChange = { if (i != selected) onSelect(i) },
                shapes = shapes,
                modifier = Modifier.weight(1f).height(48.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
            ) { Text(label, maxLines = 1) }
        }
    }
}

private val fakeRegion = RegionData(
    "odeska-oblast", "Одеська область", "Odesa Region", false,
    mapOf("1.1" to emptyList(), "2.1" to emptyList(), "2.2" to emptyList()),
)
private val fakeUpdate = Release(99, "1.3.0", "x.apk", 1, "00", mapOf("en" to "Notes"))
private val fakeState = MainUiState(
    places = listOf(Place(1, "", "odeska-oblast", "2.1")),
    place = Place(1, "", "odeska-oblast", "2.1"),
    regions = listOf(fakeRegion),
    region = fakeRegion,
    hasFeed = true,
    fetchedAt = 1_762_000_000_000,
)

@Composable
private fun PreviewHost(state: MainUiState) {
    SvitlografTheme {
        MainScreen(state, object : MainActions {}) {
            Box(it.background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(24.dp)))
        }
    }
}

@Preview(showBackground = true, heightDp = 1800)
@Composable
private fun MainLightPreview() = PreviewHost(fakeState)

@Preview(showBackground = true, heightDp = 1800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MainDarkPreview() = PreviewHost(fakeState)

@Preview(showBackground = true, heightDp = 1800)
@Composable
private fun MainMultiPreview() {
    val second = Place(2, "Робота", "odeska-oblast", "1.1")
    PreviewHost(fakeState.copy(places = fakeState.places + second, place = second))
}

@Preview(showBackground = true, heightDp = 2000)
@Composable
private fun MainUpdatePreview() =
    PreviewHost(fakeState.copy(update = fakeUpdate, needNotif = true, needExact = true, needBattery = true, updatesEnabled = true))
