import Foundation

/// The device clock. Mirrors Android's `ClockDataSource`.
public protocol ClockDataSource: Sendable {
    func now() -> Date

    /// The device's current time zone, read at every call so travel is picked up.
    func zone() -> TimeZone
}
