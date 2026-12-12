# 1.9.0: "Month by month" table in the doctor report (T103)

Change `improve-doctor-report-clinical` (D315, EC-REP-26 to EC-REP-37), task 0.1. Base
`feature/improve-doctor-report-clinical` a917f924. Date 2026-12-12. Author `ux-designer`. No device was used: every
width below is measured from Roboto's own metrics, and every date range from ICU4J 78, not from a rendered PDF.

Read: the change's proposal, design and spec; BRD D315; `170-pdf-strings.md`; `180-uzbek.md`;
`ReportPageLayout.kt` (sizes, padding, `columnWidths`); `ReportDateTimeFormatter.kt`; the reused strings in
`features/report/ui/values*`; medical-reviewer's verdict of 2026-12-12 (D1 to D3 PASS, D4 FIX), relayed by main.

**Who the table is for.** A neurologist or GP with ten minutes, or a payer's reviewer filling in a CGRP form, who needs
"migraine days in October" and "medication days in October" without counting squares. They read the page on paper,
often a greyscale print or a fax, and they read down a column. The person with migraine never reads this table during
an attack; they hand it over.

## 1. Decisions

**M1. Column weights: Month 1.2, Days in this report 1, Migraine days 1, Days with attack medication 1.4, on A4 and
Letter alike.** This replaces design D2's starting point of 1.6 / 1 / 1 / 1.4.

| Paper | Content width | Month | Days in this report | Migraine days | Days with attack medication |
|---|---|---|---|---|---|
| A4 | 515 pt | 134 pt | 112 pt | 112 pt | 157 pt |
| Letter | 532 pt | 139 pt | 116 pt | 116 pt | 162 pt |

Why:
- **Every header and every cell is one line in all six languages on both papers**, with at least 11% to spare. That
  includes the partial-month date range of M2. The tightest fits on A4:

  | Text | Width | Usable | Spare |
  |---|---|---|---|
  | es header "Días con medicación para las crisis" | 134.6 pt | 151 pt | 11% |
  | es range "12–30 de septiembre de 2026" | 113.5 pt | 128 pt | 12% |
  | pt-BR range "12 – 30 de setembro de 2026" | 111.2 pt | 128 pt | 13% |
  | de header "Tage in diesem Bericht" | 88.0 pt | 106 pt | 17% |
  | uz cell "Heç narsa yozilmagan" | 83.8 pt | 106 pt | 21% |

- With the starting 1.6 / 1 / 1 / 1.4 the Spanish medication header had 2.5% to spare, so a phone whose default font
  is slightly wider than Roboto would wrap it. With 1 / 1 / 1 / 1.4 the Spanish and Portuguese ranges had 0% to spare.
- **The three number columns are equal**, so the counts fall on an even rhythm. The medication column is last and
  widest because its header is the longest in every language.

**Method.** The renderer's sizes: `headerCellPaint` is Roboto Bold 8.5 pt, `cellPaint` is Roboto Regular 8.5 pt, and
cells have 3 pt padding on each side. The fonts are Roboto from SDK android-29. The method reproduces the 1.7.0
on-device figures ("A beaucoup ou totalement aidé" 119.0 pt, "totalement" 41.5 pt). The scripts and their output are
in `migrely-work/ux-t103/`: `fit.py` and `fit-output.txt` for the headers, `fit2.py` and `fit2-output.txt` for the
ranges, and `icu/R.java` and `icu/out.txt` for the ICU ranges.
- Negative control: weights of 4 / 1 / 1 / 1 give two- and three-line headers in `fit-output.txt`.
- At 1 / 1 / 1 / 1.4, `fit2-output.txt` shows the Spanish range filling its column with 0% to spare.

| Language | Days in this report | Migraine days | Days with attack medication | "Nothing logged" | Longest full month | Longest range |
|---|---|---|---|---|---|---|
| en | 69.6 | 53.9 | 107.7 | 57.8 | 62.4 | 95.1 (en-US) |
| de | 88.0 | 48.5 | 96.7 | 51.1 | 62.4 | 93.7 |
| es | 78.9 | 66.5 | **134.6** | 53.4 | 75.9 | **113.5** |
| pt-BR | 74.5 | 78.9 | 129.9 | 53.4 | 67.6 | 111.2 |
| fr | 83.7 | 69.2 | 116.1 | 46.9 | 62.4 | 88.6 |
| uz | 72.5 | 57.6 | 125.9 | **83.8** | 52.2 | 82.8 |

