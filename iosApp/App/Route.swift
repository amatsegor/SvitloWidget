/// A screen pushed on top of the settings screen.
enum Route: Hashable {
    case map
}

/// A native alert the app shows over the settings screen.
enum AppAlert: Identifiable {
    case badChannelLink
    case addWidgetHelp

    var id: Self { self }
}
