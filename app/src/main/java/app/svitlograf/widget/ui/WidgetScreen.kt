package app.svitlograf.widget.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import app.svitlograf.R
import app.svitlograf.ui.preview.WidgetColorsFakes
import app.svitlograf.ui.preview.WidgetStateFakes
import app.svitlograf.widget.LocalWidgetColors
import app.svitlograf.widget.WidgetClicks
import app.svitlograf.widget.WidgetColors
import app.svitlograf.widget.WidgetData
import app.svitlograf.widget.WidgetPlan
import app.svitlograf.widget.WidgetState

/** The whole widget for [data] at the size being composed; without [clicks] it ignores taps. */
@Composable
fun WidgetScreen(data: WidgetData, clicks: WidgetClicks?) {
    val ctx = LocalContext.current
    val size = LocalSize.current

    val state = remember(ctx, data, size) {
        WidgetState.create(
            ctx,
            data,
            widthDp = size.width.value.toInt(),
            heightDp = size.height.value.toInt(),
        )
    }
    val theme = GlanceTheme.colors
    val colors = remember(ctx, theme) { WidgetColors.load(ctx, theme) }

    WidgetTheme(colors) { WidgetScreenContent(state, clicks) }
}

@Composable
private fun WidgetScreenContent(state: WidgetState, clicks: WidgetClicks?) {
    val colors = LocalWidgetColors.current
    val modifier = GlanceModifier
        .fillMaxSize()
        .background(
            ImageProvider(R.drawable.shape_widget),
            colorFilter = colors.surface.drawableTint,
        )
        .padding(16.dp)

    Column(clicks?.let { modifier.clickable(it.open) } ?: modifier) {
        WidgetHeader(state.header, clicks?.refresh)

        state.countdown?.let { countdown ->
            CountdownPill(countdown, modifier = GlanceModifier.padding(top = 10.dp))
        }

        state.emergencyBanner?.let { banner ->
            Text(
                banner,
                style = TextStyle(
                    color = colors.error.provider,
                    fontSize = WidgetPlan.LINE_TEXT_SP.sp,
                ),
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )
        }

        state.timeline?.let { timeline ->
            PowerTimeline(timeline, modifier = GlanceModifier.padding(top = 10.dp))
        }

        state.intervals?.let { intervals ->
            Text(
                intervals,
                style = TextStyle(
                    color = colors.onSurfaceVariant.provider,
                    fontSize = WidgetPlan.LINE_TEXT_SP.sp,
                ),
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
            )
        }

        state.upcoming?.let { upcoming ->
            // Pushes the list to the bottom of very tall widgets.
            Spacer(GlanceModifier.defaultWeight())

            UpcomingList(upcoming, modifier = GlanceModifier.padding(top = 12.dp))
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = WidgetStateFakes.MEDIUM_WIDTH_DP, heightDp = WidgetStateFakes.MEDIUM_HEIGHT_DP)
@Composable
private fun WidgetScreenMediumLightPreview() = WidgetTheme(WidgetColorsFakes.light) {
    WidgetScreenContent(WidgetStateFakes.medium(LocalContext.current), clicks = null)
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = WidgetStateFakes.MEDIUM_WIDTH_DP, heightDp = WidgetStateFakes.MEDIUM_HEIGHT_DP)
@Composable
private fun WidgetScreenMediumDarkPreview() = WidgetTheme(WidgetColorsFakes.dark) {
    WidgetScreenContent(WidgetStateFakes.medium(LocalContext.current), clicks = null)
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = WidgetStateFakes.MINI_WIDTH_DP, heightDp = WidgetStateFakes.MINI_HEIGHT_DP)
@Composable
private fun WidgetScreenMiniLightPreview() = WidgetTheme(WidgetColorsFakes.light) {
    WidgetScreenContent(WidgetStateFakes.mini(LocalContext.current), clicks = null)
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = WidgetStateFakes.MINI_WIDTH_DP, heightDp = WidgetStateFakes.MINI_HEIGHT_DP)
@Composable
private fun WidgetScreenMiniDarkPreview() = WidgetTheme(WidgetColorsFakes.dark) {
    WidgetScreenContent(WidgetStateFakes.mini(LocalContext.current), clicks = null)
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = WidgetStateFakes.TALL_WIDTH_DP, heightDp = WidgetStateFakes.TALL_HEIGHT_DP)
@Composable
private fun WidgetScreenTallLightPreview() = WidgetTheme(WidgetColorsFakes.light) {
    WidgetScreenContent(WidgetStateFakes.tall(LocalContext.current), clicks = null)
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = WidgetStateFakes.TALL_WIDTH_DP, heightDp = WidgetStateFakes.TALL_HEIGHT_DP)
@Composable
private fun WidgetScreenTallDarkPreview() = WidgetTheme(WidgetColorsFakes.dark) {
    WidgetScreenContent(WidgetStateFakes.tall(LocalContext.current), clicks = null)
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = WidgetStateFakes.MEDIUM_WIDTH_DP, heightDp = WidgetStateFakes.MEDIUM_HEIGHT_DP)
@Composable
private fun WidgetScreenEmergencyLightPreview() = WidgetTheme(WidgetColorsFakes.light) {
    WidgetScreenContent(WidgetStateFakes.emergency(LocalContext.current), clicks = null)
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = WidgetStateFakes.MEDIUM_WIDTH_DP, heightDp = WidgetStateFakes.MEDIUM_HEIGHT_DP)
@Composable
private fun WidgetScreenEmergencyDarkPreview() = WidgetTheme(WidgetColorsFakes.dark) {
    WidgetScreenContent(WidgetStateFakes.emergency(LocalContext.current), clicks = null)
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = WidgetStateFakes.MEDIUM_WIDTH_DP, heightDp = WidgetStateFakes.MEDIUM_HEIGHT_DP)
@Composable
private fun WidgetScreenNotSetLightPreview() = WidgetTheme(WidgetColorsFakes.light) {
    WidgetScreenContent(WidgetStateFakes.notSet(LocalContext.current), clicks = null)
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = WidgetStateFakes.MEDIUM_WIDTH_DP, heightDp = WidgetStateFakes.MEDIUM_HEIGHT_DP)
@Composable
private fun WidgetScreenNotSetDarkPreview() = WidgetTheme(WidgetColorsFakes.dark) {
    WidgetScreenContent(WidgetStateFakes.notSet(LocalContext.current), clicks = null)
}
