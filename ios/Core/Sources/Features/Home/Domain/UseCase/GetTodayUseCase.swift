import ArchitectureDomain
import Foundation

/// Today's date in the zone the device is in now. The domain assigns days, never the UI.
public struct GetTodayUseCase: UseCase {
    private let getNowRepository: any GetNowRepository

    public init(getNowRepository: any GetNowRepository) {
        self.getNowRepository = getNowRepository
    }

    public func execute(_ input: Void) async throws -> TodayDomainModel {
        let now = try await getNowRepository.now()
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = now.zone
        let components = calendar.dateComponents([.year, .month, .day], from: now.instant)
        return TodayDomainModel(
            year: components.year ?? 1970,
            month: components.month ?? 1,
            day: components.day ?? 1
        )
    }
}
