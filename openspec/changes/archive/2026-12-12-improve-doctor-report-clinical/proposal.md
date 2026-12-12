# Proposal

## Why

T103, Growth wave 1. The report is what people praise most in migraine diaries: 23.3% of 4–5 star reviews in the
2026-12 review study mention the doctor report or export. Doctors and payers ask month by month:
- NICE CG150 asks for a diary of at least 8 weeks.
- ICHD-3 8.2 counts medication days a month over at least 3 months.
- Access to CGRP treatment depends on documented migraine days a month. That holds for NICE TA682 and for insurers'
  forms, at the start and again for continuation.

Today the PDF gives the period's average a month and a heat map, but no count for each month. A doctor who needs
"migraine days in October" counts squares on the calendar. The positioning "a clear record for your doctor: migraine
days and medication days" (strategy §6) needs that number printed.

## What Changes

- **D315:** a "Month by month" table on page 1, after the summary facts and before the calendar. It shows only when the
  period touches two or more calendar months. It has one row per month, oldest first, with four columns:
  - Month;
  - Days in this report;
  - Migraine days;
  - Days with attack medication.
- A month the period covers only in part names its dates in the Month cell, for example "September 12 – 30, 2026" in English, on
  one line (medical-reviewer D4). A whole month keeps its title, "October 2026". No new string: the range comes from
  the platform's date-interval formatter.
- The rows count by the summary's own rules, so they add up to the summary's totals. A full month matches History's
  month summary.
- When a month's days in the period hold nothing at all, its count cells say "Nothing logged" instead of a 0.
- The trend is the rows themselves. There are no arrows, percentages, differences, charts or words like "improved".
- The table is never shortened. The 50-page limit still shortens only the migraines and notes tables.
- New strings: 3 in each of 6 languages. Two column headers and "Nothing logged" reuse PDF strings that are already
  reviewed.

## Out of scope

- **A "treatment started" marker, or any before and after line.**
  - It needs a new stored date: a Room migration, backup and CSV format changes, an Edit medication field and new
    strings in 6 languages.
  - Guessing the start from logged intakes would be wrong, because people do not log every preventive dose.
  - A before and after line reads as an efficacy claim.
  - We revisit it if users ask for it.
- Headache days as distinct from migraine days. The app records migraines only.
- Per-category columns (simple painkiller, triptan, combination). The medications table and the ICHD-3 spans already
  cover these.
- Any change to the summary facts, the chronic fact, the overuse spans, the heat map, CSV, backup, the report screen
  (its "report_about" text too), the paywall, the store listing or the site.
- A chart, a tagged or accessible PDF, or a new layout primitive. The table uses the existing table block.

## Capabilities

### New Capabilities
- None.

### Modified Capabilities
- `doctor-report`: adds "Month by month", "Month rows count like the summary", "A month in part names its dates", "A month with nothing logged",
  "Numbers only between months", "The month table is never shortened", "The month table in every report language" and
  "The month table changes nothing else".

## Impact

- **Code:**
  - `features/report/domain`: `ReportCalculator.monthRows` and a `ReportMonthRowDomainModel` in `ReportDomainModel`.
  - `features/report/data`: `ReportDocumentMapper` adds one `Heading` and one `Table` block, and `ReportStrings` gets
    3 keys.
  - `app`: `ResourceReportStrings` maps the 3 keys.
  - `features/report/ui`: `values*/strings.xml` in 6 languages.
  - No datasource or renderer change.
- **Data:** none. Room stays at 7, the backup and CSV formats are unchanged, and no permission is added.
- **Premium:** unchanged. The PDF stays Premium, and the monthly counts stay free in History.
- **Release:** 1.9.0 (cut ~2026-12-18). It does not hold the cut: anything not merged and walked by then ships the next
  week.
- **BRD:** D315, EC-REP-26 to EC-REP-38, §13 row 75, REP-F2.
- **Reviewers:** `medical-reviewer` for the 3 new keys in 6 languages, the 3 reused strings in their new place and the
  no-trend rule. `ux-designer` for the table layout.
