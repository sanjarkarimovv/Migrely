import ArchitecturePresentation
import ArchitectureUI
import HomeUI
import SwiftUI

struct RootView: View {
    let container: AppContainer

    @State private var router = Router<Route>()
    @SceneStorage("navigation.path") private var savedPath: Data?
    private let navigationEventMapper = AppNavigationEventMapper()

    var body: some View {
        NavigationStack(path: $router.path) {
            // With the first route: `.navigationDestination(for: Route.self)` with one case per route.
            HomeScreen(dependencies: container.homeDependencies, onNavigationEvent: navigate)
        }
        .task {
            router.restorePath(from: savedPath)
        }
        .onChange(of: router.path) {
            savedPath = router.encodedPath()
        }
    }

    private func navigate(_ event: any PresentationNavigationEvent) {
        guard let command = navigationEventMapper.toCommand(event) else {
            assertionFailure("No navigation command for \(event)")
            return
        }
        router.perform(command)
    }
}
