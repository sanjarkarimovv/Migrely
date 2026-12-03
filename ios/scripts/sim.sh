#!/bin/bash
# Creates or shows Migrely's own simulators. It never touches any other simulator on this Mac: other
# projects use them (HANDBOOK §6). Usage: scripts/sim.sh create dev|qa  |  scripts/sim.sh status
set -euo pipefail
cd "$(dirname "$0")/.."
# shellcheck source=/dev/null
source toolchain.env

name_for() {
    case "$1" in
        dev) echo "$SIM_DEV" ;;
        qa) echo "$SIM_QA" ;;
        *) echo "unknown simulator role: $1 (dev or qa)" >&2; exit 2 ;;
    esac
}

udid_of() {
    xcrun simctl list devices available -j | python3 -c '
import json, sys
name = sys.argv[1]
for devices in json.load(sys.stdin)["devices"].values():
    for device in devices:
        if device["name"] == name:
            print(device["udid"])
            sys.exit(0)
' "$1"
}

case "${1:-status}" in
    create)
        name=$(name_for "${2:-dev}")
        if [[ -n "$(udid_of "$name")" ]]; then
            echo "$name exists: $(udid_of "$name")"
            exit 0
        fi
        # The newest runtime and the newest plain "iPhone N" that this runtime runs, chosen together: a new
        # Xcode can also install a device-only runtime of the same version (iOS-27-2-iPhone19-4 runs only
        # "iPhone Duo"), and pairing it with an iPhone it does not run makes `simctl create` fail.
        pair=$(xcrun simctl list runtimes -j | python3 -c '
import json, re, sys
pairs = [
    ([int(p) for p in r["version"].split(".")], int(t["name"].split()[1]), t["identifier"], r["identifier"])
    for r in json.load(sys.stdin)["runtimes"] if r["platform"] == "iOS" and r["isAvailable"]
    for t in r.get("supportedDeviceTypes", []) if re.fullmatch(r"iPhone \d+", t["name"])
]
if not pairs:
    sys.exit("No iOS runtime that runs an iPhone: xcodebuild -downloadPlatform iOS")
print(*max(pairs)[2:])
')
        device_type=${pair% *}
        runtime=${pair#* }
        echo "creating $name: $device_type on $runtime"
        xcrun simctl create "$name" "$device_type" "$runtime"
        ;;
    status)
        for role in dev qa; do
            name=$(name_for "$role")
            udid=$(udid_of "$name")
            echo "$role: $name ${udid:-(not created: scripts/sim.sh create $role)}"
        done
        ;;
    *)
        echo "usage: scripts/sim.sh create dev|qa | status" >&2
        exit 2
        ;;
esac
