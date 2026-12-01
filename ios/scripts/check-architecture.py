#!/usr/bin/env python3
"""Architecture rules for Migrely iOS: the iOS twin of the Android Konsist tests.

Checks, for every module of ios/Core, ios/Platform and the app (docs/ARCHITECTURE-ios.md §3 and §9):
  1. declared dependencies follow the layer rule (no feature -> feature, UI never sees Domain, ...);
  2. every `import` in a source file is allowed for its module (a transitive module is visible to the
     compiler, so the declared graph alone proves nothing);
  3. naming: types in Model/, Mapper/, UseCase/, Repository/, ViewModel/, DataSource/ folders end with
     their suffix; a mapper's public functions are `to…()`; one main type per file, named like the file;
  4. generator markers (`<Name>…Module.swift`) are deleted once a module has real code.

`--self-test` runs every rule against built-in bad examples and fails unless each one is caught.
Exit 0 when clean, 1 with one line per violation.
"""
import json
import os
import re
import subprocess
import sys

IOS = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

FOUNDATION = {"Foundation", "Observation"}
# Apple frameworks that only datasource implementations may use: services, storage, the system.
DATASOURCE_FRAMEWORKS = {
    "StoreKit", "UserNotifications", "UIKit", "GRDB", "PDFKit", "UniformTypeIdentifiers", "CoreGraphics",
    "CoreText", "StoreKitTest",
}
UI_FRAMEWORKS = {"SwiftUI", "Charts", "UniformTypeIdentifiers", "CoreTransferable", "CoreGraphics"}
# Never anywhere: network, web, cloud, tracking and health-data sharing (HANDBOOK §1).
FORBIDDEN_EVERYWHERE = {
    "Network", "WebKit", "SafariServices", "CFNetwork", "MultipeerConnectivity", "CloudKit", "HealthKit",
    "AppTrackingTransparency", "AdSupport", "AdServices", "iAd", "AuthenticationServices", "GameKit",
}
TEST_FRAMEWORKS = {"Testing", "XCTest"}


def run_json(args, cwd):
    return json.loads(subprocess.run(args, cwd=cwd, check=True, capture_output=True, text=True).stdout)


def marked_list(package_swift, marker):
    text = open(package_swift, encoding="utf-8").read()
    block = re.search(rf"// {marker}:begin(.*?)// {marker}:end", text, re.S)
    return re.findall(r'"([A-Za-z]+)"', block.group(1)) if block else []


def strip_comments_and_strings(source):
    """Blank out comments and string literals, keeping line numbers."""
    out, i, n = [], 0, len(source)
    while i < n:
        if source.startswith("//", i):
            j = source.find("\n", i)
            j = n if j == -1 else j
            i = j
        elif source.startswith("/*", i):
            j = source.find("*/", i + 2)
            j = n if j == -1 else j + 2
            out.append("\n" * source.count("\n", i, j))
            i = j
        elif source.startswith('"""', i):
            j = source.find('"""', i + 3)
            j = n if j == -1 else j + 3
            out.append('""' + "\n" * source.count("\n", i, j))
            i = j
        elif source[i] == '"':
            j = i + 1
            while j < n and source[j] not in '"\n':
                j += 2 if source[j] == "\\" else 1
            out.append('""')
            i = j + 1
        else:
            out.append(source[i])
            i += 1
    return "".join(out)


class Module:
    def __init__(self, name, kind, feature, path, declared, is_test):
        self.name, self.kind, self.feature, self.path = name, kind, feature, path
        self.declared, self.is_test = set(declared), is_test


def classify(name, features, shared):
    """(kind, feature) of a source module."""
    fixed = {
        "ArchitectureDomain": "architecture-domain", "ArchitecturePresentation": "architecture-presentation",
        "ArchitectureUI": "architecture-ui", "ArchitectureTestSupport": "test-support",
        "DataSource": "datasource", "DataSourceImplementation": "datasource-implementation",
        "DesignSystem": "design-system", "Migrely": "app",
    }
    if name in fixed:
        return fixed[name], None
    for feature in features + shared:
        for layer in ("Domain", "Data", "Presentation", "UI"):
            if name == feature + layer:
                return ("shared-domain" if feature in shared else layer.lower()), feature
    return "unknown", None


