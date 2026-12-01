import XCTest

/// A smoke walk of the shell. Device settings changed here are restored in tearDown (HANDBOOK §6).
final class HomeSmokeUITests: XCTestCase {
    override func setUp() async throws {
        continueAfterFailure = false
    }

    override func tearDown() async throws {
        await MainActor.run {
            XCUIDevice.shared.orientation = .portrait
        }
    }

    @MainActor
    private func launch(arguments: [String] = [], environment: [String: String] = [:]) -> XCUIApplication {
        let app = XCUIApplication()
        app.launchArguments += arguments
        app.launchEnvironment.merge(environment) { _, new in new }
        app.launch()
        return app
    }

    @MainActor
    func testShowsTodayOnLaunch() throws {
        let app = launch()

        let today = app.staticTexts["home.today"]
        XCTAssertTrue(today.waitForExistence(timeout: 10))
        XCTAssertFalse(today.label.isEmpty)
        XCTAssertTrue(app.navigationBars["Migrely"].exists)
    }

    @MainActor
    func testNoTextIsClippedAtTheLargestTextSizeInLandscape() throws {
        let app = launch(arguments: ["-UIPreferredContentSizeCategoryName", "UICTContentSizeCategoryAccessibilityXXXL"])
        XCUIDevice.shared.orientation = .landscapeLeft

        XCTAssertTrue(app.staticTexts["home.today"].waitForExistence(timeout: 10))
        try app.performAccessibilityAudit(for: [.textClipped, .dynamicType])
    }

    @MainActor
    func testPassesTheAccessibilityAudit() throws {
        let app = launch()
        XCTAssertTrue(app.staticTexts["home.today"].waitForExistence(timeout: 10))

        try app.performAccessibilityAudit()
    }

    /// UTC+14 and UTC-12 are 26 hours apart, so their dates always differ: this fails at any hour if the app
    /// ignored the device's zone.
    @MainActor
    func testShowsTheDateOfTheDeviceZone() throws {
        let labels = try ["Pacific/Kiritimati", "Etc/GMT+12"].map { identifier in
            let zone = try XCTUnwrap(TimeZone(identifier: identifier))
            let app = launch(
                arguments: ["-AppleLanguages", "(en)", "-AppleLocale", "en_US"],
                environment: ["TZ": identifier]
            )
            let today = app.staticTexts["home.today"]
            XCTAssertTrue(today.waitForExistence(timeout: 10))
            let style = Date.FormatStyle(
                date: .complete,
                time: .omitted,
                locale: Locale(identifier: "en_US"),
                calendar: Calendar(identifier: .gregorian),
                timeZone: zone
            )
            XCTAssertEqual(today.label, Date().formatted(style), identifier)
            return today.label
        }
        XCTAssertNotEqual(labels[0], labels[1])
    }
}
