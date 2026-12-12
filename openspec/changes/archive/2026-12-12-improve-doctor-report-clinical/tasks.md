# Tasks

- BRD: D315, EC-REP-26 to EC-REP-38.
- Gate: `./gradlew assembleDebug test ktlintCheck detekt lint`.
- Evidence goes in `migrely-work/t103/` (the brief's folder; this line first named `pdf-clinical-t103/`).
- UX: `docs/ux/t103-month-table.md` (M1 weights, M2 partial-month range, M3 "Nothing logged", §4 tests).
- Strings: medical PASS 2026-12-12 (med-wave1b), all 6 languages.

## 0. Review before code

- [x] 0.1 ux-designer writes `docs/ux/t103-month-table.md`. It covers the column weights, how a partial month row
  reads, the final English for the 3 new keys, and the check that "Nothing logged" reads right in a count cell.
  Verify: the file exists on this branch.
  Done: 631c94d2.
- [x] 0.2 medical-reviewer PASS on the 3 new keys, the 3 reused keys in their new place, the no-trend rule (D315 (5))
  and the partial-month range (D4).
  Done: English D1–D3 PASS, D4 FIX (2026-12-12). medical PASS 2026-12-12 (med-wave1b): the 5 translations of ux §2
  (de, es, pt-BR, fr, uz) and the M2 range, which resolves D4. Relayed by main.

## 1. Domain

- [x] 1.1 Add `ReportMonthRowDomainModel`, `ReportMonthCountsDomainModel` and `ReportDomainModel.monthRows`. Each row
  carries the period's dates clipped to its month: the `from` and `to` that `daysInReport` counts.
  `ReportCalculator.monthRows` shares the summary's date sets (design D1). Tests:
  - every counting scenario of the spec;
  - the totals invariant on seeded random records;
  - no rows for a single month.
  Verify: `./gradlew :features:report:domain:test` green, and a mutation that counts whole months turns it red.
  Done: `ReportCalculatorMonthRowsTest` 19/19 green (200 seeded random rounds for the invariant). The row keeps
  `dates` and derives `daysInReport` and `isWholeMonth`. Mutation (rows count every record's migraine dates, not the
  period's): 3 of 19 red (invariant, EC-REP-34, began-before), then reverted.
- [x] 1.2 `CreateReportUseCase` fills `monthRows`. Verify: its test asserts rows for a 3-month period.

## 2. Data

- [x] 2.1 Add the `ReportText` keys `HeadingMonths`, `ColumnMonth` and `ColumnDaysInReport`. `ReportDocumentMapper` adds
  the heading and `Table([Month 1.2f, Days in this report 1f, Migraine days 1f, Days with attack medication 1.4f])`
  after the summary. The table has no `shortenedNote`. Empty months get "Nothing logged" in both count cells.
  JVM tests:
  - block order;
  - the single-month case;
  - empty months;
  - integer formatting in de and fr.
  Verify: `./gradlew :features:report:data:test` green.
  Done: 6 new `ReportDocumentMapperTest` cases (order, weights and no `shortenedNote`, rows with ranges and "Nothing
  logged", one day each, single month, de and fr integers), red before the mapper change, green after.
- [x] 2.2 Add `ReportDateTimeFormatter.formatMonthPart(from, to, locale)`, injected as a function the way
  `bestDateTimePattern` is (design D2). The steps are: format in UTC, then `letters`, then the no-break step
  (U+0020 and U+2009 become U+00A0, "-" becomes U+2011). The app passes
  `DateIntervalFormat.getInstance("yMMMMd", locale)`. JVM tests with a fake formatter:
  - a range for the first, the last and the current month, and a single day; assert on the dates passed to the
    formatter, never on hard-coded spacing;
  - none for whole months;
  - no U+0020, U+2009 or "-" left in a range cell.
  Verify: `./gradlew :features:report:data:test` green, and a build without the no-break step turns the last test red.
  Done: data 49/49. Which rows get a range is asserted in the mapper test with a recording fake. Negative control: the
  no-break step removed turns the 3 `formatMonthPart` tests red (49 run, 3 failed), then restored. The app passes
  `DateIntervalFormat.getInstance("yMMMMd", locale)` with `TimeZone.GMT_ZONE` (`ReportModule.monthDaysInterval`).

## 3. Strings

- [x] 3.1 Add `pdf_heading_months`, `pdf_col_month` and `pdf_col_days_in_report` from ux §2 to `features/report/ui`
  `values`, `-de`, `-es`, `-pt`, `-fr` and `-uz` (Uzbek in the new alphabet, D312). Map them in
  `app/.../ResourceReportStrings.kt`. Verify: the gate's translation check passes, and removing one `-uz` key turns it
  red.
  Done: the ux §2 text in all 6 files. Robolectric `ReportPdfLanguagesTest` asserts them per language, the German count
  headers (EC-REP-32), and each range equal to ICU's interval after `UzbekLetters` and the no-break step. Negative
  control: `pdf_col_month` removed from `values-uz` turns that test red and `:features:report:ui:lintDebug` fails with
  `MissingTranslation`; restored.

## 4. Layout checks (instrumented)

- [x] 4.1 Real ICU on API 36: the en-GB, de and uz cells of the scenarios in "A month in part names its dates" equal
  `DateIntervalFormat` output for those dates after `letters` and the no-break step (no hard-coded spacing). Record
  what API 26 gives. Verify: the test is green on emulator-5570, and the API 26 strings are saved in the evidence
  folder.
  Done: `app/src/androidTest/.../ReportMonthPartIcuTest` 2/2 green on emulator-5570 API 36, run with `am instrument`
  on the installed APKs (not `:app:connectedDebugAndroidTest`, which uninstalls the app). API 36 strings for 7
  locales, with code points: `migrely-work/t103/icu-api36.txt`. API 36 en-GB writes "12–30 September 2026" with no
  space around the dash, unlike ICU4J 78's thin spaces; the test compares with the device's interval, so it holds.
  API 26 (Migrely_API_26 on port 5570): 2/2 green, `icu-api26.txt`. API 26 en-GB has no-break spaces around the
  dash ("12 – 30 September 2026"); de, es, pt-BR, fr and uz match API 36.
- [x] 4.2 Extend `ReportLanguagesFittingTest` with every month-table cell, ranges included, in 6 languages on A4 and
  Letter. Each cell is one line, and no line ends inside a word. Record the header line count; ux expects 1.
  - Negative control: a build without the no-break step breaks the uz range.
- [x] 4.3 Extend `ReportPdfGlyphsTest` with one range cell per language, so U+00A0 and U+2011 are checked.
- [x] 4.4 Extend `ReportDocumentDataSourceImplTest` with 24 months, 900 attacks and notes: 50 pages or fewer, and the
  month table whole.
  Verify for 4.2–4.4: `ANDROID_SERIAL=emulator-5570 ./gradlew :datasource:implementation:connectedDebugAndroidTest`
  green for those classes.
  Done: `:datasource:implementation:connectedDebugAndroidTest` 155/155 green on API 36. Header line counts: 1 for
  every header, 6 languages, A4 and Letter (`migrely-work/t103/fitting-api36.txt`). Negative control is in the test
  itself: the Uzbek range ICU gives breaks in a narrow column, the no-break one stays one line. 4.3 is the Robolectric
  `ReportPdfGlyphsTest` (4/4): one range cell per language through the app's formatter, U+00A0 and U+2011 found.
  4.4: 24 months, 900 migraines with notes: at most 50 pages, the month table keeps its 25 rows (by identity after
  `fittedBlocks`), migraines and notes shortened with their two notes.
  After the walk fix (5.2): 156/156, with the new orphan-heading test. `:designsystem:connectedDebugAndroidTest`:
  77 run, 7 skipped, 1 failed: `MonthSkyCalendarTest.leadingEmptyDaysPushTheFirstDayToItsWeekday` (day 1 and day 4
  tops differ by 3 dp). It fails the same at font 100% and with the display override reset; the diff does not touch
  `designsystem`, so it is not this change's. Reported to main.

## 5. Verify

- [x] 5.1 Run the gate. Verify: `./gradlew assembleDebug test ktlintCheck detekt lint` exits 0, with the log saved.
  Done: `nice -n 19 ./gradlew --max-workers=2 assembleDebug test ktlintCheck detekt lint` exit 0, BUILD SUCCESSFUL
  (`migrely-work/t103/gate-1.log`); 4731 JVM tests, 0 failures (report domain 57, data 49, app 510).
- [x] 5.2 Device walk on emulator-5570 (API 36), plus one report on API 26. Make:
  - 3-month reports in en, de and uz, viewed at 100% zoom;
  - one report from 25 Nov to 5 Dec;
  - 12- and 24-month custom ranges;
  - page 1 printed to PDF in greyscale.
  Check the rows against History's month summaries and the summary totals. Look at the spacing between the summary,
  the "Month by month" heading and the calendar (ux §5).
  Verify: the PDFs and a notes file are in the evidence folder.
  Done: `migrely-work/t103/walk-notes.md` (14 rows), PDFs in `pdfs/`, renders in `shots/`. 3 months in en, de and
  uz; 25 Nov to 5 Dec in en, de and uz; one day each; one month; 12 and 24 months; rows equal History's October and
  September; rows add up to the totals in 5 PDFs; 200% font and landscape give pixel-identical pages; greyscale
  render. Found and fixed: the 12-month report left "Calendar" alone at the foot of page 1 (ux §5's worry). A heading
  now keeps 72 pt or the whole of what follows, whichever is taller (`ReportPageLayout.keptBelow`, 06ffdb47), with an
  instrumented test that was red before. Not walked: TalkBack, rotation and process death (the report screen is
  unchanged), paywall and restore (no billing code in the diff), a real printer, and the 1.8.0 cached file.
  The migraine in progress was a forced state: attack mode hides History, so the walk set the end to NULL in the
  database with the report screen open.
- [x] 5.3 `:app:checkReleasePermissions` passes, unchanged. Verify: the command exits 0.
  Done: BUILD SUCCESSFUL (`migrely-work/t103/permissions.log`). No manifest or dependency change in the diff.
- [x] 5.4 code-reviewer, then qa-engineer on the diff (time-boxed, handbook §1a). Verify: the review and the Go/No-Go
  record are linked in the PR.
  Done: code-reviewer 2026-12-12: MERGE, 4 nits (none blocking), two folded in by the docs commit, two left as nits.
  QA 2026-12-12: GO on 707f0879, evidence `migrely-work/qa-t103/` (1.8.0 update with a report in the cache, a migraine
  deleted after a report, free user on 1.8.0 and 707f0879, rows against History, EN/DE/UZ strings). One failing test,
  `MonthSkyCalendarTest.leadingEmptyDaysPushTheFirstDayToItsWeekday`, fails the same on `develop` f10d8705
  (2 runs each, same numbers), and `git diff f10d8705 707f0879 -- designsystem` is empty: issue #277, S4, not caused by
  this change (`migrely-work/qa-t103/logs/c277.md`).

## 6. Docs

- [x] 6.1 Archive the change into `openspec/specs/doctor-report`, and mark BRD §13 row 75 as done. Verify:
  `openspec validate --strict` passes after the archive.
  Done: archived as `2026-12-12-improve-doctor-report-clinical` (8 requirements added to `doctor-report`, Purpose
  updated); `openspec validate --all --strict` 32 passed, 0 failed; BRD §13 row 75 marked archived.
