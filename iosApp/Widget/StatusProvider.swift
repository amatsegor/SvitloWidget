import SvitlografCore
import WidgetKit

/// One entry for every moment the widget's look changes, from the App Group's saved data.
struct StatusProvider: AppIntentTimelineProvider {
    func placeholder(in context: Context) -> StatusEntry {
        StatusEntry(.previewOn)
    }

    func snapshot(for configuration: SelectPlaceIntent, in context: Context) async -> StatusEntry {
        let state = AppleStatus.shared.current(placeId: placeId(configuration), nowMs: nowMs)

        return StatusEntry(model(state))
    }

    func timeline(
        for configuration: SelectPlaceIntent,
        in context: Context
    ) async -> Timeline<StatusEntry> {
        let states = AppleStatus.shared.timeline(placeId: placeId(configuration), nowMs: nowMs)
        let entries = states.map { StatusEntry(model($0)) }
        let last = entries.last?.date ?? .now

        return Timeline(entries: entries, policy: .after(last.addingTimeInterval(Self.reloadDelay)))
    }

    private static let reloadDelay: TimeInterval = 15 * 60

    private var nowMs: Int64 { Date.now.milliseconds }

    /// Zero asks for the selected address.
    private func placeId(_ configuration: SelectPlaceIntent) -> Int32 {
        Int32(configuration.place?.id ?? 0)
    }

    private func model(_ state: StatusState) -> StatusModel {
        StatusModel(state, languageTag: AppGroup.shared.languageTag)
    }
}
