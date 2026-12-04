package app.svitlograf.ui.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.R
import app.svitlograf.localization.AppLanguage
import app.svitlograf.model.Region
import app.svitlograf.ui.preview.PreviewFakes
import app.svitlograf.ui.theme.SvitlografTheme
import java.text.Collator

/**
 * A dropdown of [regions] sorted by their localized name, showing [selected].
 * Without data ([hasData] false) it shows "no data yet" and stays closed.
 */
@Composable
fun RegionField(
    regions: List<Region>,
    selected: Region?,
    hasData: Boolean,
    onSelect: (regionId: String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val locale = LocalLocale.current
    val language = AppLanguage.ofTexts(locale.platformLocale).tag
    val sortedRegions = remember(regions, locale, language) {
        val collator = Collator.getInstance(locale.platformLocale)
        regions.sortedWith(compareBy(collator) { it.name(language) })
    }

    ExposedDropdownMenuBox(expanded, onExpandedChange = { if (hasData) expanded = it }) {
        OutlinedTextField(
            value = if (!hasData) {
                stringResource(R.string.no_data_yet)
            } else {
                selected?.name(language).orEmpty()
            },
            onValueChange = {},
            readOnly = true,
            enabled = hasData,
            label = { Text(stringResource(R.string.region)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )

        ExposedDropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            sortedRegions.forEach { region ->
                DropdownMenuItem(
                    text = { Text(region.name(language)) },
                    onClick = {
                        onSelect(region.id)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RegionFieldSelectedPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            RegionField(PreviewFakes.regions, PreviewFakes.region, hasData = true) {}
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RegionFieldNoDataPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            RegionField(emptyList(), selected = null, hasData = false) {}
        }
    }
}
