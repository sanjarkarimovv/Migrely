# Proposal

## Why

Release 1.7.0 (versionCode 20, upload 2026-12-12). Migrely speaks five languages, but a person can only choose one
through the phone's language, or through Android 13's hidden "App language" page. On Android 8 to 12 there is no choice
at all. A Spanish speaker with an English phone, which is common in the US, never sees Spanish. The owner (2026-12-06)
wants growth from the languages we already ship.

## What Changes

- **D310:** Settings › Look › Language offers "Match the phone" plus English, Deutsch, Español, Português (Brasil) and
  Français, each name in its own language. ux-designer gives the final form in `docs/ux/170-language.md`.
- On Android 13 and newer the choice goes through the platform's `LocaleManager`, so the system page and Settings always
  agree. On Android 8 to 12 the choice is stored by the app and read by the existing language rule.
- Notifications, channel names, reminders and the PDF's default language follow the choice on every version.
- The app bundle stops splitting by language and keeps only the five languages, so a picked language is always installed.
- The picker is not blocked during an attack, because the state is kept.
- "Delete all data" resets the language. The JSON export never carries it, and Android's backup does.

## Out of scope

- AppCompat and its `autoStoreLocales`: the app runs on `ComponentActivity`, and one small migration does the same job.
- Play Core on-demand language download (it needs network and a library).
- Languages beyond the five, and right-to-left.
- A language choice in onboarding. That waits for data on whether people miss it.
- Dynamic shortcuts: the static shortcut is only checked (EC-L10N-54).
- The privacy-policy and data-safety text: updated in the 1.7.0 code PR under change 70 task 3.4 (legal CHANGE 3), read by
  legal before merge, because the app now stores the pick on Android 8 to 12.

## Capabilities

### New Capabilities
- None.

### Modified Capabilities
- `app-settings`: "The settings list" adds Language.
- `app-language`:
  - modifies "The system's app language on Android 13 and newer";
  - adds "Choosing the language in Settings", "The choice on Android 8 to 12", "Every language is installed", "Text
    outside the screen follows the choice" and "The language across backup and deletion".

## Impact

- **Code:**
  - `features/settings` (presentation, ui): the row and the list.
  - `app/locale`: `PhoneLanguages` puts the stored pick first on API 26 to 32; `AppLanguageStore` uses
    `LocaleManager` on API 33+ and the settings file below; the migration on start.
  - The notification datasource and the reminder workers get a localized context on API 26 to 32.
  - Delete all data.
  - `app/build.gradle.kts`: `bundle { language { enableSplit = false } }` and `androidResources { localeFilters }`.
- **Data:** one device preference on API 26 to 32 (the settings file and Android's backup, not JSON). No Room change.
- **Permissions:** none. INTERNET stays absent.
- **BRD:** D310, D311, EC-L10N-47 to EC-L10N-60, section 13 row 71.
