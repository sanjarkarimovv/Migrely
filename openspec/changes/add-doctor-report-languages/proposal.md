# Proposal

## Why

T78 and T96, for release 1.7.0 (versionCode 20, upload 2026-12-12). Migrely's app speaks English, German, Spanish,
Portuguese and French, but the doctor report, which is the Premium feature, is English only. Today the report screen and
the paywall have to warn about this. The owner (2026-12-06) wants growth and a professional translation with no errors.
A doctor may not share the patient's language, so the PDF needs its own language choice.

## What Changes

- **D309:**
  - The PDF is made in a "Report language": by default the app's language, otherwise English, Deutsch, Español,
    Português (Brasil) or Français, picked on the report screen. The pick persists.
  - Every fixed PDF text is translated; typed text stays as typed.
  - Dates, times and numbers follow the report language, with the phone's region, 12/24 h setting and first day of the
    week.
  - Every language is checked for layout and font glyphs.
  - The PDF strings move from the data mappers into string resources, read in the report language.
- The "PDF is in English" lines on the report screen and the paywall are removed. `report_credit_switch_summary` gets
  updated. The "Your data" screen says the CSV stays English.
- The translations come from ux-designer (`docs/ux/170-pdf-strings.md`) under 8 binding medical rules. medical-reviewer
  gives a PASS per key and language, and legal-finance-analyst reads the disclaimers.
- All four languages ship together, or the English PDF stays.

## Out of scope

- Translating the CSV: it stays English (D309 (9), the existing "Exports stay language-neutral").
- Translating the privacy policy page and the share message (D195 (20)).
- Right-to-left languages and any language beyond the five.
- A file name per language.
- The website's English sample PDF.
- Store and site text: aso-seo-specialist changes it at 100% rollout (D309 (8)).
- Calling any translation professional, medically reviewed or doctor-approved (T31 is open).

## Capabilities

### New Capabilities
- None.

### Modified Capabilities
- `doctor-report`: adds "Report language", "The PDF speaks the report language", "Report dates in the report language",
  "Every report language fits" and "The four languages ship together"; removes "The report screen names the PDF's
  language".
- `app-language`: removes "The paywall names the PDF's language".
- `data-backup`: adds "Your data says the CSV is English".

## Impact

- **Code:**
  - `features/report/data`: `ReportDocumentMapper` and `ReportRecordsDomainMapper` read resources; the date and time
    formatting moves to the report locale.
  - `features/report/presentation` and `ui`: the "Report language" control and the stored pick.
  - `datasource` report layout: the fitting tests per language and a glyph test.
  - `app`: a report-language resolver and a localized context.
  - `PdfLanguageNoteShownResolver` and its two strings are removed.
  - `features/backup/ui`: the CSV line.
- **Data:** one device preference, the report language. It is in the settings file and in Android's backup, not in the
  JSON export. No Room change and no permission.
- **Privacy text:** privacy-policy.md ("what Migrely keeps") and data-safety.md line 33 are updated with 1.7.0 (legal
  CHANGE 3).
- **BRD:** D309, D311, EC-REP-14 to EC-REP-25, section 13 row 70. It replaces D195 (4), D304 (11), EC-REP-10, EC-L10N-09
  and EC-L10N-39 for 1.7.0 and later.
