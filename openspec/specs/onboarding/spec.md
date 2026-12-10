# onboarding Specification

## Purpose
Defines Migrely's first start: four short, skippable steps that learn the user's goal and how often migraines come,
set period tracking, offer the daily check-in, show the medical disclaimer, and lead a returning user back to their
backup; the first step also lets a new user pick the app's language (BRD ONB-F1–F3, EC-BAK-05, D76–D80, D312 (3)).

## Requirements

### Requirement: Shown once, to a new user
Onboarding SHALL show on the first start, before home, when the phone holds no health record. It SHALL NOT show when
the app opens to start an attack, nor once it was finished or skipped. A phone that already holds records SHALL mark it
finished without showing it. Home SHALL NOT appear before the decision (BRD ONB-F2, D76).

#### Scenario: A new user
- **WHEN** Migrely starts for the first time on a phone with no entries
- **THEN** onboarding shows its first step

#### Scenario: An update
- **WHEN** a user with logged attacks updates to this version
- **THEN** home opens and onboarding never shows

#### Scenario: Starting an attack from the shortcut
- **WHEN** a new user opens Migrely through the "Start attack" shortcut
- **THEN** the attack starts and no onboarding is shown

### Requirement: Four skippable steps
Onboarding SHALL have four steps: the goal, how often migraines come, period tracking, and the daily reminder. Each
SHALL show "Step N of 4" and "Skip". Choosing an answer SHALL save it and move on, and "Skip" SHALL move on without
one. Back SHALL return to the previous step. After the last step home SHALL open, and onboarding is finished (BRD
ONB-F1, ONB-F2, D77).

#### Scenario: Answering
- **WHEN** the user chooses "Find what triggers my migraines" on step 1
- **THEN** it is saved and step 2 shows

#### Scenario: Skipping everything
- **WHEN** the user taps "Skip" on all four steps
- **THEN** home opens, nothing was saved but onboarding being finished, and period tracking is on

### Requirement: The disclaimer
The first step SHALL show the one-line disclaimer "Migrely is a headache diary. It doesn't diagnose or treat.", with
nothing to accept and nothing to scroll through (BRD ONB-F3).

#### Scenario: Seeing it
- **WHEN** step 1 shows
- **THEN** the disclaimer is on it and the user can go on at once

### Requirement: Restore from a backup
The first step SHALL offer "Restore from a backup file", which opens Your data. Back from there SHALL return to
onboarding (BRD EC-BAK-05).

#### Scenario: A new phone without Android's backup
- **WHEN** the user taps "Restore from a backup file" and imports their file
- **THEN** their entries are on the phone, and Back returns to onboarding

### Requirement: The daily reminder offer
The fourth step SHALL offer the daily reminder at 8:00 PM, with "Turn on" and "Not now". "Turn on" SHALL ask for
notification permission by the Reminders rules. A refusal SHALL still finish the step, with the reminder off (BRD
REM-F1, EC-REM-01, D80).

#### Scenario: Turning it on
- **WHEN** the user taps "Turn on" and allows notifications
- **THEN** the daily reminder is on at 8:00 PM and home opens

### Requirement: The paywall after onboarding
After the last onboarding step, a free user SHALL see the paywall once, and closing it SHALL lead to home. It SHALL count
toward the 7-day limit on paywalls that show themselves (BRD §7.3, D110).

#### Scenario: Finishing onboarding
- **WHEN** a new user finishes or skips the last onboarding step
- **THEN** the paywall opens, and closing it shows home

### Requirement: The goal choices name a record, not an outcome
Step 1 SHALL offer "Keep a record for my doctor", "Find what triggers my migraines" and "Keep track of my medication days".
No goal SHALL suggest taking less medicine or promise a result. The medicine goal SHALL keep its stored value
`fewer_painkillers`, so an upgrade, a backup and a restore change nothing (BRD ONB-F1, D77, D177).

#### Scenario: The label
- **WHEN** step 1 shows
- **THEN** its third choice reads "Keep track of my medication days"
- **AND** no text on step 1 says "fewer painkillers", in any letter case

#### Scenario: Choosing it
- **WHEN** a new user taps "Keep track of my medication days"
- **THEN** the goal is saved as `fewer_painkillers` and step 2 shows (BRD EC-ONB-04)

#### Scenario: An upgrade with the old goal stored
- **WHEN** a user who chose "Take fewer painkillers" in an earlier version updates to this one
- **THEN** the stored `fewer_painkillers` still reads as the medicine goal, with no migration and no error
- **AND** onboarding does not show again (BRD EC-ONB-01, D76)

