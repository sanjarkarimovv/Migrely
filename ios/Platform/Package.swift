// swift-tools-version: 6.2
// The iOS-only modules of Migrely: the UI architecture base, the design system, the datasource
// implementations (Apple frameworks live here and nowhere else) and each feature's SwiftUI screens.
// Tests run on the iOS simulator through `xcodebuild` (docs/ARCHITECTURE-ios.md §11).
import PackageDescription

/// A feature's UI module. `new-feature.py` adds entries between the markers; keep one per line.
let features: [String] = [
    // features:begin
    "Home"
    // features:end
]

let strict: [SwiftSetting] = [
    .swiftLanguageMode(.v6),
    .enableUpcomingFeature("ExistentialAny"),
    .treatAllWarnings(as: .error),
]

func core(_ name: String) -> Target.Dependency {
    .product(name: name, package: "Core")
}

var targets: [Target] = [
    .target(
        name: "ArchitectureUI",
        dependencies: [core("ArchitecturePresentation")],
        path: "Sources/Architecture/UI",
        swiftSettings: strict
    ),
    .target(name: "DesignSystem", path: "Sources/DesignSystem", swiftSettings: strict),
    .target(
        name: "DataSourceImplementation",
        dependencies: [core("DataSource")],
        path: "Sources/DataSource/Implementation",
        swiftSettings: strict
    ),
    .testTarget(
        name: "ArchitectureUITests",
        dependencies: ["ArchitectureUI", core("ArchitecturePresentation")],
        path: "Tests/Architecture/UITests",
        swiftSettings: strict
    ),
    .testTarget(
        name: "DataSourceImplementationTests",
        dependencies: ["DataSourceImplementation", core("DataSource")],
        path: "Tests/DataSource/ImplementationTests",
        swiftSettings: strict
    ),
]

for name in features {
    let ui = "\(name)UI"
    targets += [
        .target(
            name: ui,
            dependencies: [
                core("\(name)Presentation"), core("ArchitecturePresentation"), "ArchitectureUI", "DesignSystem",
            ],
            path: "Sources/Features/\(name)/UI",
            resources: [.process("Resources")],
            swiftSettings: strict
        ),
        .testTarget(
            name: "\(ui)Tests",
            dependencies: [.target(name: ui), core("\(name)Presentation")],
            path: "Tests/Features/\(name)/UITests",
            swiftSettings: strict
        ),
    ]
}

let libraryTargets = targets.filter { $0.type == .regular }.map(\.name)

let package = Package(
    name: "MigrelyPlatform",
    defaultLocalization: "en",
    platforms: [.iOS(.v26)],
    products: libraryTargets.map { .library(name: $0, targets: [$0]) },
    dependencies: [.package(name: "Core", path: "../Core")],
    targets: targets
)
