# Tasks

BRD D312, EC-L10N-63 to EC-L10N-82. Gate: `./gradlew assembleDebug test ktlintCheck detekt lint` (under load:
`nice -n 19 ./gradlew --max-workers=2 …`, with `set -o pipefail`). Evidence outside the repo goes to
`migrely-work/l10n-180/`. Order follows design D9.

## 1. Decisions before any Uzbek string (no code)

- [ ] 1.0 `team-lead`: the alphabet decision (law, letters, effective date, real use, font and keyboard support) and
  the Uzbek character set; `product-manager` writes it into BRD D312 (4) and design D2, including any font task.
  Verify: `git show origin/develop:docs/BRD.md | grep -c 'OCHIQ, alifbo'` is 0 after the update, and design D2 names
  the set.
- [ ] 1.1 `ux-designer`: `docs/ux/180-uzbek.md` with the voice (PM recommends "siz"), the quotation-mark pair, units,
  the UI glossary, the long-word approach and the onboarding Language row's place and states (design D5, D8). Verify:
  the file exists on the branch and lists each item.
- [ ] 1.2 `medical-reviewer`: the Uzbek health glossary (design D6), the attack and seizure words, the emergency line
  (and whether 103 or 112 is added), the overuse banned-word list. Verify: `migrely-work/l10n-180/medical-glossary.md`
  with a source per term; design D6 marked reviewed.
- [ ] 1.3 `legal-finance-analyst`: "not a medical device" in Uzbek, the subscription glossary (trial, renewal, cancel,
  one-time purchase), the languages-line timing. Verify: a dated report under `reports/` named in the packet.

## 2. Shared code, PR 1 (no Uzbek visible)

- [ ] 2.1 Domain of the rule, `:app` `locale/FormattingLocaleResolver.kt`: Uzbek only in Latin or no script with a
  Latin likely script (design D1); `APP_LANGUAGES` unchanged in this PR. Tests: every D1 row with a test-only set
  including `uz`; a row compares the likely-script table with ICU. Verify:
  `./gradlew :app:testDebugUnitTest --tests '*FormattingLocaleResolver*'` green; red with the script check removed.
- [ ] 2.2 `designsystem/format`: the date hyphen helper (U+2060 after a digit-hyphen before a letter, design D4) and uz
  rows in `CapitalizeStartTest`; wire into the formatters that print "d-MMMM" (list them here with file:line). Verify:
  `./gradlew :designsystem:test` and the affected `:features:*:ui` tests green; en, de, es, pt, fr output unchanged.
- [ ] 2.3 Gate, `LocalizationCompletenessTest`: character set per language and both fonts' cmaps (design D2), sets for
  de, es, pt, fr built from today's values; plural rule per language (uz: exactly one and other); apostrophe letter
  counted inside long words. Verify: clean tree green; negative controls each red then reverted, logged in
  `migrely-work/l10n-180/gate-controls.log`: a character outside a set, a character missing from Figtree (U+02BB), an
  Uzbek "many", an Uzbek "one" without its number, a long word split by the apostrophe letter.
- [ ] 2.4 Gate and permissions on PR 1. Verify: gate exit 0 with the test count; `./gradlew :app:checkReleasePermissions`
  exit 0, no INTERNET.
- [ ] 2.5 `code-reviewer` on PR 1, fixes, merge into `develop`. Verify: PR number and merge SHA here.

## 3. Uzbek, PR 2 (after 1.0 to 1.3)

- [ ] 3.1 Domain and presentation: `AppLanguageDomainModel.Uzbek`, `ReportLanguageDomainModel.Uzbek` and their
  presentation models and mappers (exhaustive `when`). Verify: `./gradlew :features:settings:domain:test
  :features:settings:presentation:test :features:report:domain:test :features:report:presentation:test` green.
- [ ] 3.2 Data: the settings and report language data mappers map `uz` both ways; an unknown stored tag still maps to
  "Match the phone" or the app language. Verify: `./gradlew :features:settings:data:test :features:report:data:test`
  green.
- [ ] 3.3 UI: `OwnLanguageName.Uzbek("uz", <name per 1.0>)` between French and Portuguese; Settings and "PDF language"
  show it with a `LocaleSpan` uz. Verify: `./gradlew :designsystem:test :features:settings:ui:testDebugUnitTest
  :features:report:ui:testDebugUnitTest` green; order test covers the six names.
