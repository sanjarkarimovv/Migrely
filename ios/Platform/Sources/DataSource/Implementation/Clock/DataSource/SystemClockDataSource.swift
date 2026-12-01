import DataSource
import Foundation

/// The device clock.
///
/// `zone()` returns a fixed snapshot of the zone the device is in at the call, not the auto-updating
/// zone: a stored event keeps the zone it started in (BRD EC-TIM-01) even after the user travels.
public struct SystemClockDataSource: ClockDataSource {
    public init() {}

    public func now() -> Date {
        Date()
    }

    public func zone() -> TimeZone {
        TimeZone(identifier: TimeZone.autoupdatingCurrent.identifier) ?? .gmt
    }
}
