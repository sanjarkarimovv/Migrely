# home-widget Specification

## Purpose
Defines the "Migraine started" home-screen widget: one tap opens the launcher shortcut's start-attack path, with no
state and no health data on it, always in the dark-room look, in the app's language, in sizes from 1×1 to 4 columns
with a label that fits or goes, and the same for Free and Premium. It also holds the stopped-app limit (Force stop or
Clear storage on API 31+ cancels the tap until the user opens Migrely), the unchanged manifest permissions and data
(BRD D316, EC-WID-01–23, ATK-F1, EC-ATK-01, D76, D185, D310).

## Requirements

### Requirement: One tap from the home screen
A home-screen widget "Migraine started" SHALL start an attack in one tap. It SHALL do so by sending the launcher
shortcut's intent with the flags the launcher gives a static shortcut, so the tap behaves as the shortcut does:
- the start is now, in the current zone;
- Undo is offered;
- an attack already in progress is shown rather than a new one;
- no onboarding or payment message comes first.

(BRD ATK-F1, EC-ATK-01, D76, D316 (2).)

#### Scenario: No attack in progress
- **WHEN** no attack is in progress and the user taps the widget
- **THEN** Migrely opens in attack mode with an attack started at the tap time in the phone's current zone, and Undo is
  offered (EC-WID-01)

#### Scenario: An attack in progress
- **WHEN** an attack is in progress and the user taps the widget
- **THEN** no new attack is created and the attack in progress is shown (EC-WID-02)

#### Scenario: An attack ended a moment ago
- **WHEN** the user ended an attack a minute ago and then taps the widget
- **THEN** a new attack starts, the ended one keeps its end, and Undo removes only the new one (EC-WID-03)

#### Scenario: An end left a few minutes ahead by the clock tolerance
- **WHEN** a past migraine ends 3 minutes after now and the user taps the widget
- **THEN** that migraine's end moves to the new start, as with the in-app button (EC-WID-03, EC-ATK-05)

#### Scenario: Before onboarding is done
- **WHEN** onboarding was never finished, or all data was deleted, or storage was cleared and Migrely has been opened
  since, and the user taps the widget
- **THEN** the attack starts with no onboarding first (EC-WID-04)

#### Scenario: The app open on another screen
- **WHEN** Migrely is in the background on the paywall, a dialog, Settings or an unsaved form, and the user taps the
  widget
- **THEN** home opens in attack mode with the attack started, as with the launcher shortcut (EC-WID-05)

#### Scenario: The process is gone
- **WHEN** Migrely's process was killed (low memory, `kill -9`), or the phone restarted, and the user taps the widget
- **THEN** Migrely starts from nothing and the attack starts (EC-WID-06)

#### Scenario: A double tap, or two widgets
- **WHEN** the user taps the widget twice quickly, or taps two widgets one after the other
- **THEN** exactly one attack is in progress (EC-WID-07)

#### Scenario: Storage cannot be written
- **WHEN** the phone's storage is full and the user taps the widget
- **THEN** Migrely shows its existing start failure, and the widget is unchanged (EC-WID-18)

#### Scenario: Clock moved back or a new zone
- **WHEN** the phone's clock was moved back, or the phone is in a new zone, and the user taps the widget
- **THEN** the start is the phone's current time in its current zone, as with the in-app button (EC-WID-19)

### Requirement: The widget after the user stopped the app
On Android 12 and later (API 31+), Android cancels the widget's tap action when the user force-stops Migrely or clears
its storage, and a tap SHALL then do nothing until the user opens Migrely. Migrely SHALL send the tap action again at
every process start, so one opening restores it. The widget, Settings and the app SHALL add no text or screen about
this (BRD D316 (12)).

#### Scenario: Force stop, then a tap
- **WHEN** the user force-stops Migrely and taps the widget before opening the app
- **THEN** nothing happens and nothing is lost, and Migrely shows no message (EC-WID-23)

#### Scenario: Clear storage, then a tap
- **WHEN** the user clears Migrely's storage and taps the widget before opening the app
- **THEN** nothing happens, and the widget stays on the home screen (EC-WID-23)

#### Scenario: Android 8 (API 26)
- **WHEN** the user force-stops Migrely on API 26 and taps the widget
- **THEN** the attack starts as in EC-WID-01: this limit is not seen on API 26 (QA 2026-12-12), and it is not promised
  either way on API 27–30 (EC-WID-23)

#### Scenario: Opened once
- **WHEN** Migrely is opened once after a force stop or Clear storage, and the user taps the widget
- **THEN** the attack starts as in EC-WID-01, and with onboarding unfinished it starts with no onboarding first
  (EC-WID-23, EC-WID-04)

### Requirement: The widget shows no health data
The widget SHALL show only the shortcut's storm-cloud mark and "Migraine started". It SHALL never show whether an attack is in progress,
a time, a count or a last migraine, SHALL not change when an attack starts or ends, and SHALL have no update timer. It
SHALL be offered for the home screen only, not the lock screen (BRD D316 (3)).

#### Scenario: Seen by someone else during an attack
- **WHEN** an attack is in progress and someone looks at the home screen
- **THEN** the widget looks exactly as it does with no attack (EC-WID-14)

