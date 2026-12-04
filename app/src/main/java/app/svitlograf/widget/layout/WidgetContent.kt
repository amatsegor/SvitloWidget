package app.svitlograf.widget.layout

/**
 * What there is to show: [intervalLines] holds the screen lines each interval text ("Today: …",
 * "Tomorrow: …") takes, [alertLines] the emergency banner's (0 without one), [upcomingCount] the
 * number of upcoming outages.
 */
data class WidgetContent(val intervalLines: List<Int>, val alertLines: Int, val upcomingCount: Int)
