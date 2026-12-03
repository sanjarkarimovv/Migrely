import ArchitectureDomain
import ArchitecturePresentation
import ArchitectureTestSupport
import Testing

private enum TestNotification: PresentationNotification, Equatable {
    case saved
}

private enum TestNavigationEvent: PresentationNavigationEvent, Equatable {
    case onViewDetails(id: Int)
}

private final class TestViewModel: BaseViewModel<String, TestNotification> {
    func onSaveAction() {
        notify(.saved)
    }

    func onDetailsAction(id: Int) {
        emitNavigationEvent(TestNavigationEvent.onViewDetails(id: id))
    }

    func onLoadAction(_ useCase: StubUseCase<Void, String>) {
        execute(useCase, onResult: { [weak self] in self?.updateViewState($0) })
    }

    func onObserveAction(_ useCase: some ContinuousUseCase<Void, String>) async {
        await observe(useCase, ()) { [weak self] in self?.updateViewState($0) }
    }
}

private struct CountingUseCase: ContinuousUseCase {
    func execute(_ input: Void) -> AsyncStream<String> {
        AsyncStream { continuation in
            continuation.yield("one")
            continuation.yield("two")
            continuation.finish()
        }
    }
}

@MainActor
struct BaseViewModelTests {
    private let viewModel = TestViewModel(initialViewState: "initial", useCaseExecutor: UseCaseExecutor())

    @Test func startsInTheInitialState() {
        #expect(viewModel.viewState == "initial")
    }

    @Test func updatesTheStateFromAUseCaseResult() async throws {
        viewModel.onLoadAction(StubUseCase { "loaded" })

        try await waitUntil { viewModel.viewState == "loaded" }
    }

    @Test func sendsNotificationsAndNavigationEventsInOrder() async {
        let events = viewModel.events.subscribe()
        viewModel.onSaveAction()
        viewModel.onDetailsAction(id: 3)

        var iterator = events.makeAsyncIterator()
        guard case .notification(.saved) = await iterator.next() else {
            Issue.record("expected the notification first")
            return
        }
        guard case .navigation(let event) = await iterator.next() else {
            Issue.record("expected the navigation event second")
            return
        }
        #expect(event as? TestNavigationEvent == .onViewDetails(id: 3))
    }

    @Test func followsAContinuousUseCaseToItsEnd() async {
        await viewModel.onObserveAction(CountingUseCase())

        #expect(viewModel.viewState == "two")
    }
}
