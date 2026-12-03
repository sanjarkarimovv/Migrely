import DataSourceImplementation
import Foundation
import Testing

struct SystemClockDataSourceTests {
    private let clock = SystemClockDataSource()

    @Test func readsTheCurrentInstant() {
        let before = Date()
        let now = clock.now()
        let after = Date()

        #expect(now >= before)
        #expect(now <= after)
    }

    @Test func returnsAFixedSnapshotOfTheDeviceZone() {
        let zone = clock.zone()

        #expect(zone.identifier == TimeZone.autoupdatingCurrent.identifier)
        #expect(zone != TimeZone.autoupdatingCurrent)
    }
}
