#!/usr/bin/env python3
"""Privacy check for a built Migrely.app: the iOS twin of Android's `:app:checkReleasePermissions`.

iOS has no INTERNET permission: any app may open a connection. This check blocks the known routes in the built
bundle. It is a denylist, one of three layers (SwiftLint and the architecture check guard the source), so every new
Apple framework the app adopts is reviewed against it (docs/ARCHITECTURE-ios.md §7):
  1. no Mach-O file in the bundle (the app, a debug dylib, embedded frameworks) links a network, web, location or
     messaging framework, or references a networking symbol;
  2. Info.plist has no transport exceptions, local network or Bonjour keys, background modes, tracking prompt or a
     usage description that no BRD decision allows, and declares no own encryption;
  3. the entitlements (code signature and the simulator's __TEXT,__entitlements section) hold nothing that reaches a
     server or turns data protection off;
  4. PrivacyInfo.xcprivacy says no tracking and no collected data, and gives a reason for every required-reason API
     the binary uses (App Store rejects a missing one, ITMS-91053).

Usage: check-privacy.py <path/to/Migrely.app>  |  check-privacy.py --self-test
Exit 0 when clean, 1 with one line per problem.
"""
import os
import plistlib
import re
import shutil
import struct
import subprocess
import sys
import tempfile

FORBIDDEN_FRAMEWORKS = [
    "Network", "WebKit", "SafariServices", "CFNetwork", "MultipeerConnectivity", "CloudKit", "HealthKit",
    "AppTrackingTransparency", "AdSupport", "AdServices", "AuthenticationServices", "LinkPresentation", "MapKit",
    "MessageUI", "WeatherKit", "CoreLocation", "NetworkExtension", "PushKit", "BackgroundAssets", "Social",
    "Accounts", "GameKit",
]
# Undefined (imported) symbols that open connections, resolve hosts, fetch previews or show web pages.
FORBIDDEN_SYMBOLS = re.compile(
    r"(NSURLSession|URLSession|NSURLConnection|NSURLDownload|_nw_[a-z]|CFSocket|CFStreamCreatePairWith|"
    r"CFHost|CFHTTPMessage|CFReadStreamCreateForHTTPRequest|WKWebView|SFSafariViewController|"
    r"ASWebAuthenticationSession|LPMetadataProvider|CLGeocoder|MKLocalSearch|MKMapSnapshotter|"
    r"MFMailComposeViewController|MFMessageComposeViewController|"
    r"^_socket$|^_connect$|^_getaddrinfo$|^_gethostbyname)"
)
# Required-reason API categories: symbols the binary imports, and Objective-C selectors it sends.
REQUIRED_REASON_SYMBOLS = {
    "NSPrivacyAccessedAPICategoryUserDefaults": r"NSUserDefaults|UserDefaults|AppStorage",
    "NSPrivacyAccessedAPICategoryFileTimestamp": (
        r"NSFileCreationDate|NSFileModificationDate|NSURLCreationDateKey|NSURLContentModificationDateKey|"
        r"NSURLContentAccessDateKey|NSURLAttributeModificationDateKey|^_stat$|^_fstat$|^_lstat$|^_fstatat$|"
        r"^_getattrlist|^_fgetattrlist|getattrlistbulk"
    ),
    "NSPrivacyAccessedAPICategorySystemBootTime": r"^_mach_absolute_time$",
    "NSPrivacyAccessedAPICategoryDiskSpace": (
        r"NSURLVolumeAvailableCapacity|NSURLVolumeTotalCapacity|NSFileSystemFreeSize|NSFileSystemSize|"
        r"^_statfs$|^_statvfs$|^_fstatfs$|^_fstatvfs$"
    ),
}
REQUIRED_REASON_SELECTORS = {
    "NSPrivacyAccessedAPICategoryFileTimestamp": r"^(fileModificationDate|fileCreationDate)$",
    "NSPrivacyAccessedAPICategorySystemBootTime": r"^systemUptime$",
    "NSPrivacyAccessedAPICategoryActiveKeyboards": r"^activeInputModes$",
    "NSPrivacyAccessedAPICategoryUserDefaults": r"^standardUserDefaults$",
}
FORBIDDEN_PLIST_KEYS = {
    "NSAppTransportSecurity": "transport security exceptions",
    "NSLocalNetworkUsageDescription": "local network access",
    "NSBonjourServices": "Bonjour services",
    "UIBackgroundModes": "background modes",
    "NSUserTrackingUsageDescription": "the tracking prompt",
}
# Usage descriptions a BRD decision allowed. Add one only with that decision's number.
ALLOWED_USAGE_DESCRIPTIONS = set()
FORBIDDEN_ENTITLEMENTS = re.compile(
    r"^(com\.apple\.developer\.(icloud|ubiquity|networking|associated-domains|healthkit|applesignin|nfc|siri|"
    r"carplay|location)|aps-environment)"
)
MACHO_MAGICS = (b"\xcf\xfa\xed\xfe", b"\xca\xfe\xba\xbe", b"\xfe\xed\xfa\xcf", b"\xbe\xba\xfe\xca")