All widths are in pt.

**How a header wraps, if it ever does.** A phone's default font can be wider than Roboto, because some makers ship
their own.
- A header then wraps at a space, never inside a word. `columnWidths` already makes each column at least as wide as
  its widest word; the widest header word in this table is German "Akutmedikation" at 60.7 pt.
- The header row takes the height of its tallest cell.
- When the table crosses a page, the header repeats at the top of the next page.
- A wrapped header is acceptable. A broken word is not.

**M2. A month the report covers only in part names the dates it covers in its Month cell (medical D4 FIX).**

Example: a 3-month report made on 11 December 2026 in en-GB, with a migraine in progress:

```
Month by month
Month                    Days in this report   Migraine days    Days with attack medication
12–30 September 2026     19                    4                3
October 2026             31                    9                7
November 2026            30                    Nothing logged   Nothing logged
1–11 December 2026       11                    2                2
```

Why a range, and why this form:
- **Why.** A reader going down the Migraine days column saw "4" for September and "2" for December next to 9. In a
  CGRP continuation check, that reads as a fall. The range sits in the first cell of the row, so it is read before
  the count, and the "Days in this report" column then confirms it.
- **The form tells the two kinds of row apart.** A full month stays "October 2026", the calendar's title. A partial
  month starts with its days. No style, shading or mark is needed (D315 (5)), and none is added.
- **Which months get a range.** A month gets a range when the period starts after its first day or ends before its
  last day. That covers the first month, the last month and the current month when the report ends today. There is no
  other case: a period is one unbroken run of days.
- **The current month, with a migraine in progress.** The range ends on the report's last day, which is today:
  "1–11 December 2026". The end date is printed, so nobody can take the row for the whole of December. The words "so
  far" or "in progress" are not added: they would be new health-adjacent strings, and the period line at the top
  already says when the report was made. The in-progress migraine counts today as a migraine day (EC-REP-28), and the
  range includes today, so the row is consistent with itself.
- **A single day.** When only one day of a month is in the period, ICU prints one date, not a range: "1 December 2026",
  "1. Dezember 2026", "1-dekabr, 2026". That is right as it is.
- **One month, one year.** A range is always inside one calendar month, so it never needs a second month name or
  year.

**The form in each language.** These are the strings ICU4J 78 gives for the skeleton `yMMMMd` with the interval
formatter. The spaces around the en dash are U+2009 in ICU 78.

| Locale | Partial month | Single day | Full month (unchanged) |
|---|---|---|---|
| en-GB | 12 – 30 September 2026 | 1 December 2026 | September 2026 |
| en-US | September 12 – 30, 2026 | December 1, 2026 | September 2026 |
| de | 12.–30. September 2026 | 1. Dezember 2026 | September 2026 |
| es | 12–30 de septiembre de 2026 | 1 de diciembre de 2026 | Septiembre de 2026 |
| pt-BR | 12 – 30 de setembro de 2026 | 1 de dezembro de 2026 | Setembro de 2026 |
| fr | 12–30 septembre 2026 | 1 décembre 2026 | Septembre 2026 |
| uz | 12 – 30-sentabr, 2026 | 1-dekabr, 2026 | Sentabr, 2026 |

Notes on the table:
- The month name inside a range keeps the language's own case: lower case in es, pt, fr and uz, as in running text.
- The full-month title keeps its capital, as `formatMonth` already does.
- The Uzbek text goes through `letters`, like every other report date. These month names need no change in the new
  alphabet.

**Why the full month name and not the report's short date.** Elsewhere the report writes dates as `yMMMd` ("12 Sept
2026"). The Month column names months in full, so its ranges do too: the column then reads as one list of months.
"20–30 September 2026" is the form medical asked for.

