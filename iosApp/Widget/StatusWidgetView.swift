import SwiftUI
import WidgetKit

/// Picks the layout for the widget's size; tapping anywhere opens the app on the address.
struct StatusWidgetView: View {
    let entry: StatusEntry

    @Environment(\.widgetFamily) private var family
    @Environment(\.widgetRenderingMode) private var renderingMode

    var body: some View {
        let l10n = L10n(languageTag: entry.model.languageTag)
        let style = TimelineStyle.widget(renderingMode)

        Group {
            switch family {
            case .systemMedium: MediumWidgetView(model: entry.model, l10n: l10n, style: style)
            case .systemLarge: LargeWidgetView(model: entry.model, l10n: l10n, style: style)
            default: SmallWidgetView(model: entry.model, l10n: l10n)
            }
        }
        .containerBackground(.fill.tertiary, for: .widget)
        .widgetURL(URL(string: "svitlograf://place/\(entry.model.placeId)"))
    }
}
