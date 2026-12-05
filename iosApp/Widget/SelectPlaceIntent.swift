import AppIntents
import WidgetKit

/// The widget's Edit menu: which address it shows.
struct SelectPlaceIntent: WidgetConfigurationIntent {
    static let title: LocalizedStringResource = "widget_place"

    @Parameter(title: "widget_place")
    var place: PlaceEntity?
}
