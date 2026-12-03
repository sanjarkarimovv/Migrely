import ArchitectureDomain
import Observation

/// The base of every view model.
///
/// - The view model is stateless in the Android sense: it never reads `viewState` back to decide
///   anything; the UI passes what it shows back as parameters. It keeps only the last state it emitted,
///   because SwiftUI renders from observation (profile §8, enforced by SwiftLint `view_model_reads_state`).
/// - Its public functions are events: `onEnter()`, `on{Subject}Action()`.
/// - The members subclasses use have `package` access: feature presentation modules live in this package
///   and can call them, the UI package cannot.
@MainActor
@Observable
open class BaseViewModel<ViewState: Sendable & Equatable, Notification: PresentationNotification> {
    public private(set) var viewState: ViewState

    @ObservationIgnored public let events = EventChannel<ViewModelEvent<Notification>>()
    @ObservationIgnored private let useCaseExecutor: UseCaseExecutor

    public init(initialViewState: ViewState, useCaseExecutor: UseCaseExecutor) {
        viewState = initialViewState
        self.useCaseExecutor = useCaseExecutor
    }

    package final func updateViewState(_ newState: ViewState) {
        viewState = newState
    }

    package final func notify(_ notification: Notification) {
        events.send(.notification(notification))
    }

    package final func emitNavigationEvent(_ event: any PresentationNavigationEvent) {
        events.send(.navigation(event))
    }

    package final func execute<Action: UseCase>(
        _ useCase: Action,
        _ input: Action.Input,
        latestWinsKey: String? = nil,
        onResult: @escaping @MainActor (Action.Output) -> Void,
        onError: @escaping @MainActor (any DomainError) -> Void = { _ in }
    ) {
        useCaseExecutor.execute(
            useCase,
            input,
            latestWinsKey: latestWinsKey,
            onResult: onResult,
            onError: onError
        )
    }

    package final func execute<Action: UseCase>(
        _ useCase: Action,
        latestWinsKey: String? = nil,
        onResult: @escaping @MainActor (Action.Output) -> Void,
        onError: @escaping @MainActor (any DomainError) -> Void = { _ in }
    ) where Action.Input == Void {
        useCaseExecutor.execute(
            useCase,
            latestWinsKey: latestWinsKey,
            onResult: onResult,
            onError: onError
        )
    }

    /// Follows a continuous use case until the calling task is cancelled. Call it only from an
    /// `on…` event that the screen awaits in its `.task`, so the observation ends with the screen.
    package final func observe<Action: ContinuousUseCase>(
        _ useCase: Action,
        _ input: Action.Input,
        onResult: @MainActor (Action.Output) -> Void
    ) async {
        for await output in useCase.execute(input) {
            guard !Task.isCancelled else { return }
            onResult(output)
        }
    }
}