def load_modules():
    modules = []
    features = marked_list(os.path.join(IOS, "Core/Package.swift"), "features")
    shared = marked_list(os.path.join(IOS, "Core/Package.swift"), "shared-domains")
    ui_features = marked_list(os.path.join(IOS, "Platform/Package.swift"), "features")
    for package in ("Core", "Platform"):
        root = os.path.join(IOS, package)
        manifest = run_json(["swift", "package", "dump-package"], root)
        for target in manifest["targets"]:
            declared = []
            for dependency in target.get("dependencies", []):
                for key in ("byName", "target", "product"):
                    if key in dependency:
                        declared.append(dependency[key][0])
            is_test = target["type"] == "test"
            subject = re.sub(r"Tests$", "", target["name"]) if is_test else target["name"]
            kind, feature = classify(subject, features, shared)
            path = os.path.join(root, target.get("path") or f"Sources/{target['name']}")
            modules.append(Module(target["name"], kind, feature, path, declared, is_test))
    modules.append(Module("Migrely", "app", None, os.path.join(IOS, "App/Sources"), [], False))
    modules.append(Module("MigrelyTests", "app", None, os.path.join(IOS, "App/Tests"), [], True))
    modules.append(Module("MigrelyUITests", "app", None, os.path.join(IOS, "App/UITests"), [], True))
    return modules, features, shared, ui_features


def allowed_imports(module, own_modules, shared):
    """The modules `module` may import, or None for "anything of ours"."""
    feature = module.feature
    shared_domains = {s + "Domain" for s in shared}
    rules = {
        "architecture-domain": set(),
        "architecture-presentation": {"ArchitectureDomain"},
        "datasource": set(),
        "shared-domain": {"ArchitectureDomain"} | shared_domains,
        "domain": {"ArchitectureDomain"} | shared_domains,
        "data": {"ArchitectureDomain", "DataSource", f"{feature}Domain"} | shared_domains,
        "presentation": {"ArchitectureDomain", "ArchitecturePresentation", f"{feature}Domain"} | shared_domains,
        "architecture-ui": {"ArchitecturePresentation"} | UI_FRAMEWORKS,
        "design-system": UI_FRAMEWORKS,
        "datasource-implementation": {"DataSource"} | DATASOURCE_FRAMEWORKS,
        "ui": {"ArchitecturePresentation", "ArchitectureUI", "DesignSystem", f"{feature}Presentation"}
        | UI_FRAMEWORKS,
        "test-support": {"ArchitectureDomain"},
    }
    if module.kind == "app":
        return None
    allowed = rules.get(module.kind, set()) | FOUNDATION
    if module.is_test:
        # A test sees its subject, the subject's own allowed modules, the test support and the frameworks.
        allowed |= {re.sub(r"Tests$", "", module.name), "ArchitectureTestSupport"} | TEST_FRAMEWORKS
        if module.kind in ("domain", "data", "presentation", "ui"):
            allowed |= {f"{feature}Domain", f"{feature}Presentation", "DataSource", "ArchitectureDomain",
                        "ArchitecturePresentation"}
    return allowed


def swift_files(path):
    for directory, _, files in os.walk(path):
        for name in sorted(files):
            if name.endswith(".swift"):
                yield os.path.join(directory, name)


SUFFIX_BY_FOLDER = [
    # (folder, module kinds, allowed suffixes)
    ("Model", {"domain", "shared-domain"}, ("DomainModel",)),
    ("Model", {"presentation"}, ("PresentationModel", "ViewState")),
    ("Model", {"ui"}, ("UiModel",)),
    ("Model", {"datasource"}, ("DataModel",)),
    ("Model", {"datasource-implementation"}, ("LocalModel", "DataModel")),
    ("Mapper", None, ("Mapper", "Resolver")),
    ("UseCase", {"domain", "shared-domain"}, ("UseCase",)),
    ("Repository", {"domain", "data"}, ("Repository",)),
    ("ViewModel", {"presentation"}, ("ViewModel",)),
    ("Notification", {"presentation"}, ("PresentationNotification",)),
    ("Navigation", {"presentation"}, ("PresentationNavigationEvent",)),
    ("DataSource", {"datasource", "datasource-implementation"}, ("DataSource",)),
    ("Error", {"domain", "shared-domain"}, ("DomainError",)),
]

TYPE_DECLARATION = re.compile(
    r"^(?:@[\w.]+(?:\([^)]*\))?\s+)*(?:(?:public|package|internal|fileprivate|private|open|final|nonisolated|indirect)\s+)*"
    r"(struct|enum|class|actor|protocol)\s+([A-Za-z_]\w*)",
    re.M,
)


