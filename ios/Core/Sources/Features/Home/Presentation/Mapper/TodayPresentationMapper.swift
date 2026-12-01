import HomeDomain

public struct TodayPresentationMapper: Sendable {
    public init() {}

    public func toPresentation(_ today: TodayDomainModel) -> TodayPresentationModel {
        TodayPresentationModel(year: today.year, month: today.month, day: today.day)
    }
}
