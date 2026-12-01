# Tasks

- [x] 1. BRD: D303, row 66, §6.3. Verify: `git diff docs/BRD.md`.
- [x] 2. Core package: architecture domain and presentation, datasource contract, test support, Home domain, data and
  presentation with tests. Verify: `cd ios/Core && swift test` and two negative controls (latest-wins removed fails two
  tests; an undeclared import fails the build).
- [x] 3. Platform package: `ViewModelObserver`, `Router`, navigation commands, design system seed, clock datasource,
  Home UI with strings and tests. Verify: simulator tests in the gate.
- [x] 4. App: XcodeGen `project.yml`, composition root, navigation with restoration, privacy manifest, unit and UI
  tests. Verify: `ios/scripts/gate.sh`.
- [x] 5. Lint and format: `.swift-format`, `.swiftlint.yml` with the project rules. Verify: a `print` is caught.
- [x] 6. `check-architecture.py` with `--self-test`. Verify: the self-test catches every bad example; the real check
  reports 0 violations.
- [x] 7. `check-privacy.py`. Verify: clean Release app passes; URLSession and an undeclared UserDefaults each fail it.
- [x] 8. `gate.sh`, `check-toolchain.sh`, `sim.sh`, `toolchain.env`. Verify: the gate passes; a failing test and a
  missing runtime each stop it.
- [x] 9. `new-feature.py`. Verify: generate, marker rule, refusal with real code, remove round-trip byte-identical,
  duplicate and bad names refused.
- [x] 10. `docs/ARCHITECTURE-ios.md`, `ios/README.md`.
- [ ] 11. Independent review (`code-reviewer`), fixes recorded below.
- [ ] 12. `openspec validate add-ios-foundation --strict`, archive, `openspec validate --specs --strict`, PR.

## Verification record

Machine: macOS 26.5.2, Xcode 26.2 (Swift 6.2.3), iOS 26.3.1 simulator runtime, simulator `Migrely-iOS-Dev`
(iPhone, created by `scripts/sim.sh create dev`). Host load during runs: 4 to 37.

| Check | Command | Result |
|---|---|---|
| Full gate | `ios/scripts/gate.sh` | `GATE PASSED in 43s` (run 8, load 37); toolchain, format, lint, architecture 0 violations, Core 22 tests, iOS 22 tests (2 app unit, 4 UI, 16 package), privacy 0 problems, tree unchanged |
| Fast gate | `ios/scripts/gate.sh --fast` | `FAST GATE PASSED in 4s` |
| Latest-wins control | remove `runs[previous]?.cancel()` | 2 tests fail; restored, 22 pass |
| Import-check control | `import DataSource` in `TodayPresentationMapper` | build fails: "imports another target (DataSource) … without declaring it" |
| SwiftLint controls | a `print(…)` in App; a `var note` in `HomeViewModel` | `no_logging` and `view_model_stored_var` errors |
| Architecture self-test | `check-architecture.py --self-test` | 11 rules caught their bad examples |
| Privacy control | Release build with `URLSession.shared.data` and `UserDefaults.standard.set` | 3 networking symbols and the UserDefaults category reported, exit 1; restored build: 0 problems |
| Privacy on a Debug bundle | `check-privacy.py …/Debug-iphonesimulator/Migrely.app` | 13 binaries (debug and preview dylibs, test libraries) and their required-reason APIs: the reason the gate checks Release |
| Gate stops on a failing test | wrong expected year in `GetTodayUseCaseTests` | `Core tests FAILED`, exit 1 |
| Clean-tree control | an untracked file created between the two states | detected |
| Missing runtime | `check-toolchain.sh` before the runtime was installed | "No iOS simulator runtime", exit 1 |
| Generator | `new-feature.py Sample`, real file beside a marker, `--remove`, duplicate, bad name | 25 host tests; marker rule fires; removal refused with real code; round trip byte-identical; both refusals exit 1 |
| Environment failure | gate run 7 at load 33 | 5 UI tests "Busy (Application failed preflight checks)": the simulator was not fully booted; the gate now waits with `simctl bootstatus -b`, and run 8 passed at load 37 |

Not checked: a physical iPhone; Xcode 27 and the iOS 27 SDK (not installed; needs macOS 26.6); VoiceOver by ear
(the accessibility audit and labels are automated only); the app ended in the background and its stack restored on a
device (no route exists yet to restore); signing and App Store processing.
