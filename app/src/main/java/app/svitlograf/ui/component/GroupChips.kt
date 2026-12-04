package app.svitlograf.ui.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.R
import app.svitlograf.ui.preview.PreviewFakes
import app.svitlograf.ui.theme.SvitlografTheme

/** The outage groups as chips; tapping the [selected] one again clears it (null). */
@Composable
fun GroupChips(groups: List<String>, selected: String?, onSelect: (group: String?) -> Unit) {
    Text(
        stringResource(R.string.group),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )

    Text(
        stringResource(R.string.group_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.padding(top = 10.dp),
    ) {
        groups.forEach { group ->
            val isSelected = group == selected

            FilterChip(
                selected = isSelected,
                onClick = { onSelect(if (isSelected) null else group) },
                label = { Text(group, textAlign = TextAlign.Center) },
                leadingIcon = if (isSelected) {
                    {
                        Icon(
                            painterResource(R.drawable.ic_check),
                            null,
                            Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else null,
                modifier = Modifier.defaultMinSize(minWidth = 56.dp),
            )
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupChipsSelectedPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            GroupChips(PreviewFakes.groups, selected = "2.1") {}
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupChipsUnselectedPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            GroupChips(PreviewFakes.groups, selected = null) {}
        }
    }
}
