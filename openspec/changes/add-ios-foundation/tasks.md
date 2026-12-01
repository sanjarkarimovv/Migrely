# Tasks

- [x] 1. BRD: D303, row 66, §6.3. Verify: `git diff docs/BRD.md`.
- [x] 2. Core package: architecture domain and presentation, datasource contract, test support, Home domain, data and
  presentation with tests. Verify: `cd ios/Core && swift test` and two negative controls (latest-wins removed fails two
  tests; an undeclared import fails the build).
- [ ] 3. Platform package: `ViewModelObserver`, `Router`, navigation commands, design system seed, clock datasource,
  Home UI with strings and tests. Verify: simulator tests in the gate.
- [ ] 4. App: XcodeGen `project.yml`, composition root, navigation with restoration, privacy manifest, unit and UI
  tests. Verify: `ios/scripts/gate.sh`.
- [x] 5. Lint and format: `.swift-format`, `.swiftlint.yml` with the project rules. Verify: a `print` is caught.
- [x] 6. `check-architecture.py` with `--self-test`. Verify: the self-test catches every bad example; the real check
  reports 0 violations.
- [ ] 7. `check-privacy.py`. Verify: clean Release app passes; URLSession and an undeclared UserDefaults each fail it.
- [ ] 8. `gate.sh`, `check-toolchain.sh`, `sim.sh`, `toolchain.env`. Verify: the gate passes; a failing test and a
  missing runtime each stop it.
- [x] 9. `new-feature.py`. Verify: generate, marker rule, refusal with real code, remove round-trip byte-identical,
  duplicate and bad names refused.
- [x] 10. `docs/ARCHITECTURE-ios.md`, `ios/README.md`.
- [ ] 11. Independent review (`code-reviewer`), fixes recorded below.
- [ ] 12. `openspec validate add-ios-foundation --strict`, archive, `openspec validate --specs --strict`, PR.

## Verification record

Filled in from fresh runs before the PR.
