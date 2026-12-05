import WidgetKit

/// The status at the moment [date]; the address's id is in the model.
struct StatusEntry: TimelineEntry {
    let date: Date
    let model: StatusModel

    init(_ model: StatusModel) {
        date = model.date
        self.model = model
    }
}