**Wrapping: never.** A range is printed on one line, as one unbreakable unit:
- Every U+0020 and U+2009 in the range becomes U+00A0 (no-break space).
- Every "-" becomes U+2011 (non-breaking hyphen). Only Uzbek has one, in "30-sentabr".
- Roboto has both glyphs (cmap checked).
- `WORD_BREAK` then sees the whole range as one word, so `columnWidths` widens the Month column to fit it even on a
  wider phone font. This is the renderer's existing guarantee, and it needs no layout change.
- Without this, Android may break after the en dash or after the Uzbek hyphen ("12 – 30-" / "sentabr, 2026"). That
  separates the days from their month, which is the very misreading we are fixing.
- U+2060, which the app uses for Uzbek dates on screen, is not used here: Roboto has no glyph for it, and
  `ReportPdfGlyphsTest` would flag it.

**M3. "Nothing logged" in a count cell reads right. Keep it, in both count cells (medical D2 PASS).**
- Read across, the row says "November 2026, 30 days in this report, migraine days: nothing logged". That is the true
  statement: the diary has no record, which is not the same as no migraine (D315 (4)).
- Both count cells carry it. One blank cell would look like a printing fault, and a dash would need a legend.
- It is the calendar legend's own string, so the reader meets the same words twice on page 1 with the same meaning.
- A partial month with nothing logged reads "12–30 September 2026, 19, Nothing logged, Nothing logged".

**M4. Cells are left-aligned, as in every other table.** Right-aligned numbers would line up their units, but the
renderer has no column alignment, and the counts only run from 0 to 31. Not worth a renderer change in this release.

**M5. Print and greyscale.**
- The table is black text on white, with the existing 0.5 pt light grey rule under each row.
- It uses no colour and no fill, so greyscale printing, photocopying and faxing lose nothing. The text contrast is
  21:1.
- The rules keep a reader on the row. If a printer drops them, the rows are still about 16 pt apart and read as
  lines.
- The table has no shading, arrows or marks, so nothing in it can read as better or worse (D315 (5)).

## 2. Copy

The English is final and unchanged from the spec. Medical passed the three keys (D1); the date range adds no string.

| Key | en | de | es | pt-BR | fr | uz | Rev |
|---|---|---|---|---|---|---|---|
| `pdf_heading_months` | Month by month | Monat für Monat | Mes a mes | Mês a mês | Mois par mois | Oyma-oy | M |
| `pdf_col_month` | Month | Monat | Mes | Mês | Mois | Oy | |
| `pdf_col_days_in_report` | Days in this report | Tage in diesem Bericht | Días en este informe | Dias neste relatório | Jours dans ce rapport | Hisobotdagi kunlar | M |

Reused in the new place, unchanged: `pdf_migraine_days`, `pdf_medication_days` and `pdf_legend_nothing` (medical D2
PASS).

Notes:
- **"Days in this report" names the report, not a "period".** In every app language "period" also means
  menstruation, and the trigger list uses it that way. "Bericht", "informe", "relatório", "rapport" and "hisobot" are
  the words each language's `pdf_title` already uses.
- **"Month by month" describes the layout, not a trend.** No language version uses a word such as de "Verlauf" or fr
  "évolution", which would suggest change over time.
- **Uzbek "Oyma-oy"** is the standard hyphenated form. The heading has the whole content width, so it never breaks at
  the hyphen.
- **Uzbek "Hisobotdagi kunlar"** drops "this" (şu): there is only one report on the page.

**Medical review:**
- English: D1 (the three keys), D2 ("Nothing logged") and D3 (no trend) PASS. D4 FIX, designed in M2. Verdict of
  2026-12-12, relayed by main.
- The five translations in the table above still need medical's pass. Record it here.

## 3. For the product manager (spec text to add; ux does not edit `openspec/`)

Add to `specs/doctor-report/spec.md`, after "Month rows count like the summary":

