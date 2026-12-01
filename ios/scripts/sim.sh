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
        runtime=$(xcrun simctl list runtimes -j | python3 -c '
import json, sys
ios = [r for r in json.load(sys.stdin)["runtimes"] if r["platform"] == "iOS" and r["isAvailable"]]
if not ios:
    sys.exit("No iOS runtime: xcodebuild -downloadPlatform iOS")
print(sorted(ios, key=lambda r: [int(p) for p in r["version"].split(".")])[-1]["identifier"])
')
        device_type=$(xcrun simctl list devicetypes -j | python3 -c '
import json, re, sys
phones = [t for t in json.load(sys.stdin)["devicetypes"] if re.fullmatch(r"iPhone \d+", t["name"])]
print(sorted(phones, key=lambda t: int(t["name"].split()[1]))[-1]["identifier"])
')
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
