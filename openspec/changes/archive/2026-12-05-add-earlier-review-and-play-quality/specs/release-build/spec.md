## ADDED Requirements

### Requirement: R8 optimisation stays on
The release build SHALL run R8 in full mode with optimisation, shrinking and obfuscation on. The build SHALL fail, naming
the rule, when its merged R8 configuration holds `-dontoptimize`, `-dontshrink` or `-dontobfuscate`, when
`android.enableR8.fullMode` is false, or when the configuration cannot be read. A change to R8 settings SHALL be its own
commit (BRD D307, EC-REL-07, EC-REL-08).

#### Scenario: A library turns optimisation off
- **WHEN** a dependency's consumer rules add `-dontoptimize`
- **THEN** the release build fails and names that rule (EC-REL-07)

#### Scenario: Full mode turned off
- **WHEN** `android.enableR8.fullMode=false` is added to `gradle.properties`
- **THEN** the release build fails (EC-REL-07)

#### Scenario: Configuration missing
- **WHEN** the merged R8 configuration file is not found
- **THEN** the release build fails instead of passing quietly (EC-REL-07)

#### Scenario: An R8 change breaks the release smoke
- **WHEN** a commit that changes R8 settings makes a release smoke flow fail or crash
- **THEN** that commit is reverted on the release branch and the release ships without it (EC-REL-08)
