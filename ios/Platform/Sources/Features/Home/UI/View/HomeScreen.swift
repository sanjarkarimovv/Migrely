import ArchitecturePresentation
import ArchitectureUI
import DesignSystem
import HomePresentation
import SwiftUI

public struct HomeScreen: View {
    @State private var viewModel: HomeViewModel
    @State private var isTodayUnavailable = false
    @Environment(\.locale) private var locale
    @Environment(\.timeZone) private var zone

    private let dependencies: HomeDependencies
    private let onNavigationEvent: @MainActor (any PresentationNavigationEvent) -> Void

    public init(
        dependencies: HomeDependencies,
        onNavigationEvent: @escaping @MainActor (any PresentationNavigationEvent) -> Void
    ) {
        _viewModel = State(initialValue: dependencies.makeViewModel())
        self.dependencies = dependencies
        self.onNavigationEvent = onNavigationEvent
    }

    public var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: MigrelySpacing.medium) {
                switch viewModel.viewState {
                case .loading:
                    ProgressView()
                        .accessibilityLabel(Text("home_loading", bundle: .module))
                case .loaded(let today):
                    Text(dependencies.todayUiMapper.toUi(today, locale: locale, zone: zone).text)
                        .font(.title2)
                        .accessibilityIdentifier("home.today")
                }
                if isTodayUnavailable {
                    Text("home_today_unavailable", bundle: .module)
                        .foregroundStyle(.secondary)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(MigrelySpacing.medium)
        }
        .navigationTitle(Text("home_title", bundle: .module))
        .modifier(
            ViewModelObserver(
                viewModel: viewModel,
                onEnter: { viewModel.onEnter() },
                onResume: { viewModel.onResume() },
                onNavigationEvent: onNavigationEvent,
                onNotification: { notification in
                    switch notification {
                    case .todayUnavailable:
                        isTodayUnavailable = true
                    }
                }
            )
        )
    }
}
