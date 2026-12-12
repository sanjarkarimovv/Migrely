# Design

## Context

- `ReportCalculator` (features/report/domain) already computes the period's migraine dates (`touched`, in each attack's
  zone, with `now` ending one in progress) and its acute-intake dates (`dateOf`, in the intake's zone). `monthsOfPeriod`
  lists the calendar months the period touches, oldest first.
- `ReportDocumentMapper` builds the PDF from generic blocks (`Title`, `Heading`, `Paragraph`, `Facts`, `Table`,
  `HeatMap`). `Table` repeats its header on every page, and only a table with a `shortenedNote` is ever shortened
  (`ReportFitting.fittedBlocks`).
- The existing strings, already reviewed in 6 languages, are `pdf_migraine_days` ("Migraine days"),
  `pdf_medication_days` ("Days with attack medication") and `pdf_legend_nothing` ("Nothing logged").
  `ReportDateTimeFormatter.formatMonth` names the heat map's months.

## Decisions

### D1. Domain: one row per month, from the same sets as the summary
- Add `data class ReportMonthRowDomainModel(val month: YearMonth, val daysInReport: Int, val counts:
  ReportMonthCountsDomainModel)`.
- `ReportMonthCountsDomainModel` is a sealed type with `NothingLogged` and `Counted(migraineDays, medicationDays)`.
- `ReportDomainModel` gets `monthRows: List<ReportMonthRowDomainModel>`, which is empty when the period touches one
  month.
- `ReportCalculator.monthRows(records)` groups the very sets `summary` builds: `migraineDates` and `medicationDates`,
  both already limited to the period. Building the sets once and sharing them keeps the invariant "rows add up to the
  totals" true by construction.
- "Nothing logged" for a month means:
  - no attack date of the period in it;
  - no intake of any kind dated in it within the period;
  - no pain-free date of the period in it.
- That is the per-month form of `anythingLogged` (D81). Period marks are not in `ReportRecordsDomainModel` and are not
  needed.
- `daysInReport` is the number of the month's dates inside `dates.from..dates.to`.

### D2. Data: one heading and one table, no shortening
- `summary(report)` is followed, only when `monthRows` is not empty, by:
  - `Heading(pdf_heading_months)`;
  - `Table(columns = [Month 1.2f, Days in this report 1f, Migraine days 1f, Days with attack medication 1.4f], rows)`.
- The table has no `shortenedNote`, so `fittedBlocks` never shortens it. The weights are ux's (M1 in
  `docs/ux/t103-month-table.md`): every header and cell fits one line in all 6 languages on A4 and Letter, with at least
  11% to spare.
- The cells are:
  - a whole month: `formatMonth(month, locale)`, the same as the heat map title;
  - a month in part (the period starts after its first day or ends before its last): `formatMonthPart(from, to, locale)`,
    a new function in `ReportDateTimeFormatter`, injected like `bestDateTimePattern` because the data module is JVM.
    The app passes `android.icu.text.DateIntervalFormat.getInstance("yMMMMd", locale)` (API 24+). The interval is
    built from the two dates at midnight UTC and formatted in UTC, never the phone's zone. One day gives one date.
    Then `letters` (Uzbek), then the no-break step: every U+0020 and U+2009 becomes U+00A0 and every "-" becomes
    U+2011, so `columnWidths` treats the range as one word and it never wraps (ux M2);
  - the counts: `NumberFormat.getIntegerInstance(locale)`;
  - an empty month: `NothingLogged` puts `text(LegendNothing)` in both count cells.
- `ReportText` gets `HeadingMonths`, `ColumnMonth` and `ColumnDaysInReport`. The two count headers map to the existing
  `MigraineDays` and `MedicationDays` keys, and the empty-month cell to `LegendNothing`.

#### D2 amendment (2026-12-12, device walk): a heading keeps its next piece
D2 planned no change to the page layout. The walk showed that was not true for one report: with the 12-month table
(13 rows) on page 1, the "Calendar" heading was left alone at the foot of the page, its row of months on page 2.
- Before: a heading kept only `HEADING_KEEP` (72 pt) free below it, which a row of months is taller than.
- Now (06ffdb47, `ReportPageLayout.keptBelow`): a heading keeps below it whichever is taller, 72 pt or the whole of the
  next piece. If that does not fit on the page, the heading moves to the next page with it. A piece taller than a page
  still starts a new page once (`current.isNotEmpty()` guard), so nothing loops.
- Scope: this is in the shared layout, so it applies to every heading in every report, not only to "Month by month"
  or "Calendar". A report that had a heading near a page's foot can now break one line earlier than 1.8.0 did. It
  never drops or reorders anything.
- Evidence: the instrumented test `givenRoomForAHeadingButNotItsCalendarRow_whenWritten_thenTheHeadingGoesOverWithIt`
  (red before the change, green after; `datasource/implementation` 156/156 on API 36), and QA's 12-12 12-month report
  (`migrely-work/qa-t103/pdfs/r8-en-12m.pdf`: page 1 ends with the table, page 2 starts with "Calendar"). The walk's
  before and after pages are `migrely-work/t103/shots/pdf-en-12m-24m-pages.png` and `pdf-en-12m-fixed-pages.png`.
