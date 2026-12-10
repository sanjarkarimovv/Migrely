# Tasks

BRD D312, EC-L10N-63 to EC-L10N-101. Gate: `./gradlew assembleDebug test ktlintCheck detekt lint` (under load:
`nice -n 19 ./gradlew --max-workers=2 …`, with `set -o pipefail`). Evidence outside the repo goes to
`migrely-work/l10n-180/`. Order follows design D9.

## 1. Decisions before any Uzbek string (no code)

- [x] 1.0 `team-lead`: the alphabet decision (law, letters, effective date, real use, font and keyboard support) and
  the Uzbek character set; `product-manager` writes it into BRD D312 (4) and design D2, including any font task.
  Verify: `grep -c 'OCHIQ, alifbo' docs/BRD.md` is 0 after the update, and design D2 names the set.
  Done 2026-12-07: Law OʻRQ-1184 alphabet (Ö Ğ Ş Ç, tutuq ’ U+2019, "Özbekça"), research in
  `reports/Lotin alifbosi islohoti 2026.md`; no font task (both fonts draw the set). Written into D312 (4), design D2,
  EC-L10N-83 to EC-L10N-87. The gate files and the converter were already built in PR 1 (2.2, 2.3).
- [x] 1.1 `ux-designer`: `docs/ux/180-uzbek.md` with the voice (PM recommends "siz"), the quotation-mark pair, units,
  the UI glossary, the long-word approach and the onboarding Language row's place and states (design D5, D8). Verify:
  the file exists on the branch and lists each item.
  Done 2026-12-07 (ed32da9f): `docs/ux/180-uzbek.md` on the branch, sections 1 voice ("siz", U1), 2 quotation marks and
  the tutuq, 3 units, numbers and dates, 4 UI glossary (medical's and legal's terms folded in, 4.6 and 4.7), 5 long
  words, 6 the onboarding row (U6: layout, value, states). Proves the decisions exist; the values themselves were passed
  in 3.6.
- [x] 1.2 `medical-reviewer`: the Uzbek health glossary (design D6), the attack and seizure words, the emergency line
  (and whether 103 or 112 is added), the overuse banned-word list. Verify: `migrely-work/l10n-180/medical-glossary.md`
  with a source per term; design D6 marked reviewed.
  Done 2026-12-07: `migrely-work/l10n-180/medical-glossary.md` (sources table: ICD-11 Uzbek edition, Kun.uz, Uzbek
  Wikipedia and others, each term with its source id; decision (a) "tez yordam raqami", no 103 or 112, accepted by the
  lead; decision (b) the overuse banned stems, later gate check 14 in 3.13) and the per-key verdicts
  `migrely-work/l10n-180/uz/medical-verdicts.md` (472 rows, 466 PASS, 6 FIX, applied in 3.6). Design D6 marked reviewed.
  Not a clinician sign-off: T31 open.
- [x] 1.3 `legal-finance-analyst`: "not a medical device" in Uzbek, the subscription glossary (trial, renewal, cancel,
  one-time purchase), the languages-line timing. Verify: a dated report under `reports/` named in the packet.
  Done 2026-12-07 (in the team's private `reports/`, outside the repo): `2026-12-07-uzbek-legal-terms.md` ("tibbiy jihoz
  emas" from Cabinet Resolution 738, Annex 2 point 2; the subscription terms, section 3; the languages-line timing,
  section 7: only with or after 1.8.0 at 100%) and `2026-12-07-uzbek-legal-key-read.md` (119 keys, 115 PASS, 4 FIX,
  applied in 3.6). Drafts for a licensed lawyer; no lawyer has signed.

## 2. Shared code, PR 1 (no Uzbek visible)

- [x] 2.1 Domain of the rule, `:app` `locale/FormattingLocaleResolver.kt`: Uzbek only in Latin or no script with a
  Latin likely script (design D1); `APP_LANGUAGES` unchanged in this PR. Tests: every D1 row with a test-only set
  including `uz`; a row compares the likely-script table with ICU. Verify:
  `./gradlew :app:testDebugUnitTest --tests '*FormattingLocaleResolver*'` green; red with the script check removed.
  Done 2026-12-07 (android-engineer, 50818c83): `LanguageScript` (written script uz → Latn; likely uz → Latn,
  uz-AF → Arab, uz-CN → Cyrl), judged on the locale as given; a picked "uz" on an AF or CN phone formats as uz-Latn-AF /
  uz-Latn-CN. `FormattingLocaleResolverUzbekTest` 19 rows + 2, `LanguageScriptIcuTest` every ISO region against ICU on
  API 26 and 35. Red with the script check removed (6 rows), with the uz-CN row dropped (ICU test), and with the Latin
  pin removed (2 rows): `migrely-work/l10n-180/gate-controls.log`.
