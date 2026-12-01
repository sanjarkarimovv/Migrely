import ArchitectureDomain
import ArchitecturePresentation
import ArchitectureTestSupport
import HomeDomain
import HomePresentation
import Testing

@MainActor
struct HomeViewModelTests {
    private func makeViewModel(_ useCase: any UseCase<Void, TodayDomainModel>) -> HomeViewModel {
        HomeViewModel(
            getTodayUseCase: useCase,
            todayPresentationMapper: TodayPresentationMapper(),
            useCaseExecutor: UseCaseExecutor()
        )
    }

    @Test func startsLoading() {
        let viewModel = makeViewModel(StubUseCase { TodayDomainModel(year: 2026, month: 12, day: 1) })

        #expect(viewModel.viewState == .loading)
    }

    @Test func showsTodayOnEnter() async throws {
        let viewModel = makeViewModel(StubUseCase { TodayDomainModel(year: 2026, month: 12, day: 1) })

        viewModel.onEnter()

        try await waitUntil {
            viewModel.viewState == .loaded(today: TodayPresentationModel(year: 2026, month: 12, day: 1))
        }
    }

    @Test func tellsTheUserWhenTodayIsUnavailable() async {
        let viewModel = makeViewModel(StubUseCase { throw StubError() })
        let events = viewModel.events.subscribe()

        viewModel.onEnter()

        var iterator = events.makeAsyncIterator()
        guard case .notification(.todayUnavailable) = await iterator.next() else {
            Issue.record("expected todayUnavailable")
            return
        }
        #expect(viewModel.viewState == .loading)
    }

    @Test func aSlowEarlierReadNeverOverwritesALaterOne() async throws {
        let gate = Gate()
        let calls = Counter()
        let viewModel = makeViewModel(
            StubUseCase {
                if await calls.next() == 1 {
                    await gate.wait()
                    return TodayDomainModel(year: 2026, month: 11, day: 30)
                }
                return TodayDomainModel(year: 2026, month: 12, day: 1)
            }
        )
        let latest = HomeViewState.loaded(today: TodayPresentationModel(year: 2026, month: 12, day: 1))

        viewModel.onEnter()
        while await calls.value < 1 { await Task.yield() }
        viewModel.onResume()
        try await waitUntil { viewModel.viewState == latest }
        await gate.open()
        try await Task.sleep(for: .milliseconds(50))

        #expect(viewModel.viewState == latest)
    }
}

private actor Counter {
    private(set) var value = 0

    func next() -> Int {
        value += 1
        return value
    }
}
