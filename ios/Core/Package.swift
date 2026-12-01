// swift-tools-version: 6.2
// Pure Swift layers of Migrely for iOS: architecture base, datasource contracts, and each feature's
// domain, data and presentation. Nothing here may import SwiftUI, UIKit or any Apple service framework,
// so the whole package builds and tests on the Mac host with `swift test` (docs/ARCHITECTURE-ios.md §3).
import PackageDescription

/// A feature's pure layers. `new-feature.py` adds entries between the markers; keep one per line.
let features: [String] = [
    // features:begin
    "Home"
    // features:end
]

/// Domain modules that several features share, each with its own reason to exist (profile §3).
let sharedDomains: [String] = [
    // shared-domains:begin
    // shared-domains:end
]

/// Every target is strict: Swift 6 language mode, explicit `any`, and warnings fail the build.
let strict: [SwiftSetting] = [
    .swiftLanguageMode(.v6),
    .enableUpcomingFeature("ExistentialAny"),
    .treatAllWarnings(as: .error),
]

var targets: [Target] = [
    .target(name: "ArchitectureDomain", path: "Sources/Architecture/Domain", swiftSettings: strict),
    .target(
        name: "ArchitecturePresentation",
        dependencies: ["ArchitectureDomain"],
        path: "Sources/Architecture/Presentation",
        swiftSettings: strict
    ),
    .target(name: "DataSource", path: "Sources/DataSource", swiftSettings: strict),
    // Test helpers shared by every test target, like Android's `:architecture:presentation-test`.
    .target(
        name: "ArchitectureTestSupport",
        dependencies: ["ArchitectureDomain"],
        path: "Tests/Support",
        swiftSettings: strict
    ),
    .testTarget(
        name: "ArchitectureDomainTests",
        dependencies: ["ArchitectureDomain", "ArchitectureTestSupport"],
        path: "Tests/Architecture/DomainTests",
        swiftSettings: strict
    ),
    .testTarget(
        name: "ArchitecturePresentationTests",
        dependencies: ["ArchitecturePresentation", "ArchitectureDomain", "ArchitectureTestSupport"],
        path: "Tests/Architecture/PresentationTests",
        swiftSettings: strict
    ),
]

for name in sharedDomains {
    targets += [
        .target(
            name: "\(name)Domain",
            dependencies: ["ArchitectureDomain"],
            path: "Sources/Features/\(name)/Domain",
            swiftSettings: strict
        ),
        .testTarget(
            name: "\(name)DomainTests",
            dependencies: [.target(name: "\(name)Domain")],
            path: "Tests/Features/\(name)/DomainTests",
            swiftSettings: strict
        ),
    ]
}

for name in features {
    let domain = "\(name)Domain"
    let data = "\(name)Data"
    let presentation = "\(name)Presentation"
    targets += [
        .target(
            name: domain,
            dependencies: ["ArchitectureDomain"],
            path: "Sources/Features/\(name)/Domain",
            swiftSettings: strict
        ),
        .target(
            name: data,
            dependencies: [.target(name: domain), "ArchitectureDomain", "DataSource"],
            path: "Sources/Features/\(name)/Data",
            swiftSettings: strict
        ),
        .target(
            name: presentation,
            dependencies: [.target(name: domain), "ArchitectureDomain", "ArchitecturePresentation"],
            path: "Sources/Features/\(name)/Presentation",
            swiftSettings: strict
        ),
        .testTarget(
            name: "\(domain)Tests",
            dependencies: [.target(name: domain), "ArchitectureDomain", "ArchitectureTestSupport"],
            path: "Tests/Features/\(name)/DomainTests",
            swiftSettings: strict
        ),
        .testTarget(
            name: "\(data)Tests",
            dependencies: [.target(name: data), .target(name: domain), "DataSource", "ArchitectureTestSupport"],
            path: "Tests/Features/\(name)/DataTests",
            swiftSettings: strict
        ),
        .testTarget(
            name: "\(presentation)Tests",
            dependencies: [
                .target(name: presentation), .target(name: domain), "ArchitectureDomain",
                "ArchitecturePresentation", "ArchitectureTestSupport",
            ],
            path: "Tests/Features/\(name)/PresentationTests",
            swiftSettings: strict
        ),
    ]
}

// Test support never ships in the app.
let libraryTargets = targets.filter { $0.type == .regular && !$0.name.hasSuffix("TestSupport") }.map(\.name)

let package = Package(
    name: "MigrelyCore",
    defaultLocalization: "en",
    // macOS is here only so `swift test` runs on the Mac host. Keep it at or below the host's macOS.
    platforms: [.iOS(.v26), .macOS(.v26)],
    // One product per module, so a module in another package can depend on exactly the layers it may
    // see. scripts/check-architecture.py checks the imports themselves.
    products: libraryTargets.map { .library(name: $0, targets: [$0]) },
    targets: targets
)
