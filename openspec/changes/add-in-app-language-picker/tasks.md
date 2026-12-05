# Tasks

BRD D310, EC-L10N-47 to EC-L10N-60. The gate: `./gradlew assembleDebug test ktlintCheck detekt lint`.

android-engineer builds this change first, starting now. It does not wait for the translation review of
`add-doctor-report-languages`. The copy comes from ux-designer (`docs/ux/170-language.md`, by 2026-12-07); the five
language names are endonyms and need no translation. Cut: 2026-12-10 18:00.

## 1. Domain and data

- [ ] 1.1 `AppLanguageStore` with its two backends (D1), plus the migration on start (D2). Verify: unit tests for API 33
  (fake `LocaleManager`) and API 26 to 32 (settings file):
  - set, read and clear;
  - a failed write;
  - the migration with an empty system value and with a set one.
- [ ] 1.2 `PhoneLanguages` puts the stored pick first on API 26 to 32. Verify: `FormattingLocaleResolverTest` and
  `PhoneLanguagesTest` rows for a French pick on an English phone, and on a Russian phone.
- [ ] 1.3 `LocalizedContextProvider` (D3), used by notifications, workers, the channel-name refresh and report strings.
  Verify: Robolectric tests at SDK 30 showing German reminder text after a German pick.

## 2. Presentation and UI

- [ ] 2.1 Settings ViewModel: the current value read on every resume, the pick, double-tap protection, and "Couldn't
  save". Verify: tests.
- [ ] 2.2 The Language row and the list per ux:
  - endonyms with `LocaleSpan`;
  - "Match the phone" in the app language;
  - TalkBack "selected";
  - 200% font, landscape and the keyboard.
  Verify: Compose tests, including the `LocaleSpan` locale per item.
- [ ] 2.3 Delete all data resets the language (D6). Verify: a test on both backends.

## 3. Build

- [ ] 3.1 The bundle language split off, and `localeFilters` (D4). Verify: `bundletool get-size total` for v1.6.0 and
  for the branch, with the difference recorded in `migrely-work/lang-picker-170/size.txt`; `:app:checkReleasePermissions`
  exits 0.
- [ ] 3.2 Install test: `bundletool build-apks` from the release AAB, then `install-apks` on an English-only emulator.
  Pick Português and check 5 screens. Verify: screenshots and logcat with no missing-resource lines (EC-L10N-51).

- [ ] 3.3 Privacy and backup, with change 70 task 3.4 and in the same 1.7.0 code PR (legal condition 1):
  - `data-safety.md` line 33 names the Android 8–12 app-language choice in the app's settings file;
  - Android's backup carries it through the existing `sharedpref` include; the JSON export does not;
  - on Android 13+ it is the system's setting.
  Verify: a unit test confirms the key's shared-preferences file is included in `data_extraction_rules.xml` and
  `backup_rules.xml` and is not `migrely_entitlement.xml`. Legal reads the diff before merge.

## 4. Verify

- [ ] 4.1 Gate. Verify: exit 0 with the test count.
- [ ] 4.2 Device walk on API 36 and API 26:
  - every EC from EC-L10N-47 to EC-L10N-60;
  - a pick during attack mode;
  - process death through `adb shell am kill`;
  - a reminder firing after a switch;
  - the static shortcut;
  - Warning signs;
  - the paywall;
  - Delete all data;
  - an Auto Backup restore through `bmgr` on API 30 to API 34.
  Verify: `migrely-work/lang-picker-170/walk.md` with one row per EC.
- [ ] 4.3 `code-reviewer`, then qa-engineer in the 1.7.0 QA pass. The QA pass is thorough by owner request (D311).
  Verify: the verdicts.
- [ ] 4.4 Archive and validate `--specs --strict`. Update the Purpose of `app-language` and `app-settings` to name D310.
  Verify: all valid.
