# Migrely for iOS — Architecture Profile

This is the project profile that the `clean-arch-for-ios-developers` skill reads before any Swift is written (skill
"Step 0"). It fixes the project-specific bindings. It never overrides the skill's twelve rules. The Android profile is
`docs/ARCHITECTURE.md`; this file follows its sections so the two can be read side by side.

## 1. Sources of truth and precedence

1. The skill's **twelve rules**: always apply and are never overridden.
2. **This profile**: project bindings, naming extras and recorded deviations.
3. **The Android app** (`app/`, `features/`, `datasource/`): the reference for behaviour. Every rule, edge case and
   failure the Android code handles, the iOS code handles the same way, unless §14 records a deviation.
4. **The BRD and OpenSpec specs** (`docs/BRD.md`, `openspec/specs/`): one source for both platforms.
5. Apple's documentation and Human Interface Guidelines for everything platform-specific.

## 2. Toolchain

| Item | Version | Notes |
|---|---|---|
| Xcode | 26.2 or newer (`ios/toolchain.env`, `XCODE_MIN`) | Xcode 27 needs macOS 26.6+: the owner updates macOS and installs it; then `XCODE_MIN` and the SDK move up in one commit |
| Swift | 6 language mode, strict concurrency | tools-version 6.2 manifests; `ExistentialAny`; every warning is an error (`treatAllWarnings(as: .error)`, `SWIFT_TREAT_WARNINGS_AS_ERRORS`) |
| iOS deployment target | 26.0 | one design language (Liquid Glass), no availability branches; newest SDK features behind `if #available` only when they are worth it |
| Devices | iPhone (`TARGETED_DEVICE_FAMILY = 1`) | portrait and landscape; iPad is a product decision (§15) |
| Project | XcodeGen 2.49.0 (`ios/App/project.yml`) | `Migrely.xcodeproj` is generated and git-ignored: no `.pbxproj` merge conflicts |
| Lint, format | SwiftLint 0.65.1 (`ios/.swiftlint.yml`), swift-format from the Xcode toolchain (`ios/.swift-format`) | 120 columns |
| Tests | Swift Testing (unit), XCTest/XCUITest (UI) | |
| Third-party code | none yet | GRDB comes with the first datasource (§7a). Every dependency is pinned exactly, has no network code, and is recorded here |

`ios/scripts/check-toolchain.sh` fails the gate when the Mac differs from `ios/toolchain.env`.

## 3. Module layout

Two Swift packages and the app, under `ios/`. A layer is a module, so the compiler enforces the boundaries;
`ios/scripts/check-architecture.py` checks the imports a transitive module would still allow.

