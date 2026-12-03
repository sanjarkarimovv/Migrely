# Tasks

BRD D304, EC-L10N-31 to EC-L10N-46. Gate: `./gradlew assembleDebug test ktlintCheck detekt lint` (under load:
`nice -n 19 ./gradlew --max-workers=2 …`). Evidence outside the repo goes to `migrely-work/l10n-150/`. Order follows
design D9: reviews of the glossary, the shared code (PR 1), one PR per language, the walk, reviews, outside the app,
archive.

## 1. Decisions before any string (no code)

- [x] 1.1 `ux-designer`: confirm or change the voice per language ("tú", "você", "vous") with evidence, the quotation
  marks, and the copy owner's rules for regional words (design D1, D5). Verify: verdict file
  `migrely-work/l10n-150/ux-voice.md` exists and design D5 is updated in the plan branch.
  Done 2026-12-02: voices confirmed (14 of 15 migraine apps per store), gender-neutral address, typography and five
  banned space and hyphen characters, "many" = "other", paywall line placement and copy, TalkBack frames and labels,
  regional word tables, 12 hot-spot screens. Folded into design D1, D4, D5, D6, D7.
- [x] 1.2 `medical-reviewer`: decide every health term of the design D5 table per language, the seizure word, the
  "not a medical device" term for one Spanish text, and complete the banned-word list for overuse strings per language.
  Verify: `migrely-work/l10n-150/medical-glossary.md` with a source per term; design D5 marked "reviewed".
  Done 2026-12-02 (non-clinician): every CHANGE applied to D5 (pt triptana, es triptanes, fr antalgique simple, the
  "simple(s)" qualifier, the emergency-number wording, es drug examples, es "Fechas"/"Intervalo", fr
  "Étourdissements"), the seizure rule and the three banned-word lists. No key passed yet: per-key PASS is 3.2, 4.2,
  5.2.
- [x] 1.3 `legal-finance-analyst`: can "Diario", "Diário" and "Suivi" appear in a listing name; the Spanish "not a
  medical device" term (with 1.2); the paywall's PDF-language line (design D4). Verify: a dated report under `reports/`
  named in the packet.
  Done 2026-12-02 (internal legal draft, not legal advice): the words are free but never first after the colon; no name
  is cleared (registers blocked, task 8.0); the paywall line is needed in all four non-English languages. Lead decisions
  where verdicts differed are in BRD D304 (17) and design D4, D5, D10.

## 2. Shared code, PR 1 (no new language visible)

- [x] 2.1 `:app` `locale/FormattingLocaleResolver.kt`: replace the German-only branch with "first supported non-English
  language" (design D2); `APP_LANGUAGES` stays en, de in this PR. Tests: every row of the D2 table in
  `FormattingLocaleResolverTest`, run with a test-only language set that includes es, pt, fr. Verify:
  `./gradlew :app:testDebugUnitTest --tests '*FormattingLocaleResolverTest'` green, and the D195 rows unchanged.
  Done 6c233987: `FormattingLocaleResolver(appLanguages = APP_LANGUAGES)`, "first supported non-English language"
  keeps its locale and region; no other German-only branch in `app/src/main` (`git grep -n 'GERMAN\|"de"'`: only
  `APP_LANGUAGES` and `locales_config.xml`). `FormattingLocaleResolverMoreLanguagesTest` (20 D2 rows on en, de, es, pt,
  fr) red with the German branch (14 failed), green after; the 21 D195 rows unchanged; 48 of 48 green. CLDR gives pt-PT
  a Sunday first day (the row says so). Logs `migrely-work/l10n-150/pr1/2.1-red.log`, `2.1-green.log`.