def run(args):
    return subprocess.run(args, capture_output=True, text=True, check=False)


def mach_o_files(bundle):
    for directory, _, files in os.walk(bundle):
        for name in files:
            path = os.path.join(directory, name)
            if os.path.islink(path) or not os.access(path, os.R_OK):
                continue
            with open(path, "rb") as handle:
                if handle.read(4) in MACHO_MAGICS:
                    yield path


def macho_section(path, segment, section):
    """The bytes of a section in every 64-bit slice of a (possibly fat) Mach-O file."""
    data = open(path, "rb").read()
    found = []

    def slice_at(base):
        if struct.unpack_from("<I", data, base)[0] != 0xFEEDFACF:
            return
        commands = struct.unpack_from("<I", data, base + 16)[0]
        cursor = base + 32
        for _ in range(commands):
            command, size = struct.unpack_from("<II", data, cursor)
            if command == 0x19:  # LC_SEGMENT_64
                sections = struct.unpack_from("<I", data, cursor + 64)[0]
                entry = cursor + 72
                for _ in range(sections):
                    name = data[entry:entry + 16].rstrip(b"\0").decode(errors="replace")
                    owner = data[entry + 16:entry + 32].rstrip(b"\0").decode(errors="replace")
                    length = struct.unpack_from("<Q", data, entry + 40)[0]
                    offset = struct.unpack_from("<I", data, entry + 48)[0]
                    if owner == segment and name == section:
                        found.append(data[base + offset:base + offset + length])
                    entry += 80
            cursor += size

    if struct.unpack_from(">I", data, 0)[0] == 0xCAFEBABE:
        for index in range(struct.unpack_from(">I", data, 4)[0]):
            slice_at(struct.unpack_from(">I", data, 8 + index * 20 + 8)[0])
    else:
        slice_at(0)
    return found


def check_binaries(bundle):
    problems, used = [], set()
    binaries = list(mach_o_files(bundle))
    if not binaries:
        return [f"{bundle}: no Mach-O file found; is this a built .app?"], used, 0
    for binary in binaries:
        relative = os.path.relpath(binary, bundle)
        for line in run(["otool", "-L", binary]).stdout.splitlines()[1:]:
            library = line.strip().split(" (")[0]
            for framework in FORBIDDEN_FRAMEWORKS:
                if f"/{framework}.framework/" in library:
                    problems.append(f"{relative} links {framework}.framework")
        symbols = run(["nm", "-u", "-j", binary]).stdout.split()
        selectors = [s.decode(errors="replace") for section in macho_section(binary, "__TEXT", "__objc_methname")
                     for s in section.split(b"\0") if s]
        for symbol in symbols:
            if FORBIDDEN_SYMBOLS.search(symbol):
                problems.append(f"{relative} uses the networking symbol {symbol}")
        for category, pattern in REQUIRED_REASON_SYMBOLS.items():
            if any(re.search(pattern, s) for s in symbols):
                used.add(category)
        for category, pattern in REQUIRED_REASON_SELECTORS.items():
            if any(re.search(pattern, s) for s in selectors):
                used.add(category)
    return problems, used, len(binaries)