| Module | Package | Contents | May import |
|---|---|---|---|
| `ArchitectureDomain` | Core | `UseCase`, `ContinuousUseCase`, `UseCaseExecutor`, `DomainError`, `UnknownDomainError` | Foundation |
| `ArchitecturePresentation` | Core | `BaseViewModel`, `EventChannel`, `ViewModelEvent`, `PresentationNavigationEvent`, `PresentationNotification` | ArchitectureDomain, Observation |
| `ArchitectureTestSupport` | Core (tests only, never shipped) | `Recorder`, `Gate`, `StubUseCase`, `StubError`, `waitUntil` | ArchitectureDomain |
| `DataSource` | Core | datasource protocols, `*DataModel`, `*DataError`, one folder per resource (`Clock/`, …) | Foundation |
| `<Feature>Domain` | Core | `Model/`, `Repository/` (protocols), `UseCase/`, `Error/` | ArchitectureDomain, shared domains |
| `<Feature>Data` | Core | `Repository/` (implementations), `Mapper/` | its Domain, DataSource, ArchitectureDomain |
| `<Feature>Presentation` | Core | `ViewModel/`, `Model/` (presentation models and the view state), `Mapper/`, `Notification/`, `Navigation/` | its Domain, ArchitectureDomain, ArchitecturePresentation |
| `ArchitectureUI` | Platform | `ViewModelObserver`, `Router`, `NavigationCommand`, `NavigationEventDestinationMapper` | ArchitecturePresentation, SwiftUI |
| `DesignSystem` | Platform | theme tokens and shared SwiftUI components (moved from Android's `:designsystem` as screens are ported) | SwiftUI |
| `DataSourceImplementation` | Platform | `*DataSource` implementations: the only place for StoreKit, UserNotifications, UIKit, GRDB, PDFKit | DataSource and those frameworks |
| `<Feature>UI` | Platform | `View/`, `Model/` (`*UiModel`), `Mapper/`, `DI/` (`<Feature>Dependencies`), `Resources/Localizable.xcstrings` | its Presentation, ArchitecturePresentation, ArchitectureUI, DesignSystem, SwiftUI |
| `Migrely` (app) | App | `MigrelyApp`, `Composition/AppContainer`, `Navigation/` (`Route`, `RootView`, `AppNavigationEventMapper`), `Resources/PrivacyInfo.xcprivacy` | everything |

- Core is pure Swift: it builds and tests on the Mac host (`swift test`), like Android's JVM modules. Its macOS platform
  stays at or below the host's macOS.
- Platform is iOS only and tests on the simulator.
- No feature imports another feature. Something two features need goes to `:app` (navigation, slots), a datasource, or
  a shared domain module with its own reason (as Android's `AttackDays` and `PatternsReadiness`), registered between
  the `shared-domains` markers of `Core/Package.swift`.
- Never anywhere: Network, WebKit, SafariServices, CFNetwork, CloudKit, HealthKit, tracking and ad frameworks.

## 4. Generating code

`ios/scripts/new-feature.py <Name>` creates the four modules with a marker file and a marker test each, registers them
in both `Package.swift` files and in `App/project.yml`, and formats the manifests. `--remove` undoes it while only
markers exist. The architecture check fails while a marker sits beside real code. The Xcode project is regenerated by
the gate (`xcodegen generate`); never edit it.

## 5. Dependency injection

No DI framework. `App/Sources/Composition/AppContainer.swift` is the composition root, the twin of Android's
`:app/di`: datasources live as long as the app; a view model and its `UseCaseExecutor` live as long as their screen.
Each UI module receives a plain `<Feature>Dependencies` value: a `makeViewModel` factory and the UI mappers. The factory
must be cheap and free of side effects: SwiftUI may call it more than once and keep the first result.

## 6. Navigation

- A view model emits a `PresentationNavigationEvent` (`onViewAttackDetails(id:)`). It never sees routes.
- `AppNavigationEventMapper` maps each feature's event enum to a `NavigationCommand<Route>` with one exhaustive
  function per enum, so a new case fails to compile until it is mapped.
- `Router` owns `NavigationStack(path:)`. Pushing the route already on top does nothing (a double tap opens one
  screen); back on the root does nothing.
- The path is saved in `@SceneStorage` and restored at launch. A path that no longer decodes (routes changed in an
  update) restores to the root. `Route` cases therefore carry only ids, never models.
- Sheets and full-screen covers are app routes too, so a restored stack brings them back the same way.

## 7. Network binding

None, as on Android. iOS has no INTERNET permission, so three layers block the known routes. Each is a denylist: it
stops what it names, not everything imaginable, so every Apple framework the app adopts is reviewed against it and the
list grows in the same commit.

1. Source: SwiftLint `no_network_api`, `no_remote_url_literal`, `no_contents_of_url` (`contentsOf:` also downloads a
   web address; files are read only through `LocalFileReader`, which refuses a non-file URL), `no_logging` and
   `no_file_protection_off`; the architecture check forbids the network, web, location and messaging frameworks.
2. Built app: `ios/scripts/check-privacy.py` scans every Mach-O file in the Release bundle (the app, a debug dylib,
   embedded frameworks) for those frameworks and networking symbols; checks `Info.plist` (no transport exceptions,
   local network, Bonjour, background modes, tracking prompt or unapproved usage description;
   `ITSAppUsesNonExemptEncryption` is NO); reads the entitlements from the code signature and the simulator's
   `__TEXT,__entitlements` section (no iCloud, push, associated domains, HealthKit, Sign in with Apple, location, and
   no `default-data-protection` of `NSFileProtectionNone`); and checks `PrivacyInfo.xcprivacy` (no tracking, no
   collected data, a reason for every required-reason API the binary imports or sends as a selector). Its
   `--self-test` compiles nine probe apps and fails unless each bad one is caught and the clean one passes.
3. App Store: the App Privacy answer is "Data Not Collected".

StoreKit 2 talks to the App Store through the system, as Play Billing does through the Play Store app. Links the user
opens (the privacy policy) go to the browser through SwiftUI's `openURL`; their addresses live only in
`App/Sources/Links/ExternalLinks.swift`.

## 7a. Persistence binding

- **GRDB** (SQLite), added with the first datasource change and pinned to an exact version. Chosen over SwiftData and
  Core Data for explicit, tested migrations and the same relational model as Android's Room schema, which keeps the
  backup format identical (BRD BAK-F1). Record types are `*LocalModel` and live only in `DataSourceImplementation`;
  mappers turn them into `*DataModel`s.
- Times are stored as epoch milliseconds plus the IANA zone id where the event started (BRD EC-TIM-01), as on Android.
  `ClockDataSource.zone()` returns a fixed snapshot of the device zone.
- The database file lives in Application Support with iOS's default data protection (complete until first unlock), so
  reminder actions can read it while the phone is locked after the first unlock. Turning protection off is blocked by
  SwiftLint (`no_file_protection_off`) and by the entitlement check.
- Opening the database can fail (a full disk at first launch). The app must not crash: the composition root hands
  features a datasource that fails every call, and screens show their "unavailable" state, never an empty diary.
- A full disk can surface as `SQLITE_FULL` or as an I/O error during a WAL write; map both to the storage-full value
  only after a device check proves the second one.
- **Open (product decision before the first datasource ships):** iOS includes app data in the user's iCloud or computer
  backup by default, and iCloud Backup is end-to-end encrypted only when the user turned on Advanced Data Protection,
  which the app cannot detect. Android's equivalent is allowed with end-to-end encryption only (D74, EC-STO-11). The iOS answer
  (exclude the database from backup, or allow it and say so in the privacy text) is a BRD decision with
  `legal-finance-analyst`.

## 8. Failure routing (skill rule 9)

1. Repositories catch every datasource error and return expected failures as values: a domain enum such as
   `SaveAttackResultDomainModel { case saved(...), storageFull, overlaps }`.
2. Anything else becomes a `DomainError` thrown by the use case. `UseCaseExecutor` wraps whatever is not a
   `DomainError` in `UnknownDomainError` and hands it to `onError` on the main actor.
3. A cancelled run delivers nothing: no result, no error.
4. `ContinuousUseCase` streams never throw: the repository emits failure values. They are consumed only through
   `BaseViewModel.observe`, called from an event the screen awaits in its `.task`, so the observation ends with the
   screen (Android's never-cancelled `ContinuousExecutingUseCase` scope, §7.6 there, cannot happen here).
5. Nothing is logged: no `print`, `NSLog`, `os_log` or `Logger` (health data could reach the system log).

## 9. UI events and state

- `BaseViewModel` is `@MainActor @Observable`. It keeps the last `viewState` it emitted because SwiftUI renders from
  observation, but it never reads it back (SwiftLint `view_model_reads_state`): the UI passes what it shows as
  parameters, exactly as on Android (§14).
- Members a subclass uses (`updateViewState`, `notify`, `emitNavigationEvent`, `execute`, `observe`) have `package`
  access: feature presentation modules live in Core and can call them; the UI package cannot.
- Navigation events and notifications travel on one `EventChannel` (no replay; two identical events in a row are both
  delivered). `ViewModelObserver` subscribes before it calls `onEnter`.
- `onEnter` runs once per screen; `onResume` runs when the screen appears again and when the app returns from the
  background. Screens load with one-shot use cases on both, under one `latestWinsKey`.
- What the user types lives in the UI (`@State`) and reaches the view model as parameters of an event
  (`onSaveAction(note:painLevel:)`). A view model has no stored `var` (SwiftLint `view_model_stored_var`): a subclass's
  stored properties are not even observed by `BaseViewModel`'s `@Observable`.
- A health draft that must survive the app being ended (a note, a pain level) is saved as a draft through its
  datasource, as Android does (`AttackImpactNoteSections.kt`: written after typing pauses and when the screen leaves),
  never in `@SceneStorage`: Apple says not to put sensitive data there, and it is discarded when the user swipes the
  app away. `@SceneStorage` holds only the navigation path, whose routes carry ids and no health text.

## 10. Naming extras (on top of the skill)

- Suffixes by folder, checked by the architecture script: `*DomainModel`, `*PresentationModel` or `*ViewState`,
  `*UiModel`, `*DataModel`, `*LocalModel`, `*Mapper` / `*Resolver`, `*UseCase`, `*Repository`, `*ViewModel`,
  `*PresentationNotification`, `*PresentationNavigationEvent`, `*DataSource`, `*DomainError`.
- One main type per file, named like the file (`Type+Purpose.swift` for extensions).
- View model functions are events: `onEnter()`, `onResume()`, `on{Subject}Action(...)`; no gesture words.
- Enum cases are lowerCamelCase: `.onViewAttackDetails(id:)`.
- String keys carry the module prefix: `home_title`.

## 11. Theme, resources and accessibility

- Strings: one String Catalog per UI module; every language Android ships (English, German) before a feature is done.
- Dates, numbers and units through `FormatStyle` with the environment's locale, calendar and zone.
- Dynamic Type to the largest accessibility size without truncation; VoiceOver labels and order checked on every
  screen; Reduce Motion respected (migraine-safe motion, as Android); dark mode; minimum 44 pt touch targets.
- The `DesignSystem` gets Android's colours, the sky drawings and motion rules as the screens that use them are
  ported, following the iOS design from `ux-designer`.
- App icon and launch screen: from `ux-designer`, before the first TestFlight build.

## 12. Testing

| What | Where | Framework |
|---|---|---|
| Use cases, domain logic | `Core/Tests/Features/<F>/DomainTests` | Swift Testing, host |
| Repositories, data mappers (value and failure path) | `.../DataTests` | Swift Testing, host |
| View models, presentation mappers | `.../PresentationTests` | Swift Testing, host, `ArchitectureTestSupport` |
| UI mappers, datasource implementations, router | `Platform/Tests/...` | Swift Testing, simulator |
| Navigation mapper, composition | `App/Tests` | Swift Testing, simulator |
| Smoke walk: launch, largest text in landscape, accessibility audit, a far time zone | `App/UITests` | XCUITest |
| Architecture rules | `ios/scripts/check-architecture.py` (`--self-test` proves every rule fires) | |

No mocking library: fakes are small structs conforming to the one-function repository protocols. End-to-end flows and
the release Go/No-Go stay with `qa-engineer` (`Migrely-iOS-QA` simulator).

## 13. Quality gate and Definition of Done

```bash
ios/scripts/gate.sh          # the gate: ends with GATE PASSED
ios/scripts/gate.sh --fast   # host steps only, for iterating; never reported as the gate
```

Steps: toolchain, swift-format, SwiftLint, architecture (self-test, then the real check), Core build with the explicit
target-dependency import check and host tests, XcodeGen, simulator build and every test, a Release build with the
privacy proof, and a check that the build changed no file in the tree. A change is done when the gate passes,
`openspec validate <change> --strict` passes and every task in `tasks.md` is checked with its verification met.

## 14. Parity with Android and known deviations

- One BRD, one set of OpenSpec specs. A platform-specific requirement says so in its own scenario.
- Logic ported from Android keeps its test cases: the same inputs and expected outputs (zones, DST days, overlaps),
  so both platforms answer the same.
- The backup JSON is the same format and version on both platforms: a file exported on one imports on the other.

| Deviation from Android | Reason | Ends |
|---|---|---|
| `BaseViewModel` keeps the last view state | SwiftUI renders from observation; reading it back is forbidden by lint | permanent |
| Use cases are `async` functions, not callbacks | Swift concurrency; `UseCaseExecutor` keeps Android's `onResult`/`onError` shape for the view model | permanent |
| No DI framework | a composition root is enough and keeps third-party code at zero | permanent |
| Events and notifications share one channel | one subscription before `onEnter`, order kept | permanent |
| `onResume` also fires on return from the background | iOS ends apps in the background more often; the date and data may have changed | permanent |

## 15. Open decisions

| Decision | Owner | Needed before |
|---|---|---|
| Apple Developer account, team id, bank and tax (tracker T26) | the owner | the first TestFlight build |
| Xcode 27 / iOS 27 SDK on this Mac (macOS 26.6+ first) | the owner | the first ported screen |
| iCloud and computer backup of the database (§7a) | `product-manager`, `legal-finance-analyst` | the first datasource |
| iPad support | `product-manager` | the first TestFlight build |
| iOS design of each screen | `ux-designer` | each screen's port |