- [x] 2.2 `designsystem/format`: the date hyphen helper (U+2060 after a digit-hyphen before a letter, design D4) and uz
  rows in `CapitalizeStartTest`; wire into the formatters that print "d-MMMM" (list them here with file:line). Verify:
  `./gradlew :designsystem:test` and the affected `:features:*:ui` tests green; en, de, es, pt, fr output unchanged.
  Done 2026-12-07 (ff918e55, dfea78f9, 5537947c, da3345a6, review fixes 7414a51c):
  `keepDayWithMonth` (internal) inside `dateForScreen(text, locale)`, which also writes Android's Uzbek dates in the new
  letters (`UzbekLetters`, alphabet decision 2026-12-07). Wired, on screen: `designsystem/…/format/MigrelyDateFormat.kt:31`,
  `features/home/ui/…/TimeUiFormatter.kt:50, 85`, `features/history/ui/…/HistoryTimeUiFormatter.kt:94` (and
  `CalendarLayoutUiMapper.kt:23`, initials), `features/attack/ui/…/AttackTimeUiFormatter.kt:76`,
  `features/medication/ui/…/MedicationTimeUiFormatter.kt:34`, `features/insights/ui/…/InsightsSections.kt:323`,
  `features/backup/ui/…/YourDataScreen.kt:482`, `features/report/ui/…/ReportScreen.kt:568-569`,
  `features/subscription/ui/…/SubscriptionDates.kt:19`, the range picker's headline, shown and spoken
  (`designsystem/…/picker/RangeHeadline.kt:44`, Uzbek case in `RangeHeadlineTest`). The joiner is Uzbek only
  (review: en-PK and en-BZ write "dd-MMM-y"). PDF: letters and initials through `ReportDateTimeFormatter`
  (`app/…/di/ReportModule.kt:83-84`), no joiner. `KeepDayWithMonthIcuTest` (API 26, 35): en (en-PK, en-BZ, en-IN
  included), de, es, pt, fr dates of a year in every skeleton byte for byte unchanged; red with the Uzbek guard removed. Device (emulator-5570, API 36) `KeepDayWithMonthLayoutTest` 3/3: no
  width, no pixel, no line ending on "7-"; note Android 16 does not break there without the joiner either
  (`migrely-work/l10n-180/break-probe-api36.log`), API 26 is on QA's list. Not covered: Material's DatePicker head and
  weekday row (Material draws them), the time zone offset name.
- [x] 2.3 Gate, `LocalizationCompletenessTest`: character set per language and both fonts' cmaps (design D2), sets for
  de, es, pt, fr built from today's values; plural rule per language (uz: exactly one and other); apostrophe letter
  counted inside long words. Verify: clean tree green; negative controls each red then reverted, logged in
  `migrely-work/l10n-180/gate-controls.log`: a character outside a set, a character missing from Figtree (U+02BB), an
  Uzbek "many", an Uzbek "one" without its number, a long word split by the apostrophe letter.
  Done 2026-12-07 (748698f7, c82c3a85, d32460b1): sets for de, es, pt, fr built from today's
  values (+ A–Z, a–z, 0–9, other case of each letter found; ux-designer reviews); `l10n/uz/characters.txt` in the new
  alphabet, `banned-in-words.txt` (sh, ch), `allowed-words.txt` (empty). Cmaps read by `FontCmap` (cross-checked with
  fontTools: 391 and 624 code points). Plural forms per language (uz one and other), every form keeps the number. All
  controls in `migrely-work/l10n-180/gate-controls.log`, each red then restored (tree clean): 'é' outside de's set; U+02BB
  in a value and in de's set (missing from both fonts); a uz fixture (values-uz = "Matn" + English placeholders) green as
  baseline, then uz many, uz one without its number, "ma’lumotlarimizning" (19 with the tutuq; green under the old word
  rule), no uz set, each of ʻ ‘ ' ` ō ḡ ñ ŏ õ ı ș and a decomposed ö named separately, "dushanba" / "Chorsanba", and an
  allow-listed "Washington" green. Check 13 (review fix): a character on `l10n/<lang>/between-letters.txt` (uz: the
  tutuq ’) only between two letters (EC-L10N-85); red for a leading ’, a trailing ’ and ’ as quotation marks, each
  named; green for "ma’lumot" and "San’at" (`NotBetweenLettersTest` 5).