- [ ] 3.4 Strings: `values-uz/strings.xml` in `:app` and the 11 feature `ui` modules from the reviewed glossaries;
  `l10n/uz/characters.txt`, `same-as-english.txt`, `long-words.txt`; plurals one and other. Verify: gate green;
  `<string` count per module equals English minus not-translatable (table in `migrely-work/l10n-180/uz/count-table.md`).
- [ ] 3.5 App wiring: `uz` in `APP_LANGUAGES`, `locales_config.xml`, `localeFilters`; `ReportPdfGlyphsTest` and the
  report fitting tests add `uz`. Verify: `./gradlew :app:testDebugUnitTest` green; `bundletool get-size total` on the
  release bundle against 1.7.0 recorded, growth under 1 MB; merged resources checked for `b+uz+Cyrl` and the result
  recorded (EC-L10N-82).
- [ ] 3.6 Review packets: ux-designer every value; medical-reviewer every health and safety key, with the banned-word
  scan (0 hits, planted control red); legal-finance-analyst every subscription and privacy key. Verify: PASS per key
  with dates in the packet; changes applied and re-passed.
- [ ] 3.7 Gate and permissions on PR 2. Verify: gate exit 0 with the test count; `:app:checkReleasePermissions` exit 0.

## 4. Onboarding Language row, PR 3 (independent, cuttable)

- [ ] 4.1 Presentation: onboarding exposes the current language and a pick action through the existing settings use
  cases (design D8). Verify: `./gradlew :features:onboarding:presentation:test` green.
- [ ] 4.2 UI and wiring: the row on step 1 in six languages, the shared dialog, focus back to the row after Cancel and
  after recreation; app wiring. Verify: `./gradlew :features:onboarding:ui:testDebugUnitTest :app:testDebugUnitTest`
  green, with tests for pick, Cancel, process death and 200% font.
- [ ] 4.3 `code-reviewer`, ux-designer check of the placement, merge. Verify: PR number and merge SHA here.

## 5. Walk (android-engineer, emulator-5570)

- [ ] 5.1 Uzbek walk at 200% font, 360 dp, portrait and landscape: home, attack mode, Log medication, History, Insights,
  Settings, Language and PDF language dialogs, Warning signs, paywall, Your data, Reminders, onboarding with its row,
  the PDF opened; dates at line start and "7-dekabr" not split; no fallback glyph; notifications expanded; channel names.
  Verify: `migrely-work/l10n-180/walk/walk.md` with one row per EC-L10N-63 to EC-L10N-82 that a device can show.
- [ ] 5.2 Phone lists uz-Cyrl-UZ, uz-Cyrl-UZ then de-DE, ru-RU, ru-RU then uz-UZ; pick Uzbek on ru-RU on API 26 and 36;
  TalkBack voice recorded; update from 1.7.0 on an Uzbek phone with a reminder planned. Verify: rows in `walk.md`.
- [ ] 5.3 Owner's 20-minute read (main session, owner present, phone `14634fa97d7c`), notes to ux-designer; changed
  health keys re-passed by medical-reviewer. Non-blocking. Verify: notes file and the applied changes listed here.

## 6. Outside the app

- [ ] 6.1 `aso-seo-specialist`: the languages line in the English and existing listings names Uzbek (and the PDF
  languages sentence of D309 (8)), read by medical-reviewer and legal-finance-analyst; sent only after 1.8.0 is at 100%.
  Upload and "Publish changes" are the owner's. Verify: the listing files' diff and both reviews dated.
- [ ] 6.2 Site statements of the app's languages (`/about/`, `/compare/`, `llms.txt`, LANGUAGES_LIMIT) after 1.8.0 is
  live everywhere. Verify: the site PR and the deploy check.

## 7. Release and close

- [ ] 7.1 `qa-engineer` Go/No-Go on the release SHA (design D10). Verify: verdict file under `docs/qa/`.
- [ ] 7.2 BRD D312 "as built" (merge SHAs, counts, reviews, limits); archive with `openspec archive
  add-uzbek-localization --yes`, Purpose checked by hand. Verify: `openspec validate --specs --strict` passes.