```
### Requirement: A month in part names its dates
When the period covers a calendar month only in part, that row's Month cell SHALL name the dates it covers, from the
period's first day in that month to its last, in the report's language and locale, with the month written in full, as
one line that never breaks: for example "20–30 September 2026". A single day SHALL be written as one date. A month the
period covers whole SHALL keep the month's title, as over the calendar. The "Days in this report" column SHALL stay
(BRD D315 (3), medical-reviewer D4).

#### Scenario: The first and the current month
- **WHEN** a 3-month report is made on 11 December 2026 in English (United Kingdom), covering 12 September to
  11 December, with a migraine in progress
- **THEN** the Month cells read "12 – 30 September 2026", "October 2026", "November 2026" and "1 – 11 December 2026"
- **AND** the December row counts today as a migraine day

#### Scenario: One day of a month
- **WHEN** the period is 30 November to 1 December 2026
- **THEN** the rows read "30 November 2026" and "1 December 2026", each with 1 day in this report

#### Scenario: German and Uzbek
- **WHEN** a report covering 12 September to 11 December 2026 is made in German, and again in Uzbek
- **THEN** the first row reads "12.–30. September 2026" in German and "12 – 30-sentabr, 2026" in Uzbek, each on one
  line on A4 and on Letter, with no break after the dash or the hyphen
```

The spaces around the dash in the en-GB and Uzbek examples are the ones ICU gives, U+2009, which the cell turns into
U+00A0. The PM may write them as plain spaces in the spec; the tests compare against the formatter.

Also change design D3 ("Rejected"): its bullet that rejects a date range in the Month cell is reversed by medical D4.
Design D2's weights become 1.2 / 1 / 1 / 1.4.

## 4. For the engineer

- `Table(columns = [Month 1.2f, Days in this report 1f, Migraine days 1f, Days with attack medication 1.4f])`. Rows
  stay plain strings: no new block, style or alignment.
- **The range formatter.**
  - Add `formatMonthPart(from: LocalDate, to: LocalDate, locale: Locale)` to `ReportDateTimeFormatter`.
  - Inject it as a function, the way `bestDateTimePattern` is injected, because the data module is JVM.
  - The app passes `android.icu.text.DateIntervalFormat.getInstance("yMMMMd", locale)`, available from API 24.
  - Build the interval from the two dates at midnight in UTC, and format with a UTC `TimeZone`. Never use the
    phone's zone: a zone west of UTC would shift both dates back a day.
  - Then apply `letters`, then the no-break step of M2.
- **When to use it.** Use the range when `from` is after the month's first day, or `to` is before its last day.
  Otherwise use `formatMonth`. `from` and `to` are the period's dates clipped to the month, the same days that
  `daysInReport` counts.
- **Tests.**
  - JVM, with a fake formatter: which rows get a range (first, last, current, single day, none for full months).
  - JVM: the no-break step, which leaves no U+0020, U+2009 or "-" in a range cell.
  - Instrumented, with the real ICU: the en-GB, de and uz strings of the scenarios above on API 36. Record what API 26
    gives; older ICU may use plain spaces or no spaces around the dash, and either is fine once made no-break.
  - `ReportLanguagesFittingTest`, per language and paper: every month-table cell, ranges included, is one line, and
    no line ends inside a word. Headers may be two lines; record the actual count, I expect one.
  - `ReportPdfGlyphsTest`: add a range cell from each language, so U+00A0 and U+2011 are checked for glyphs.
- **Walk evidence I need to see:**
  - the en, de and uz 3-month PDFs at 100% zoom;
  - one 25 Nov to 5 Dec report;
  - one page 1 printed, or printed to PDF in greyscale.

## 5. What I could not judge without seeing it

- **The rendered page.** The spacing between the summary facts, the "Month by month" heading and the calendar. Also
  whether a 12-month table pushes the calendar's heading to the bottom of page 1 with no grid under it; the existing
  72 pt keep-with-next should prevent that.
- **Android's ICU on API 26 and 36.** My strings come from ICU4J 78 on the Mac. Android 8's older ICU may space or
  order a range differently, and the uz data may differ. The no-break step makes any of them safe, but the exact text
  in the scenarios must come from the device.
- **A phone whose default font is not Roboto.** My widths are Roboto's. The renderer protects words either way.
- **Print quality.** How a real fax or a cheap laser printer treats the 0.5 pt light grey rules.
- **Real readers.** Whether doctors read a partial month correctly now. Only real use will tell.