- [x] 2.2 `designsystem/format`: `capitalizeStart(text, locale)` (design D3) with tests: es, pt, fr dates start upper
  case, "é" becomes "É", a digit or an upper-case start is untouched, English and German output byte-identical. Wire it
  into each formatter whose date opens a line, listed here with file:line. Verify: `./gradlew :designsystem:test` and the
  affected `:features:*:ui` tests green; the list of call sites in this task.
  Done 5a5af6c1: `designsystem/format/CapitalizeStart.kt` (`capitalizeStart(text, locale)`, `capitalizedStart(text)`
  for a composed line). Formatters whose date always opens a line capitalise inside; a date that also sits inside
  sentences stays as CLDR gives it and the view capitalises the composed line (never a line a typed name can open).
  Call sites: `home/ui/mapper/TimeUiFormatter.kt:48` (day title), `attack/ui/mapper/AttackTimeUiFormatter.kt:58` (day
  under the title), `history/ui/mapper/HistoryTimeUiFormatter.kt:26` (month header); views
  `attack/ui/view/AttackTimeSection.kt:231` (time row value), `attack/ui/view/AttackPainSection.kt:133` (pain row),
  `home/ui/view/TodayContents.kt:229` (attack row), `history/ui/view/HistoryScreen.kt:447` (day title), `:653` (row
  description), `:680` (row), `history/ui/view/HistoryCalendar.kt:111` (day description),
  `history/ui/view/MonthSkyCard.kt:77`, `:93` (card title and description), `history/ui/view/MonthSummary.kt:64`
  (summary title), `insights/ui/view/InsightsSections.kt:261` (the month, which opens the bar and its
  description; `InsightsMonthCapitalTest` es, fr, de, en, red with the call removed: review finding 2),
  `medication/ui/view/LogMedicationScreen.kt:443` (taken-at value), `reminders/ui/view/DoctorVisitSection.kt:118`
  (next visit value), `designsystem/picker/MigrelyDatePicker.kt:162`, `:164` (headline, shown and spoken). Not
  changed: dates that start with a digit (report "Covers", Your data, subscription dates) and dates inside a sentence
  (notifications, visit card, attack mode's "Started"). `CapitalizeStartTest` 9 (es, pt, fr upper case, "é" to "É",
  digit and upper case untouched, every day of a year in 10 patterns and 7 en/de locales unchanged) and one test per
  formatter; a no-op helper turns 8 of them red (`2.2-red.log`). `:designsystem:test` 391 and the home, attack,
  history, insights, medication, reminders UI tests (134, 192, 71, 21, 160, 33) green.
