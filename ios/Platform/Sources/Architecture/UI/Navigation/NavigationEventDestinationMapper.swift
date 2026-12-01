import ArchitecturePresentation

/// Maps a feature's navigation event to a command on the app's stack. Only the app implements it.
/// `nil` means the event is not one this app handles, which a unit test of the mapper must rule out.
public protocol NavigationEventDestinationMapper<Route> {
    associatedtype Route: Hashable & Sendable

    func toCommand(_ event: any PresentationNavigationEvent) -> NavigationCommand<Route>?
}
