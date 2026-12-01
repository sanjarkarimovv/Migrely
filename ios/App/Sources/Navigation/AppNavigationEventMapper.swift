import ArchitecturePresentation
import ArchitectureUI

/// Maps every feature's navigation events to commands on the app's stack. Each feature's event enum
/// gets its own exhaustive function, so a new case fails to compile until it is mapped.
struct AppNavigationEventMapper: NavigationEventDestinationMapper {
    func toCommand(_ event: any PresentationNavigationEvent) -> NavigationCommand<Route>? {
        if let event = event as? CommonPresentationNavigationEvent {
            return toCommand(event)
        }
        return nil
    }

    private func toCommand(_ event: CommonPresentationNavigationEvent) -> NavigationCommand<Route> {
        switch event {
        case .back:
            .back
        }
    }
}
