package app.svitlograf.ui.component

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.svitlograf.R
import app.svitlograf.model.Power
import app.svitlograf.ui.theme.SvitlografTheme

/** Same look as the badge_*.xml layer-lists, which painterResource cannot load. */
@Composable
fun PowerBadge(power: Power, configured: Boolean) {
    val (container, onContainer, icon) = when {
        configured && power == Power.ON -> Triple(
            R.color.power_on_container,
            R.color.power_on_on_container,
            R.drawable.ic_bolt
        )
        configured && power == Power.OFF -> Triple(
            R.color.power_off_container,
            R.color.power_off_on_container,
            R.drawable.ic_bolt_off
        )
        else -> Triple(R.color.w_track, R.color.w_on_surface_variant, R.drawable.ic_bolt)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .background(colorResource(container), CircleShape)
    ) {
        Icon(
            painterResource(icon),
            null,
            tint = colorResource(onContainer),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PowerBadgeOnPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            PowerBadge(Power.ON, configured = true)
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PowerBadgeOffPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            PowerBadge(Power.OFF, configured = true)
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PowerBadgeUnknownPreview() = SvitlografTheme {
    Surface {
        Column(Modifier.padding(16.dp)) {
            PowerBadge(Power.UNKNOWN, configured = false)
        }
    }
}
