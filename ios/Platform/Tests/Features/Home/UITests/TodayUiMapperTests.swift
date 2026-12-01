import Foundation
import HomePresentation
import HomeUI
import Testing

struct TodayUiMapperTests {
    private let mapper = TodayUiMapper()
    private let firstOfDecember = TodayPresentationModel(year: 2026, month: 12, day: 1)

    private func zone(_ identifier: String) throws -> TimeZone {
        try #require(TimeZone(identifier: identifier))
    }

    @Test func writesTheFullDateInEnglish() throws {
        let text = mapper.toUi(firstOfDecember, locale: Locale(identifier: "en_US"), zone: try zone("UTC")).text

        #expect(text.contains("Tuesday"))
        #expect(text.contains("December"))
        #expect(text.contains("2026"))
    }

    @Test func writesTheFullDateInGerman() throws {
        let text = mapper.toUi(firstOfDecember, locale: Locale(identifier: "de_DE"), zone: try zone("UTC")).text

        #expect(text.contains("Dienstag"))
        #expect(text.contains("Dezember"))
    }

    @Test func usesTheLocaleCalendar() throws {
        // The Thai Buddhist calendar counts 2026 as 2569.
        let text = mapper.toUi(firstOfDecember, locale: Locale(identifier: "th_TH"), zone: try zone("UTC")).text

        #expect(text.contains("2569"))
    }

    @Test(arguments: ["Pacific/Kiritimati", "Pacific/Pago_Pago", "Asia/Tashkent", "America/Santiago"])
    func showsTheDomainDayInEveryZone(identifier: String) throws {
        let text = mapper.toUi(firstOfDecember, locale: Locale(identifier: "en_US"), zone: try zone(identifier)).text

        #expect(text.contains("December 1,"))
    }

    @Test func showsTheDayWhoseMidnightIsSkipped() throws {
        // Santiago skipped midnight on 7 September 2025 (clocks went from 00:00 to 01:00). A regression guard:
        // Foundation resolves the skipped midnight to the same day, so this passes with midnight too.
        let skipped = TodayPresentationModel(year: 2025, month: 9, day: 7)

        let text = mapper.toUi(skipped, locale: Locale(identifier: "en_US"), zone: try zone("America/Santiago")).text

        #expect(text.contains("September 7,"))
    }
}
