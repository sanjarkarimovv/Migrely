import Foundation
import HomeDomain

public struct NowDomainMapper: Sendable {
    public init() {}

    public func toDomain(instant: Date, zone: TimeZone) -> NowDomainModel {
        NowDomainModel(instant: instant, zone: zone)
    }
}
