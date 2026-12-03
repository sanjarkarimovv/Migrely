#!/bin/bash
# The iOS quality gate: the twin of `./gradlew assembleDebug test ktlintCheck detekt lint`.
# A change is not done until this exits 0 (docs/ARCHITECTURE-ios.md §12). Steps stop at the first failure.
#
#   scripts/gate.sh            the whole gate
#   scripts/gate.sh --fast     only the host steps (toolchain, format, lint, architecture, Core tests)
#
# Simulator: $MIGRELY_SIM or toolchain.env's SIM_DEV. Build output stays in ios/.build (ignored).
set -euo pipefail
cd "$(dirname "$0")/.."
IOS=$(pwd)
# shellcheck source=/dev/null
source toolchain.env
SIM="${MIGRELY_SIM:-$SIM_DEV}"
DERIVED="$IOS/.build/DerivedData"
RESULT="$IOS/.build/gate.xcresult"
FAST=0
[[ "${1:-}" == "--fast" ]] && FAST=1

SOURCES=(Core/Sources Core/Tests Platform/Sources Platform/Tests App/Sources App/Tests App/UITests
    Core/Package.swift Platform/Package.swift)
started=$(date +%s)
step() { printf '\n== %s\n' "$1"; }

# What the whole working tree looks like: status, the content of every change and of every untracked file.
tree_state() {
    git status --porcelain --untracked-files=all | sort
    git diff --no-ext-diff | shasum
    git ls-files --others --exclude-standard -z | xargs -0 shasum 2>/dev/null | sort | shasum
}
tree_before=$(tree_state)

step "toolchain"
if [[ $FAST -eq 1 ]]; then scripts/check-toolchain.sh --host; else scripts/check-toolchain.sh; fi
echo "host load: $(sysctl -n vm.loadavg)"

step "format (swift-format)"
swift format lint --strict --recursive "${SOURCES[@]}"
echo "format OK"

step "lint (SwiftLint)"
swiftlint lint --strict --quiet
echo "lint OK"

step "architecture"
python3 scripts/check-architecture.py --self-test
python3 scripts/check-architecture.py

step "Core: build and unit tests on the Mac host"
core_log="$IOS/.build/core-test.log"
mkdir -p "$IOS/.build"
(cd Core && swift build --build-tests --explicit-target-dependency-import-check error >/dev/null)
if ! (cd Core && swift test --explicit-target-dependency-import-check error) >"$core_log" 2>&1; then
    { grep -E "error:|✘|failed" "$core_log" || true; } | head -40
    echo "Core tests FAILED (full log: $core_log)"
    exit 1
fi
# Swift 6.4 runs each test target in its own run, one "Test run with N tests" line each: count them all, and
# fail when nothing ran, so a target that silently stops running its tests cannot pass as green.
awk '/Test run with [0-9]+ tests? in/ { for (i = 1; i < NF; i++) if ($i == "with") { tests += $(i + 1); runs++ } }
    END { if (tests == 0) { print "Core: no test ran"; exit 1 }
          printf "Core: %d tests passed in %d test runs\n", tests, runs }' "$core_log"

if [[ $FAST -eq 1 ]]; then
    printf '\nFAST GATE PASSED in %ss (simulator steps skipped: not a full gate)\n' $(($(date +%s) - started))
    exit 0
fi

step "project (XcodeGen)"
(cd App && xcodegen generate --quiet)
echo "Migrely.xcodeproj generated"

step "iOS: build and every test on $SIM"
if ! xcrun simctl list devices available | grep -q " $SIM ("; then
    echo "Simulator $SIM does not exist: scripts/sim.sh create dev"
    exit 1
fi
# Boot the simulator and wait until it is fully up: launching the app into a half-booted simulator fails with
# "Busy (Application failed preflight checks)", which is the host, not the code.
sim_udid=$(xcrun simctl list devices available -j | python3 -c '
import json, sys
print(next(d["udid"] for ds in json.load(sys.stdin)["devices"].values() for d in ds if d["name"] == sys.argv[1]))
' "$SIM")
xcrun simctl bootstatus "$sim_udid" -b >/dev/null
rm -rf "$RESULT"
ios_log="$IOS/.build/ios-test.log"
if ! xcodebuild test -project App/Migrely.xcodeproj -scheme Migrely \
    -destination "platform=iOS Simulator,name=$SIM" -derivedDataPath "$DERIVED" \
    -resultBundlePath "$RESULT" -quiet >"$ios_log" 2>&1; then
    { grep -E "error:|failed|Failing tests|✘" "$ios_log" || true; } | head -40
    echo "iOS build or tests FAILED (full log: $ios_log, results: $RESULT)"
    exit 1
fi
python3 scripts/xcresult-summary.py "$RESULT"

step "Release build and privacy proof"
xcodebuild build -project App/Migrely.xcodeproj -scheme Migrely -configuration Release \
    -destination "generic/platform=iOS Simulator" -derivedDataPath "$DERIVED" -quiet >"$IOS/.build/release.log" 2>&1 \
    || { tail -30 "$IOS/.build/release.log"; echo "Release build FAILED"; exit 1; }
python3 scripts/check-privacy.py --self-test
python3 scripts/check-privacy.py "$DERIVED/Build/Products/Release-iphonesimulator/Migrely.app"

step "the gate changed no file in the tree"
tree_after=$(tree_state)
if [[ "$tree_before" != "$tree_after" ]]; then
    echo "The build changed or created files that are not ignored:"
    diff <(echo "$tree_before") <(echo "$tree_after") || true
    exit 1
fi
echo "working tree unchanged"

printf '\nGATE PASSED in %ss\n' $(($(date +%s) - started))
