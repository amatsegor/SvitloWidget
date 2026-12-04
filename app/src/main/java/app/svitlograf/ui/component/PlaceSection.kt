package app.svitlograf.ui.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.R
import app.svitlograf.ui.label
import app.svitlograf.ui.preview.PlaceSectionFakes
import app.svitlograf.ui.theme.SegBottom
import app.svitlograf.ui.theme.SegMid
import app.svitlograf.ui.theme.SegTop
import app.svitlograf.ui.theme.SvitlografTheme

/** The settings of the selected place: name, region, group and its two notification switches. */
@Composable
fun PlaceSection(
    state: PlaceSectionState,
    actions: PlaceSectionActions,
    focusName: Boolean,
    onFocusHandled: () -> Unit,
) {
    val place = state.place

    Text(
        if (state.showPlaceName) place.label() else stringResource(R.string.section_location),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, top = 24.dp, bottom = 10.dp),
    )

    SegCard(shape = SegTop) {
        PlaceNameField(place, focusName, onFocusHandled, actions::rename)
    }

    Spacer(Modifier.height(2.dp))

    SegCard(shape = SegMid) {
        RegionField(state.regions, state.region, state.hasFeed, actions::setRegion)
    }

    Spacer(Modifier.height(2.dp))

    SegCard(shape = SegMid) {
        GroupChips(
            state.region?.sortedGroups.orEmpty(),
            place.group,
            actions::setGroup
        )
    }

    Spacer(Modifier.height(2.dp))

    SegCard(shape = SegMid) {
        SwitchRow(
            R.string.notify_changes,
            R.string.notify_changes_sub,
            place.notifyChanges,
            actions::setNotifyChanges
        )
    }

    Spacer(Modifier.height(2.dp))

    SegCard(shape = SegBottom) {
        SwitchRow(
            R.string.notify_before,
            R.string.notify_before_sub,
            place.notifyBefore,
            actions::setNotifyBefore
        )
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PlaceSectionConfiguredPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            PlaceSection(
                PlaceSectionFakes.configured,
                PlaceSectionFakes.actions,
                focusName = false
            ) {}
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PlaceSectionNoFeedPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            PlaceSection(
                PlaceSectionFakes.noFeed,
                PlaceSectionFakes.actions,
                focusName = false
            ) {}
        }
    }
}
