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
    func testShowsTodayAtTheLargestTextSizeInLandscape() throws {
        let app = launch(arguments: ["-UIPreferredContentSizeCategoryName", "UICTContentSizeCategoryAccessibilityXXXL"])
        XCUIDevice.shared.orientation = .landscapeLeft

        let today = app.staticTexts["home.today"]
        XCTAssertTrue(today.waitForExistence(timeout: 10))
        XCTAssertTrue(today.isHittable)
    }

    @MainActor
    func testPassesTheAccessibilityAudit() throws {
        let app = launch()
        XCTAssertTrue(app.staticTexts["home.today"].waitForExistence(timeout: 10))

        try app.performAccessibilityAudit()
    }

    @MainActor
    func testShowsTheDeviceDayInAFarAheadZone() throws {
        // UTC+14: for ten hours of every day this is already tomorrow in most of the world.
        let zone = try XCTUnwrap(TimeZone(identifier: "Pacific/Kiritimati"))
        let app = launch(
            arguments: ["-AppleLanguages", "(en)", "-AppleLocale", "en_US"],
            environment: ["TZ": zone.identifier]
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
        XCTAssertEqual(today.label, Date().formatted(style))
    }
}
