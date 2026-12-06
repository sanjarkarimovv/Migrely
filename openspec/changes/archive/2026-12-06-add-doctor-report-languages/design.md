# Design

## Context

develop 060afb0d.
- `ReportDocumentMapper` (`features/report/data`) holds about 63 English literals, and `ReportRecordsDomainMapper` about
  29 more (symptoms, triggers, locations).
- `ReportDateTimeFormatter.formatTime` forces English with the phone's region (the 1.5.0 "p. m." fix).
- The PDF draws with `Typeface.DEFAULT` (`ReportPageLayout`), and `ReportFitting` measures the columns.
- The report screen and the paywall show "PDF is in English" lines (`PdfLanguageNoteShownResolver`).
- The app's language comes from `FormattingLocaleResolver` (D195, D304).

## Decisions

### D1. One report locale, resolved once per PDF
- `ReportLocaleResolver(appLocale, phoneLocale, pick)`:
  - with no pick, or a pick equal to the app's language, it gives the app's formatting locale;
  - otherwise it gives `Locale(pick, phoneRegion)` with the phone's `fw` keyword.
- The formatter and the strings take that locale. `formatTime` stops forcing English and uses the report locale with the
  12/24 h setting.
- Where it lives: `app/.../locale/ReportLocaleResolver.kt`, beside `FormattingLocaleResolver`, sharing its `fw` helper
  (`FirstDayOfWeek.kt`). It is plain `java.util.Locale` logic with no Android type, so it stays unit-tested on the JVM,
  but its inputs, the app's formatting locale and the system's own locale, exist only in `:app`, which already owns
  both resolvers (D117, D310). The report modules see only the port: `ReportStringsFactory.create(languageTag)` in
  `features/report/data`, implemented in `:app` by `ResourceReportStringsFactory`, the adapter that calls the resolver
  and reads the resources. Putting it in the report data module would make that module depend on `:app`'s locale
  sources or duplicate them (lead decision 2026-12-06).

### D2. Strings as resources, read through a localized context
- Every fixed PDF text becomes a string resource in `features/report/data` (or `datasource`, wherever it is drawn),
  with plurals for counts.
- The mapper gets a `ReportStrings` port. Its implementation lives in `app` or `datasource` and uses
  `context.createConfigurationContext(config with reportLocale)`.
- The domain stays free of Android. The gate's completeness test covers the new keys in all five languages.
- Typed text passes through untouched.

### D3. The pick
- It is stored in the existing settings file as a language tag, or nothing.
- It is read when the report screen opens, and kept in saved state.
- A failed write keeps it in memory (the D197 style).
- "Delete all data" clears the settings file, so the pick goes with it. Android's backup (Auto Backup and device
  transfer, through the existing `sharedpref` include, like `report_credit_shown`) carries it, and the JSON export
  leaves it out.

### D4. Fitting and glyphs
- `ReportFittingTest` runs the longest real string of each language in each column.
- A new JVM or Robolectric test runs `Paint.hasGlyph` over every character of every PDF string in every language, with
  `Typeface.DEFAULT`.
- A device check on API 26 and API 36 renders the German and French samples.

### D5. Statements
- Both "PDF is in English" lines and `PdfLanguageNoteShownResolver` are removed in this change.
- `report_credit_switch_summary` gets new copy from ux.
- Outside the repo app code: the listings, Play benefits, screenshot captions, data-safety and privacy text, and the
  site follow D309 (8), with their owners, at 100% rollout.

### D6. All or nothing
- The branch merges only after every key in every language has PASS.
- If that is missed by the 1.7.0 cut (2026-12-10 18:00), release/1.7.0 is cut without this change.

## Risks

- **A translation slips.** The cut rule (D6) protects the release.
- **An OEM default font lacks a glyph.** `Typeface.DEFAULT` is the system font, and the test runs on the emulator's.
  The API 26 device render covers the oldest one.
- **A longer German PDF.** The page count may grow. The counts stay right and the 6-page site sample is unaffected,
  because the site sample stays English.