ATTRIBUTES = r"(?:@[\w.]+(?:\([^)]*\))?\s+)*"
IMPORT = re.compile(
    rf"^\s*{ATTRIBUTES}(?:(?:public|package|internal|private|fileprivate)\s+)?import\s+"
    r"(?:(?:struct|class|enum|protocol|func|var|let|typealias)\s+)?([A-Za-z_]\w*)"
)
PUBLIC_FUNCTION = re.compile(
    rf"^\s*{ATTRIBUTES}((?:(?:public|package|open|static|class|nonisolated|final|override|mutating)\s+)*)"
    r"func\s+(\w+)",
    re.M,
)


def check_file(module, path, allowed, own_modules):
    violations = []
    relative = os.path.relpath(path, IOS)
    source = strip_comments_and_strings(open(path, encoding="utf-8").read())
    for number, line in enumerate(source.splitlines(), 1):
        for statement in line.split(";"):
            match = IMPORT.match(statement)
            if match:
                violations += import_violations(module, relative, number, match.group(1), allowed)
    if module.is_test:
        return violations
    violations += naming_violations(module, path, relative, source)
    return violations


def import_violations(module, relative, number, imported, allowed):
    if imported in FORBIDDEN_EVERYWHERE:
        return [f"{relative}:{number}: {module.name} imports {imported}, which Migrely never uses "
                "(no network, web, cloud, tracking or health sharing)"]
    if allowed is not None and imported not in allowed:
        return [f"{relative}:{number}: {module.name} may not import {imported}"]
    return []


def naming_violations(module, path, relative, source):
    violations = []
    folders = set(os.path.relpath(os.path.dirname(path), module.path).split(os.sep))
    top_level = [m for m in TYPE_DECLARATION.finditer(source) if not source[: m.start()].rstrip().endswith("{")
                 and _depth(source, m.start()) == 0]
    for folder, kinds, suffixes in SUFFIX_BY_FOLDER:
        if folder in folders and (kinds is None or module.kind in kinds):
            for declaration in top_level:
                name = declaration.group(2)
                if not name.endswith(suffixes):
                    violations.append(f"{relative}: {name} is in {folder}/ and must end with "
                                      f"{' or '.join(suffixes)}")
    stem = os.path.splitext(os.path.basename(path))[0]
    if top_level and "+" not in stem and stem not in {d.group(2) for d in top_level}:
        violations.append(f"{relative}: the file is named {stem} but declares "
                          f"{', '.join(d.group(2) for d in top_level)}; name the file after its main type")
    if "Mapper" in folders:
        for match in PUBLIC_FUNCTION.finditer(source):
            modifiers, name = match.group(1).split(), match.group(2)
            if ({"public", "package", "open"} & set(modifiers)) and not re.fullmatch(r"to[A-Z]\w*", name):
                violations.append(f"{relative}: mapper function {name}() must be named to{{Layer}}()")
    return violations


def _depth(source, index):
    return source.count("{", 0, index) - source.count("}", 0, index)


def check_dependencies(module, own_modules, shared):
    allowed = allowed_imports(module, own_modules, shared)
    if allowed is None:
        return []
    bad = sorted(d for d in module.declared if d in own_modules and d not in allowed)
    return [f"{module.name} declares a dependency on {d}, which its layer may not see" for d in bad]


def check_markers(module):
    files = list(swift_files(module.path))
    subject = re.sub(r"Tests$", "", module.name)
    marker_names = {f"{subject}Module.swift", f"{subject}ModuleTests.swift"}
    markers = [f for f in files if os.path.basename(f) in marker_names]
    if markers and len(files) > len(markers):
        return [f"{os.path.relpath(m, IOS)}: delete the generator marker now that {module.name} has real code"
                for m in markers]
    return []


def check(modules, shared):
    own = {m.name for m in modules}
    violations = []
    for module in modules:
        if module.kind == "unknown":
            violations.append(f"{module.name}: not a known kind of module; add it to the profile and this script")
            continue
        violations += check_dependencies(module, own, shared)
        allowed = allowed_imports(module, own, shared)
        for path in swift_files(module.path):
            violations += check_file(module, path, allowed, own)
        violations += check_markers(module)
    return violations


