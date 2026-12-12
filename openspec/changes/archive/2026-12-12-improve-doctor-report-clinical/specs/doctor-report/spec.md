## ADDED Requirements

### Requirement: Month by month
When the period touches two or more calendar months, page 1 SHALL show, after the summary facts and before the calendar,
a table headed "Month by month". It SHALL have one row per calendar month the period touches, oldest first. Its columns
SHALL be "Month", "Days in this report", "Migraine days" and "Days with attack medication" (BRD REP-F2, D315 (1), (2)).

#### Scenario: Three months
- **WHEN** a 3-month report is made on 11 December 2026, covering 12 September to 11 December
- **THEN** page 1 shows "Month by month" after the summary, with rows for September, October, November and December
  2026 in that order
- **AND** their "Days in this report" are 19, 31, 30 and 11

#### Scenario: A period inside one month
- **WHEN** the custom range is 3 to 20 November 2026
- **THEN** the report has no "Month by month" table, and the summary is as before (EC-REP-26)

#### Scenario: A short period across two months
- **WHEN** the period is 25 November to 5 December 2026
- **THEN** the table has a November row with 6 days and a December row with 5 days

### Requirement: Month rows count like the summary
Each row SHALL count only its month's days in the period, by the summary's rules:
- a migraine on each date it touches, in the zone it was logged in, up to now while in progress;
- a date with an attack-medication intake, in the zone it was taken, once however many intakes.

Preventive intakes and attacks being deleted SHALL be left out. The rows SHALL add up to the summary's totals (BRD D45,
D57, D83, D315 (3)).

#### Scenario: A migraine across the month change
- **WHEN** a migraine ran from 30 September 22:00 to 1 October 03:00, logged in the phone's zone
- **THEN** it counts as 1 migraine day in September and 1 in October (EC-REP-28)

#### Scenario: A migraine that began before the period
- **WHEN** the period starts 12 September and a migraine ran from 10 to 13 September
- **THEN** the September row counts 12 and 13 September only (EC-REP-28)

#### Scenario: A migraine in progress
- **WHEN** a migraine started yesterday and is still in progress when the report is made
- **THEN** yesterday and today each count as a migraine day in their month's row (EC-REP-28)

#### Scenario: An all-day migraine
- **WHEN** an all-day migraine was logged for 31 October
- **THEN** it counts as 1 migraine day in October and none in November (EC-REP-28)

#### Scenario: An intake near midnight in another zone
- **WHEN** a triptan was taken at 23:30 on 31 October in New York, when it was already 1 November in Tashkent, the
  phone's zone now
- **THEN** it counts on 31 October, in the October row (EC-REP-30)

#### Scenario: Several intakes on one date and a DST day
- **WHEN** ibuprofen was taken twice in Berlin on 25 October 2026, the day the clocks went back
- **THEN** the October row counts 25 October once (EC-REP-30)

#### Scenario: Preventive and not-sure medications
- **WHEN** in November a preventive was taken on 30 dates and an acute medication of type "Not sure" on 3 dates
- **THEN** the November row shows 3 days with attack medication (EC-REP-30)

#### Scenario: Rows add up to the totals
- **WHEN** any report with the table is made
- **THEN** the migraine days in all rows add up to the summary's migraine days
- **AND** the medication days in all rows add up to the summary's days with attack medication (EC-REP-28, EC-REP-30)

#### Scenario: A full month matches History
- **WHEN** October 2026 lies wholly in the period
- **THEN** its row's migraine days and days with attack medication equal History's October summary (EC-REP-27)

#### Scenario: A migraine being deleted
- **WHEN** a migraine was deleted and its Undo is still showing when "Create report" is tapped
- **THEN** no row counts it (EC-REP-36)

#### Scenario: Records changed before the report
- **WHEN** a migraine was edited, or a backup restored or a file imported, before "Create report" is tapped
- **THEN** the rows count the records as they stand at that tap (EC-REP-36)

### Requirement: A month in part names its dates
When the period covers a month only in part, that row's Month cell SHALL name the dates it covers, from the period's
first day in that month to its last, as the locale's date-interval format writes them (month in full, spacing as ICU
gives), on one line that never breaks. A single day SHALL be one date; a whole month SHALL keep its calendar title. The
"Days in this report" column SHALL stay (BRD D315 (3), EC-REP-38).

#### Scenario: The first and the current month
- **WHEN** a 3-month report is made on 11 December 2026 in English, covering 12 September to 11 December, with a
  migraine in progress
- **THEN** the Month cells read "September 12 – 30, 2026", "October 2026", "November 2026" and "December 1 – 11, 2026"
- **AND** the two ranges equal the English date-interval output for those dates, made no-break (the spaces around the
  dash are no-break spaces), and the two whole months read as on the calendar
- **AND** the December row counts today as a migraine day (EC-REP-38)

