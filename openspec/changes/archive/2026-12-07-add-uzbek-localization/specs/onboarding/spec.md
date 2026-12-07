# onboarding

## ADDED Requirements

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
