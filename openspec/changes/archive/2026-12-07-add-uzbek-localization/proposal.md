# Proposal

## Why

**T98, release 1.8.0 (weekly growth release, target 2026-12-19).** The owner (2026-12-07): add Uzbek "professionally,
like the other languages". Uzbekistan has a large, active migraine audience, phones are mostly Android, and ads there
are cheap. Today a person in Uzbekistan reads Migrely in English. Store research (aso-seo-specialist,
`marketing/research/2026-12-07-uzbek-play-research.md`): Migrely already ranks 7 of 50 for "migren" in Uzbek, no
competitor has an Uzbek listing, and paid content works in Uzbekistan.

German (D195), Spanish, Portuguese and French (D304), the PDF in five languages (D309) and the in-app picker (D310)
built the language rule, the gate, the review process, the PDF strings and the walk. This change reuses all of it and
records only what differs for Uzbek (BRD D312).

## What Changes

- **Uzbek in Latin script (D312 (1)):** `values-uz` in `:app` and the 11 feature `ui` modules, about 840 entries
  including the PDF texts: screens, notifications, channel names, content descriptions, the shortcut label, the paywall,
  subscription and in-app privacy words. "Özbekça" joins Settings › Language and "PDF language". The doctor PDF gets its 6th language and is Uzbek by default in the Uzbek
  app.
- **The language rule knows scripts (D312 (2)):** `APP_LANGUAGES`, `locales_config` and `localeFilters` add `uz`.
  Uzbek counts only in Latin script or with no script, as Android's own resource matching does, so a Cyrillic or Arabic
  Uzbek phone gets the next supported language or English, with words and dates in one language.
- **Phones in Russian (D312 (3)):** a Russian phone stays English, as before; Russian is not added. A "Language" row
  with a globe icon on the first onboarding step opens the D310 choice, so a new user from an Uzbek ad can switch at
  once. Separate PR, cuttable to the next week without holding Uzbek.
- **The new Uzbek alphabet (D312 (4)):** at the owner's request, Uzbek uses the alphabet of Law OʻRQ-1184 (signed
  2026-10-21, in force 2027-04-22): Ö, Ğ, Ş, Ç in NFC and the tutuq ’ (U+2019). Android's own Uzbek dates are still in
  the 1995 alphabet, so an idempotent converter rewrites them for screens and the PDF. The gate gets a reviewed
  character set per language, checks every character against it and both brand fonts' cmaps, and rejects the old
  apostrophe letters, "sh"/"ch" inside words and decomposed letters. A reader over 50 joins the owner's read; the
  Cabinet programme and the new spelling rules trigger rechecks.
- **New-alphabet edge cases (D312 (17)):** library strings that Material3 and AndroidX ship in the 1995 spelling are
  overridden in the app's `values-uz`, with a gate over the merged resources; the duplicate check of typed tags and
  medication names compares a folded key (apostrophe signs everywhere, Uzbek letters in the Uzbek app) and never
  rewrites what was typed; the gate scans Uzbek values for medical's banned stems, the monitoring words and legal's
  lifetime words. Sorting by the new alphabet's order is later.
- **Plurals and dates (D312 (5), (6)):** Uzbek plurals have only "one" and "other", the noun singular after a number.
  Dates in uz: lower-case month and weekday names, capitalised at the start of a line (D304 (5)); "7-dekabr" never
  breaks after its hyphen; "2,5"; week from Monday; 12 or 24 hours from the phone.
- **Reviews (D312 (7) to (9)):** `ux-designer` owns the Uzbek copy, the voice (PM recommends "siz") and the glossary;
  `medical-reviewer` passes every health and safety key (blocking); `legal-finance-analyst` passes subscription and
  privacy keys. A non-blocking 20-minute read by the owner, a native reader, on his phone after the walk.
- **Outside the app (D312 (11), (12)):** no Uzbek listing, because Google Play has no Uzbek listing language; the
  existing listings' languages line names Uzbek once 1.8.0 reaches every user. No Russian listing. Payment facts and an
  open owner item on Uzbekistan pricing are recorded in the BRD; no price is set here.
