# Tasks

BRD D309, EC-REP-14 to EC-REP-25. The gate: `./gradlew assembleDebug test ktlintCheck detekt lint`.

This change runs in parallel with `add-in-app-language-picker`. android-engineer builds group 2 with English and with
the drafts while group 1 is under review, and the branch merges only after 1.4. Cut: 2026-12-10 18:00.

## 1. Copy and review (not code)

- [ ] 1.1 ux-designer, by 2026-12-07 end of day: `docs/ux/170-pdf-strings.md` holds every PDF key in en, de, es, pt-BR
  and fr. The draft follows the 8 medical rules (D309 (6)) and the legal device terms. It also includes the "Report
  language" control design, the `report_credit_switch_summary` copy and the CSV line copy.
  Verify: the file exists, and its key count equals the resource keys.
- [ ] 1.2 medical-reviewer, 2026-12-08: a PASS or CHANGE per key and language (TSV). The main session saves it to
  `migrely-work/pdf-l10n-170/medical-verdicts.tsv`. Verify: no CHANGE is left open.
- [ ] 1.3 legal-finance-analyst, 2026-12-08: the disclaimers and the credit line in four languages. Verify: PASS with
  the date.
- [ ] 1.4 ux-designer applies the CHANGEs, and medical-reviewer re-checks the changed keys. Verify: all keys PASS, by
  2026-12-09 end of day.

## 2. Code (android-engineer)

- [ ] 2.1 Domain and presentation:
  - `ReportLocaleResolver` (D1), with tests for the EC-REP-14 cases, a pick equal to the app's language, a phone
    language outside the five, and the `fw` keyword;
  - the report-language pick in the report ViewModel: the default, persisting, saved state, and a failed write.
  Verify: the module tests are green, with one mutation shown red.
- [ ] 2.2 Data: move every PDF literal into resources behind the `ReportStrings` port. `formatTime` uses the report
  locale. Verify: the `ReportDocumentMapperTest` English output is byte-identical to develop's for a fixed fixture,
  which proves no English text changed.
- [ ] 2.3 Translations: add the passed strings in de, es, pt and fr. Verify: `LocalizationCompletenessTest` is green;
  a script diffs the resource values against the PASS TSV with 0 differences.
- [ ] 2.4 Fitting and glyphs (D4). Verify: `ReportFittingTest` per language and the glyph test are green, and a removed
  glyph shows red.
- [ ] 2.5 UI:
  - the "PDF language" control per ux;
  - remove `report_pdf_language_note`, `subscription_pdf_language_note` and `PdfLanguageNoteShownResolver`;
  - the new `report_credit_switch_summary`;
  - the CSV line on "Your data".
  Verify: Compose tests for the control (TalkBack names through `LocaleSpan`, 200% font, keyboard), the paywall with no
  line, and a grep showing no "is in English" string left in the app resources.

## 3. Verify

- [ ] 3.1 Gate and `:app:checkReleasePermissions`. Verify: exit 0 with the counts.
- [ ] 3.2 Device walk on API 36 and API 26. Make one PDF per language from the same fixture data, with:
  - all day and timed attacks;
  - an empty period;
  - 24 months;
  - a 12 h and a 24 h phone;
  - an English report from the Spanish app;
  - Free to paywall.
  Verify: the 10 PDFs are saved in `migrely-work/pdf-l10n-170/` and read by ux-designer for fit; a medical spot check
  covers 1 PDF per language.
- [ ] 3.3 `code-reviewer` on the PR; qa-engineer in the 1.7.0 QA pass (D311: no 2-hour cap). Verify: the verdicts.
- [ ] 3.4 Privacy text, inside the 1.7.0 code PR rather than at rollout, because the policy must never say less than
  the app stores (legal, 2026-12-06):
  - `docs/release/privacy-policy.md` and `.html` ("what Migrely keeps", with a new effective date);
  - `docs/release/data-safety.md` lines 33 and 35;
  - both name the report language and, on Android 8–12, the app language as preferences kept on the phone, never sent.
  legal-finance-analyst drafts the text and reads it before merge. One PR covers both change 70 and change 71: whichever
  merges first carries it, and the other one adds its part.
  Verify: legal PASS with the date; `git grep -n -i 'language' docs/release/privacy-policy.md docs/release/data-safety.md`
  shows the new lines.
- [ ] 3.5 qa-engineer: a Free user cannot reach "PDF language". Doctor report opens the paywall, and no other entry
  leads to the report screen. Verify: one row in the QA verdict (legal condition, D309 (8)).
- [ ] 3.6 Outside the app, owned by aso-seo-specialist with a legal read. This goes in the 2026-12-12 Console send with
  T95, because 1.7.0 goes to 100% at once (D309 (8)), and only if this change merged by the cut. The site follows once
  1.7.0 is live. If the owner picks a staged rollout instead, this waits for 100%:
  - the listings and the Play benefits (play-products.md);
  - the es 03 screenshot and a check of the en and de captions;
  - the site's LANGUAGES_LIMIT, /compare/ and llms.txt;
  - the privacy claims on the site and listing, matched to 3.4;
  - the 1.7.0 release notes.
  Verify: legal PASS, and a list of the changed files.
- [ ] 3.7 Archive and validate `--specs --strict`. Update the Purpose of `doctor-report` and `app-language` to name D309.
  Verify: all valid.
