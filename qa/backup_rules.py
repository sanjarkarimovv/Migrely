"""Does every backup rule in an APK leave out a file? (D115: the entitlement cache is never backed up)

    python3 -I qa/backup_rules.py <app.apk> <shared-preferences file name>

The rules are read from the APK itself, so the check covers the build under test, release builds with shortened
resource names included: the manifest's fullBackupContent and dataExtractionRules point at resource ids, and every
configuration of each id is read (#352): the default file, and each qualified copy such as xml-v28, which Android 9
to 11 read instead of the default. A section that takes shared preferences must exclude the file. A section takes
them when it includes the "sharedpref" or the "root" domain, or when it includes nothing at all (Android then backs
up everything not excluded):
- in the data extraction rules (Android 12 and later), cloud-backup and device-transfer each, and both must be there
  in every configuration (a missing section moves everything);
- in the full-backup rules (Android 11 and older), once per configuration, since an exclude there applies to every
  include.
A full-backup configuration that Android 8 and 8.1 read (no API qualifier, or one below v28) may carry only domain
and path on each include and exclude: their parser rejects a third attribute and then backs up nothing, or
everything (#349).
Prints what it checked, then every rule that would back the file up, and exits 1 if there is any.
"""
import re
import subprocess
import sys
from pathlib import Path

ANDROID_HOME = Path.home() / "Library/Android/sdk"
RULES = {"fullBackupContent": "full-backup", "dataExtractionRules": "data-extraction"}
FIRST_API_WITH_FLAGS = 28  # Android 9: the first parser that takes requireFlags


def fail(message):
    print(f"FAIL: {message}")
    sys.exit(1)


def aapt2():
    tools = sorted((ANDROID_HOME / "build-tools").glob("*/aapt2"),
                   key=lambda p: [int(n) for n in re.findall(r"\d+", p.parent.name)])
    if not tools:
        fail(f"no aapt2 under {ANDROID_HOME / 'build-tools'}")
    return str(tools[-1])


def run(*args):
    out = subprocess.run([aapt2(), *args], capture_output=True, text=True)
    if out.returncode != 0:
        fail(f"aapt2 {' '.join(args[:2])}: {out.stderr.strip()}")
    return out.stdout


def rule_files(apk):
    # Manifest attribute -> resource id -> [(kind, configuration, file)], one per configuration of the id.
    manifest = run("dump", "xmltree", "--file", "AndroidManifest.xml", apk)
    resources = run("dump", "resources", apk)
    files = []
    for attribute, kind in RULES.items():
        match = re.search(rf":{attribute}\(0x[0-9a-f]+\)=@(0x[0-9a-f]+)", manifest)
        if not match:
            fail(f"the manifest has no {attribute}")
        block = re.search(rf"resource {match.group(1)} \S+\n((?:[ \t]+\(.*\n?)+)", resources)
        entries = re.findall(r"^\s+\(([^)]*)\) \(file\) (\S+)", block.group(1), re.M) if block else []
        if not entries:
            fail(f"no file for {attribute} ({match.group(1)})")
        files += [(kind, config, path) for config, path in entries]
    return files


def min_api(config):
    # The lowest Android version that reads a configuration: its vNN qualifier, or every version without one.
    version = re.search(r"(?:^|-)v(\d+)(?:-|$)", config)
    return int(version.group(1)) if version else 0


def sections(apk, path):
    # [(section tag, [element])] from aapt2's indented tree; element = {"tag", "domain", "path", "attributes"}.
    found, current, element = [], None, None
    for line in run("dump", "xmltree", "--file", path, apk).splitlines():
        tag = re.match(r"\s*E: (\S+)", line)
        if tag:
            name = tag.group(1)
            element = None
            if name in ("cloud-backup", "device-transfer", "full-backup-content"):
                current = (name, [])
                found.append(current)
            elif name in ("include", "exclude") and current:
                element = {"tag": name, "domain": None, "path": None, "attributes": []}
                current[1].append(element)
            continue
        attribute = re.match(r'\s*A: (?:\S+:)?([A-Za-z]+)(?:\(0x[0-9a-f]+\))?="([^"]*)"', line)
        if attribute and element is not None:
            element["attributes"].append(attribute.group(1))
            if attribute.group(1) in ("domain", "path"):
                element[attribute.group(1)] = attribute.group(2)
    return found


def main():
    if len(sys.argv) != 3:
        sys.exit(__doc__)
    apk, name = sys.argv[1], sys.argv[2]
    checked, problems = [], []
    for kind, config, path in rule_files(apk):
        label = f"{path} ({config or 'default'})"
        found = sections(apk, path)
        if not found:
            problems.append(f"{label} has no backup section")
        for section, rules in found:
            includes = [r for r in rules if r["tag"] == "include"]
            takes = not includes or any(r["domain"] in ("sharedpref", "root") for r in includes)
            excluded = any(r["tag"] == "exclude" and r["domain"] == "sharedpref" and r["path"] == name for r in rules)
            if takes and not excluded:
                problems.append(f"{section} in {label} takes shared preferences and does not exclude {name}")
            if kind == "full-backup" and min_api(config) < FIRST_API_WITH_FLAGS:
                for r in rules:
                    if len(r["attributes"]) > 2:
                        problems.append(f"{r['tag']} {r['domain']}/{r['path']} in {label} has "
                                        f"{', '.join(r['attributes'])}: Android 8 rejects the whole file (#349)")
            checked.append(f"{section} in {label}: {'excluded' if takes and excluded else 'no shared preferences' if not takes else 'NOT excluded'}")
        if kind == "data-extraction":
            for section in ("cloud-backup", "device-transfer"):
                if not any(s == section for s, _ in found):
                    problems.append(f"{label} has no {section} section, so it would take everything")
    print(f"Checked {len(checked)} sections for {name}:")
    for line in checked:
        print(f"  {line}")
    if problems:
        for problem in problems:
            print(f"FAIL: {problem}")
        sys.exit(1)
    print(f"Backup rules ok: {name} left out of every section")


if __name__ == "__main__":
    main()
