#!/usr/bin/env python3
"""Privacy proof for a built Migrely.app: the iOS twin of Android's `:app:checkReleasePermissions`.

iOS has no INTERNET permission: any app may open a connection. So the proof is made from the built bundle:
  1. no Mach-O file in the bundle (the app, its debug dylib, embedded frameworks) links a network or web
     framework or references a networking symbol;
  2. Info.plist has no transport exceptions, no local-network or Bonjour keys, no background modes, no
     tracking prompt, no usage description that a BRD decision did not allow, and declares no own
     encryption;
  3. the signed entitlements hold nothing that reaches a server (iCloud, push, associated domains,
     HealthKit, Sign in with Apple);
  4. PrivacyInfo.xcprivacy says no tracking and no collected data, and declares a reason for every
     "required reason" API the binary uses (App Store rejects a missing one, ITMS-91053).

Usage: check-privacy.py <path/to/Migrely.app>. Exit 0 when clean, 1 with one line per problem.
"""
import os
import plistlib
import re
import subprocess
import sys

FORBIDDEN_FRAMEWORKS = [
    "Network.framework", "WebKit.framework", "SafariServices.framework", "CFNetwork.framework",
    "MultipeerConnectivity.framework", "CloudKit.framework", "HealthKit.framework",
    "AppTrackingTransparency.framework", "AdSupport.framework", "AdServices.framework",
    "AuthenticationServices.framework",
]
# Undefined (imported) symbols that open connections, resolve hosts or show web pages.
FORBIDDEN_SYMBOLS = re.compile(
    r"(NSURLSession|URLSession|NSURLConnection|NSURLDownload|_nw_[a-z]|CFSocket|CFStreamCreatePairWith|"
    r"CFHost|CFHTTPMessage|CFReadStreamCreateForHTTPRequest|WKWebView|SFSafariViewController|"
    r"ASWebAuthenticationSession|^_socket$|^_connect$|^_getaddrinfo$|^_gethostbyname)"
)
# Required-reason API categories and the symbols or selectors that use them.
REQUIRED_REASON = {
    "NSPrivacyAccessedAPICategoryUserDefaults": re.compile(r"NSUserDefaults|UserDefaults|AppStorage"),
    "NSPrivacyAccessedAPICategoryFileTimestamp": re.compile(
        r"NSFileCreationDate|NSFileModificationDate|NSURLCreationDateKey|NSURLContentModificationDateKey|"
        r"NSURLContentAccessDateKey|NSURLAttributeModificationDateKey|^_stat$|^_fstat$|^_lstat$|"
        r"^_fstatat$|^_getattrlist|getattrlistbulk"
    ),
    "NSPrivacyAccessedAPICategorySystemBootTime": re.compile(r"^_mach_absolute_time$|systemUptime"),
    "NSPrivacyAccessedAPICategoryDiskSpace": re.compile(
        r"NSURLVolumeAvailableCapacity|NSURLVolumeTotalCapacity|NSFileSystemFreeSize|NSFileSystemSize|"
        r"^_statfs$|^_statvfs$|^_fstatfs$|^_fstatvfs$"
    ),
    "NSPrivacyAccessedAPICategoryActiveKeyboards": re.compile(r"activeInputModes"),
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
    r"^(com\.apple\.developer\.(icloud|ubiquity|networking|associated-domains|healthkit|applesignin|"
    r"nfc|siri|carplay)|aps-environment|com\.apple\.developer\.default-data-protection-disabled)"
)


def run(args):
    return subprocess.run(args, capture_output=True, text=True, check=False)


def mach_o_files(bundle):
    for directory, _, files in os.walk(bundle):
        for name in files:
            path = os.path.join(directory, name)
            if os.path.islink(path) or not os.access(path, os.R_OK):
                continue
            with open(path, "rb") as handle:
                magic = handle.read(4)
            if magic in (b"\xcf\xfa\xed\xfe", b"\xca\xfe\xba\xbe", b"\xfe\xed\xfa\xcf", b"\xbe\xba\xfe\xca"):
                yield path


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
                if library.endswith(framework.replace(".framework", "")) and framework in library:
                    problems.append(f"{relative} links {framework}")
        symbols = run(["nm", "-u", "-j", binary]).stdout.split()
        selectors = run(["strings", "-a", binary]).stdout.split()
        for symbol in symbols:
            if FORBIDDEN_SYMBOLS.search(symbol):
                problems.append(f"{relative} uses the networking symbol {symbol}")
        for category, pattern in REQUIRED_REASON.items():
            if any(pattern.search(s) for s in symbols) or any(pattern.search(s) for s in selectors
                                                                 if not s.startswith("_")):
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


def check_entitlements(bundle):
    result = run(["codesign", "-d", "--entitlements", "-", "--xml", bundle])
    xml = result.stdout.encode()
    start = xml.find(b"<?xml")
    if start == -1:
        return []
    entitlements = plistlib.loads(xml[start:])
    return [f"entitlement {key} reaches a server or another app" for key in entitlements
            if FORBIDDEN_ENTITLEMENTS.search(key)]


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
    declared = {}
    for entry in manifest.get("NSPrivacyAccessedAPITypes", []):
        declared[entry.get("NSPrivacyAccessedAPIType")] = entry.get("NSPrivacyAccessedAPITypeReasons", [])
    for category in sorted(used):
        if not declared.get(category):
            problems.append(f"the binary uses a {category} API but PrivacyInfo.xcprivacy declares no reason for it")
    for category in sorted(set(declared) - used):
        notes.append(f"note: PrivacyInfo.xcprivacy declares {category}, which the binary no longer uses")
    return problems, notes


def main():
    if len(sys.argv) != 2 or not sys.argv[1].rstrip("/").endswith(".app"):
        print(__doc__.strip().splitlines()[-2])
        return 2
    bundle = sys.argv[1].rstrip("/")
    if not os.path.isdir(bundle):
        print(f"{bundle}: not found; build the app first")
        return 1
    if os.path.exists(os.path.join(bundle, "__preview.dylib")) or any(
        name.endswith(".debug.dylib") for name in os.listdir(bundle)
    ):
        print("note: a Debug bundle carries Xcode's preview and test libraries, which use required-reason APIs; "
              "the gate checks the Release bundle")
    problems, used, count = check_binaries(bundle)
    problems += check_info_plist(bundle)
    problems += check_entitlements(bundle)
    manifest_problems, notes = check_manifest(bundle, used)
    problems += manifest_problems
    for line in problems + notes:
        print(line)
    print(f"privacy: {count} binaries checked, required-reason APIs used: {sorted(used) or 'none'}, "
          f"{len(problems)} problems")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
