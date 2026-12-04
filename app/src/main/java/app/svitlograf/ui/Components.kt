package app.svitlograf.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.svitlograf.Place
import app.svitlograf.Power
import app.svitlograf.R

/** Segmented list cards (Android 16+ settings look): big outer corners, small inner ones. */
fun segShape(index: Int, count: Int): Shape {
    val top = if (index == 0) 28.dp else 6.dp
    val bottom = if (index == count - 1) 28.dp else 6.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomEnd = bottom, bottomStart = bottom)
}

val SegSingle: Shape = RoundedCornerShape(28.dp)
val SegTop: Shape = segShape(0, 2)
val SegMid: Shape = RoundedCornerShape(6.dp)
val SegBottom: Shape = segShape(1, 2)

@Composable
fun SegCard(
    modifier: Modifier = Modifier,
    shape: Shape = SegSingle,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CardDefaults.cardColors(containerColor = color)
    val inner: @Composable ColumnScope.() -> Unit = {
        Column(Modifier.padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = 14.dp), content = content)
    }
    if (onClick != null) Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = shape, colors = colors, content = inner)
    else Card(modifier = modifier.fillMaxWidth(), shape = shape, colors = colors, content = inner)
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, top = 24.dp, bottom = 10.dp),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
fun RowTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
}

@Composable
fun RowSub(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Same look as the badge_*.xml layer-lists, which painterResource cannot load. */
@Composable
fun PowerBadge(power: Power, configured: Boolean) {
    val (container, onContainer, icon) = when {
        configured && power == Power.ON -> Triple(R.color.power_on_container, R.color.power_on_on_container, R.drawable.ic_bolt)
        configured && power == Power.OFF -> Triple(R.color.power_off_container, R.color.power_off_on_container, R.drawable.ic_bolt_off)
        else -> Triple(R.color.w_track, R.color.w_on_surface_variant, R.drawable.ic_bolt)
    }
    Box(Modifier.size(40.dp).background(colorResource(container), CircleShape), contentAlignment = Alignment.Center) {
        Icon(painterResource(icon), null, Modifier.size(18.dp), tint = colorResource(onContainer))
    }
}

/** Mirrors Context.lang(), but follows the Compose configuration so it recomposes on a language change. */
@Composable
fun appLang(): String = if (LocalConfiguration.current.locales[0].language == "uk") "uk" else "en"

@Composable
fun Place.label(): String = name.ifBlank { stringResource(R.string.place_default, id) }
