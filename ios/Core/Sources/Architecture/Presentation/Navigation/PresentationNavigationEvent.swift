/// What the user wants to see next, in presentation words (`onViewAttackDetails(id:)`).
///
/// Features never see routes or a navigation stack: the app maps each event to a command.
public protocol PresentationNavigationEvent: Sendable {}

/// Events every screen may emit.
public enum CommonPresentationNavigationEvent: PresentationNavigationEvent, Equatable {
    case back
}
