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
- [x] 2.6 `code-reviewer` on PR 1; fix the real findings; merge into `develop`.
  Done 2026-12-02: MERGE with 4 Minor findings, all fixed (one `PdfLanguageNoteShownResolver`, the Insights month
  test red then green, check 8 reads `translatable="false"` values, "made explicit" wording); PR #311 merged, b35a563e.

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
  pt "Um golpe ou uma lesão…"; fr bd19e9c4, es and pt e8dae8b4), because the old words could read as a visible wound only; re-pass PASS.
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
  the overuse indicator in es/pt, and the German head-injury item. No S1. Four findings, all the same in English, so
  none is a localization defect:
  - F1 (S4): the attack-mode end button is half below the edge at landscape 200%.
  - F2 (S4): the paywall trial button wraps left-aligned in fr/es.
  - F4 (S4): the time picker's OK is below the edge at landscape 200%.
  - F5 (S2, safety path, pre-existing since the #274 layout): the 72-hour card is below the rain card in portrait at
    200%. Filed as #318; fixed before `release/1.5.0` by PR #319 (fd1e2ff6), BRD D305. F1, F2 and F4 are S4 in #316.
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

- [x] 7.1 Language cut on 2026-12-30: every language without all its PASS leaves (design D9). Verify: BRD D304 note of
  which languages ship, `locales_config.xml` equals the shipped list.
  Done 2026-12-03 (lead): es, pt and fr each have ux, medical and legal PASS, so none leaves; `locales_config.xml` =
  en, de, es, pt, fr (D304 (18) (b)).
- [x] 7.2 `qa-engineer` Go/No-Go on the 1.5.0 release SHA within the 2-hour box (D304 (14)): English-text scan in each
  shipped language with an `en-US` control, safety and money paths in each at 200%, one smoke walk, API 26 short walk in
  one language, `:app:checkReleasePermissions`. Verify: QA verdict file and INTERNET 0.
  Done 2026-12-03: QA GO on 779f84d2 (`docs/qa/go-no-go-1.5.0.md`); S-6, S-7, S-8 closed PASS (PR #323, #324), AAB
  INTERNET 0, `git diff 779f84d2 v1.5.0` empty.

## 8. Outside the app (not engineering)

- [x] 8.0 A human searches the official trademark registers (EUIPO/TMview, OEPM, INPI BR, INPI FR; classes 9, 42, 44,
  10) for the three names and the brand before any es, pt or fr listing is published; automated access was blocked on
  2026-12-02. The owner decides who (through `team-lead`). Verify: dated screenshots and a result line in the private
  legal folder, named in the packet; no listing publish before it.
  Done 2026-12-03: register search on 2026-12-03, no blocking hit; legal: met. This is not a clearance. Evidence in
  the private legal folder.
- [x] 8.1 `aso-seo-specialist`: `docs/release/listing-es.md`, `listing-pt-BR.md`, `listing-fr.md` (draft names from
  design D10, "Diario", "Diário" or "Suivi" never first after the colon, PDF said to be English, no competitor named;
  Play product benefit 1 names the English PDF and the full description says the PDF, CSV and privacy policy are
  English; `medical-reviewer`'s store wording); `medical-reviewer` and `legal-finance-analyst` read each. Verify: each
  file states its reviews with dates.
  Done 2026-12-03 (PR #320, d69f7f46): each of the three files states "medical-reviewer PASS 2026-12-03;
  legal-finance-analyst PASS 2026-12-03" (es after 2 legal CHANGEs, applied). Nothing is entered in Play Console (8.3).
- [x] 8.2 `aso-seo-specialist`: at least 4 screenshots and a feature graphic per shipped language with the de-DE method,
  captured from the 1.5.0 build on emulator-5590. Verify: files listed with sizes; no English screenshot in the set.
  Done 2026-12-03 (PR #320): per language 7 screenshots 1080x1920 (01, 02, 04 to 08; the doctor-report screen 03 is
  left out by lead decision) and a 1024x500 feature graphic in `docs/release/store/{es,pt-BR,fr}/`, de-DE method,
  emulator-5590, demo data, debug build of develop 9dc6cac4 (before #319; #319 changes attack mode only when the
  72-hour check is due, which no shot shows: 01 is a 30-minute attack). An OCR pass found no English function word.
  Sizes in bytes, 01/02/04/05/06/07/08/feature graphic: es 219427, 274026, 296662, 244306, 576786, 324700, 341378,
  45637; pt-BR 206498, 281862, 294789, 197789, 594579, 332377, 352468, 47786; fr 222057, 287080, 292455, 251125,
  575204, 333754, 350843, 45763.
- [x] 8.3 Owner (through `team-lead`): upload 1.5.0 and enter the listings (es-419, es-ES, es-US, pt-BR, fr-FR, fr-CA),
  never while another Play review is open. Verify: public store pages with `hl=es`, `hl=pt-BR`, `hl=fr` show the new
  name.
  Done 2026-12-05 14:35 Tashkent: production 18 (1.5.0) at 100%, tag v1.5.0 = 39b570b5; listings es-419, es-ES, es-US,
  pt-BR, fr-FR, fr-CA with graphics, release notes in 8 codes; the public Play page shows 1.5.0 and the three new
  names. Held back: the five-language lines in the en-US and de-DE listings (tracker T95).
- [x] 8.4 `aso-seo-specialist`: on the day 1.5.0 is live, the site's statements of the app's languages (`/about/`,
  `/compare/`, `llms.txt`) name the shipped languages. Verify: build checks and the live bytes.
  Done 2026-12-05: PR #325 (3a216488), legal PASS; deployed (e56d835a), live `llms.txt` and `/compare/` byte-equal to
  the deploy, IndexNow 200.
- [x] 8.5 Follow-ups recorded, not done here: `/es/` and `/pt/` site pages; the PDF report in de, es, pt, fr; an in-app
  language picker if reviews ask. Verify: tracker rows named in the final packet.
  Done 2026-12-05: tracker T95 (Play language lines after 2026-12-12, Premium product names in es/pt/fr) and T96
  (`/es/` and `/pt/` pages, the PDF in de/es/pt/fr, an in-app language picker).

## 9. Docs and archive

- [x] 9.1 BRD D304: add an "as built" item with commits, the shipped languages, the PASS dates and the limits. Verify:
  `git diff develop -- docs/BRD.md`.
  Done 2026-12-03 on `release/1.5.0`, in the commit that ticks this task: D304 (18) names the merges (#310, #311, #312, #313, #315, #317), the
  languages in 1.5.0 (es, pt-BR text, fr), the review dates per language, the head-injury safety change in es, pt, fr
  and de, the gate and walk counts, the known limits (T31, no "medically reviewed", PDF/CSV/privacy policy in English,
  pt-PT and fr-CA read the one variant, #314, shortcut on `[tr-TR, es-ES]`) and what was not proven. The row also gets
  its missing "Kim" and "Sana" cells. D305 and EC-ATK-25 record the #318 order rule found by this walk (fixed by PR #319). `git diff
  develop -- docs/BRD.md`: the D304 line changed, the D305 and EC-ATK-25 lines added.
- [x] 9.2 Verification record in this file: counts, results, what was not checked and why.
  Record 2026-12-03. The walk PR #317 merged at 9dc6cac4 (2026-12-03, code-reviewer MERGE after a FIX FIRST that added
  the "Still going?" rows W45-W58). Its code equals 690c4091; 0187f59d changes only this file.
  **Gate** on 690c4091: `set -o pipefail; nice -n 19 ./gradlew --max-workers=2 assembleDebug test ktlintCheck detekt
  lint :app:checkReleasePermissions` exit 0. The 643 `TEST-*.xml` result files sum to 4182 tests, 0 failures, 0
  errors, 0 skipped. The merged release manifest has 6 permissions (ACCESS_NETWORK_STATE, POST_NOTIFICATIONS,
  RECEIVE_BOOT_COMPLETED, WAKE_LOCK, BILLING, the dynamic-receiver permission) and no INTERNET. With #319 the gate on b6bdb336 ran 4199 tests,
  0 failures. The release SHA gets its own gate in 7.2.
  **Strings:** es, pt and fr each have 750 entries in the 12 modules (708 strings, 40 plurals with one, many and
  other, 2 arrays). "many" equals "other" in all 40 sets per language. `APP_LANGUAGES` and `locales_config.xml` =
  en, de, es, pt, fr. Gate controls of design D6: 14 of 14 went red, then were reverted, and the clean tree was green
  (2.4). Check 9 also fails a missing French no-break space (06f01881, red on 3 planted texts). The lock-screen visit
  test per language is red on a mutated text and green on the shipped one (3.3, 4.3, 5.3).
  **Reviews** (AI roles; no clinician, no native reader):
  | Lang | ux-designer | medical-reviewer (246 keys) | legal-finance-analyst (110 keys) | code-reviewer |
  |---|---|---|---|---|
  | es | 2026-12-02: 825 of 840 rows PASS, 13 keys CHANGE, applied | 2026-12-02: 245 PASS + 1 CHANGE; re-pass 10/10 rows at 6437cac4 | 2026-12-02: 104 PASS + 6 CHANGE; re-pass at 6437cac4 PASS | MERGE 2026-12-02 (#312) |
  | pt | 2026-12-03: 836 PASS + 4 CHANGE, applied in e353b2bb | 2026-12-03: 246/246 PASS; re-pass 1/1 | 2026-12-03: 110/110 PASS; re-pass 3/3 | MERGE 2026-12-03 (#313) |
  | fr | 2026-12-03: 839 PASS + 1 CHANGE, applied in bd19e9c4 | 2026-12-03: 245 PASS + 1 CHANGE; re-pass at e8dae8b4 PASS | 2026-12-03: 107 PASS + 3 CHANGE; re-pass at e8dae8b4 PASS | MERGE 2026-12-03 (#315) |
  Shared code: legal PASS on the paywall PDF line 2026-12-02, code-reviewer MERGE 2026-12-02 (#311). The banned-word
  scan over the 840 values per language found 0 hits, and each run had a planted-text control that did hit.
  Head-injury item [8] in es, pt, fr and de: medical PASS 2026-12-03. Walk PR #317: code-reviewer MERGE 2026-12-03.
  **Walk** (emulator-5570, API 36, 2026-12-03, `walk.md`):
  - 6.2: W1-W58 (fr 28, es 11, pt 9, de 2, English controls 5, mixed 3) at 200% portrait and landscape, plus the es
    130% threshold. The font scale and rotation are logged for each capture. The rows include the "Still going?"
    card in fr, es and pt with the fr answers, the overuse indicator in es and pt, and the German item [8] (whole at
    200% in both orientations).
  - 6.3: S1-S10, each PASS or recorded. The update from 1.4.1 on pt-BR kept the planned reminder (same work id and
    due time). The CSV uses a comma on es-MX and a semicolon on es-ES. pt-PT and fr-CA dates are right.
    `[ca-ES, es-ES]` gives Spanish and `[ru-RU, en-US, fr-FR]` gives English. On `[tr-TR, es-ES]` the shortcut stays
    English (known limit). The app draws French "1 234" nowhere.
  - Device settings and app data were restored.
  **Findings:** no S1. All four findings are the same in English, so none is a localization defect.
  - F5 (S2, safety path, pre-existing): at 200% portrait the "Still going?" card with the 72-hour line is below the
    rain card on first view. It is #318, fixed before release by PR #319 (fd1e2ff6) under D305; at 200% landscape the
    card fills the left column and the rest needs one scroll (lead accepted: the safety line comes first). Its acceptance
    (title and 72-hour line visible with no swipe in en, de, es, pt and fr) is checked in 7.2.
  - F1 (S4): in attack mode at landscape 200%, the end button is half below the edge on first view.
  - F2 (S4): on the paywall at portrait 200%, the trial button wraps to two left-aligned lines in fr and es; English
    and pt fit.
  - F4 (S4): in the date-time picker's time step at landscape 200%, OK and Cancel are below the edge.
  F1, F2 and F4 are in #316 for the monthly batch. F3 was withdrawn (it was a scrolled capture). #314 (S4): U+202F
  appears before AM/PM on 12-hour fr and de phones; it goes in the monthly batch.
  **Not checked, and why:**
  - No native speaker or clinician has read any string, because T31 is open.
  - es and pt were not walked at landscape 200% for History, Insights, Your data, Reminders, Log medication,
    onboarding and the safety card, because French is the longest language on every module (6.1). es and pt
    onboarding were not walked either.
  - 130% was checked only at the one threshold that 6.1 named.
  - TalkBack speech was not heard: the labels were read from the accessibility tree.
  - The real Play purchase sheet was not used, because 5570 has the Play stub.
  - Notifications were not shown on screen.
  - API 26 and small windows were not walked, because they run on the QA emulators only.
  These checks go to the 7.2 Go/No-Go. The test count comes from result files on disk after a mostly up-to-date run,
  so it proves the state of the suite at 690c4091, not a fresh run of every test.
- [x] 9.3 `openspec archive add-es-pt-fr-localization --yes`, then `openspec validate --specs --strict`. Verify: all
  specs valid.
  Done 2026-12-05: archived as `2026-12-05-add-es-pt-fr-localization` (+12, ~5, -0, 1 renamed into app-language and
  app-shell); `openspec validate --specs --strict` 32 passed, 0 failed; `--all --strict` 32 passed, 0 failed.
