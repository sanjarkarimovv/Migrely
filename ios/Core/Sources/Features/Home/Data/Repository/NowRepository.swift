import DataSource
import HomeDomain

/// Reads the device clock. The clock cannot fail, so there is no failure to map.
public struct NowRepository: GetNowRepository {
    private let clockDataSource: any ClockDataSource
    private let nowDomainMapper: NowDomainMapper

    public init(clockDataSource: any ClockDataSource, nowDomainMapper: NowDomainMapper) {
        self.clockDataSource = clockDataSource
        self.nowDomainMapper = nowDomainMapper
    }

    public func now() async throws -> NowDomainModel {
        nowDomainMapper.toDomain(instant: clockDataSource.now(), zone: clockDataSource.zone())
    }
}
