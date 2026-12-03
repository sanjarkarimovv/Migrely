import Foundation

/// An instant and the zone the device is in at that instant.
public struct NowDomainModel: Equatable, Sendable {
    public let instant: Date
    public let zone: TimeZone

    public init(instant: Date, zone: TimeZone) {
        self.instant = instant
        self.zone = zone
    }
}
