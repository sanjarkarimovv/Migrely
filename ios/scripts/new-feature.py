#!/usr/bin/env python3
"""Creates or removes a feature's four modules: the iOS twin of `cag --new-feature`.

    scripts/new-feature.py Medication            create Domain, Data, Presentation (Core) and UI (Platform)
    scripts/new-feature.py Medication --remove   undo it, only while the modules hold nothing but markers

It writes one marker file and one marker test per module (SwiftPM needs a file in every target), registers
the modules in Core/Package.swift, Platform/Package.swift and App/project.yml, and formats the manifests.
Then build the feature domain first (skill rule 1) and delete each marker with the module's first real
file: scripts/check-architecture.py fails while a marker sits beside real code.
"""
import os
import re
import shutil
import subprocess
import sys

IOS = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RESERVED = {"Architecture", "DataSource", "DesignSystem", "Migrely", "App", "Core", "Platform", "Test", "Tests"}
CORE_LAYERS = ("Domain", "Data", "Presentation")
EMPTY_CATALOG = '{\n  "sourceLanguage" : "en",\n  "strings" : {\n\n  },\n  "version" : "1.0"\n}\n'


def paths(name):
    """Every directory the generator owns for `name`."""
    core = [os.path.join(IOS, "Core/Sources/Features", name, layer) for layer in CORE_LAYERS]
    core_tests = [os.path.join(IOS, "Core/Tests/Features", name, f"{layer}Tests") for layer in CORE_LAYERS]
    ui = os.path.join(IOS, "Platform/Sources/Features", name, "UI")
    ui_tests = os.path.join(IOS, "Platform/Tests/Features", name, "UITests")
    return core, core_tests, ui, ui_tests


def marker(module, layer_hint):
    return (
        f"/// Generator marker for {module}. {layer_hint} Delete this file with the module's first real one.\n"
        f"public enum {module}Module {{}}\n"
    )


def marker_test(module):
    return (
        "import Testing\n"
        f"import {module}\n\n"
        f"struct {module}ModuleTests {{\n"
        "    @Test func moduleBuilds() {\n"
        f"        _ = {module}Module.self\n"
        "    }\n"
        "}\n"
    )


HINTS = {
    "Domain": "Start the feature here: models, repository protocols, then use cases (skill rule 1).",
    "Data": "Repositories implement the domain's protocols and map datasource failures to values.",
    "Presentation": "View model, view state, notifications, navigation events and presentation mappers.",
    "UI": "SwiftUI screens, UI models and mappers, and the plain Dependencies value.",
}


def generated_files(name):
    """Every file the generator writes for `name`, with its exact content."""
    core, core_tests, ui, ui_tests = paths(name)
    files = {}
    for layer, directory, test_directory in zip(CORE_LAYERS, core, core_tests):
        module = f"{name}{layer}"
        files[os.path.join(directory, f"{module}Module.swift")] = marker(module, HINTS[layer])
        files[os.path.join(test_directory, f"{module}ModuleTests.swift")] = marker_test(module)
    files[os.path.join(ui, f"{name}UIModule.swift")] = marker(f"{name}UI", HINTS["UI"])
    files[os.path.join(ui, "Resources/Localizable.xcstrings")] = EMPTY_CATALOG
    files[os.path.join(ui_tests, f"{name}UIModuleTests.swift")] = marker_test(f"{name}UI")
    return files


def edited_list(text, manifest, marker_name, name, add):
    """`text` with `name` added to or removed from the list between the // <marker>:begin and :end lines."""
    begin, end = f"// {marker_name}:begin\n", f"// {marker_name}:end"
    if begin not in text or end not in text:
        sys.exit(f"{manifest}: the // {marker_name}:begin/end markers are missing; nothing was changed")
    start = text.index(begin) + len(begin)
    end_line = text.rfind("\n", 0, text.index(end, start)) + 1
    names = re.findall(r'"([A-Za-z]+)"', text[start:end_line])
    names = names + [name] if add else [n for n in names if n != name]
    return text[:start] + "".join(f'    "{n}",\n' for n in names) + text[end_line:]