def check_info_plist(bundle):
    problems = []
    with open(os.path.join(bundle, "Info.plist"), "rb") as handle:
        info = plistlib.load(handle)
    for key, what in FORBIDDEN_PLIST_KEYS.items():
        if key in info:
            problems.append(f"Info.plist declares {key} ({what})")
    for key in info:
        if key.endswith("UsageDescription") and key not in ALLOWED_USAGE_DESCRIPTIONS:
            problems.append(f"Info.plist asks for {key}, which no BRD decision allows")
    if info.get("ITSAppUsesNonExemptEncryption") is not False:
        problems.append("Info.plist must set ITSAppUsesNonExemptEncryption to NO")
    return problems


def entitlements_of(bundle):
    """Entitlements from the code signature and, for simulator builds, the __entitlements section."""
    found = {}
    xml = run(["codesign", "-d", "--entitlements", "-", "--xml", bundle]).stdout.encode()
    if b"<?xml" in xml:
        found.update(plistlib.loads(xml[xml.find(b"<?xml"):]))
    executable = plistlib.load(open(os.path.join(bundle, "Info.plist"), "rb")).get("CFBundleExecutable")
    if executable and os.path.exists(os.path.join(bundle, executable)):
        for section in macho_section(os.path.join(bundle, executable), "__TEXT", "__entitlements"):
            if section.strip(b"\0"):
                found.update(plistlib.loads(section.rstrip(b"\0")))
    return found


def check_entitlements(bundle):
    entitlements = entitlements_of(bundle)
    problems = [f"entitlement {key} reaches a server or another service" for key in entitlements
                if FORBIDDEN_ENTITLEMENTS.search(key)]
    if entitlements.get("com.apple.developer.default-data-protection") == "NSFileProtectionNone":
        problems.append("entitlement com.apple.developer.default-data-protection turns file protection off")
    return problems, len(entitlements)


def check_manifest(bundle, used):
    path = os.path.join(bundle, "PrivacyInfo.xcprivacy")
    if not os.path.exists(path):
        return ["PrivacyInfo.xcprivacy is missing from the app bundle"], []
    with open(path, "rb") as handle:
        manifest = plistlib.load(handle)
    problems, notes = [], []
    if manifest.get("NSPrivacyTracking") is not False:
        problems.append("PrivacyInfo.xcprivacy: NSPrivacyTracking must be false")
    if manifest.get("NSPrivacyTrackingDomains"):
        problems.append("PrivacyInfo.xcprivacy: NSPrivacyTrackingDomains must be empty")
    if manifest.get("NSPrivacyCollectedDataTypes"):
        problems.append("PrivacyInfo.xcprivacy: Migrely collects no data; NSPrivacyCollectedDataTypes must be empty")
    declared = {entry.get("NSPrivacyAccessedAPIType"): entry.get("NSPrivacyAccessedAPITypeReasons", [])
                for entry in manifest.get("NSPrivacyAccessedAPITypes", [])}
    for category in sorted(used):
        if not declared.get(category):
            problems.append(f"the binary uses a {category} API but PrivacyInfo.xcprivacy declares no reason for it")
    for category in sorted(set(declared) - used):
        notes.append(f"note: PrivacyInfo.xcprivacy declares {category}, which the binary no longer uses")
    return problems, notes


def check(bundle):
    """(problems, notes, summary) for a built .app."""
    notes = []
    if os.path.exists(os.path.join(bundle, "__preview.dylib")) or any(
        name.endswith(".debug.dylib") for name in os.listdir(bundle)
    ):
        notes.append("note: a Debug bundle carries Xcode's preview and test libraries, which use required-reason "
                     "APIs; the gate checks the Release bundle")
    problems, used, count = check_binaries(bundle)
    problems += check_info_plist(bundle)
    entitlement_problems, entitlement_count = check_entitlements(bundle)
    problems += entitlement_problems
    manifest_problems, manifest_notes = check_manifest(bundle, used)
    problems += manifest_problems
    summary = (f"privacy: {count} binaries, {entitlement_count} entitlements checked, required-reason APIs used: "
               f"{sorted(used) or 'none'}, {len(problems)} problems")
    return problems, notes + manifest_notes, summary


# ---------------------------------------------------------------- self-test

