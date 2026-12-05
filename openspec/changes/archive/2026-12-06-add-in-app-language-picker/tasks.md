# Tasks

BRD D310, EC-L10N-47 to EC-L10N-60. The gate: `./gradlew assembleDebug test ktlintCheck detekt lint`.

android-engineer builds this change first, starting now. It does not wait for the translation review of
`add-doctor-report-languages`. The copy comes from ux-designer (`docs/ux/170-language.md`, by 2026-12-07); the five
language names are endonyms and need no translation. Cut: 2026-12-10 18:00.

## 1. Domain and data

- [x] 1.1 `AppLanguageStore` with its two backends (D1), plus the migration on start (D2). Verify: unit tests for API 33
  (fake `LocaleManager`) and API 26 to 32 (settings file):
  - set, read and clear;
  - a failed write;
  - the migration with an empty system value and with a set one.
- [x] 1.2 `PhoneLanguages` puts the stored pick first on API 26 to 32. Verify: `FormattingLocaleResolverTest` and
  `PhoneLanguagesTest` rows for a French pick on an English phone, and on a Russian phone.
- [x] 1.3 `LocalizedContextProvider` (D3), used by notifications, workers, the channel-name refresh and report strings.
  Verify: Robolectric tests at SDK 30 showing German reminder text after a German pick.

## 2. Presentation and UI

- [x] 2.1 Settings ViewModel: the current value read on every resume, the pick, double-tap protection, and "Couldn't
  save". Verify: tests.
- [x] 2.2 The Language row and the list per ux:
  - endonyms with `LocaleSpan`;
  - "Match the phone" in the app language;
  - TalkBack "selected";
  - 200% font, landscape and the keyboard.
  Verify: Compose tests, including the `LocaleSpan` locale per item.
- [x] 2.3 Delete all data resets the language (D6). Verify: a test on both backends.

## 3. Build

- [x] 3.1 The bundle language split off, and `localeFilters` (D4). Verify: `bundletool get-size total` for v1.6.0 and
  for the branch, with the difference recorded in `migrely-work/lang-picker-170/size.txt`; `:app:checkReleasePermissions`
  exits 0.
- [x] 3.2 Install test: `bundletool build-apks` from the release AAB, then `install-apks` on an English-only emulator.
  Pick Português and check 5 screens. Verify: screenshots and logcat with no missing-resource lines (EC-L10N-51).

- [ ] 3.3 Privacy and backup, with change 70 task 3.4 and in the same 1.7.0 code PR (legal condition 1):
  - `data-safety.md` line 33 names the Android 8–12 app-language choice in the app's settings file;
  - Android's backup carries it through the existing `sharedpref` include; the JSON export does not;
  - on Android 13+ it is the system's setting.
  Verify: a unit test confirms the key's shared-preferences file is included in `data_extraction_rules.xml` and
  `backup_rules.xml` and is not `migrely_entitlement.xml`. Legal reads the diff before merge.
  (Open at archive: done in change 70's code PR, as planned. Android 8.0/8.1 backup needs #349, PR #350.)

## 4. Verify

- [x] 4.1 Gate. Verify: exit 0 with the test count.
- [x] 4.2 Device walk on API 36 and API 26:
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
- [x] 4.3 `code-reviewer`, then qa-engineer in the 1.7.0 QA pass. The QA pass is thorough by owner request (D311).
  Verify: the verdicts.
- [x] 4.4 Archive and validate `--specs --strict`. Update the Purpose of `app-language` and `app-settings` to name D310.
  Verify: all valid.

## Results (android-engineer, 2026-12-06)

- 4.1 Gate on dc701791: `assembleDebug test ktlintCheck detekt lint :app:checkReleasePermissions` exit 0; 4477 tests,
  0 failures, 0 errors, 0 skipped (all test-results XML).
- 3.1 `get-size total`: v1.6.0 2,904,091–2,959,596 bytes; branch 2,976,636–3,008,439 (+72,545 / +48,843). Languages
  in the bundle: de, es, fr, pt and the default (1.6.0 had 86). No INTERNET.
- 3.2 Release APK set on an English emulator, Português: 5 screens, no missing-resource line.
- 4.2 Walk on API 36 and API 26 in `migrely-work/lang-picker-170/walk.md`. Not met by this change: the static shortcut
  label follows the system (allowed limit), and TalkBack 16 reads the names in the app's voice, not their own. Also
  not done: a real `bmgr` set on Android 8, blocked by the pre-existing #349, which is fixed in its own bugfix next;
  the restore was simulated on API 36; "Couldn't save" was checked by unit tests only.

- 4.3 code-reviewer at 87ac0e3a: FIX-THEN-MERGE.
  - I1 (a region the system page stored was overwritten when the user picked the same language again): fixed in
    ceb618a7, with tests for es-ES, en-GB and pt-PT.
  - M1 (an English pick lost the phone's country): fixed by lead decision. A pick with no region formats with the
    phone's country and its first day. "es,en-US" -> es-US.
  - M2 (TalkBack voice) and M3 (design names AppLanguageStore and LocalizedContextProvider; the code has
    AppLanguageDataSource and FormattingLocales.localizedContext): routed to product-manager.
  - Re-review of ceb618a7: MERGE. Gate exit 0, 4489 tests. QA 1.7.0: one bare pick on a ru-RU phone (week start).