#### Scenario: Several widgets
- **WHEN** the user has three widgets of different sizes on two home screens
- **THEN** all show the same label and mark, and each starts an attack the same way (EC-WID-08)

#### Scenario: The lock screen
- **WHEN** the user looks for Migrely's widget among the lock-screen widgets, on a tablet that offers them
- **THEN** it is not offered there (EC-WID-13)

### Requirement: Nothing new asked of the phone
The widget SHALL add one broadcast receiver and its provider XML to the manifest, and nothing else. It SHALL add no
`uses-permission` entry, no library and no network use, and SHALL store nothing. The merged release manifest's
permission list SHALL equal 1.8.0's (BRD D316 (6)).

#### Scenario: The release manifest
- **WHEN** `:app:checkReleasePermissions` runs on the release build
- **THEN** it passes with the same permissions as 1.8.0, and INTERNET is absent (EC-WID-14)

#### Scenario: Backup and CSV
- **WHEN** a backup is made, or a CSV exported, after widgets were added
- **THEN** the file is the same as it would be without them (EC-WID-17)

### Requirement: The widget's dark-room look
The widget SHALL always have the dark-room look: a dim surface, never bright white. That SHALL hold whatever the phone's
dark mode or the app's theme setting. Its edge SHALL show on light and dark wallpapers, its label SHALL have a contrast
of at least 4.5:1, and nothing on it SHALL move (BRD D316 (4)).

#### Scenario: Phone in light mode
- **WHEN** the phone is in light mode with a white wallpaper
- **THEN** the widget is the same dim surface, and its edge and label are clear (EC-WID-09)

#### Scenario: Phone in dark mode at night
- **WHEN** the phone is in dark mode with a dark wallpaper
- **THEN** the widget is the same dim surface, with no bright area (EC-WID-09)

### Requirement: The widget for every reader
The widget SHALL be 2×1 by default and resizable from 1×1 to 4 columns wide, and taller. Its label SHALL never be clipped or broken inside a
word; when it cannot fit, only the mark SHALL show. It SHALL be one accessibility node named "Migraine started" with a
button role, and SHALL work the same from API 26 (BRD D316 (4), EC-WID-10…12).

#### Scenario: Largest font in a 1×1 cell
- **WHEN** the font size is 200%, the display size is largest and the widget is 1×1
- **THEN** the label is whole or absent, never cut, and the mark shows (EC-WID-10)

#### Scenario: TalkBack
- **WHEN** TalkBack focuses the widget
- **THEN** it says "Migraine started, Button" once, and a double tap starts the attack (EC-WID-11)

#### Scenario: Switch Access or a keyboard
- **WHEN** a Switch Access or launcher keyboard user selects the widget
- **THEN** it starts the attack as a tap does (EC-WID-11)

#### Scenario: Android 8
- **WHEN** the user adds the widget on API 26
- **THEN** the picker shows its preview image, the widget has rounded corners, and a tap starts the attack
  (EC-WID-12)

#### Scenario: Android 12 and up
- **WHEN** the user opens the widget picker on API 31 or later
- **THEN** it shows the widget's live preview and the description "Log that a migraine started" (EC-WID-12)

### Requirement: The widget speaks the app's language
The widget's label and spoken name SHALL be in the app's language. They SHALL follow a change made in Migrely's Language
setting or in the phone's language. The picker's name and description SHALL be the launcher shortcut's existing strings
(BRD D310, D316 (5)).

#### Scenario: Language changed in Migrely
- **WHEN** the user picks Deutsch in Settings, Language
- **THEN** every widget reads "Migräne beginnt" when the user returns to the home screen (EC-WID-15)

#### Scenario: Phone language changed
- **WHEN** Migrely follows the phone and the phone's language changes to Español
- **THEN** every widget reads "Empezó la migraña" (EC-WID-15)

### Requirement: The same widget for everyone
The widget SHALL work the same for Free, trial, subscription, lifetime and promo-code users, and offline. Nothing on the
way SHALL open the paywall or a payment message. The widget SHALL carry no safety text: the app it opens SHALL reach
Warning signs as when opened from its icon (BRD D316 (8), (9)).

#### Scenario: A free user after the trial
- **WHEN** a free user whose trial ended taps the widget
- **THEN** the attack starts, and no paywall or Premium message shows (EC-WID-16)

#### Scenario: Warning signs
- **WHEN** the app was opened by the widget and the attack has ended
- **THEN** Warning signs is reached from Settings as usual (EC-WID-20)

### Requirement: The widget across updates and phones
After an app update the widget SHALL keep working without being added again. When a launcher restores it on a new phone,
it SHALL work as soon as Migrely is installed. Uninstalling Migrely SHALL leave no widget behind (BRD D316 (6)).

#### Scenario: Updating from 1.9.0 to a later version
- **WHEN** the app updates while a widget is on the home screen
- **THEN** the widget stays and a tap starts an attack (EC-WID-17)

#### Scenario: A new phone
- **WHEN** the launcher restores the home screen on a new phone and Migrely is installed
- **THEN** the widget works, and nothing in Migrely's backup was needed for it (EC-WID-17)

#### Scenario: Uninstalling
- **WHEN** Migrely is uninstalled
- **THEN** Android removes its widgets (EC-WID-17)