- **Records:** BRD D312, EC-L10N-63 to EC-L10N-101, section 13 row 72, section 16 item 9.

## Out of scope

- Uzbek in Cyrillic (`uz-Cyrl`) or Arabic script; Russian (app or listing): a later decision on Play Console data 30
  days after 1.8.0.
- An Uzbek store listing or Uzbek screenshots (Play cannot hold one); a `/uz/` site page for informational searches
  ("migren belgilari"); site statement updates before 1.8.0 is live everywhere.
- A price change or a lower Uzbekistan price (owner's money decision, open item); any change to Premium rules.
- Adding glyphs to the brand fonts (not needed: both draw Ö Ğ Ş Ç ’; mapping U+02BC in Figtree is a later, optional
  change). Folding old and new spellings of typed tag names (a later product-manager decision; no search in 1.8.0).
- Translated CSV, shared message text, privacy policy page, JSON export; iOS.
- Any change to data, Room schema, backup format, permissions, navigation or the "DELETE" keyword.
- Layout failures English shares at the same settings: issues, unless on a safety path (D195 (10)).
- An Uzbek text-to-speech voice: none exists in Google's TalkBack list; recorded as a limit.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `app-language`: MODIFIED "The app's languages", "One rule picks the app's language", "The system's app language on
  Android 13 and newer", "Plurals follow each language's rules", "Each language ships whole or not at all" and
  "Choosing the language in Settings"; ADDED "Every character is in its language's set and the brand fonts", "Uzbek
  fits at the largest font", "Uzbek health and safety words say what the English says", "Uzbek subscription words match
  English", "TalkBack in Uzbek", "Uzbek in typed names and after an update" and "Uzbek outside the app follows the app".
- `app-shell`: MODIFIED "Dates and times in the app's language" and "A date that starts a line starts with a capital".
- `doctor-report`: MODIFIED "PDF language" and "Every report language fits".
- `onboarding`: ADDED "Language on the first step".

## Impact

- **Code:** `:app` `locale/FormattingLocaleResolver.kt` (`APP_LANGUAGES`, the script condition),
  `res/xml/locales_config.xml`, `app/build.gradle.kts` `localeFilters`; `designsystem/language/OwnLanguageName.kt`;
  the app-language models and mappers in `features/settings/{domain,presentation,data,ui}`; the report-language models
  and mappers in `features/report/{domain,presentation,data,ui}`; the date formatters that print "d-MMMM" (no break
  after the hyphen); `features/onboarding/{domain,data,presentation,ui}` (Language row with its own language use cases over the shared
  `AppLanguageDataSource`, design D8; keys `onboarding_language`, `onboarding_language_system`, `onboarding_cancel`) and its
  wiring; `designsystem/language/` (`LanguageRow`, `LanguagePickFocus` shared with Settings); `values-uz` in 12 modules;
  `app/src/main/res/values-uz/library_overrides.xml`; the duplicate check in `features/attack/domain`
  (`AddCustomTagUseCase`) and `features/medication/domain` (`SaveMedicationUseCase`).
- **Gate:** `app/src/test/.../l10n/LocalizationCompletenessTest.kt` (character sets and font cmaps per language, Uzbek
  plural rule, apostrophe letters inside long words), `l10n/<lang>/characters.txt`, `l10n/uz/same-as-english.txt`,
  `l10n/uz/long-words.txt`; `ReportPdfGlyphsTest` and the report fitting tests add `uz`.
- **Docs:** `docs/BRD.md`; `docs/ux/180-uzbek.md` (ux-designer); reviews under `reports/` or `migrely-work/l10n-180/`.
- **No change:** permissions (`:app:checkReleasePermissions`), network, SDKs, data formats, backup, Free and Premium.
- **BRD ids:** D312, EC-L10N-63 to EC-L10N-101; reuses D117, D181, D195, D304, D309, D310.
