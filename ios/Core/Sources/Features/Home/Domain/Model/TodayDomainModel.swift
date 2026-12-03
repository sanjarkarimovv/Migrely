/// Today's date on the device, in the device's zone (BRD D36).
public struct TodayDomainModel: Equatable, Sendable {
    public let year: Int
    public let month: Int
    public let day: Int

    public init(year: Int, month: Int, day: Int) {
        self.year = year
        self.month = month
        self.day = day
    }
}
