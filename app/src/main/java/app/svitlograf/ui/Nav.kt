package app.svitlograf.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Main : NavKey

@Serializable
data class WidgetConfig(val widgetId: Int) : NavKey