PROBES = {
    # name: (Swift source, extra Info.plist keys, entitlements, privacy manifest?, expected problem fragment)
    "clean": ("let value = 1\n_ = value\n", {}, {}, True, None),
    "URLSession": ("import Foundation\n_ = URLSession.shared\n", {}, {}, True, "networking symbol"),
    "LinkPresentation": ("import LinkPresentation\n_ = LPMetadataProvider()\n", {}, {}, True, "LinkPresentation"),
    "UserDefaults without a reason": ('import Foundation\nUserDefaults.standard.set(1, forKey: "k")\n', {}, {},
                                      True, "UserDefaults"),
    "file timestamp selector": ("import Foundation\n_ = NSDictionary().fileModificationDate()\n", {}, {}, True,
                                "FileTimestamp"),
    "transport exception": ("let value = 1\n_ = value\n", {"NSAppTransportSecurity": {}}, {}, True,
                            "NSAppTransportSecurity"),
    "iCloud entitlement": ("let value = 1\n_ = value\n", {},
                           {"com.apple.developer.icloud-container-identifiers": ["iCloud.x"]}, True, "icloud"),
    "data protection off": ("let value = 1\n_ = value\n", {},
                            {"com.apple.developer.default-data-protection": "NSFileProtectionNone"}, True,
                            "file protection off"),
    "no privacy manifest": ("let value = 1\n_ = value\n", {}, {}, False, "PrivacyInfo.xcprivacy is missing"),
}


def build_probe(root, name, source, plist_extra, entitlements, with_manifest):
    bundle = os.path.join(root, f"{name.replace(' ', '_')}.app")
    os.makedirs(bundle)
    main = os.path.join(root, f"{name.replace(' ', '_')}.swift")
    open(main, "w").write(source)
    result = run(["xcrun", "--sdk", "iphonesimulator", "swiftc", "-target", "arm64-apple-ios26.0-simulator",
                  main, "-o", os.path.join(bundle, "Probe")])
    if result.returncode != 0:
        raise RuntimeError(f"probe {name} did not compile: {result.stderr[-400:]}")
    info = {"CFBundleExecutable": "Probe", "CFBundleIdentifier": "com.migrely.probe", "CFBundlePackageType": "APPL",
            "ITSAppUsesNonExemptEncryption": False, **plist_extra}
    plistlib.dump(info, open(os.path.join(bundle, "Info.plist"), "wb"))
    if with_manifest:
        plistlib.dump({"NSPrivacyTracking": False, "NSPrivacyTrackingDomains": [], "NSPrivacyCollectedDataTypes": [],
                       "NSPrivacyAccessedAPITypes": []}, open(os.path.join(bundle, "PrivacyInfo.xcprivacy"), "wb"))
    if entitlements:
        path = os.path.join(root, f"{name.replace(' ', '_')}.entitlements")
        plistlib.dump(entitlements, open(path, "wb"))
        signed = run(["codesign", "-s", "-", "-f", "--entitlements", path, bundle])
        if signed.returncode != 0:
            raise RuntimeError(f"probe {name} could not be signed: {signed.stderr[-300:]}")
    return bundle


def self_test():
    root = tempfile.mkdtemp(prefix="migrely-privacy-probes-")
    failures = []
    try:
        for name, (source, plist_extra, entitlements, with_manifest, expected) in PROBES.items():
            problems, _, _ = check(build_probe(root, name, source, plist_extra, entitlements, with_manifest))
            if expected is None and problems:
                failures.append(f"{name}: a clean probe was flagged: {problems}")
            elif expected is not None and not any(expected.lower() in p.lower() for p in problems):
                failures.append(f"{name}: not caught (got {problems or 'nothing'})")
    finally:
        shutil.rmtree(root, ignore_errors=True)
    if failures:
        print("privacy self-test FAILED:\n  " + "\n  ".join(failures))
        return 1
    print(f"privacy self-test OK: {len(PROBES) - 1} bad probes caught, the clean probe passed")
    return 0


def main():
    if sys.argv[1:] == ["--self-test"]:
        return self_test()
    if len(sys.argv) != 2 or not sys.argv[1].rstrip("/").endswith(".app"):
        print("usage: check-privacy.py <path/to/Migrely.app> | --self-test")
        return 2
    bundle = sys.argv[1].rstrip("/")
    if not os.path.isdir(bundle):
        print(f"{bundle}: not found; build the app first")
        return 1
    problems, notes, summary = check(bundle)
    for line in problems + notes:
        print(line)
    print(summary)
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
