import Foundation
import Observation

/// The app's navigation stack, bound to `NavigationStack(path:)`.
///
/// - Pushing the route already on top does nothing: a double tap opens one screen, not two.
/// - Back on the root does nothing: iOS apps do not close themselves.
/// - The path survives the app being ended in the background through `encodedPath()` and
///   `restorePath(from:)`; a path that no longer decodes (an older version's routes) starts at the root.
@MainActor
@Observable
public final class Router<Route: Hashable & Codable & Sendable> {
    public var path: [Route] = []

    public init() {}

    public func perform(_ command: NavigationCommand<Route>) {
        switch command {
        case .push(let route):
            guard path.last != route else { return }
            path.append(route)
        case .back:
            guard !path.isEmpty else { return }
            path.removeLast()
        case .backToRoot:
            path.removeAll()
        case .replaceStack(let routes):
            path = routes
        }
    }

    public func encodedPath() -> Data? {
        try? JSONEncoder().encode(path)
    }

    public func restorePath(from data: Data?) {
        guard let data, let routes = try? JSONDecoder().decode([Route].self, from: data) else {
            path = []
            return
        }
        path = routes
    }
}