- [x] 2.3 `features/subscription/ui`: the paywall's PDF-language line in the headline block under the lead text, in
  every paywall entry, before the plan cards (design D4), new key `subscription_pdf_language_note` in `values` and
  `values-de` with the D4 copy (legal reads it). "Not English" is the app language as resolved by D2, never
  `locales[0]`; if the report screen's check at `ReportScreen.kt:446` differs, it gets the same source. Tests: shown in
  German from every entry and read by TalkBack before the first plan card; absent in English; absent for the list
  `[ru-RU, en-US]` (red with a `locales[0]` check, green with the resolved language). Verify:
  `./gradlew :features:subscription:ui:testDebugUnitTest :features:report:ui:testDebugUnitTest` green.
  Done 52eceb77: `subscription_pdf_language_note` in `values` and `values-de` (D4 copy), under the lead in
  `Headline`, so in every entry and every offer state, gone on success. Made explicit: both screens read
  FormattingLocales. One `PdfLanguageNoteShownResolver { formattingLocales.of(context) }` (D2's resolved language)
  lives in `:app` (`locale/`, from `LocaleModule`) and reaches `PaywallDependencies` and `ReportDependencies` as
  `pdfLanguageNoted: () -> Boolean` (review finding 1, 306b74c2), so the two screens cannot disagree. The report
  screen's earlier `locales[0]` check at `ReportScreen.kt:446` was not wrong in production, because MainActivity's
  `applyOverrideConfiguration` already puts the resolved locale first; it now reads the same source instead of relying
  on that. The `[ru-RU, en-US]` -> en-RU guarantee is the D195 row in `FormattingLocaleResolverTest`.
  `PaywallPdfLanguageNoteTest` 6 (German in all 5 entries; Loading, Ready, Unavailable, Unreachable; not on success;
  absent in English; absent for `[ru-RU, en-US]`; TalkBack reads it before the first plan card),
  `ReportPdfLanguageNoteTest` 3, one resolver test of 8 rows in `:app`; the walk screens add "Paywall with the PDF line". A
  `locales[0]` check turns both `[ru-RU, en-US]` tests red (`2.3-red-locales0.log`); subscription UI 62 and report UI 33
  green. New text for QA: "The PDF report for your doctor is in English." / "Der PDF-Bericht für deine Arztpraxis ist
  auf Englisch."
- [x] 2.4 `app/src/test/.../l10n/LocalizationCompletenessTest.kt`: run every check per language in `APP_LANGUAGES` minus
  English, lists moved to `l10n/de/`, new checks 8 to 10 (design D6), messages naming the language. Verify: the nine
  negative controls of design D6, each red then reverted, logged to `migrely-work/l10n-150/gate-controls.log`; clean
  tree green.
  Done 0a716a13: checks per language with "[lang]" in every message; `l10n/de/same-as-english.txt` and
  `l10n/de/long-words.txt` (moved unchanged, the second renamed); checks 8 (also English values), 9 and 10 added; units
  per language. 9 of 9 green on the clean tree (`values-de` and English have none of the five characters). All 12 D6
  controls (a fixture adds es, pt, fr built from German, green first), each red with its named message and reverted,
  then the clean tree green, `git status` empty: `migrely-work/l10n-150/gate-controls.log` (run 3; runs 1 and 2 were
  harness mistakes, recorded there). Review finding 3 (d497b1fe): check 8 also reads the `translatable="false"` values
  (licence arrays, `settings_share_text`); controls C13 (U+2010 in `settings_share_text`) and C14 (in
  `settings_licences_ofl`) were not red before it and are red after it; all 14 red, clean tree green.
- [x] 2.5 Gate and permissions on PR 1. Verify: gate exit 0 (with `set -o pipefail`, test count printed), and
  `./gradlew :app:checkReleasePermissions` exit 0 with no INTERNET.
  Done on 0a716a13: `nice -n 19 ./gradlew --max-workers=2 assembleDebug test ktlintCheck detekt lint` exit 0 (BUILD
  SUCCESSFUL in 1m 50s), 4139 tests in 639 suites, 0 failures, 0 skipped; `:app:checkReleasePermissions` exit 0,
  merged release manifest without INTERNET (ACCESS_NETWORK_STATE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED,
  WAKE_LOCK). Walk on emulator-5570, develop 37bb31da against this branch, same data, 100% font, 1080x2400: home in
  German (35 labels) and English (34) byte-identical between the two builds; branch paywall from Settings in German
  shows the line under the lead and above the Yearly card, in English it does not; attack details on develop for
  reference. App data backed up and restored (diff empty); `wm size 1080x1140`, font 2.0, app language en-US put back.
  Not checked: 200% font and landscape on the paywall line, TalkBack on the device (Robolectric order test only), a
  real `[ru-RU, en-US]` system list on the device (unit tests only). Evidence `migrely-work/l10n-150/pr1/walk/`.
- [ ] 2.6 `code-reviewer` on PR 1; fix the real findings; merge into `develop`.

## 3. Spanish, PR 2 (`feature/add-es-strings`)

- [x] 3.1 `values-es/strings.xml` in `:app` and the 11 feature `ui` modules from the reviewed glossary; plurals with
  one, many, other; `l10n/es/same-as-english.txt`, `l10n/es/long-words.txt`; `es` in `APP_LANGUAGES` and
  `locales_config.xml`. `ux-designer` settles the open copy choices first ("Ajustes" or "Configuración", "Análisis" or
  "Estadísticas", a gender-neutral "doctor report" within the length limits; design D1, D5). Verify: gate exit 0;
  `grep -c '<string ' ` per module equals English minus not-translatable.
  Done fb30f62a: 750 entries (708 strings, 40 plurals with one/many/other, 2 arrays) in the 12 modules, from
  `ux-copy-choices.md` (Configuración, Estadísticas, Informe para tu médico, item 6 word for word) and the medical
  glossary; tables and generator in `migrely-work/l10n-150/es/tr/`, `gen_es.py`. `<string` count per module equals
  English minus not-translatable in all 12 (`es/logs/count-table.md`). Lists: 6 same-as-English values (Migrely,
  Premium, Migrely Premium, Aura, Alcohol, No), no long word. `FormattingLocaleResolverTest`'s shipped es-MX row now
  expects es-MX; `ReportCreditSummaryTest` adds the Spanish quote. Gate on 74e8298d: `nice -n 19 ./gradlew
  --max-workers=2 assembleDebug test ktlintCheck detekt lint :app:checkReleasePermissions` exit 0 (BUILD SUCCESSFUL in
  2m 23s), 4134 tests in 639 suites, 0 failures, 0 skipped; `LocalizationCompletenessTest` 9 of 9 green with es;
  release manifest without INTERNET (`es/logs/release-permissions.txt`). Glossary scan over overuse/indicator, the
  safety page and every value: 0 hits, control 23 hits (`es/banned-words.log`). Smoke walk on emulator-5570 in es-MX,
  16 rows PASS, no clipping (`es/walk/walk.md`); not walked: landscape, TalkBack, 130%, the rest of 6.2.
- [x] 3.2 Review packets (design D8) to `medical-reviewer` and `legal-finance-analyst`, with the D5 banned-word list
  run over the overuse and indicator keys (0 hits) and the "not a medical device" string checked against the lead
  formula; `ux-designer` copy review (voice, gender-neutral address, 0 and 1 plurals, click labels, regional words). Verify: PASS per key for every medical key and every legal key,
  recorded with dates in the packet.
  Note 2026-12-02: reviews applied, re-pass pending. Medical (245 PASS, 1 change), legal (104 PASS, 6 changes), ux
  (825 PASS, 13 keys / 15 rows) applied as given, `settings_delete_what` as the lead merged it: 19 keys / 21 rows in
  `migrely-work/l10n-150/es/repass.tsv`. Banned-word scan rerun: 0 hits, control 23 hits.
  Re-pass 2026-12-02 at 6437cac4: medical 10/10 rows PASS, legal 8/8 PASS, the 14 ux rows equal ux's text (script
  check), `settings_delete_what` PASS by legal. Every medical and legal key now has a PASS (non-clinician, no native
  reader: T31). `code-reviewer`: MERGE. The PDF time fix (58210951) formats the time in English with the phone's
  region, so a 12-hour German phone now prints "pm" (en-DE) where 1.4.x printed "PM" (de-DE): the same as the English
  app in that region, as the doctor-report spec asks; German defaults to 24-hour.
