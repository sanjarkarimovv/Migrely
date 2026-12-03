import ArchitectureDomain
import ArchitecturePresentation
import HomeDomain

public final class HomeViewModel: BaseViewModel<HomeViewState, HomePresentationNotification> {
    private let getTodayUseCase: any UseCase<Void, TodayDomainModel>
    private let todayPresentationMapper: TodayPresentationMapper

    public init(
        getTodayUseCase: any UseCase<Void, TodayDomainModel>,
        todayPresentationMapper: TodayPresentationMapper,
        useCaseExecutor: UseCaseExecutor
    ) {
        self.getTodayUseCase = getTodayUseCase
        self.todayPresentationMapper = todayPresentationMapper
        super.init(initialViewState: .loading, useCaseExecutor: useCaseExecutor)
    }

    public func onEnter() {
        presentToday()
    }

    /// Back on screen or back from the background: the date may have changed.
    public func onResume() {
        presentToday()
    }

    private func presentToday() {
        execute(
            getTodayUseCase,
            latestWinsKey: "today",
            onResult: { [weak self] today in
                guard let self else { return }
                updateViewState(.loaded(today: todayPresentationMapper.toPresentation(today)))
            },
            onError: { [weak self] _ in
                self?.updateViewState(.unavailable)
            }
        )
    }
}
