import DataSource
import Foundation
import HomeData
import HomeDomain
import Testing

private struct FixedClockDataSource: ClockDataSource {
    let instant: Date
    let timeZone: TimeZone

    func now() -> Date { instant }

    func zone() -> TimeZone { timeZone }
}

struct NowRepositoryTests {
    @Test func readsTheInstantAndTheZoneFromTheClock() async throws {
        let instant = Date(timeIntervalSince1970: 1_800_000_000)
        let zone = try #require(TimeZone(identifier: "Asia/Tashkent"))
        let repository = NowRepository(
            clockDataSource: FixedClockDataSource(instant: instant, timeZone: zone),
            nowDomainMapper: NowDomainMapper()
        )

        #expect(try await repository.now() == NowDomainModel(instant: instant, zone: zone))
    }
}
