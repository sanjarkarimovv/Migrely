## MODIFIED Requirements

### Requirement: The system's app language on Android 13 and newer
On Android 13 and newer the app SHALL offer English, Deutsch, Español, Português and Français in the system's "App
language" setting, and that choice SHALL win over the phone's language. It SHALL be the same choice as Settings ›
Language. On Android 8 to 12 the app SHALL follow the phone's language unless a language was chosen in Settings (BRD
EC-L10N-05, EC-L10N-31, D195, D304, D310).

#### Scenario: German for Migrely on an English phone
- **WHEN** on Android 13 or newer the phone is in English and Deutsch or Español is chosen for Migrely in the system
  settings
- **THEN** Migrely is in that language and other apps stay English

#### Scenario: English for Migrely on a German phone
- **WHEN** on Android 13 or newer the phone is in German or French and English is chosen for Migrely
- **THEN** Migrely is English, with dates in that English locale

#### Scenario: The list offered
- **WHEN** the system's "App language" page for Migrely is opened
- **THEN** it lists English, Deutsch, Español, Português and Français and no other language

#### Scenario: Android 8 to 12
- **WHEN** the phone runs Android 8 to 12 in German or Portuguese and Settings › Language is "Match the phone"
- **THEN** Migrely is in that language, and switching the phone to English switches Migrely to English

#### Scenario: The system setting shows in Settings
- **WHEN** Español was chosen in the system's "App language" page and Migrely's Settings is opened
- **THEN** the Language row says Español (EC-L10N-48)

## ADDED Requirements

### Requirement: Choosing the language in Settings
Settings › Language SHALL open a single choice of "Match the phone" and English, Deutsch, Español, Português (Brasil) and
Français, each name in its own language and marked with its own language for screen readers. A pick SHALL apply at once and keep the screen's
state. "Match the phone" SHALL follow the phone as before (BRD D310 (1), (5), EC-L10N-47, EC-L10N-50, EC-L10N-52).

#### Scenario: German on Android 13 or newer
- **WHEN** the user picks Deutsch
- **THEN** Migrely recreates in German, the system's "App language" page for Migrely shows Deutsch, and Settings stays
  open (EC-L10N-47)

#### Scenario: Back to the phone's language
- **WHEN** the user picks "Match the phone" on a French phone
- **THEN** Migrely follows the phone again and is French (EC-L10N-50)

#### Scenario: Focus after the change
- **WHEN** a TalkBack or keyboard user picks Deutsch
- **THEN** after the recreation focus is on the Language row, which says Deutsch; Cancel in the dialog changes nothing

#### Scenario: Found in a language one cannot read
- **WHEN** the app is in a language the person cannot read
- **THEN** the Language row is found by its globe icon under Theme, and every option is written in its own language

#### Scenario: During an attack
- **WHEN** an attack is in progress and the user picks Español
- **THEN** attack mode comes back in Spanish with the same start, pain, medications and running timer (EC-L10N-52)