def edited_project(text, name, add):
    """`App/project.yml` with the feature's products and test target added or removed."""

    def products(package, wanted):
        nonlocal text
        match = re.search(rf"(- package: {package}\n\s+products: \[)([^\]]*)(\])", text)
        if not match:
            sys.exit(f"App/project.yml: no inline `products: [...]` list for package {package}; nothing was changed")
        items = [i.strip() for i in match.group(2).split(",") if i.strip()]
        items = items + [w for w in wanted if w not in items] if add else [i for i in items if i not in wanted]
        text = text[: match.start(2)] + ", ".join(items) + text[match.end(2) :]

    products("Core", [f"{name}{layer}" for layer in CORE_LAYERS])
    products("Platform", [f"{name}UI"])
    test_line = f"        - package: Platform/{name}UITests\n"
    if add and test_line not in text:
        anchor = re.search(r"(        - package: Platform/\w+Tests\n)(?!        - package)", text)
        if not anchor:
            sys.exit("App/project.yml: no Platform test targets in the Migrely scheme; nothing was changed")
        text = text[: anchor.end()] + test_line + text[anchor.end() :]
    elif not add:
        text = text.replace(test_line, "")
    return text


def planned_manifests(name, add):
    """The three manifests' new text, computed before anything is written, so a failure changes nothing."""
    planned = {}
    for manifest in ("Core/Package.swift", "Platform/Package.swift"):
        text = open(os.path.join(IOS, manifest), encoding="utf-8").read()
        planned[manifest] = edited_list(text, manifest, "features", name, add)
    project = open(os.path.join(IOS, "App/project.yml"), encoding="utf-8").read()
    planned["App/project.yml"] = edited_project(project, name, add)
    return planned


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as handle:
        handle.write(text)


def format_manifests():
    subprocess.run(
        ["swift", "format", "format", "-i", "Core/Package.swift", "Platform/Package.swift"], cwd=IOS, check=True
    )


def features_in(manifest):
    text = open(os.path.join(IOS, manifest), encoding="utf-8").read()
    block = re.search(r"// features:begin(.*?)// features:end", text, re.S)
    return re.findall(r'"([A-Za-z]+)"', block.group(1)) if block else []


def create(name):
    core, core_tests, ui, ui_tests = paths(name)
    existing = [p for p in core + core_tests + [ui, ui_tests] if os.path.exists(p)]
    if name in features_in("Core/Package.swift") or name in features_in("Platform/Package.swift") or existing:
        sys.exit(f"{name} already exists: {', '.join(os.path.relpath(p, IOS) for p in existing) or 'in Package.swift'}")
    planned = planned_manifests(name, add=True)
    for path, text in generated_files(name).items():
        write(path, text)
    for manifest, text in planned.items():
        write(os.path.join(IOS, manifest), text)
    format_manifests()
    print(f"Created {name}: {name}Domain, {name}Data, {name}Presentation (Core) and {name}UI (Platform).")
    print("Next: domain first (skill checklists/new-feature.md), wire App/Sources/Composition/AppContainer.swift")
    print("and the routes, delete each marker with its module's first real file, then scripts/gate.sh.")


def remove(name, force):
    core, core_tests, ui, ui_tests = paths(name)
    if name not in features_in("Core/Package.swift"):
        sys.exit(f"{name} is not a feature in Core/Package.swift")
    expected = generated_files(name)
    directories = [d for d in core + core_tests + [ui, ui_tests] if os.path.exists(d)]
    present = {os.path.join(root, f) for d in directories for root, _, files in os.walk(d) for f in files}
    foreign = sorted(p for p in present if p not in expected or open(p, encoding="utf-8", errors="replace").read()
                     != expected[p])
    if foreign and not force:
        names = ", ".join(os.path.relpath(p, IOS) for p in foreign[:5])
        sys.exit(f"{name} holds files the generator did not write, or changed ones; nothing was deleted: {names}")
    planned = planned_manifests(name, add=False)
    for directory in directories:
        shutil.rmtree(directory)
    for parent in (os.path.join(IOS, base, name) for base in
                   ("Core/Sources/Features", "Core/Tests/Features", "Platform/Sources/Features",
                    "Platform/Tests/Features")):
        if os.path.isdir(parent) and not os.listdir(parent):
            os.rmdir(parent)
    for manifest, text in planned.items():
        write(os.path.join(IOS, manifest), text)
    format_manifests()
    print(f"Removed {name}.")


def main():
    arguments = [a for a in sys.argv[1:] if not a.startswith("--")]
    if len(arguments) != 1:
        print(__doc__)
        return 2
    name = arguments[0]
    if not re.fullmatch(r"[A-Z][A-Za-z]{1,40}", name) or name in RESERVED:
        sys.exit(f"{name!r}: use a PascalCase ASCII name that is not one of {sorted(RESERVED)}")
    if "--remove" in sys.argv:
        remove(name, "--force" in sys.argv)
    else:
        create(name)
    return 0


if __name__ == "__main__":
    sys.exit(main())