- Not checked: a heading that precedes another tall piece (a long migraines table) near a page's foot has the same
  rule, but no walked report shows it.

### D3. Rejected
- Whole calendar months counted from every record, as the chronic fact does. That puts outside data in a table the
  person bounded by a period. It would also break "the rows add up to the totals", and with it the doctor's check. The
  "Days in this report" column makes a partial month plain instead (EC-REP-34).
- A bar chart. It needs a new renderer block and fitting work, and bars invite a "better or worse" reading.
- A change column or a percentage. That is an efficacy reading, and it is the doctor's to make.
- A "treatment started" marker. See proposal Out of scope and D315 (6).
- Reversed (2026-12-12): the first plan rejected a date range in the Month cell for a partial month. medical-reviewer
  D4 FIX requires it: a reader going down the column took a partial month's low count for a fall. The range is read
  before the count, and the "Days in this report" column stays to confirm it. The words "so far" or "in progress"
  are not added: they would be new strings, and the range's end date already says where the month stops.

### D4. Fitting and size
- At most 25 rows (a 24-month custom range touches at most 25 months). With 7 summary facts this may move the table onto
  page 2. That is accepted: its header repeats there.
- The fitting test for 900 attacks with notes over 24 months must still end at 50 pages or fewer.

### D5. Test strategy
What covers each case, as built. "By construction" means the code path is shared, so no separate test can differ.
- JVM `ReportCalculatorMonthRowsTest` (19 tests; the older `ReportCalculatorTest` is the summary's) names a test for:
  - EC-REP-26: a period inside one month gives no rows;
  - EC-REP-27: the three-month days (19, 31, 30, 11), and October whole equals History's October;
  - EC-REP-28: across the month change, began before the period, in progress, all-day, and the seeded random rounds
    that check "rows add up to the totals";
  - EC-REP-29: nothing logged, pain-free or preventive only (0 and 0), attack medication only (0 and 2);
  - EC-REP-30: an intake in New York near midnight, two intakes on the Berlin clock-change day, preventives with a
    "Not sure" acute;
  - EC-REP-33: a sharp change gives only the counts;
  - EC-REP-34: 16 migraine days in the month, 6 in the period.
  A period mark alone is "nothing logged" by construction: marks are not in `ReportRecordsDomainModel` (D1).
- JVM `ReportDocumentMapperTest`: block order, no table for a single month, "Nothing logged" cells, no
  `shortenedNote`, de and fr integers, which rows get a range (EC-REP-38).
- Robolectric `ReportPdfLanguagesTest` and `ReportPdfGlyphsTest`: the three keys and each range per language, U+00A0
  and U+2011 (EC-REP-32, EC-REP-38).
- Instrumented `ReportDocumentDataSourceImplTest` and `ReportLanguagesFittingTest`: 24 months with 900 attacks and
  notes, at most 50 pages, 25 rows kept (EC-REP-31); every cell one line in 6 languages on A4 and Letter (EC-REP-32);
  the orphan-heading test (D2 amendment). `ReportMonthPartIcuTest`: real ICU on API 36 and API 26 (EC-REP-38).
- Covered by no test of its own, and why:
  - EC-REP-35 (free user, Premium restored): no Premium or paywall code is in the diff. QA's 12-12 walk compared a free
    user on 1.8.0 and on 707f0879 (`migrely-work/qa-t103/shots/free-180-doctor-report.png`, `free-707f-doctor-report.png`).
    "Premium restored on a new phone" was not walked: it is covered only by the report path being unchanged.
  - EC-REP-36 (a migraine deleted; edit, restore, import): `CreateReportUseCase` reads the stored records when "Create
    report" is tapped, and `monthRows` and `summary` use the same records and calculator
    (`CreateReportUseCase.kt:44-51`), so a deleted migraine cannot be in one and not the other. The exclusion of a
    migraine being deleted is D83's, as before. QA's 12-12 walk deleted a migraine after a report and made a second
    one: October went from 4 to 3 migraine days (`r8-en-3m.pdf`, `r8-en-3m-after-delete.pdf`). Edit, backup restore
    and import were not walked: they reach the report by the same read.
  - EC-REP-37 (update from 1.8.0): no migration exists in the diff (Room stays 7). QA's 12-12 walk updated 1.8.0 with a
    report in the cache and made a new one with the table (`qa-t103/logs/cache-180.txt`, `pdfs/v180-en-3m.pdf`, which
    has no table). The evidence folder holds the cached file's checksum from before the update, not one from after, so
    "the old file is unchanged" rests on QA's verdict and on no code touching the cache.
- 200% font on the phone (EC-REP-32): the walk's two pixel-identical renders (`t103/font200.txt`, `landscape.txt`).
- Negative control: a build that counts whole months, or drops the period filter from `monthRows`, turns the invariant
  test red (3 of 19, task 1.1); a build without the no-break step turns the 3 `formatMonthPart` tests red (task 2.2).

## Risks

- A doctor reads a partial month's low count as a good month. The Month cell's date range (medical D4) and the "Days in
  this report" column are the mitigation.
- Android's ICU on API 26 may space or order a range differently from ICU4J 78. The no-break step keeps any form on
  one line; the spec's exact strings are checked on API 36.
- Translations: 3 keys × 5 languages. If any one fails review, the change waits a week (D315 (10)).