- [x] 3.3 Notification lock-screen test in Spanish (twin of `NotificationLockScreenGermanTest`): the visit reminder names
  no doctor, migraine or headache. Verify: test red on a mutated visit text, green after.
  Done 74e8298d: `NotificationLockScreenSpanishTest` (es-rMX, glossary row 17 words médic, doctor, consulta, migraña,
  cefalea, cabeza, premium; public title "Recordatorio"). Red with `notification_visit_text` mutated to "Haz un informe
  para tu médico." (1 of 4 failed: `"médic" shows: tu cita es el vie, 20 de nov de 2099 haz un informe para tu
  médico. recordatorio`), green with the shipped text, 4 of 4 (`es/logs/3.3-red.log`, `3.3-green.log`).

## 4. Portuguese (Brazil), PR 3 (`feature/add-pt-strings`)

- [x] 4.1 to 4.3 as 3.1 to 3.3 with `values-pt` and `l10n/pt/` ("Análises" or "Estatísticas", "o Migrely"). Extra verify: a pt-PT `FormattingLocaleResolverTest`
  row and a "0" plural read on pt-BR and pt-PT by `ux-designer`.
  Note 2026-12-03: "Estatísticas". 4.1 and 4.3 by android-engineer (lock-screen test red 4/4 before pt was registered,
  1/4 on a mutated visit text, then green). 4.2: medical 246/246 PASS, legal 110/110 PASS, ux 836/840 PASS with 4
  CHANGEs (articles "o"/"as" and one redundant "você") applied in e353b2bb, then re-pass medical 1/1 and legal 3/3
  PASS. The Spanish review lessons were applied before review. `code-reviewer`: MERGE. The pt-PT resolver row is in
  `FormattingLocaleResolverTest` (pt-PT dates with the Brazilian text, D2). ux read every "one" form at 0 on pt-BR;
  on pt-PT 0 takes "other" ("0 dias"), as EC-L10N-33 accepts. Not walked on a device: History, Estatísticas,
  onboarding, Your data, Reminders, landscape, TalkBack (task 6.2). Not checked by a clinician or native reader
  (T31).

## 5. French, PR 4 (`feature/add-fr-strings`)

- [x] 5.1 to 5.3 as 3.1 to 3.3 with `values-fr` and `l10n/fr/` ("Migraine", "Aura", "Triptan" expected on the
  same-as-English list; `ux-designer` chooses "De fond" or "Préventif" and "Analyse" or "Statistiques"). Extra verify: the French punctuation check passes with no exceptions.
  Note 2026-12-03: "Préventif", "Statistiques". 5.1 and 5.3 by android-engineer (lock-screen test red 4/4 before fr
  was registered, 1/4 on a mutated visit text, then green; walk fix "Totalement"). 5.2: medical 245/246 PASS + 1
  CHANGE, legal 107/110 PASS + 3 CHANGEs (no "reste acquis", "continue de se renouveler"), ux 839/840 PASS + 1 CHANGE,
  all applied in bd19e9c4 and re-passed (medical 1/1, legal 3/3). `code-reviewer`: MERGE. The French punctuation
  check (check 9) now also fails a missing no-break space, not only a plain one (06f01881; red on planted
  "Pourquoi?" and "«texte»", green on the files with no exception). Safety, all three languages: medical changed the
  warning-sign item "head injury" to name a knock too (fr "Un choc ou une blessure…", es "Un golpe o una lesión…",
  pt "Um golpe ou uma lesão…", e8dae8b4), because the old words could read as a visible wound only; re-pass PASS.
  Known S4, not fixed here: U+202F before AM/PM in runtime 12-hour times on fr and de phones (#314). Not walked:
  History, Statistiques, onboarding, Vos données, Rappels, landscape, TalkBack (task 6.2). Not checked by a
  clinician or native reader (T31).

## 6. Walk (`android-engineer`, emulator-5570; design D7)

- [x] 6.1 Longest-language ranking per screen (script in `migrely-work/l10n-150/`), and `ux-designer`'s 13-to-16-letter
  scan per language. Verify: ranking table and scan in `migrely-work/l10n-150/walk-plan.md`.
  Done 2026-12-03: French is the longest by sum on all 12 modules; per-screen extra languages, the 130% threshold
  (es effect chips) and the 13+ letter word scan are in `walk-plan.md`.
- [x] 6.2 Walk each screen in its longest language at 200% portrait and landscape and the 130% thresholds; the safety
  paths, attack mode, the paywall and Delete all data in all three; English comparison for every failure; device
  settings restored. French rows include the Insights month bar ("Décembre 2026", label and TalkBack; review of PR 1). Verify: `migrely-work/l10n-150/walk.md` with one row per state, font scale confirmed per capture.
  Done 2026-12-03: 58 rows (W1-W58: fr 28, es 11, pt 9, de 2, en controls 5, mixed 3), font scale and orientation
  logged per capture. They include the "Still going?" card in fr/es/pt portrait and landscape, with its fr answers,
  the overuse indicator in es/pt, and the German head-injury item. No S1/S2. Four findings in the S3/S4 batch issue,
  all the same in English:
  - F1 (S4): the attack-mode end button is half below the edge at landscape 200%.
  - F2 (S4): the paywall trial button wraps left-aligned in fr/es.
  - F4 (S4): the time picker's OK is below the edge at landscape 200%.
  - F5 (S3 candidate, safety path, open for the lead): the 72-hour card is below the rain card in portrait at 200%.
  Not walked:
  - es/pt landscape 200% for History, Insights, Your data, Reminders, Log medication and onboarding (fr only).
  - TalkBack was not heard; labels were read from the accessibility tree.
  - The real Play sheet, notifications on screen, and API 26.
  Device and app data restored to baseline.
- [x] 6.3 Spot checks: es-MX decimal point and dates, pt-PT Brazilian text with Portugal's dates, fr-CA dates, `[ca-ES,
  es-ES]`, `[ru-RU, en-US, fr-FR]` English, `[tr-TR, es-ES]` shortcut label recorded, update from 1.4.1 on a pt-BR
  emulator with a planned reminder, the CSV separator on es-MX and es-ES systems, French "1 234" drawn without a box.
  Verify: rows in `walk.md`.
  Done 2026-12-03: 10 rows (S1-S10). Update from 1.4.1 on pt-BR PASS: the planned 20:00 reminder survived and
  rescheduled to the next day. es-MX "$4.99" with a comma CSV, es-ES "4,99 €" with a semicolon CSV, pt-PT and
  fr-CA dates, both locale lists PASS; `[tr-TR, es-ES]` shortcut label is English (recorded limit); French "1 234" is
  not reachable in the app (no grouped number is drawn).

## 7. Release checks

- [ ] 7.1 Language cut on 2026-12-30: every language without all its PASS leaves (design D9). Verify: BRD D304 note of
  which languages ship, `locales_config.xml` equals the shipped list.
- [ ] 7.2 `qa-engineer` Go/No-Go on the 1.5.0 release SHA within the 2-hour box (D304 (14)): English-text scan in each
  shipped language with an `en-US` control, safety and money paths in each at 200%, one smoke walk, API 26 short walk in
  one language, `:app:checkReleasePermissions`. Verify: QA verdict file and INTERNET 0.

## 8. Outside the app (not engineering)

- [ ] 8.0 A human searches the official trademark registers (EUIPO/TMview, OEPM, INPI BR, INPI FR; classes 9, 42, 44,
  10) for the three names and the brand before any es, pt or fr listing is published; automated access was blocked on
  2026-12-02. The owner decides who (through `team-lead`). Verify: dated screenshots and a result line in the private
  legal folder, named in the packet; no listing publish before it.
- [ ] 8.1 `aso-seo-specialist`: `docs/release/listing-es.md`, `listing-pt-BR.md`, `listing-fr.md` (draft names from
  design D10, "Diario", "Diário" or "Suivi" never first after the colon, PDF said to be English, no competitor named;
  Play product benefit 1 names the English PDF and the full description says the PDF, CSV and privacy policy are
  English; `medical-reviewer`'s store wording); `medical-reviewer` and `legal-finance-analyst` read each. Verify: each
  file states its reviews with dates.
- [ ] 8.2 `aso-seo-specialist`: at least 4 screenshots and a feature graphic per shipped language with the de-DE method,
  captured from the 1.5.0 build on emulator-5590. Verify: files listed with sizes; no English screenshot in the set.
- [ ] 8.3 Owner (through `team-lead`): upload 1.5.0 and enter the listings (es-419, es-ES, es-US, pt-BR, fr-FR, fr-CA),
  never while another Play review is open. Verify: public store pages with `hl=es`, `hl=pt-BR`, `hl=fr` show the new
  name.
- [ ] 8.4 `aso-seo-specialist`: on the day 1.5.0 is live, the site's statements of the app's languages (`/about/`,
  `/compare/`, `llms.txt`) name the shipped languages. Verify: build checks and the live bytes.
- [ ] 8.5 Follow-ups recorded, not done here: `/es/` and `/pt/` site pages; the PDF report in de, es, pt, fr; an in-app
  language picker if reviews ask. Verify: tracker rows named in the final packet.

## 9. Docs and archive

- [ ] 9.1 BRD D304: add an "as built" item with commits, the shipped languages, the PASS dates and the limits. Verify:
  `git diff develop -- docs/BRD.md`.
- [ ] 9.2 Verification record in this file: counts, results, what was not checked and why.
- [ ] 9.3 `openspec archive add-es-pt-fr-localization --yes`, then `openspec validate --specs --strict`. Verify: all
  specs valid.
