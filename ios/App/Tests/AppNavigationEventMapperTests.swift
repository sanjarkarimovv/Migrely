import ArchitecturePresentation
import ArchitectureUI
import Testing

@testable import Migrely

private struct UnknownEvent: PresentationNavigationEvent {}

struct AppNavigationEventMapperTests {
    private let mapper = AppNavigationEventMapper()

    @Test func mapsBack() {
        #expect(mapper.toCommand(CommonPresentationNavigationEvent.back) == .back)
    }

    @Test func anUnknownEventHasNoCommand() {
        #expect(mapper.toCommand(UnknownEvent()) == nil)
    }
}
