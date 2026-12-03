public enum HomeViewState: Equatable, Sendable {
    case loading
    case loaded(today: TodayPresentationModel)
    /// Today's date could not be read. A failed read is a state of its own, never an empty screen.
    case unavailable
}
