#!/bin/bash
# Fails when this Mac's iOS toolchain differs from toolchain.env. Prints what to install.
# --host skips the simulator runtime, which only the simulator steps need.
set -euo pipefail
cd "$(dirname "$0")/.."
# shellcheck source=/dev/null
source toolchain.env

fail=0
xcode=$(xcodebuild -version | awk 'NR == 1 { print $2 }')
if [[ "$(printf '%s\n%s\n' "$XCODE_MIN" "$xcode" | sort -V | head -1)" != "$XCODE_MIN" ]]; then
    echo "Xcode $xcode is older than $XCODE_MIN: install a newer Xcode (the owner's Apple ID, Mac App Store)."
    fail=1
fi
for tool in swiftlint xcodegen; do
    if ! command -v "$tool" >/dev/null; then
        echo "$tool is missing: brew install $tool"
        fail=1
    fi
done
if command -v swiftlint >/dev/null && [[ "$(swiftlint version)" != "$SWIFTLINT_VERSION" ]]; then
    echo "SwiftLint $(swiftlint version) differs from the pinned $SWIFTLINT_VERSION."
    fail=1
fi
if command -v xcodegen >/dev/null; then
    xcodegen_version=$(xcodegen --version | awk '{ print $2 }')
    if [[ "$xcodegen_version" != "$XCODEGEN_VERSION" ]]; then
        echo "XcodeGen $xcodegen_version differs from the pinned $XCODEGEN_VERSION."
        fail=1
    fi
fi
if [[ "${1:-}" != "--host" ]] && ! xcrun simctl list runtimes -j | python3 -c \
    'import json, sys; sys.exit(0 if any(r["platform"] == "iOS" and r["isAvailable"] for r in json.load(sys.stdin)["runtimes"]) else 1)'; then
    echo "No iOS simulator runtime: xcodebuild -downloadPlatform iOS"
    fail=1
fi
if [[ $fail -eq 0 ]]; then
    echo "toolchain OK: Xcode $xcode, SwiftLint $SWIFTLINT_VERSION, XcodeGen $XCODEGEN_VERSION"
fi
exit $fail
