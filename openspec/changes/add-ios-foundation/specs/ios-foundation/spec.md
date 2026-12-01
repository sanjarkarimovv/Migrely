## ADDED Requirements

### Requirement: The iOS app proves that health data stays on the device
The iOS gate SHALL fail when the built Release app links a network or web framework, references a networking symbol,
declares transport exceptions, local network, Bonjour, background modes, the tracking prompt or a usage description no
BRD decision allows, holds an entitlement that reaches a server, or lacks a privacy manifest that declares no tracking
and no collected data (D303, D44).

#### Scenario: Network code is added
- **WHEN** app code uses URLSession and the gate runs
- **THEN** the privacy check fails and names the binary and the networking symbol

#### Scenario: A clean build
- **WHEN** the gate runs on code with no network use
- **THEN** the privacy check passes and reports how many binaries it scanned

### Requirement: Required-reason APIs are declared
The iOS gate SHALL fail when the built app uses an API that Apple requires a reason for (user defaults, file
timestamps, disk space, system boot time, active keyboards) and the privacy manifest declares no reason for that
category (D303).

#### Scenario: User defaults without a reason
- **WHEN** code starts using UserDefaults and the privacy manifest is unchanged
- **THEN** the gate fails and names the NSPrivacyAccessedAPICategoryUserDefaults category

### Requirement: Layer boundaries are checked
The architecture check SHALL fail when a module declares or imports a module its layer may not see, a type in a typed
folder lacks its suffix, a mapper's public function is not named to…(), a file is not named after its main type, or a
generator marker sits beside real code. Its self-test SHALL prove that every rule catches a bad example (D303).

#### Scenario: A screen imports the domain
- **WHEN** a feature UI module imports its feature's domain module
- **THEN** the architecture check fails and names the file, the line and the import

#### Scenario: Self-test
- **WHEN** the gate runs the architecture check
- **THEN** the self-test runs first and the gate stops if any rule did not catch its bad example

### Requirement: One iOS gate
`ios/scripts/gate.sh` SHALL run, in order and stopping at the first failure: the toolchain check, swift-format, SwiftLint,
the architecture check, the Core build with the target-dependency import check and host tests, project generation, the
simulator build with every test, a Release build with the privacy check, and a check that the build changed no file in
the tree. The fast mode SHALL run only the host steps and SHALL say it is not the full gate (D303).

#### Scenario: A unit test fails
- **WHEN** a Core unit test fails
- **THEN** the gate stops, prints the failing lines and the full log path, and exits non-zero

#### Scenario: The build writes into the tree
- **WHEN** a build step modifies a tracked file or creates a file that is not ignored
- **THEN** the gate fails and lists the changed files

### Requirement: View model runs and events are safe
`UseCaseExecutor` SHALL drop the result and error of a cancelled run, SHALL cancel an earlier run that shares the same
key so an older read never overwrites a newer one, and SHALL wrap any error that is not a domain error. A view model's
event channel SHALL deliver two identical events in a row, SHALL not replay events sent while no screen listened, and
SHALL let a screen listen again after it reappears (D303).

#### Scenario: A slow earlier read
- **WHEN** a screen loads twice under the same key and the first load finishes last
- **THEN** only the second load's result is shown

#### Scenario: The screen reappears
- **WHEN** a screen's listening task ends and the screen appears again
- **THEN** it receives the events sent after it reappeared

### Requirement: The navigation stack is safe and restorable
The app's navigation stack SHALL ignore a push of the screen already on top, SHALL ignore back on the root, and SHALL
restore the saved stack after the app was ended in the background, starting at the root when the saved stack no longer
decodes (D303).

#### Scenario: Double tap
- **WHEN** the same screen is pushed twice in a row
- **THEN** it is opened once

#### Scenario: Stack from an older version
- **WHEN** the saved stack names a screen the app no longer has
- **THEN** the app starts on the home screen

### Requirement: Home shows today's date in the device's zone
The iOS home screen SHALL show today's full date in the user's language and calendar and in the device's current time
zone. The text SHALL stay readable at the largest accessibility text size in landscape, and the screen SHALL pass the
system accessibility audit (D303, D36, EC-TIM-01).

#### Scenario: A zone ahead of the rest of the world
- **WHEN** the device is in Pacific/Kiritimati
- **THEN** the home screen shows the date in that zone, which may already be tomorrow elsewhere

#### Scenario: A day whose midnight was skipped
- **WHEN** the day is 7 September 2025 in America/Santiago, where clocks jumped from 00:00 to 01:00
- **THEN** the date shown is 7 September 2025

#### Scenario: Another calendar
- **WHEN** the user's language is Thai with the Buddhist calendar
- **THEN** the year is shown as 2569 for 2026

### Requirement: A feature is generated with its four modules
`ios/scripts/new-feature.py` SHALL create a feature's domain, data, presentation and UI modules with a marker each,
register them in both packages and in the app project, and refuse a name that exists or is reserved. Its remove mode
SHALL delete a feature only while its modules hold nothing but markers (D303).

#### Scenario: Generate and remove
- **WHEN** a feature is generated and then removed before any real code is added
- **THEN** both package manifests and the app project are byte-identical to before

#### Scenario: Remove with real code
- **WHEN** remove is asked for a feature that has a real source file
- **THEN** nothing is deleted and the real file is named
