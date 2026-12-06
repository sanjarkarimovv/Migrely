# Tasks

BRD D309, EC-REP-14 to EC-REP-25. The gate: `./gradlew assembleDebug test ktlintCheck detekt lint`.

This change runs in parallel with `add-in-app-language-picker`. android-engineer builds group 2 with English and with
the drafts while group 1 is under review, and the branch merges only after 1.4. Cut: 2026-12-10 18:00.

## 1. Copy and review (not code)

- [x] 1.1 ux-designer, by 2026-12-07 end of day: `docs/ux/170-pdf-strings.md` holds every PDF key in en, de, es, pt-BR
  and fr. The draft follows the 8 medical rules (D309 (6)) and the legal device terms. It also includes the "Report
  language" control design, the `report_credit_switch_summary` copy and the CSV line copy.
  Verify: the file exists, and its key count equals the resource keys.
  Done: `docs/ux/170-pdf-strings.md` and `170-language.md` (PR #348, #357); `gen_strings.py check` reads 78 keys from
  them, the same as the resources.
- [x] 1.2 medical-reviewer, 2026-12-08: a PASS or CHANGE per key and language (TSV). The main session saves it to
  `migrely-work/pdf-l10n-170/medical-verdicts.tsv`. Verify: no CHANGE is left open.
  Done 2026-12-06 as `medical-170.tsv` (168 rows, the one CHANGE applied; see 1.4).
- [x] 1.3 legal-finance-analyst: the disclaimers and the credit line in four languages. Every row passed on 2026-12-06
  (`migrely-work/pdf-l10n-170/legal-170.tsv`), with 6 conditions, which tasks 2.4, 2.5, 3.4, 3.5 and 3.6 carry. The
  footer's "the patient" form is acceptable to legal, and medical-reviewer may still choose another word (condition 6).
  Verify: the TSV is all PASS; the ICHD, 15-days and "helped" rows are medical's (M).
- [x] 1.4 ux-designer applies the CHANGEs, and medical-reviewer re-checks the changed keys. Verify: all keys PASS, by
  2026-12-09 end of day.
  Done 2026-12-06: medical read 168 rows, 167 PASS, 1 CHANGE, 0 BLOCK; the CHANGE (fr `pdf_col_helped` "A beaucoup
  ou totalement aidé") is in PR #348 (develop 7334bd2e), exact text, so PASS holds. Legal PASS on all rows. Files in
  the private `migrely-work/pdf-l10n-170/` (`medical-170.tsv`, `legal-170.tsv`).

## 2. Code (android-engineer)

- [x] 2.1 Domain and presentation:
  - `ReportLocaleResolver` (D1), with tests for the EC-REP-14 cases, a pick equal to the app's language, a phone
    language outside the five, and the `fw` keyword;
  - the report-language pick in the report ViewModel: the default, persisting, saved state, and a failed write.
  Verify: the module tests are green, with one mutation shown red.
  Done 2026-12-06: domain 37, presentation 18, `ReportLocaleResolverTest` 9 rows green; the mutation Spanish mapped
  to English in `ReportLanguageDomainMapper` turned 2 ViewModel tests red, then restored.
- [x] 2.2 Data: move every PDF literal into resources behind the `ReportStrings` port. `formatTime` uses the report
  locale. Verify: the `ReportDocumentMapperTest` English output is byte-identical to develop's for a fixed fixture,
  which proves no English text changed.
  Done 2026-12-06 (`migrely-work/pdf-l10n-170/english_dump.py`, develop 1f75d9f2 against this branch, the test's
  fixture, en-GB and en-US, 12 h and 24 h): en-GB is byte-identical. en-US differs only in date order, "26 Jul 2026"
  to "Jul 26, 2026" (6 lines), because dates now follow the report locale's medium form as "Report dates in the
  report language" requires; no word changed.
- [x] 2.3 Translations: add the passed strings in de, es, pt and fr. Verify: `LocalizationCompletenessTest` is green;
  a script diffs the resource values against the PASS TSV with 0 differences.
  Done 2026-12-06: `LocalizationCompletenessTest` green once the walk dated the two German long words;
  `gen_strings.py check` 78 keys x 5 languages, 0 differences (red with fr edited); code-reviewer matched the 168
  `medical-170.tsv` rows and the ux table byte for byte.
- [x] 2.4 Fitting and glyphs (D4). The credit line ("Made with Migrely, …", es about 125 characters) and the first-page
  "Made with Migrely on <date>." line each stay on one line in all 5 languages (legal condition 3). Verify:
  `ReportFittingTest` per language, the glyph test and a one-line credit test for all 5 are green; a removed glyph and
  a credit string lengthened past the width each show red.
  Done 2026-12-06 on emulator-5570 (API 36): `ReportLanguagesFittingTest` 5/5 (credit and "Made with Migrely on"
  one line in 5 languages on A4 and Letter; no header or fixed cell cut inside a word; English columns keep their
  weighted widths; a pasted link widens its column to a quarter at most), `ReportPdfGlyphsTest` 2/2. The test first
  found de "Auswirkung", "Keine Einschränkung" and es "Desencadenantes" cut inside; columns now widen to their widest
  word (no hyphen is drawn, so the PDF's text stays the strings). Red controls: the es credit lengthened by 40
  characters (2 lines on A4 and Letter), U+E000 in de `pdf_col_impact` (glyph test).
- [x] 2.5 UI:
  - the "PDF language" control per ux;
  - remove `report_pdf_language_note`, `subscription_pdf_language_note` and `PdfLanguageNoteShownResolver`;
  - the new `report_credit_switch_summary`, with a test that its quoted line equals the PDF's credit line in each of
    the 5 languages (legal condition 3);
  - the CSV line on "Your data".
  Verify: Compose tests for the control (TalkBack names through `LocaleSpan`, 200% font, keyboard), the paywall with no
  line, and a grep showing no "is in English" string left in the app resources.
  Done 2026-12-06: `ReportLanguageRowTest` 8 (TalkBack "PDF language Español" with a `LocaleSpan` es, keyboard Enter
  opens the dialog, typed-text line only when the PDF language differs, row kept and disabled while working, dialog
  of 5 own names), the touch-target audit and TalkBack walk over the new screen at 100% portrait and 200% landscape,
  `ReportPdfLanguagesTest` (summary equals `pdf_credit` in 5 languages), `PaywallNoPdfLanguageLineTest` (de, fr),
  `YourDataCsvLanguageTest` 4 (en and an unsupported ru unchanged, de and fr say the CSV stays English). Red controls:
  the typed-text line always on, the row enabled while working, the English CSV flag on. The grep leaves only the
  CSV line and the privacy-policy link, both true.

## 3. Verify

- [x] 3.1 Gate and `:app:checkReleasePermissions`. Verify: exit 0 with the counts.
  Done 2026-12-06: exit 0, 4516 tests, 0 failed, no INTERNET, at 82710330 and in code-reviewer's own run at 2b8705e0;
  rerun after the review fixes (see 3.3).
- [x] 3.2 Device walk on API 36 and API 26. Make one PDF per language from the same fixture data, with:
  - all day and timed attacks;
  - an empty period;
  - 24 months;
  - a 12 h and a 24 h phone;
  - an English report from the Spanish app;
  - Free to paywall.
  Verify: the 10 PDFs are saved in `migrely-work/pdf-l10n-170/` and read by ux-designer for fit; a medical spot check
  covers 1 PDF per language.
  API 36 done 2026-12-06 on emulator-5570 (debug build, simulated store per the owner's approval; fixture
  `walk/seed.sql`: 65 migraines over 24 months, all day and timed, built-in and typed tags, 4 kinds of medication):
  10 PDFs in `pdfs/` (en, de, es, fr, pt from the English app; English from the Spanish app on a 12 h phone, "PM" and
  no "p. m."; German from the German app on a 24 h phone, Monday first; Spanish from the Spanish app, 12 h; pt with no
  migraine, "0 dias no total"; fr over 24 months, 8 pages). In all 10 the credit and "Made with Migrely on" lines are
  one line, and German and Spanish long words are whole in the extracted text and the rendered table. A fully empty
  period disables "Create" with its empty-state line, so it makes no PDF. Free goes to the paywall, which names no PDF
  language in en and de. At 200% on 360 dp, portrait and landscape: "Medikamentennamen" whole; "Migränetagebuch-App"
  was cut inside "App" in the credit summary, fixed by hyphenating switch summaries (now broken after the hyphen).
  The 5-choice dialog scrolls with Cancel kept in landscape. The pick survives process death (`run-as kill -9`).
  Device restored: DATA RESTORE EQUAL, SETTINGS EQUAL. ux-designer fit read PASS on all 10 PDFs and medical-reviewer
  spot check PASS on p01–p05, p09 and p10, both 2026-12-06, saved by their authors in
  `migrely-work/pdf-l10n-170/ux-fit-read.md` and `migrely-work/pdf-l10n-170/medical-spot/verdict.md`. API 26 goes
  to QA's 1.7.0 pass.
- [ ] 3.3 `code-reviewer` on the PR; qa-engineer in the 1.7.0 QA pass (D311: no 2-hour cap). Verify: the verdicts.
  code-reviewer: MERGE at 2b8705e0 on 2026-12-06 with 4 Minor items, all fixed: M1 cell words give way before headers
  when the column minimums exceed the page (device test with the reviewer's example, red on the old layout, green
  now); M2 the glyph test checks U+00A0 and U+202F; M3 the no-break space written as an escape; M4 these ticks.
  qa-engineer's verdict comes in the 1.7.0 QA pass, so this stays open.
- [x] 3.4 Privacy text, inside the 1.7.0 code PR rather than at rollout, because the policy must never say less than
  the app stores. Legal PASS of 2026-12-06 (`migrely-work/pdf-l10n-170/legal-170.tsv`) holds only with all of this:
  - `docs/release/privacy-policy.md` and `.html` line 53: the credit line and the first-page "Made with Migrely" line
    are printed in the chosen PDF language;
  - `docs/release/data-safety.md` line 33: the app stores the PDF language, and on Android 8–12 its own app-language
    choice, both in the app's settings file on the phone, never sent; line 35 drops "PDF in English";
  - which backup carries them, stated exactly: Android's backup (Auto Backup to the user's Google account, end-to-end
    encrypted from Android 9 with a screen lock, and device-to-device transfer) carries them, like
    `report_credit_shown`, through the existing `sharedpref` include in `data_extraction_rules.xml` and
    `backup_rules.xml`. The exported JSON backup file does not. On Android 13+ the app language is the system's own
    setting, restored by Android;
  - a new effective date.
  legal-finance-analyst drafts the text and reads the diff before merge. One PR covers both change 70 and change 71:
  whichever merges first carries it, and the other one adds its part.
  Verify: legal PASS with the date. A unit test confirms both keys live in a shared-preferences file that the two rule
  files include and do not exclude (not `migrely_entitlement.xml`). `git grep -n -i 'language'
  docs/release/privacy-policy.md docs/release/data-safety.md` shows the new lines.
  Done 2026-12-06 with legal's text (A1 to A3, B1): effective date 12 December 2026, `.html` regenerated by
  `make_policy_html.py` with the same four changes. C1: "in English" left only for the CSV and the Share text, plus
  the policy page "stays English". C3: "Delete all data" clears the whole `migrely_preferences` file, both keys with
  it (`PreferencesDataSourceImpl.clear`); `BackupRulesTest` now checks the file is included and not excluded in all
  four rule sets (red when excluded). C4: `PrivacyContentsTest` and `PrivacyPolicyLinkTest` green. Legal reads the
  diff before merge; the site's privacy page deploys only after Play shows 1.7.0 live (C5).
  Verify: legal PASS with the date; `git grep -n -i 'language' docs/release/privacy-policy.md docs/release/data-safety.md`
  shows the new lines.
- [ ] 3.5 qa-engineer (legal condition 2):
  - a Free user cannot reach "PDF language": Doctor report opens the paywall, and no other entry leads to the report
    screen;
  - until a pick, the PDF language equals the app language, checked in 2 app languages and after an app-language
    change.
  Verify: two rows in the QA verdict (D309 (1), (8)).
- [ ] 3.6 Outside the app, owned by aso-seo-specialist with a legal read. This goes in the 2026-12-12 Console send with
  T95, because 1.7.0 goes to 100% at once (D309 (8)), and only if this change merged by the cut. The site follows once
  1.7.0 is live. If the owner picks a staged rollout instead, this waits for 100%. If this change misses the 12-10 18:00
  cut, none of it goes out (legal condition 4). Before the send:
  - aso-seo-specialist sends the five listing sentences to legal-finance-analyst and gets a PASS (condition 5);
  - managed publishing (migrely-53's answer, 2026-12-06, `migrely-work/release/160/console-1206/00-send-log.md`). Console
    publishes each change as soon as it is approved when managed publishing is off, so the build and the listing could
    go live apart. The 12-12 send therefore uses managed publishing. The owner turns it on only after 1.6.0 is live,
    then clicks "Publish changes" once, after both the build and the text are approved. That one click meets condition
    4; store caches may still show the text before every device has the update (owner's Console step).
  The items:
  - the listings and the Play benefits (play-products.md);
  - the es 03 screenshot and a check of the en and de captions;
  - the site's LANGUAGES_LIMIT, /compare/ and llms.txt;
  - the privacy claims on the site and listing, matched to 3.4;
  - the 1.7.0 release notes.
  Verify: legal PASS, the migrely-53 answer recorded, and a list of the changed files.
- [ ] 3.7 Archive and validate `--specs --strict`. Update the Purpose of `doctor-report` and `app-language` to name D309.
  Verify: all valid.
