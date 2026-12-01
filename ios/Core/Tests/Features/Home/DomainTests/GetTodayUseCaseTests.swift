import ArchitectureTestSupport
import Foundation
import HomeDomain
import Testing

private struct FixedNowRepository: GetNowRepository {
    let nowModel: NowDomainModel

    func now() async throws -> NowDomainModel { nowModel }
}

private struct FailingNowRepository: GetNowRepository {
    func now() async throws -> NowDomainModel { throw StubError() }
}

struct GetTodayUseCaseTests {
    private static func instant(_ iso: String) throws -> Date {
        try Date(iso, strategy: .iso8601)
    }

    @Test(arguments: [
        // One instant, three zones, three different days (BRD D36: the device's zone decides).
        ("2026-12-01T23:30:00Z", "UTC", TodayDomainModel(year: 2026, month: 12, day: 1)),
        ("2026-12-01T23:30:00Z", "Pacific/Kiritimati", TodayDomainModel(year: 2026, month: 12, day: 2)),
        ("2026-12-01T10:30:00Z", "Pacific/Pago_Pago", TodayDomainModel(year: 2026, month: 11, day: 30)),
        // The night clocks spring forward in New York: 03:30 local is still 8 March.
        ("2026-03-08T07:30:00Z", "America/New_York", TodayDomainModel(year: 2026, month: 3, day: 8)),
        // New Year's Eve crosses the year in Tashkent first.
        ("2026-12-31T19:30:00Z", "Asia/Tashkent", TodayDomainModel(year: 2027, month: 1, day: 1)),
    ])
    func givesTheDateInTheDeviceZone(iso: String, zoneId: String, expected: TodayDomainModel) async throws {
        let zone = try #require(TimeZone(identifier: zoneId))
        let useCase = GetTodayUseCase(
            getNowRepository: FixedNowRepository(nowModel: NowDomainModel(instant: try Self.instant(iso), zone: zone))
        )

        #expect(try await useCase.execute(()) == expected)
    }

    @Test func letsAnUnexpectedFailureThrough() async {
        let useCase = GetTodayUseCase(getNowRepository: FailingNowRepository())

        await #expect(throws: StubError.self) {
            try await useCase.execute(())
        }
    }
}
