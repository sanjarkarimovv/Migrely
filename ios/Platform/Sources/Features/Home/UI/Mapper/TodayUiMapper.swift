import Foundation
import HomePresentation

public struct TodayUiMapper: Sendable {
    public init() {}

    /// Builds the day at noon in `zone` and formats it in the same zone, so the shown day is always the
    /// domain's day. Noon, not midnight: Foundation moves a skipped midnight (a daylight-saving day) to 01:00 of
    /// the same day today, and noon keeps the day right without relying on that.
    public func toUi(_ today: TodayPresentationModel, locale: Locale, zone: TimeZone) -> TodayUiModel {
        var gregorian = Calendar(identifier: .gregorian)
        gregorian.timeZone = zone
        let components = DateComponents(year: today.year, month: today.month, day: today.day, hour: 12)
        guard let date = gregorian.date(from: components) else {
            return TodayUiModel(text: String(format: "%04d-%02d-%02d", today.year, today.month, today.day))
        }
        let style = Date.FormatStyle(
            date: .complete,
            time: .omitted,
            locale: locale,
            calendar: locale.calendar,
            timeZone: zone
        )
        return TodayUiModel(text: date.formatted(style))
    }
}