- [x] 2.4 Gate and permissions on PR 1. Verify: gate exit 0 with the test count; `./gradlew :app:checkReleasePermissions`
  exit 0, no INTERNET.
  Done 2026-12-07 on the PR 1 head: `nice -n 19 ./gradlew --max-workers=2 assembleDebug test ktlintCheck detekt lint`
  exit 0, BUILD SUCCESSFUL, 4646 unit tests in 695 result files (debug and release), 0 failed; `:app:checkReleasePermissions`
  exit 0, merged release manifest without INTERNET. Instrumented on emulator-5570: `:datasource:implementation` 150/150,
  `:designsystem` 77 with 1 failure, `MonthSkyCalendarTest.leadingEmptyDaysPushTheFirstDayToItsWeekday`, which fails the
  same on the base abe4d961 and touches no changed code (known: issue #277, S4).
- [x] 2.5 `code-reviewer` on PR 1, fixes, merge into `develop`. Verify: PR number and merge SHA here.
  Done 2026-12-07: code-reviewer verdict merge (no S1–S3; four S4 lead decisions fixed, see 2.2, 2.3, 5.2). PR #369,
  merge commit 2eeddadd into `develop`; gate on the merged head exit 0, 4663 unit tests, 0 failed.

## 3. Uzbek, PR 2 (after 1.0 to 1.3)

- [x] 3.1 Domain and presentation: `AppLanguageDomainModel.Uzbek`, `ReportLanguageDomainModel.Uzbek` and their
  presentation models and mappers (exhaustive `when`). Verify: `./gradlew :features:settings:domain:test
  :features:settings:presentation:test :features:report:domain:test :features:report:presentation:test` green.
  Done 2026-12-07 (510c4dc9): Uzbek in the four domain and presentation enums, mappers exhaustive; gate exit 0, 4731 unit tests, 0 failed (`migrely-work/l10n-180/gate-pr2-2.log`).
- [x] 3.2 Data: the settings and report language data mappers map `uz` both ways; an unknown stored tag still maps to
  "Match the phone" or the app language. Verify: `./gradlew :features:settings:data:test :features:report:data:test`
  green.
  Done 2026-12-07 (510c4dc9): `uz` both ways; uz-Cyrl-UZ, uz-Arab and unknown tags map to Match the phone
  (AppLanguageMappersTest); the report locale is pinned to Latin (`LanguageScript.pinned`).
- [x] 3.3 UI: `OwnLanguageName.Uzbek("uz", <name per 1.0>)` between French and Portuguese; Settings and "PDF language"
  show it with a `LocaleSpan` uz. Verify: `./gradlew :designsystem:test :features:settings:ui:testDebugUnitTest
  :features:report:ui:testDebugUnitTest` green; order test covers the six names.
  Done 2026-12-07 (510c4dc9): `OwnLanguageName.Uzbek("uz", "Özbekça")`, between French and Portuguese;
  ReportLanguageRowTest orders the six names; MigrelyChoiceDialogTest scrolls to the seventh row.
- [x] 3.4 Strings: `values-uz/strings.xml` in `:app` and the 11 feature `ui` modules from the reviewed glossaries;
  `same-as-english.txt`, `long-words.txt`, `allowed-words.txt` entries reviewed by ux-designer; the quotation-mark pair
  added to `l10n/uz/characters.txt`; plurals one and other. Verify: gate green;
  `<string` count per module equals English minus not-translatable (table in `migrely-work/l10n-180/uz/count-table.md`).
  Done 2026-12-07 (8eb9e219): 12 `values-uz/strings.xml` from strings.tsv (893 rows, `uz` column, sha256
  d5a5580b38bf0e3a); counts equal in all 12 modules (`migrely-work/l10n-180/uz/count-table.md`); « » in
  characters.txt, ICHD in allowed-words.txt, 7 same-as-english entries, uz units. SafetyCopyParityTest on
  medical's rule (a) (b7f938f2), controls c22-c24 red.
- [x] 3.5 App wiring: `uz` in `APP_LANGUAGES`, `locales_config.xml`, `localeFilters`; `ReportPdfGlyphsTest` and the
  report fitting tests add `uz`. Verify: `./gradlew :app:testDebugUnitTest` green; `bundletool get-size total` on the
  release bundle against 1.7.0 recorded, growth under 1 MB; merged resources checked for `b+uz+Cyrl` and the result
  recorded (EC-L10N-82).
  Done 2026-12-07 (8eb9e219, 2ec8e2b9): wiring and PDF tests with uz. Release bundle download size
  (`bundletool get-size total`): 1.7.0 2,992,689-3,024,494 B, PR 2 3,012,577-3,042,991 B, +18,497 B max (develop's
  other changes since 1.7.0 included). Locales in the bundle: de, es, fr, pt, uz; no `b+uz+Cyrl` in merged
  resources or the bundle (EC-L10N-82). The bundle comparison found `values-uz/bools.xml` missing (the CSV row
  would not say the file stays English): added, with a YourDataCsvLanguageTest row and gate check 15, both red
  without the file.
- [x] 3.6 Review packets: ux-designer every value; medical-reviewer every health and safety key, with the banned-word
  scan (0 hits, planted control red); legal-finance-analyst every subscription and privacy key. Verify: PASS per key
  with dates in the packet; changes applied and re-passed.
  Done 2026-12-07: ux self-check over 893 rows, 0 findings, its control passing; library list 113 rows, 0 problems.
  medical-reviewer: 472 rows, 466 PASS and 6 FIX, each applied word for word (`today_pain_free_subtitle` PASS); the
  scoped banned-stem scan re-run on the shipped values (all 472 equal to the glossary) flags 0, and with plants 15 of
  15. legal-finance-analyst: 119 rows, 115 PASS and 4 FIX, each applied word for word. code-reviewer compared the
  values-uz XML with the glossary: 893 of 893 equal (re-read of d8052863..2d00cd15, no new defect).
- [x] 3.8 Library overrides (design D11): generate `app/src/main/res/values-uz/library_overrides.xml` from the merged
  release `values-uz` (every library string with sh, ch or o/g + an apostrophe sign, text through `UzbekLetters.of`),
  ux-designer reviews the list; a gate check over `app/build/intermediates/merged-not-compiled-resources/release/values-uz`
  fails on an old letter outside a reviewed exception list; the completeness check treats the file as overrides.
  Verify: gate green; control: delete one override, gate red naming it; on device a switch that is off is read "Öçiq"
  (EC-L10N-89).
  Done 2026-12-07 (4414a79e): 112 overridden values in 111 resources plus 1 keep, from ux's `uz_new`;
  LibraryUzbekStringsTest over the merged release values-uz: 0 old-letter library strings, one reviewed exception
  (`abc_menu_shift_shortcut_label`); control c25 (one override removed) red naming it. Device: the installed debug
  APK holds `state_off` uz "Öçiq" (aapt2 on the pulled base.apk); TalkBack reading it is left to the walk (5.2),
  uiautomator shows no state description.
- [x] 3.9 Duplicate check (design D11): a pure check-key function in domain (NFC, apostrophe signs as one; for the uz
  app also ö/ğ/ş/ç = oʻ/gʻ/sh/ch, İ/ı = i, apostrophes dropped), used by `AddCustomTagUseCase` and
  `SaveMedicationUseCase` after the exact lookup; stored `name` and `name_key` untouched. Tests: every EC-L10N-91 row,
  "schön"/"schon" apart in German, "Bob's"/"Bob’s" equal in English, archived match. Verify:
  `./gradlew :features:attack:domain:test :features:medication:domain:test` green; red with the uz folding removed.
  Done 2026-12-07 (4c774f0d, UI test fakes 8ba58beb): `:features:names:domain` NameCheckKey; AddCustomTagUseCaseTest 14, SaveMedication
  UseCaseTest 23, NameCheckKeyTest 8, rules repositories and data tests green; DAO tests on emulator-5570 (24).
  Controls: c26 uz folding removed red (8 tests), c27 folding in every language red (schön/schon).
- [x] 3.10 Converter and typed text: tests that a note, a tag and a medication name with "Shokolad", "Choy", "o'z",
  "oʻz" come out unchanged in a History row, Attack details, a notification and the PDF; a guard test that only
  `designsystem/format` and `ReportDateTimeFormatter` call `UzbekLetters.of`; PDF tests for uz report from a German app
  (new letters) and en report from the uz app (untouched). Verify: the named tests green; red if a caller is added
  (EC-L10N-92, EC-L10N-99).
  Done 2026-12-07 (3c0530c5): UzbekConverterCallersTest with `l10n/uz/converter-callers.txt` (12 reviewed
  callers); ReportPdfLanguagesTest uz-from-German and en-from-uz; AttackTypedTextUzbekTest ("Şanba" beside
  "Shokolad", "Choy", "o'z", "oʻz"). History rows and notifications carry no typed text. Controls: c28 a new
  caller red naming it, c29 a chip through the converter red, c30 PDF without Uzbek initials red. `letters` alone
  changes nothing in today's PDF patterns (logged).
- [x] 3.11 `CapitalizeStartTest`: uz dates opening with ç, ş, ğ, ö and i, and a Turkish-phone row with the uz app giving
  "I". Verify: `./gradlew :designsystem:test` green (EC-L10N-95).
  Done 2026-12-07 (1546abde): rows for ç, ş, i dates, ğ and ö text, and uz-TR with a tr-TR default giving
  "Iyun"; `:designsystem:test` green; control c31 (default locale's capital) red.
- [x] 3.12 JSON and CSV round trip with names holding Ö Ğ Ş Ç ’, U+02BB and an NFD ö: JSON bytes equal after import, CSV
  starts with the BOM. Verify: `./gradlew :datasource:implementation:testDebugUnitTest :features:backup:data:test`
  green (EC-L10N-96).
  Done 2026-12-07 (9e56b17a): JSON encode, decode, encode gives the same UTF-8 bytes with Ö Ğ Ş Ç ’, U+02BB and
  NFD ö; CSV holds them after the BOM. Controls c32 (JSON NFC) and c33 (CSV note NFC) red.
- [x] 3.13 Gate stem scans (design D11): `l10n/uz/banned-stems.tsv` from medical-glossary decision (b) and its other
  keys, the monitoring words in every value, legal's lifetime words in subscription keys; reviewed exceptions. Verify:
  gate green on the Uzbek values; one planted stem per group red then reverted, logged (EC-L10N-98).
  Done 2026-12-07 (5e450233): `l10n/uz/banned-stems.tsv`, 133 rules in 12 groups, gate check 14 (StemRule,
  BannedStemsTest 6); 0 hits on the shipped values with one reviewed exception ("xaridlar topilmadi" in two
  subscription keys, only that verb form, lead decision 2026-12-07, 8ba58beb). One planted value per group,
  c34-c45, all red naming the group; c46 "Topilmalar" in an Insights key and c47 in an excepted key both red
  (`migrely-work/l10n-180/gate-controls.log`).
- [x] 3.7 Gate and permissions on PR 2. Verify: gate exit 0 with the test count; `:app:checkReleasePermissions` exit 0.
  Done 2026-12-07 on 2d00cd15: `assembleDebug test ktlintCheck detekt lint` exit 0, 4736 unit test results with 0
  failures (after the review fixes, with gate check 16); `:app:checkReleasePermissions --rerun` exit 0. The merged
  release manifest has no INTERNET. Its six permissions are POST_NOTIFICATIONS, ACCESS_NETWORK_STATE, BILLING, WAKE_LOCK,
  RECEIVE_BOOT_COMPLETED and the app's own receiver permission. Against develop, the branch changes no manifest and
  adds no library (only the JVM module `:features:names:domain`).

## 4. Onboarding Language row, PR 3 (independent, cuttable)

- [x] 4.1 Presentation: onboarding exposes the current language and a pick action through the existing settings use
  cases (design D8). Verify: `./gradlew :features:onboarding:presentation:test` green.
  - Choice (lead, 2026-12-07): onboarding has its own `GetAppLanguageUseCase` and `SaveAppLanguageUseCase` over the
    shared `AppLanguageDataSource` and `ScreenLanguageDataSource`, not Settings' use cases. docs/ARCHITECTURE.md
    forbids one feature depending on another, and Settings has no language read use case to share: it reads the
    language inside `GetSettingsUseCase`. A shared module would need a new domain and data pair, plus changes to
    Settings' repository and the 15 files that use its language model. The cost is about 25 repeated lines in
    onboarding's data layer, namely the tag mapper and the "same language, write nothing" rule, each covered by its own
    tests. The D8 amendment goes to product-manager through `main`. Applied 2026-12-07 in design D8 and BRD D312 (18) (d).
  - Done (f7e7b635): `:features:onboarding:{domain,data,presentation}:test` green: 8, 10 and 7 tests. New: 2 use case
    tests, 7 repository and mapper tests (uz-Arab-AF and uz-Cyrl read as the phone's; same language writes nothing), 3
    view model tests. The view model reads the language on enter and on resume, and the latest read wins.
  - Review fixes: a test where an older read answers after a newer one, red with the guard removed (control c64,
    `pr3-controls.log`). The view model comment now says the read after a rebuild comes from `onResume`.
- [x] 4.2 UI and wiring: the row full width at the top of step 1 (ux U6), key `onboarding_language` in six languages,
  the shared dialog, focus back to the row after Cancel and
  after recreation; app wiring. Verify: `./gradlew :features:onboarding:ui:testDebugUnitTest :app:testDebugUnitTest`
  green, with tests for pick, Cancel, process death and 200% font.
  - Done (f7e7b635): `LanguageRow` and `LanguagePickFocus` moved to `designsystem/language/`, used by Settings and
    onboarding. Keys `onboarding_language`, `onboarding_language_system` and `onboarding_cancel` carry the reviewed
    Settings values in six languages (lead 2026-12-07, no new wording). `OnboardingLanguageRowTest` adds 7 Robolectric
    tests: row order and speech, no row on steps 2 to 4, Cancel, pick and focus after the rebuild, a failed pick,
    process death, and 200% at 360 dp. `:features:onboarding:ui:testDebugUnitTest` has 18 tests, 0 failures.
  - The goal buttons now say their words from their own node (#255). The existing TalkBack walk test failed at 200%
    in landscape once the row moved them to the page edge.
  - Controls (`migrely-work/l10n-180/pr3-controls.log`), all red: no read on resume (3 tests), no pick mark (1),
    the row on step 2 too (1), no row on step 1 (7).
  - Gate `assembleDebug test ktlintCheck detekt lint` exit 0 after the review fixes, with 0 failures: 713 suites and
    4755 tests over `test` (1625), `testDebugUnitTest` (2112) and `testReleaseUnitTest` (1018).
    `:app:checkReleasePermissions` exit 0, no INTERNET; the only Gradle change adds test-only dependencies.
  - Walk on emulator-5570 (API 36, 360 dp, `migrely-work/l10n-180/walk/pr3/walk-pr3.md`): 12 of 12 scenarios pass,
    covering 100%, 200%, landscape, keyboard Cancel and Back, pick and focus, re-pick, process death, TalkBack order,
    the Russian-phone proxy, steps 2 to 4 and Settings. Not checked: a failed save on device, API 26, a real Russian
    system list, light theme, RTL. Device restored: data equal.
- [x] 4.3 `code-reviewer`, ux-designer check of the placement, merge. Verify: PR number and merge SHA here.
  - Done: code-reviewer says merge, with no S1, S2 or S3; its two requested fixes are in 70bab13f. The ux placement
    check passes, and its #370 fixes are recorded on the issue for the S4 batch. qa-engineer gives GO on e745c22e
    (`migrely-work/l10n-180/qa/pr3/`). PR #373 merged into develop as merge commit
    e9d92ee3b133d7a01f1441239ef1b18e7c76cdfd.
  - Open item: after a pick, TalkBack speaking "Til, Özbekça" is unproven with the keyboard harness, and Settings ›
    Language behaves the same. QA filed it as #372 (S3), for the monthly batch.

## 5. Walk (android-engineer, emulator-5570)

- [x] 5.1 Uzbek walk at 200% font, 360 dp, portrait and landscape: home, attack mode, Log medication, History, Insights,
  Settings, Language and PDF language dialogs, Warning signs, paywall, Your data, Reminders, onboarding with its row,
  the PDF opened; dates at line start and "7-dekabr" not split; weekdays in the new letters on screen and in the PDF
  (EC-L10N-83); the date picker's weekday row and month header recorded (EC-L10N-86); no fallback glyph; notifications
  expanded; channel names.
  Verify: `migrely-work/l10n-180/walk/walk.md` with one row per EC-L10N-63 to EC-L10N-82 that a device can show.
  Done 2026-12-07 on API 36 (emulator-5570, 360 dp; debug d8052863, uz-AF row on 2d00cd15): `walk/walk.md` has a row
  for every EC-L10N-63 to 82 a device can show, plus 83, 86, 88, 90, 91 to 93, 96, 97, 99. Proved: every listed screen
  in Uzbek at 100% and 200%, portrait and landscape; "Duşanba, 7-⁠dekabr" at line start and never split; the three PDFs
  opened (uz from uz, uz from de, de from uz) with initials in the new letters; channel names "Kunlik eslatma" and
  "Şifokor qabuli"; no fallback glyph; the DatePicker weekday row draws C and S (limit, S4, EC-L10N-86). The onboarding
  row was walked separately in PR 3 (`walk/pr3/walk-pr3.md`, 12 of 12, see 4.2). Finding F1 filed as #370 (S4).
  Residual, moved to 7.1: notifications expanded in Uzbek (the reminder posted nothing on a day with an entry; channel
  names checked instead).
- [x] 5.2 Phone lists uz-Cyrl-UZ, uz-Cyrl-UZ then de-DE, ru-RU, ru-RU then uz-UZ; pick Uzbek on ru-RU on API 26 and 36;
  TalkBack voice recorded; update from 1.7.0 on an Uzbek phone with a reminder planned. Verify: rows in `walk.md`.
  From PR 1 review (lead, 2026-12-07): include how TalkBack reads the word joiner U+2060 in "7-dekabr" (no pause,
  no "hyphen" said twice) and the tutuq ’ in words such as "ma’lumot" (read as part of the word, not "apostrophe"),
  on API 26 and 36.
  Done 2026-12-07 on API 36 (`walk/walk.md` rows 64, 65, 72/97; `walk/pr3/walk-pr3.md` rows 9, 10): [uz-Cyrl-UZ, en-US]
  English and [uz-Cyrl-UZ, de-DE, en-US] German, 0 Cyrillic; per-app uz-AF English with "Match the phone"; [ru-RU]
  English, [ru-RU, uz-Latn-UZ] Uzbek, [ru-RU, en-US, uz-Latn-UZ] English; Özbekça picked on the Russian phone writes
  [uz]. TalkBack 16 sends app strings with locale uz and Google TTS reads with en-US (no Uzbek voice, EC-L10N-72 limit);
  ’, U+02BB and U+2060 reach the TTS verbatim. qa-engineer GO for PR 2 (API 26 and 36, `qa/results.tsv` rows 3 and 6)
  and PR 3 (`qa/pr3/`). Not proved: the "uz-Cyrl-UZ alone" list (Android refuses it as the only system language); the
  sound itself (the emulator runs without audio).
  Residuals, moved to 7.1: the 1.7.0 → 1.8.0 update with "uz" picked and a reminder planned (EC-L10N-77, EC-L10N-96);
  TalkBack on API 26 (U+2060, ’, the voice); phone lists beyond ru-RU on a real system list and on API 26.
- [x] 5.4 New-alphabet device checks on API 26 and 36 (design D11): old-letter scanner over every Uzbek screen state
  (uiautomator dump, typed text removed, planted control found) (EC-L10N-88); DatePicker weekday names and the system
  dialogs recorded (EC-L10N-86, 90); a trigger with U+02BB and a note with U+02BC drawn without an empty box in chips,
  History, Attack details and the PDF (EC-L10N-93); the bytes of `NumberFormat` 1234.5 and a 12-hour time in uz; the CSV
  opened in a spreadsheet (EC-L10N-96); restore of the "uz" pick on 1.7.0 (EC-L10N-96). Verify: rows in `walk.md`.
  Done 2026-12-07 (qa-engineer, `qa/results.tsv` on 2d00cd15, dumps `qa/5580-*.xml` and `qa/5582-*.xml`; walk rows 66/88,
  67/93, 86, 90, 96): old-letter scan 0 hits in app text on 16 API 26 screens and every API 36 screen; the scan's hits on
  typed text and on "Deutsch" in the Language list show it fires (no separate planted string is recorded). U+02BB and
  U+02BC drawn without an empty box on API 26 and 36. `qa/probe/probe36.txt`: uz "1 234,5" with U+00A0, "2:30 TK" and
  "2:30 TO" with U+0020. DatePicker weekday row and system notification settings recorded as limits (EC-L10N-86, 90).
  JSON round trip byte for byte; CSV bytes with the BOM and the names unchanged. Play's price text may carry "soʻm" in
  the 1995 letters: recorded as EC-L10N-101.
  Residuals, moved to 7.1: the CSV opened in a spreadsheet; the "uz" pick restored on 1.7.0 (with the update in 5.2);
  the number and time bytes on API 26.

## 6. Outside the app

Both items moved to the follow-ups below.

## 7. Release and close

- [x] 7.2 BRD D312 "as built" (merge SHAs, counts, reviews, limits); archive with `openspec archive
  add-uzbek-localization --yes`, Purpose checked by hand. Verify: `openspec validate --specs --strict` passes.
  Done 2026-12-07: BRD D312 (18) (merges #369 2eeddadd, #371 7836d1eb, #373 e9d92ee3; 843 Uzbek resources in 12 modules,
  896 rows with plural and array items, 3 of them onboarding's; 113-row library list; gate 713 suites, 4755 tests;
  reviews; limits; follow-ups) and EC-L10N-101. Archived as `2026-12-07-add-uzbek-localization`; Purpose of
  app-language, doctor-report and onboarding updated by hand; `openspec validate --specs --strict` exit 0, 32 passed,
  0 failed.
- [x] 7.7 File one S4 issue for the monthly batch: typed names sort by SQLite's ASCII-only NOCASE, so names starting
  with Ö Ğ Ş Ç (and Ä Ö Ü É) sort after "z"; the law's order needs a rule collator (EC-L10N-94). Verify: the issue
  number here.
  Done 2026-12-07: #374, labels `bug` and `severity: S4 trivial`.

## Follow-ups outside this change

Lead decision 2026-12-07: the change closes now instead of staying open into 2027. These items live in tracker T98 and
the team calendar; they are not tasks of this change and are not ticked here.

- 5.3 Owner's 20-minute read on his phone with the main session, plus one reader over 50 (EC-L10N-80, EC-L10N-87;
  D312 (9), (4) (a)). Owner: main session with the owner. Date: before 2026-12-16. Read pack:
  `migrely-work/l10n-180/owner-read/index.html`. Changed health keys go back to medical-reviewer; notes after the cut go
  to the next release.
- 7.1 `qa-engineer` Go/No-Go on the 1.8.0 release SHA (design D10), verdict under `docs/qa/`. Date: 2026-12-17. It also
  carries the walk residuals: the 1.7.0 → 1.8.0 update with "uz" picked and a reminder planned, and the "uz" pick
  restored on 1.7.0 (EC-L10N-77, EC-L10N-96); expanded Uzbek notifications; the CSV opened in a spreadsheet
  (EC-L10N-96); TalkBack on API 26 (U+2060, ’, the voice) and phone lists beyond ru-RU; the number and time bytes on
  API 26.
- 6.1 `aso-seo-specialist`: the languages line in the English and other listings names Uzbek (and D309 (8)'s PDF
  sentence), read by medical-reviewer and legal-finance-analyst; upload and "Publish changes" are the owner's. Date:
  from 2026-12-28, after 1.8.0 is at 100%.
- 6.2 `aso-seo-specialist`: the site's statements of the app's languages (`/about/`, `/compare/`, `llms.txt`,
  LANGUAGES_LIMIT). Date: from 2026-12-28, after 1.8.0 is live everywhere.
- 7.3 `legal-finance-analyst`: read the Cabinet programme for the alphabet for any date that binds private apps
  (D312 (4) (b)). Date: 2026-12-21.
- 7.4 `ux-designer`: compare the Uzbek strings with the new spelling rules; changed health keys go to medical-reviewer
  (D312 (4) (c)). Date: 2027-01-15.
- 7.5 `android-engineer`: recheck `UzbekLetters` against CLDR 50 when it reaches Android (`UzbekLettersIcuTest` on the
  new API level; D312 (4) (d)). Date: 2027-03-01.
- 7.6 `team-lead`: review the handbook rule that the BRD is written with oʻ/gʻ (D312 (4)). Date: 2027-04-22.
