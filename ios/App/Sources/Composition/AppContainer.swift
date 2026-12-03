import ArchitectureDomain
import DataSource
import DataSourceImplementation
import HomeData
import HomeDomain
import HomePresentation
import HomeUI

/// The composition root: the only place that knows every module and builds the object graph, the iOS
/// twin of the Hilt modules in Android's `:app/di` (profile §5). Datasources live as long as the app;
/// a view model and its executor live as long as their screen.
@MainActor
final class AppContainer {
    private let clockDataSource: any ClockDataSource = SystemClockDataSource()

    var homeDependencies: HomeDependencies {
        let getTodayUseCase = GetTodayUseCase(
            getNowRepository: NowRepository(clockDataSource: clockDataSource, nowDomainMapper: NowDomainMapper())
        )
        return HomeDependencies(
            makeViewModel: {
                HomeViewModel(
                    getTodayUseCase: getTodayUseCase,
                    todayPresentationMapper: TodayPresentationMapper(),
                    useCaseExecutor: UseCaseExecutor()
                )
            },
            todayUiMapper: TodayUiMapper()
        )
    }
}