def self_test():
    """Every rule must catch its bad example (HANDBOOK §7: a check must be able to fail)."""
    import tempfile

    cases = {
        "UI imports Domain": ("ui", "Sources/View/AScreen.swift", "import HomeDomain\nstruct AScreen {}\n"),
        "Domain imports SwiftUI": ("domain", "Sources/Model/ADomainModel.swift",
                                   "import SwiftUI\nstruct ADomainModel {}\n"),
        "Data imports Network": ("data", "Sources/Repository/ARepository.swift",
                                 "import Network\nstruct ARepository {}\n"),
        "feature imports another feature": ("presentation", "Sources/ViewModel/AViewModel.swift",
                                            "import OtherDomain\nfinal class AViewModel {}\n"),
        "model without suffix": ("domain", "Sources/Model/Attack.swift", "struct Attack {}\n"),
        "mapper function name": ("data", "Sources/Mapper/AMapper.swift",
                                 "struct AMapper {\n    public func map() {}\n}\n"),
        "file named unlike its type": ("presentation", "Sources/Model/Wrong.swift",
                                       "struct RightPresentationModel {}\n"),
        "use case without suffix": ("domain", "Sources/UseCase/Save.swift", "struct Save {}\n"),
        "@_spi import of Domain in UI": ("ui", "Sources/View/BScreen.swift",
                                         "@_spi(Internal) import HomeDomain\nstruct BScreen {}\n"),
        "second import on one line": ("ui", "Sources/View/CScreen.swift",
                                      "import SwiftUI; import HomeDomain\nstruct CScreen {}\n"),
        "Network after Foundation on one line": ("data", "Sources/Repository/BRepository.swift",
                                                 "import Foundation; import Network\nstruct BRepository {}\n"),
        "static mapper function": ("data", "Sources/Mapper/BMapper.swift",
                                   "struct BMapper {\n    public static func map() {}\n}\n"),
        "attributed mapper function": ("presentation", "Sources/Mapper/CMapper.swift",
                                       "struct CMapper {\n    @MainActor public func map() {}\n}\n"),
        "indirect enum without suffix": ("domain", "Sources/Model/Attack.swift", "indirect enum Attack {}\n"),
    }
    failures = []
    for title, (kind, relative, text) in cases.items():
        with tempfile.TemporaryDirectory() as root:
            path = os.path.join(root, relative)
            os.makedirs(os.path.dirname(path))
            open(path, "w", encoding="utf-8").write(text)
            module = Module("Home" + {"ui": "UI"}.get(kind, kind.capitalize()), kind, "Home",
                            os.path.join(root, "Sources"), [], False)
            found = check_file(module, path, allowed_imports(module, set(), []), set())
            if not found:
                failures.append(title)
    with tempfile.TemporaryDirectory() as root:
        os.makedirs(os.path.join(root, "Sources"))
        open(os.path.join(root, "Sources/HomeDomainModule.swift"), "w").write("enum HomeDomainModule {}\n")
        open(os.path.join(root, "Sources/Real.swift"), "w").write("enum Real {}\n")
        if not check_markers(Module("HomeDomain", "domain", "Home", os.path.join(root, "Sources"), [], False)):
            failures.append("marker left beside real code")
    with tempfile.TemporaryDirectory() as root:
        os.makedirs(os.path.join(root, "Sources"))
        open(os.path.join(root, "Sources/DoseScheduleModule.swift"), "w").write("enum DoseScheduleModule {}\n")
        open(os.path.join(root, "Sources/Real.swift"), "w").write("enum Real {}\n")
        if check_markers(Module("HomeDomain", "domain", "Home", os.path.join(root, "Sources"), [], False)):
            failures.append("a real *Module.swift file was taken for a generator marker")
    bad_dependency = Module("HomeUI", "ui", "Home", IOS, ["HomeDomain"], False)
    if not check_dependencies(bad_dependency, {"HomeDomain"}, []):
        failures.append("UI declares Domain")
    clean = Module("HomeDomain", "domain", "Home", IOS, ["ArchitectureDomain"], False)
    if check_dependencies(clean, {"ArchitectureDomain"}, []):
        failures.append("a clean module was flagged")
    if failures:
        print("self-test FAILED, these rules did not fire: " + "; ".join(failures))
        return 1
    print(f"self-test OK: {len(cases) + 3} bad examples caught, 2 clean examples passed")
    return 0


def main():
    if "--self-test" in sys.argv:
        return self_test()
    modules, features, shared, ui_features = load_modules()
    violations = check(modules, shared)
    if sorted(features) != sorted(ui_features):
        violations.append(f"Core features {features} and Platform features {ui_features} differ")
    for violation in violations:
        print(violation)
    sources = sum(1 for m in modules for _ in swift_files(m.path))
    print(f"architecture: {len(modules)} modules, {sources} files, {len(violations)} violations")
    return 1 if violations else 0


if __name__ == "__main__":
    sys.exit(main())
