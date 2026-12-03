import ArchitectureUI
import Foundation
import Testing

private enum TestRoute: Hashable, Codable, Sendable {
    case details(id: Int)
    case settings
}

@MainActor
struct RouterTests {
    private let router = Router<TestRoute>()

    @Test func pushesAScreen() {
        router.perform(.push(.details(id: 1)))

        #expect(router.path == [.details(id: 1)])
    }

    @Test func aDoubleTapOpensOneScreen() {
        router.perform(.push(.details(id: 1)))
        router.perform(.push(.details(id: 1)))

        #expect(router.path == [.details(id: 1)])
    }

    @Test func aDifferentScreenIsPushed() {
        router.perform(.push(.details(id: 1)))
        router.perform(.push(.details(id: 2)))

        #expect(router.path == [.details(id: 1), .details(id: 2)])
    }

    @Test func backOnTheRootDoesNothing() {
        router.perform(.back)

        #expect(router.path.isEmpty)
    }

    @Test func backLeavesTheTopScreen() {
        router.perform(.push(.settings))
        router.perform(.push(.details(id: 1)))
        router.perform(.back)

        #expect(router.path == [.settings])
    }

    @Test func backToRootEmptiesThePath() {
        router.perform(.push(.settings))
        router.perform(.push(.details(id: 1)))
        router.perform(.backToRoot)

        #expect(router.path.isEmpty)
    }

    @Test func replacesTheStack() {
        router.perform(.push(.settings))
        router.perform(.replaceStack([.details(id: 9)]))

        #expect(router.path == [.details(id: 9)])
    }

    @Test func restoresASavedPath() {
        router.perform(.push(.settings))
        router.perform(.push(.details(id: 4)))
        let saved = router.encodedPath()

        let restored = Router<TestRoute>()
        restored.restorePath(from: saved)

        #expect(restored.path == [.settings, .details(id: 4)])
    }

    @Test(arguments: [nil, Data("not a path".utf8), Data(#"[{"removedRoute":{}}]"#.utf8)])
    func aPathThatNoLongerDecodesStartsAtTheRoot(saved: Data?) {
        router.perform(.push(.settings))

        router.restorePath(from: saved)

        #expect(router.path.isEmpty)
    }
}