#### Scenario: Large font, narrow screen, landscape
- **WHEN** step 1 shows at 200% font on a 360 dp wide screen, in portrait or in landscape
- **THEN** "Keep track of my medication days" wraps onto more lines without being clipped, cut with "…" or broken inside a word
- **AND** each choice keeps a touch target of at least 48 dp, and the disclaimer, "Restore from a backup file" and "Skip" are
  reachable by scrolling (BRD EC-ONB-02)

#### Scenario: TalkBack and keyboard
- **WHEN** a TalkBack, keyboard or Switch Access user moves through step 1
- **THEN** the third choice is announced as "Keep track of my medication days" and is actionable
- **AND** the order stays: step counter, "Skip", title, the three choices, disclaimer, "Restore from a backup file" (BRD EC-ONB-03)

#### Scenario: Skip and Back on step 1
- **WHEN** the user taps "Skip" on step 1
- **THEN** step 2 shows and no goal is saved
- **AND** the system Back on step 1 still leaves the app, and onboarding shows again next time (BRD EC-ONB-04, D77)

#### Scenario: Backup and restore
- **WHEN** the user exports a JSON backup, or imports one with Add or Replace
- **THEN** the file holds no goal, exactly as before this change, and it stays readable by earlier versions
- **AND** an Auto Backup restore of `fewer_painkillers` on a new phone reads as the medicine goal (BRD EC-ONB-05, D78)

#### Scenario: Offline, Free or Premium, dark theme
- **WHEN** step 1 shows with no network, for a free or a Premium user, in the dark theme
- **THEN** the same three choices show, with the same colours and contrast as before (BRD EC-ONB-06)

### Requirement: Skip has one spoken name
On every step, "Skip" SHALL show the word "Skip" and SHALL be read by TalkBack once, as "Skip this step" with its button
role, never followed by "Skip". The button SHALL keep its role, click action, focus order and 48 dp height, so that
"Skip this step" still finds it for automation and "Tap Skip" can match it in Voice Access (BRD EC-ONB-07, EC-ONB-03,
D181, #217).

#### Scenario: TalkBack on a step
- **WHEN** TalkBack is on, the user touches "Step 1 of 4" and swipes forward once
- **THEN** TalkBack says "Skip this step, Button" and does not say "Skip" after it

#### Scenario: Every step
- **WHEN** the user reaches Skip on steps 1, 2, 3 and 4, at 100% and 200% font, in portrait and landscape
- **THEN** each time the node has the content description "Skip this step", no separate text node, and the screen shows
  "Skip"

#### Scenario: Skip still works
- **WHEN** the user taps Skip, or presses Enter on it with a keyboard, on step 1
- **THEN** step 2 shows without saving a goal, as before

### Requirement: Language on the first step
The first onboarding step SHALL show, full width between the step header and the question, a "Language" row with a
globe icon and the current choice (key `onboarding_language`), opening the same choice as Settings › Language. A pick SHALL apply at once and keep the step and its answers; Cancel SHALL change nothing. The
row SHALL be reachable by TalkBack and keyboard and whole at 200% font and landscape (BRD EC-L10N-65, EC-L10N-79, D310,
D312 (3)).

#### Scenario: A phone in Russian
- **WHEN** a new user on a phone in Russian (Russia) sees step 1 in English and picks Özbekça from the Language row
- **THEN** step 1 shows again in Uzbek, Settings › Language says Özbekça, and onboarding goes on from step 1
  (EC-L10N-65, EC-L10N-79)

#### Scenario: Cancel
- **WHEN** the user opens the Language row and taps Cancel
- **THEN** nothing changes and focus returns to the row

#### Scenario: Process death after the pick
- **WHEN** Android ends the process after the pick, before step 1 is answered
- **THEN** Migrely reopens on step 1 in the picked language

#### Scenario: Accessible row
- **WHEN** TalkBack, a keyboard, 200% font, landscape or Android 8.0 is used on step 1
- **THEN** the row is read with its name and current value, reached with Tab, shown whole, and the disclaimer and the
  restore link stay visible by scrolling (EC-L10N-79)

#### Scenario: The row in every language
- **WHEN** the app is English, German, Spanish, Portuguese, French or Uzbek
- **THEN** the row's words are in that language and the gate holds its strings like any other

#### Scenario: Where the row stands
- **WHEN** step 1 opens in any language
- **THEN** the Language row is the first item under "Step 1 of 4" and above the question, so it is found before any
  answer
