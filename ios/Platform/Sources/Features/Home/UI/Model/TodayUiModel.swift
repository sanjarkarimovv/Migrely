public struct TodayUiModel: Equatable, Sendable {
    /// The full date in the user's language and calendar, for example "Tuesday, 1 December 2026".
    public let text: String

    public init(text: String) {
        self.text = text
    }
}
