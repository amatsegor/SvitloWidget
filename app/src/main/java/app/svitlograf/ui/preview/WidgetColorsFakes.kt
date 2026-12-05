package app.svitlograf.ui.preview

import androidx.compose.ui.graphics.Color
import androidx.glance.unit.ColorProvider
import app.svitlograf.R
import app.svitlograf.widget.WidgetColor
import app.svitlograf.widget.WidgetColors

/**
 * Fixed widget palettes for the Glance previews: Android Studio renders them in the light theme
 * only, so every role is fixed, the `shape_*` drawables and the countdown included, and the dark
 * previews are dark throughout. Hex values from `values/colors.xml` and `values-night/colors.xml`.
 */
object WidgetColorsFakes {
    val light = WidgetColors(
        mapOf(
            R.color.w_surface to fixed(0xFFF3EDF7),
            R.color.w_on_surface to fixed(0xFF1D1B20),
            R.color.w_on_surface_variant to fixed(0xFF49454F),
            R.color.w_track to fixed(0xFFE2DCE7),
            R.color.w_pill to fixed(0xFFE8DEF8),
            R.color.w_on_pill to fixed(0xFF1D192B),
            R.color.w_row to fixed(0xFFECE6F0),
            R.color.w_error to fixed(0xFFBA1A1A),
            R.color.power_on to fixed(0xFF2E9E5B),
            R.color.power_off to fixed(0xFFE0473F),
            R.color.power_on_container to fixed(0xFFC4EED0),
            R.color.power_on_on_container to fixed(0xFF00391B),
            R.color.power_off_container to fixed(0xFFFFDAD6),
            R.color.power_off_on_container to fixed(0xFF410002),
        ),
    )

    val dark = WidgetColors(
        mapOf(
            R.color.w_surface to fixed(0xFF1D1B20),
            R.color.w_on_surface to fixed(0xFFE6E0E9),
            R.color.w_on_surface_variant to fixed(0xFFCAC4D0),
            R.color.w_track to fixed(0xFF36343B),
            R.color.w_pill to fixed(0xFF4A4458),
            R.color.w_on_pill to fixed(0xFFE8DEF8),
            R.color.w_row to fixed(0xFF2B2930),
            R.color.w_error to fixed(0xFFFFB4AB),
            R.color.power_on to fixed(0xFF6FD99A),
            R.color.power_off to fixed(0xFFFF8A80),
            R.color.power_on_container to fixed(0xFF14502F),
            R.color.power_on_on_container to fixed(0xFFB8F3CA),
            R.color.power_off_container to fixed(0xFF7E1E19),
            R.color.power_off_on_container to fixed(0xFFFFDAD6),
        ),
    )

    /** The same colour by day and by night, in place of the role's resource. */
    private fun fixed(argb: Long): WidgetColor {
        val color = Color(argb)

        return WidgetColor(ColorProvider(color), fixed = color)
    }
}
