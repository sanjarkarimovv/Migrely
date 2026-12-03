/// What the app's navigation stack does in answer to a presentation navigation event.
public enum NavigationCommand<Route: Hashable & Sendable>: Equatable, Sendable {
    case push(Route)
    case back
    case backToRoot
    case replaceStack([Route])
}
