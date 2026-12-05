## ADDED Requirements

### Requirement: Edge-to-edge on every Android version
The app SHALL draw edge to edge on every supported Android version, by `enableEdgeToEdge` below Android 15 and by the
platform from 15. No text, control or message SHALL sit under a system bar or the display cutout, in gesture or
three-button navigation, portrait or landscape, at 100% and 200% font. The app SHALL not opt out of edge-to-edge and
SHALL call no system-bar API that Android 15 deprecates (BRD D307, EC-UX-91).

#### Scenario: Three-button navigation, landscape, cutout
- **WHEN** a screen or dialog is shown on Android 16 with three-button navigation, in landscape, on a device with a
  display cutout
- **THEN** every text and control is clear of the bars and the cutout, and the background reaches the screen edges

#### Scenario: Android 8
- **WHEN** the same screens are shown on Android 8.0
- **THEN** they draw behind transparent bars and stay clear of them, as on Android 16

#### Scenario: Attack mode and the safety paths
- **WHEN** attack mode, the safety card or Warning signs is shown in any of those settings
- **THEN** nothing of it is under a bar or the cutout; an overlap there is an S2 defect (EC-UX-91)

#### Scenario: No deprecated bar call of our own
- **WHEN** the app's own code is searched for the system-bar calls Android 15 deprecates, and the themes for an
  edge-to-edge opt-out
- **THEN** none is found; one left inside a library is recorded with its library and version (EC-REL-08)
