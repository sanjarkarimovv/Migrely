public enum HomeViewState: Equatable, Sendable {
    case loading
    case loaded(today: TodayPresentationModel)
}
