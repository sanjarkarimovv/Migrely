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
- JVM: `ReportCalculatorTest` covers every EC-REP-26 to EC-REP-36 case, and checks the totals invariant on randomised
  records with a fixed seed.
- JVM: `ReportDocumentMapperTest` covers block order, the absence of the table for a single month, "Nothing logged",
  and that the month table never gets a `shortenedNote`.
- Instrumented: the existing `ReportLanguagesFittingTest` and `ReportDocumentDataSourceImplTest` gain the month table
  in all 6 languages on A4 and Letter. No header breaks inside a word.
- JVM with a fake range formatter: which rows get a range (first, last, current, single day; none for whole months),
  and the no-break step leaves no U+0020, U+2009 or "-" in a range cell.
- Instrumented with the real ICU: the en-GB, de and uz strings of the spec on API 36; record what API 26 gives (spacing
  may differ, and is safe once no-break).
- `ReportLanguagesFittingTest`: every month-table cell, ranges included, is one line; no line ends inside a word;
  record the header line count. `ReportPdfGlyphsTest`: one range cell per language, so U+00A0 and U+2011 are checked.
- Negative control: a build that counts whole months, or drops the period filter from `monthRows`, turns the invariant
  test red; a build without the no-break step breaks the uz range in the fitting test.

## Risks

- A doctor reads a partial month's low count as a good month. The Month cell's date range (medical D4) and the "Days in
  this report" column are the mitigation.
- Android's ICU on API 26 may space or order a range differently from ICU4J 78. The no-break step keeps any form on
  one line; the spec's exact strings are checked on API 36.
- Translations: 3 keys × 5 languages. If any one fails review, the change waits a week (D315 (10)).
