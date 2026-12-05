import AppIntents

/// The widget's refresh button: the app's sync, run in the widget.
struct RefreshIntent: AppIntent {
    static let title: LocalizedStringResource = "refresh"

    @MainActor
    func perform() async throws -> some IntentResult {
        await SyncCoordinator().sync()

        return .result()
    }
}
