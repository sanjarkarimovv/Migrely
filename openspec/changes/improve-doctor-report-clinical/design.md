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
  - `Table(columns = [Month 1.6f, Days in this report 1f, Migraine days 1f, Days with attack medication 1.4f], rows)`.
- The table has no `shortenedNote`, so `fittedBlocks` never shortens it. The weights are a starting point;
  `ux-designer` sets the final ones against the German and Uzbek headers.
- The cells are:
  - the month: `formatMonth(month, locale)`, the same as the heat map title;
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
- Putting the month into the "Month" cell as a date range for a partial month. A number column scans faster and needs
  no new date-range wording.
- A "treatment started" marker. See proposal Out of scope and D315 (6).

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
- Negative control: a build that counts whole months, or drops the period filter from `monthRows`, turns the invariant
  test red.

## Risks

- A doctor reads a partial month's low count as a good month. The "Days in this report" column is the mitigation, and
  ux may also set the partial rows apart in type. medical-reviewer judges.
- Translations: 3 keys × 5 languages. If any one fails review, the change waits a week (D315 (10)).
