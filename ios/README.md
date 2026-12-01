# Migrely for iOS

The iOS app: the same diary as Android, with a native iOS interface. Architecture and rules:
[`docs/ARCHITECTURE-ios.md`](../docs/ARCHITECTURE-ios.md).

```bash
scripts/check-toolchain.sh        # is this Mac ready? (Xcode, SwiftLint, XcodeGen, simulator runtime)
scripts/sim.sh create dev         # the engineer's simulator, Migrely-iOS-Dev (QA: create qa)
scripts/gate.sh                   # the quality gate; a change is done when it prints GATE PASSED
scripts/gate.sh --fast            # host-only steps while iterating (seconds)
scripts/new-feature.py <Name>     # a feature's four modules, registered everywhere
cd App && xcodegen generate       # Migrely.xcodeproj, to open in Xcode (generated, never committed)
```

| Folder | What |
|---|---|
| `Core/` | Swift package, pure Swift: architecture base, datasource contracts, each feature's Domain, Data, Presentation |
| `Platform/` | Swift package, iOS only: UI architecture, design system, datasource implementations, each feature's UI |
| `App/` | the app target: composition root, navigation, privacy manifest, app and UI tests (`project.yml`) |
| `scripts/` | gate, architecture and privacy checks, toolchain check, simulators, feature generator |
