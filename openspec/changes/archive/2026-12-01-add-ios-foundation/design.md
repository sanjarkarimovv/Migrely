# Design

## Context

Android is live (1.4.x) with a multi-module Clean Architecture (Boudjnah) and about 47,000 lines of Kotlin. The owner
wants the same diary on iPhone, with a native iOS interface and the same behaviour, and wants every tool in place
before the port starts (BRD D303). This Mac has Xcode 26.2 and Swift 6.2; Xcode 27 needs a macOS update by the owner.

## Goals and non-goals

Goals: an architecture that maps one to one onto Android's layers; checks that make the rules mechanical (layers,
naming, privacy) and prove they can fail; a gate an agent runs in one command; a generator for new features; a sample
feature that exercises every layer; a role, its files and its simulator, isolated from Android's.

Non-goals: porting features, persistence, signing and distribution, real screen design, iPad.

## Decisions

| # | Decision | Why | Rejected |
|---|---|---|---|
| D1 | Native Swift 6 and SwiftUI | Android's domain and presentation use `java.time` in 187 files; KMP would refactor the live app. Native keeps Android untouched | Kotlin Multiplatform; Flutter or React Native (a third UI and toolchain) |
| D2 | Two packages: Core (pure Swift, host tests) and Platform (iOS), plus the app | Core tests in seconds on the Mac, like Android's JVM modules; a layer is a module, so the compiler enforces it | One package (UI targets would not build on the host); one package per module (dozens of manifests) |
| D3 | One product per module; `check-architecture.py` checks imports | A transitive module is visible to the compiler, so declared dependencies alone prove nothing | Harmonize (SwiftSyntax build cost; rules here are few and textual); an umbrella product (leaks every layer) |
| D4 | `BaseViewModel` is `@Observable` and keeps the last view state; reading it back is a lint error | SwiftUI renders from observation; the Android rule (UI and data are the sources of truth) stays enforceable | A stream of states into `@State` (an `AsyncStream` dies with its first consumer; states sent off screen are lost) |
| D5 | One `EventChannel` for navigation events and notifications, a new stream per subscription, subscribed before `onEnter` | Order is kept; a screen that reappears listens again; nothing sent in `onEnter` is lost | Two channels (two subscriptions race `onEnter`) |
| D6 | `UseCaseExecutor` with `latestWinsKey` | Android's S2: an older, slower read overwrote a newer one | Ordering by timestamps in each view model |
| D7 | XcodeGen, project not committed | No `.pbxproj` conflicts between agents; the project is reproducible | A committed project; Tuist (heavier, its own version cycle) |
| D8 | Privacy proven on the built Release bundle, every Mach-O file | iOS has no INTERNET permission; Debug builds move code into a debug dylib | Source scanning only (a dependency could hide network code) |
| D9 | No logging at all | Health data in the system log can leave the device in a sysdiagnose | `Logger` with privacy redaction (one mistake leaks) |
| D10 | Deployment target iOS 26.0, iPhone only | One design language, no availability branches; iPad doubles screenshots and layouts | iOS 17/18 (older design, more branches) |
| D11 | Home shows today's date as the sample feature | The smallest real slice through clock datasource, domain day rules, view model, UI formatting and the app | An empty shell (proves no layer) |

## Risks

- **Two codebases drift.** Mitigation: one BRD and one set of specs; ported logic keeps Android's test cases; the backup
  format stays the same; a divergence is a finding for `product-manager`.
- **Xcode 27 changes defaults** (strict concurrency, SDK behaviour). Mitigation: the toolchain is pinned in
  `ios/toolchain.env`; the upgrade is one commit that runs the whole gate.
- **The privacy symbol list misses an API.** Mitigation: three layers (lint, imports, binary) and the frameworks list;
  App Review's "Data Not Collected" answer is the owner's legal statement, so the list grows with every new framework.
- **The guard and the simulator names live outside the repository.** Mitigation: `ios/toolchain.env` names the
  simulators; the handbook and the guard read the same names.