#### Scenario: One day of a month
- **WHEN** the period is 30 November to 1 December 2026
- **THEN** each row names its one date, "November 30, 2026" and "December 1, 2026" in English, as the locale's single
  date (no range), each with 1 day in this report (EC-REP-38)

#### Scenario: German and Uzbek
- **WHEN** a report covering 12 September to 11 December 2026 is made in German, and again in Uzbek
- **THEN** the first row equals that language's date-interval output for 12 to 30 September 2026, after the alphabet
  and no-break steps (in German "12.–30. September 2026", with no space around the dash; in Uzbek "12 – 30‑sentabr,
  2026", with spaces around the en dash and U+2011 as the hyphen), each on one line on A4 and on Letter, with no break
  after the dash or the hyphen (EC-REP-38)

### Requirement: A month with nothing logged
When a month's days in the period hold no attack, no intake of any kind and no pain-free mark, its two count cells SHALL
read "Nothing logged" in place of 0. A period mark alone SHALL count as nothing logged (BRD D81, D315 (4)).

#### Scenario: An empty month
- **WHEN** nothing at all was logged in the period's days of October
- **THEN** the October row reads "Nothing logged" under both "Migraine days" and "Days with attack medication"
  (EC-REP-29)

#### Scenario: Only a period mark
- **WHEN** October holds only period marks
- **THEN** the October row reads "Nothing logged" in both count cells (EC-REP-29)

#### Scenario: Only a pain-free mark or a preventive
- **WHEN** October holds only a pain-free mark, or only preventive intakes
- **THEN** the October row reads 0 and 0 (EC-REP-29)

#### Scenario: Only attack medication
- **WHEN** October holds no migraine and ibuprofen on 4 and 5 October
- **THEN** the October row reads 0 migraine days and 2 days with attack medication (EC-REP-29)

### Requirement: Numbers only between months
The table SHALL show only the person's counts and the days in the report. It SHALL NOT compare months: no arrow,
percentage, difference, average change, chart, colour, shading, threshold mark, or words such as "better", "worse",
"fewer" or "improved". The summary facts SHALL stay as they are (BRD D151, D315 (5)).

#### Scenario: A sharp change between months
- **WHEN** September has 3 migraine days and October has 12
- **THEN** the rows show 3 and 12, and nothing else on the page compares them (EC-REP-33)

#### Scenario: A partly covered month with 15 or more migraine days
- **WHEN** the period starts 20 September, September had 16 migraine days in all, and 6 of them fall in the period
- **THEN** the September row names "September 20 – 30, 2026" in English, with 11 days in this report and 6 migraine
  days
- **AND** "A month with 15 or more migraine days" still reads "Yes", as History counts it (EC-REP-34)

### Requirement: The month table is never shortened
The month table SHALL keep every row at any period size, up to the 25 rows of a 24-month range. When the report would
pass 50 pages, only the migraines and notes tables SHALL be shortened, as before (BRD EC-REP-02, D84, D315 (8)).

#### Scenario: Twenty-four heavy months with notes
- **WHEN** a custom range of 24 months holds 900 migraines, each with a note, and "Include notes" is on
- **THEN** the report has at most 50 pages, the month table has all 25 rows, and the migraines and notes tables say how
  many they show (EC-REP-31)

### Requirement: The month table in every report language
The table's headers and cells SHALL be in the report language. Months SHALL be named as on the calendar, and numbers
written in the report's locale. No header or cell SHALL break inside a word, on A4 or Letter, in any of the six
languages. The phone's font size SHALL NOT change the PDF (BRD D309, D315 (10)).

#### Scenario: German on Letter paper
- **WHEN** a 6-month report is made in German on Letter paper
- **THEN** the headers read "Migränetage" and "Tage mit Akutmedikation", each word whole, and every row fits the page
  width (EC-REP-32)

#### Scenario: Uzbek
- **WHEN** a 3-month report is made in Uzbek
- **THEN** the month names match the calendar's, and the empty months read "Heç narsa yozilmagan" (EC-REP-32)

#### Scenario: Large font on the phone
- **WHEN** the phone's font size is 200% and a report is made
- **THEN** the table is the same as at 100% (EC-REP-32)

### Requirement: The month table changes nothing else
The report SHALL stay Premium, and the monthly counts SHALL stay free in History. The report screen, paywall, CSV,
backup, database version 7 and permissions SHALL NOT change. An earlier report in the cache SHALL stay as it was until it
is cleaned up (BRD §7.1, D85, D315 (9)).

#### Scenario: A free user
- **WHEN** a free user taps "Doctor report"
- **THEN** the paywall opens as before, and History still shows each month's counts (EC-REP-35)

#### Scenario: Premium restored on a new phone
- **WHEN** Premium is restored on a new phone and a report is made
- **THEN** it holds the month table like any Premium report (EC-REP-35)

#### Scenario: Updating from 1.8.0
- **WHEN** a person on 1.8.0 with a report in the cache updates
- **THEN** no migration runs, the old file is unchanged until it is cleaned up, and the next report holds the table
  (EC-REP-37)
