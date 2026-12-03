# Proposal

## Why

**T87, release 1.5.0, target window 2027-01-05..12.** Every new language is a new Google Play search index. Internal
keyword research (2026-12-02) found that Play's automatic translation of the English listing already places Migrely at
#20 to #28 for the Spanish "migraña" queries, that Migrely is not in the top 50 for any Portuguese query, and that in
French it shows only for "suivi migraine" (#14). Its recommendation: Spanish GO, Portuguese (Brazil) GO, French NARROW
(app and listing, no site page). Migrely speaks English and German today (D195): on a Spanish, Brazilian or French phone a
person in a migraine reads every word in a second language.

The German change (`archive/2026-11-25-add-german-localization`) built the language rule, the translation gate, the
review process and the walk. This change reuses all of it and records only what differs for three languages at once.

## What Changes

- **Three languages (D304 (1), (2)):** `values-es` (one neutral Spanish), `values-pt` (Brazilian Portuguese) and
  `values-fr` (French of France) in `:app` and the 11 feature `ui` modules. Language-level folders, so every region
  gets them. `APP_LANGUAGES` and `locales_config` grow to en, de, es, pt, fr. The D195 rule is unchanged in shape: the
  first supported language in the phone's list decides, and a non-English choice formats in that locale (es-MX keeps
  Mexican dates and a decimal point).
- **Each language ships whole or not at all (D304 (4)):** a language enters 1.5.0 only with every string and every
  required PASS (ux, medical per key, legal) by 2026-12-30. A language that misses it leaves the release in one commit;
  the others do not wait. Order if one must slip: ES, PT-BR, FR.
- **A date that starts a line starts with a capital (D304 (5)):** Spanish, Portuguese and French format month and weekday
  names in lower case. Where a date opens a line, a title or a button, its first letter is capitalised by that
  language's rule. English and German are unchanged.
- **The paywall names the PDF's language (D304 (11), (17)):** in every app language other than English, German
  included, every paywall entry says under its lead text, before the plan cards, that the PDF report is in English. One
  visible change for German users.
- **The gate covers every language (D304 (5), (8), (9)):** the D195 checks run for each language in `APP_LANGUAGES`, with
  per-language reviewed lists; each plural carries "one", "many" and "other"; French punctuation needs a no-break space;
  no U+202F, U+2011, U+2010, U+2009 or U+2007 in any string (the brand fonts lack them); "many" equals "other".
- **Reviews (D304 (7)):** `ux-designer` owns the copy and the voice per language; `medical-reviewer` passes every health
  and safety key in each language; `legal-finance-analyst` checks subscription and privacy keys in each. The voice,
  the health glossary (non-clinician) and the legal read were done on 2026-12-02 (tasks 1.1 to 1.3); where they
  differed, team-lead decided (D304 (17)).
- **Outside the app (D304 (12), (13)):** `aso-seo-specialist` writes `docs/release/listing-es.md`, `listing-pt-BR.md`
  and `listing-fr.md` and at least 4 screenshots per language; the site's statements of the app's languages are
  corrected the day 1.5.0 is live. Uploads and "Publish changes" stay with the owner.
- **Records:** BRD D304, EC-L10N-01 and EC-L10N-22 (updated), EC-L10N-31 to EC-L10N-46 (new), section 13 row 67.

## Out of scope

- Regional variants (es-ES, pt-PT, fr-CA, Argentine "vos"), any other language, right-to-left layout.
- An in-app language picker (Android 8 to 12 follow the phone, as in D195).
- A translated PDF doctor report: one later change for German, Spanish, Portuguese and French together.
- Translated CSV columns (D72), the shared message's text and subject (D195 (20) (a)), the privacy policy page.
- The `/es/` and `/pt/` site pages and their printable diaries: a separate website change by `aso-seo-specialist` after
  1.5.0 is live on Play (D148). No `/fr/` page until the 2027-02 remeasure.
- fr-BE and fr-CH listing work, a pt-PT listing (the owner may paste the pt-BR text later), more than the agreed
  screenshots, iOS.
- Any change to data, Room schema, backup format, Free and Premium, permissions, navigation, or the "DELETE" keyword.
- Layout failures that English shares at the same settings: issues, unless on a safety path (D195 (10)).
- Play's edge-to-edge and R8 recommendations (T90): their own change in 1.5.0 if planned.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `app-language`: RENAMED "English and German" to "The app's languages" and MODIFIED it; MODIFIED "One rule picks the
  app's language", "The system's app language on Android 13 and newer" and "No untranslated text passes the gate";
  ADDED "Each language ships whole or not at all", "One text serves every region of its language", "Plurals follow each
  language's rules", "Spanish, Portuguese and French fit at the largest font", "Spanish, Portuguese and French health
  and safety words say what the English says", "Spanish, Portuguese and French subscription words match English",
  "The paywall names the PDF's language", "TalkBack in Spanish, Portuguese and French", "Accented letters in typed
  names", "An update brings the phone's language" and "Spanish, Portuguese and French outside the app follow the app".
- `app-shell`: MODIFIED "Dates and times in the app's language" for the three languages; ADDED "A date that starts a
  line starts with a capital".

## Impact

- **Code:** `:app` `locale/FormattingLocaleResolver.kt` (`APP_LANGUAGES`, the non-English branch),
  `res/xml/locales_config.xml`; a capitalisation helper in `designsystem/format` used by the formatters that put a date
  at the start of a line (home `TimeUiFormatter`, Insights month titles, History, Medication and Attack formatters, as
  the engineer finds them); `features/subscription/ui` (the PDF-language line, en and de); `values-es`, `values-pt`,
  `values-fr` in 12 modules (713 strings, 40 plurals, minus 8 not translatable, as of develop 77e3f204).
- **Tests:** `FormattingLocaleResolverTest` rows for the new languages; `LocalizationCompletenessTest` per language with
  lists under `app/src/test/resources/l10n/<lang>/`; a capitalisation test; the lock-screen notification test per
  language; negative controls for each new check.
- **No change to:** permissions (proved by `:app:checkReleasePermissions`), INTERNET (none), Room schema, backup, CSV,
  Free and Premium, navigation, domain layers.
- **Process:** after this change every new string needs five values (en, de, es, pt, fr); the gate enforces it.
- **BRD:** D304, EC-L10N-01, EC-L10N-22, EC-L10N-31 to EC-L10N-46, section 13 row 67.
- **Owner steps (after the app):** the 1.5.0 AAB upload and the es-419, es-ES, es-US, pt-BR, fr-FR and fr-CA listings in
  Play Console, never while another Play review is open. No money, no account.