#### Scenario: Accessible list
- **WHEN** TalkBack, a keyboard, 200% font, landscape or Android 8.0 is used
- **THEN** each name carries a `LocaleSpan` of its own language, and the language it is spoken in depends on the screen
  reader (TalkBack 16 uses the app's voice, a known limit); "selected" is on the current one, the list scrolls, no name
  is cut, and Tab and Enter pick (EC-L10N-59)

#### Scenario: A pick that cannot be saved
- **WHEN** on Android 8 to 12 storage is full when the user picks a language, or the user taps twice quickly
- **THEN** "Couldn't save" shows and the language stays; a double tap makes one change (EC-L10N-60)

### Requirement: The choice on Android 8 to 12
On Android 8 to 12 a pick SHALL be stored in the app's settings file and put first in the language list the language
rule reads, so words, dates and formats follow it; "Match the phone" SHALL remove it. It SHALL survive process death. The
CSV separator SHALL still follow the phone (BRD D310 (2), EC-L10N-49, EC-L10N-55).

#### Scenario: French on Android 10
- **WHEN** on an English phone with Android 10 the user picks Français
- **THEN** Migrely and its dates are French, and stay French after the phone's language changes (EC-L10N-49)

#### Scenario: Process death
- **WHEN** Android ends the process and the user opens Migrely again
- **THEN** the first screen is already in the chosen language (EC-L10N-55)

#### Scenario: CSV separator
- **WHEN** the phone is in English (United States), German is picked on Android 10 and the CSV is exported
- **THEN** the columns are separated by commas, as on that phone before

### Requirement: A picked language keeps the phone's region
A language picked in Settings SHALL be stored without a region and SHALL format dates, times, numbers and the week with
the phone's region, as D309 does for the PDF. A regional tag set on the system page SHALL be kept as it is, and picking
the language already checked SHALL change nothing (BRD D310 (9), EC-L10N-61).

#### Scenario: English on a Russian phone
- **WHEN** the phone is ru-RU and the user picks English
- **THEN** Migrely is English with ru-RU formats, en-RU: the week starts on Monday and a date reads "6 Dec", the same as
  "Match the phone" gives (EC-L10N-61)

#### Scenario: German on a Russian phone
- **WHEN** the phone is ru-RU and the user picks Deutsch
- **THEN** Migrely is German with the formats of de-RU (EC-L10N-61)

#### Scenario: A regional tag from the system page
- **WHEN** English (United Kingdom) was set for Migrely on the system page and Settings › Language shows English checked
- **THEN** en-GB stays, and tapping the checked English changes nothing and recreates nothing (EC-L10N-61)

### Requirement: Every language is installed
The app bundle SHALL not split resources by language and SHALL keep only English, German, Spanish, Portuguese and French
resources, so a language picked in the app is always complete after a Play install (BRD D310 (4), EC-L10N-51).

#### Scenario: Portuguese on an English-only phone
- **WHEN** Migrely is installed from the release bundle on a phone whose only language is English, and Português is
  picked
- **THEN** every screen is in Portuguese, with no English fallback

#### Scenario: Size check
- **WHEN** the release bundle is built
- **THEN** its download size grows by less than 1 MB over 1.6.0, measured with bundletool

### Requirement: Text outside the screen follows the choice
Notifications, channel names, reminders and the PDF's default language SHALL follow the chosen language on every Android
version; a notification already shown SHALL keep its words. The static shortcut SHALL be checked on a device (BRD D310
(3), EC-L10N-53, EC-L10N-54, EC-L10N-58).

#### Scenario: The next reminder
- **WHEN** a daily reminder is scheduled, the user picks Deutsch on Android 10, and the reminder fires
- **THEN** its title and text are German, and the channel names in Android's settings are German (EC-L10N-53)

#### Scenario: The launcher shortcut
- **WHEN** the language changes and the user long-presses the Migrely icon
- **THEN** the shortcut's label is in the app's language on Android 13 or newer; if the launcher keeps the phone's
  language, that is recorded as a known limit (EC-L10N-54)

#### Scenario: Warning signs and the paywall
- **WHEN** Warning signs or the paywall is open when the language changes
- **THEN** both tiers of Warning signs show in the new language at once, and the paywall's words change while the price
  stays as Google Play formats it (EC-L10N-58)

### Requirement: The language across backup and deletion
The language SHALL stay out of the JSON export. Android's backup SHALL carry the Android 8 to 12 pick; on Android 13 or
newer a restored pick SHALL be written to the system once if it has none. "Delete all data" SHALL reset the language to
"Match the phone" on every version (BRD D310 (6), EC-L10N-56, EC-L10N-57).

#### Scenario: A new Android 14 phone
- **WHEN** Android's backup from an Android 12 phone with Deutsch picked is restored on an Android 14 phone with no
  language set for Migrely
- **THEN** Migrely is German, the system page shows Deutsch, and the stored copy is removed (EC-L10N-56)

#### Scenario: Phone updated to Android 13
- **WHEN** a phone with Français picked updates from Android 12 to 13
- **THEN** Migrely stays French through the system setting (EC-L10N-56)

#### Scenario: JSON backup
- **WHEN** a JSON backup is made and imported on another phone
- **THEN** that phone's language is not changed (EC-L10N-56)

#### Scenario: Delete all data
- **WHEN** a user with Español picked deletes all data
- **THEN** the app starts onboarding in the phone's language, and on Android 13 or newer the system page shows the
  default (EC-L10N-57)
