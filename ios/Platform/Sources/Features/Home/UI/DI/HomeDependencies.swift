import HomePresentation

/// What the app hands the home screen. A plain value, no DI framework (profile §5).
public struct HomeDependencies {
    /// Must be cheap and free of side effects: SwiftUI may call it more than once while the screen
    /// keeps the first view model. Work starts in `onEnter`, never in `init`.
    public let makeViewModel: @MainActor () -> HomeViewModel
    public let todayUiMapper: TodayUiMapper

    public init(makeViewModel: @escaping @MainActor () -> HomeViewModel, todayUiMapper: TodayUiMapper) {
        self.makeViewModel = makeViewModel
        self.todayUiMapper = todayUiMapper
    }
}
