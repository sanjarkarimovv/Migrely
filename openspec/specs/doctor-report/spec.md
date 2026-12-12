# doctor-report Specification

## Purpose
Defines the report a patient shares with their doctor: the period it covers, what it holds and how it counts, how a
large period is handled, how an all-day migraine shows, the language it is printed in (English, German, Spanish,
Portuguese (Brazil), French or Uzbek, the app's language until the patient picks another), the "Month by month" table
of a period that touches two or more months, and how the file is made and shared without any permission (BRD
REP-F1–F4, REP-F2, EC-REP-01–03, EC-REP-26–38, D81–D85, D308, D309, D312, D315).

## Requirements

### Requirement: Choosing the period
The "Doctor report" screen SHALL offer 1, 3, 6 and 12 months and a custom range of at most 24 months ending no later
than today, and an "Include notes" switch that is off at first. When the last doctor visit is within 24 months, it
SHALL also offer "Since <short date>", from that visit's day to today, listed first and chosen at first, with the
covers line "Since your last visit: <from> to <to>"; otherwise 3 months SHALL be chosen at first (BRD REP-F1,
EC-REP-04, D81, D168).

#### Scenario: Opening the report
- **WHEN** the user with no past doctor visit taps "Doctor report" in History
- **THEN** 3 months is chosen, notes are off, and the screen shows the dates the report will cover

#### Scenario: Since the last visit
- **WHEN** the last visit was August 20 and the user opens the report on November 18
- **THEN** the chip "Since Aug 20" is listed first and chosen, TalkBack reads it as "Since your last visit, Thursday,
  August 20, 2026", and the line reads "Since your last visit: Aug 20, 2026 to Nov 18, 2026"

#### Scenario: A last visit too long ago
- **WHEN** the last visit was more than 24 months ago
- **THEN** no "Since" chip is offered and 3 months is chosen

#### Scenario: Made on the visit day
- **WHEN** visits are saved for August 20 and November 20 and the report is opened on November 20
- **THEN** the chip reads "Since Aug 20" and covers August 20 to November 20

#### Scenario: A short period
- **WHEN** the last visit was 10 days ago and its "Since" chip is chosen
- **THEN** the summary gives totals for the 11 days and no averages a month, as for any period under 28 days

#### Scenario: Opened from the reminder
- **WHEN** a Premium user opens the report from the visit reminder
- **THEN** the period chosen is the same as when opened from History

#### Scenario: A visit last year
- **WHEN** on January 10, 2027 the last visit was December 15, 2026
- **THEN** the chip reads "Since Dec 15, 2026", and TalkBack reads the full date

#### Scenario: A cancelled visit left in place
- **WHEN** a visit date passed without the visit, and the user did not remove it
- **THEN** the chip still starts from that date, and the user can choose another period

### Requirement: Nothing to report
When nothing was logged in the chosen period, "Create report" SHALL be off and say "Nothing was logged in this period."
(BRD EC-REP-01, D81).

#### Scenario: An empty month
- **WHEN** the user chooses 1 month and nothing was logged in it
- **THEN** "Create report" is off and the reason shows next to it

### Requirement: The summary page
The first page SHALL show the period, the date made, and, for the period:
- migraine days a month on average;
- the number of attacks;
- attack-medication days a month on average, and the 30-day spans back from its last day that reach an ICHD-3 8.2
  medication-day threshold, as home's card counts them;
- the number of "Bed rest" attacks;
- the average peak level;
- whether a calendar month it touches had 15 or more migraine days, as History counts them.

(BRD REP-F2, D82, D151.)

#### Scenario: Three months
- **WHEN** the report covers 92 days with 18 migraine days and 4 attacks at "Bed rest"
- **THEN** the summary says 5.9 migraine days a month and 4 "Bed rest" attacks

#### Scenario: A month only partly in the period
- **WHEN** a one-month report starts on 26 September and triptans were taken on 11 of its days across the month change
- **THEN** the span 26 September to 25 October reaches the threshold, as home's card says

#### Scenario: The label does not say limit
- **WHEN** the summary page shows the overuse spans
- **THEN** the label reads "30-day spans reaching an ICHD-3 8.2 medication-day threshold", and the value is the dates or
  "None"

### Requirement: The details
After the summary the report SHALL hold:
- a calendar heat map per month that reads in black and white;
- the attacks table;
- the medications table, with intakes, days used and how they helped;
- the notes, only when chosen.

Every page SHALL end with "Patient-entered data. Not a diagnosis." and its page number (BRD REP-F2, REP-F3, D82).

#### Scenario: Notes left out
- **WHEN** "Include notes" is off
- **THEN** no attack's note appears anywhere in the report

### Requirement: Counting like the app
Days SHALL be counted as the app counts them: an attack's days in the zone it was logged in, a medication's days in
the zone it was taken in, and attacks being deleted left out (BRD D45, D57, D83).

#### Scenario: Logged in Tokyo
- **WHEN** an attack was logged in Tokyo on the evening of 14 October, Tashkent time
- **THEN** the report counts it on 14 or 15 October as the calendar shows it

### Requirement: Large periods
The report SHALL be made in the background with progress showing, and SHALL have at most 50 pages. When the migraines
table would not fit, it SHALL show the latest and say "Showing the latest N of M migraines. The summary counts all of
them."; the notes are shortened the same way: only the notes of those N migraines, after "Notes from the latest N
migraines." (BRD EC-REP-02, D84).

#### Scenario: Twelve heavy months
- **WHEN** the user makes a 12-month report with 900 attacks
- **THEN** the report has at most 50 pages and the attacks table says how many it shows

#### Scenario: Twelve heavy months with notes
- **WHEN** the user makes a 12-month report of 900 attacks, each with a note, with "Include notes" on
- **THEN** the report has at most 50 pages, the attacks table shows the latest N of 900, and the notes section says
  "Notes from the latest N migraines." and holds only their notes

#### Scenario: Notes of a report that fits
- **WHEN** the user makes a report with notes on whose migraines all fit
- **THEN** every note is in it, with no "Notes from the latest" line

#### Scenario: No note among the migraines shown
- **WHEN** the migraines table is shortened and none of the migraines it shows has a note
- **THEN** the notes section says "Notes from the latest N migraines." over an empty notes table

### Requirement: The file and sharing
The report SHALL be written to the app's cache under a temporary name and renamed when complete. Leftover partial files
and reports older than a day SHALL be removed when a report starts and when the app starts. "Share" SHALL open the
system share sheet with the PDF, and no permission SHALL be asked for (BRD REP-F4, EC-REP-03, D85).

#### Scenario: Closed while making it
- **WHEN** the app is closed while a report is being made
- **THEN** no partial file is left after the next start, and a new report can be made

### Requirement: The doctor report is premium
The doctor report SHALL need Premium. A free user's tap on "Doctor report" SHALL open the paywall with its headline, and
the report screen SHALL open once Premium is on (BRD §7.1, D108).

#### Scenario: Free user
- **WHEN** a free user taps "Doctor report"
- **THEN** the paywall opens; after buying, the report screen opens

### Requirement: Custom range at any size
The custom range picker SHALL fill the screen, with Cancel, its title and Done at the top. The weeks of the month SHALL
stay visible and pickable in landscape and in portrait at a 200% font size. Done SHALL be on only once the range has an
end; picking the same day twice SHALL give a range of one day (BRD EC-UX-03, EC-UX-04, D127).

#### Scenario: Largest font size in landscape
- **WHEN** the phone is in landscape, the system font size is 200%, and the user taps "Custom" on the "Doctor report"
  screen
- **THEN** at least two weeks of the month can be seen, and a range can be picked and taken with "Done"

#### Scenario: Only a start chosen
- **WHEN** the user picks October 5 as the start and no end
- **THEN** "Done" is off

#### Scenario: One day
- **WHEN** the user picks October 5 twice and taps "Done"
- **THEN** the report covers October 5 alone

### Requirement: The Migrely credit line
While the credit switch is on, the last page SHALL carry "Made with Migrely, a personal migraine diary app. Not a medical
device. migrely.health" as a second footer line under "Patient-entered data. Not a diagnosis.", placed by line 1's
measured height, in the footer's small grey type across the content width. It SHALL have no logo, colour, QR or link,
never be cut or overlap the page number, and not change the page count (BRD REP-F5, D186).

#### Scenario: A three-month report
- **WHEN** a Premium user with the switch on, as by default, makes a report of several pages
- **THEN** only the last page shows the credit line, below the footer rule and under the disclaimer, and no other page
  or content block shows it (EC-REP-05)

#### Scenario: One page
- **WHEN** the report has one page
- **THEN** that page shows the credit line (EC-REP-06)

#### Scenario: A4 and Letter
- **WHEN** the report is made on A4 (595 × 842) or on Letter (612 × 792)
- **THEN** the credit line lays out as one line with no ellipsis (`lineCount == 1`, `getEllipsisCount(0) == 0`), inside
  the bottom margin, clear of "Page N of M", and the page count equals that of the same report with the switch off
  (EC-REP-06)

#### Scenario: The 50-page cap
- **WHEN** a report is cut at the page limit (EC-REP-02)
- **THEN** the credit line is on the last page drawn

#### Scenario: Turned off
- **WHEN** the switch is off and a report is made
- **THEN** the PDF has no credit line, its pages are laid out as before this change, and "Patient-entered data. Not a
  diagnosis." is still on every page (EC-REP-07; QA negative control, medical-reviewer condition)
- **AND** the first page keeps its sentence "Made with Migrely on <date>.", shipped before this change, since the switch
  governs only the credit line (D186)

#### Scenario: Changed after sharing
- **WHEN** a report was shared and the switch is changed afterwards
- **THEN** the shared file is unchanged, and the next report follows the new choice (EC-REP-08)

#### Scenario: Another device language
- **WHEN** the phone's language is not English, or is right to left
- **THEN** the PDF and the credit line are in the report language (D309), left to right (EC-REP-10)

### Requirement: The credit switch
The Doctor report SHALL offer "Mention Migrely in the report", after "Include notes", on by default; its summary SHALL
quote the credit line exactly. The choice SHALL survive restarts and process death, move with Android's backup, return to
on after "Delete all data", and stay out of JSON and CSV exports, whose content and `schemaVersion` SHALL not change
(BRD REP-F5, D71, D186).

#### Scenario: The summary quotes the line
- **WHEN** the switch's summary is shown
- **THEN** it reads 'One small line on the last page: "Made with Migrely, a personal migraine diary app. Not a medical
  device. migrely.health"', and a test asserts it contains the mapper's credit constant exactly (medical-reviewer
  condition W6)

#### Scenario: Kept
- **WHEN** the user turns the switch off, then the app restarts or its process is killed and restored
- **THEN** the switch is still off

#### Scenario: Not saved
- **WHEN** the choice cannot be saved, as with storage full or a write error
- **THEN** the switch returns to the stored value and the report shows "Couldn't save that. Try again." as an error
  message, so a switch never looks changed when it is not (EC-REP-12)

#### Scenario: Loading and making a report
- **WHEN** the screen is loading, or a report is being made
- **THEN** the switch is hidden until its value is read, and is shown but disabled while the report is made, which uses
  the value at the tap on "Create report" (EC-REP-13)

#### Scenario: Delete all data
- **WHEN** the user deletes all data
- **THEN** the switch is on again (EC-REP-07)

#### Scenario: Exports unchanged
- **WHEN** the user exports JSON or CSV with the switch on or off
- **THEN** the files are the same as before this change, and `schemaVersion` is unchanged (EC-REP-07)

#### Scenario: Free or lapsed Premium
- **WHEN** a Free user, or one whose Premium ended, opens the doctor report
- **THEN** the paywall shows, the switch is not shown, and the stored choice is kept for when Premium returns (EC-REP-09)

#### Scenario: TalkBack, 200% font, landscape and keyboard
- **WHEN** the switch is reached with TalkBack, at 200% font, in landscape or with a keyboard
- **THEN** it is one node with its title, its summary, its on or off state and the switch role, the text wraps without
  "…", and Tab reaches it between "Include notes" and "Create report"; Space toggles it (EC-REP-11)

### Requirement: The custom range's headline stays whole and is said once
The custom range picker's headline SHALL show the start and the end, each a date or its placeholder, whole. It SHALL
wrap only between them, the dash kept after the start, in Material's style and colour. TalkBack SHALL say it once, as
one polite node: the start, then the end, each its date or "not chosen", in English and German (BRD EC-L10N-28, D181,
D195 (18)).

#### Scenario: German at the largest font
- **WHEN** the app is German at 200% font on a 360 dp phone and the custom range picker opens with no date chosen
- **THEN** the headline shows "Startdatum –" and "Enddatum", each whole, the end on the next line if both do not fit,
  and no word breaks inside

#### Scenario: English at the largest font
- **WHEN** the app is English at 200% font on a 360 dp phone and the custom range picker opens
- **THEN** "Start date –" and "End date" each stay whole, and "End date" never breaks after "En"

#### Scenario: Chosen dates
- **WHEN** a start and an end are chosen at 200% font on a 360 dp phone
- **THEN** each date, such as "23. Nov. 2026", stays on one line, and the line wraps only between the two dates

#### Scenario: Room for both
- **WHEN** the headline fits on one line, as at 100% font
- **THEN** the start, the dash and the end show on one line

#### Scenario: TalkBack in English
- **WHEN** TalkBack is on, the app is English and no date is chosen
- **THEN** the headline is one stop that says "Start date, not chosen, end date, not chosen" once, and the shown words
  are not read again after it

#### Scenario: TalkBack in German
- **WHEN** TalkBack is on, the app is German and no date is chosen
- **THEN** the headline says "Startdatum, nicht gewählt, Enddatum, nicht gewählt" once

#### Scenario: A date is picked
- **WHEN** TalkBack is on and the person picks the start date
- **THEN** the headline is announced politely, with the start's date in its spoken form and the end "not chosen"

### Requirement: All-day migraines in the report
The doctor report SHALL count an all-day migraine as one migraine and one day, and its attack row SHALL show the date
with "All day" for the start and "All day" for the duration, instead of times and hours (BRD D308, EC-ATK-31).

#### Scenario: A report with an all-day migraine
- **WHEN** the period holds a timed migraine of 3 h and an all-day migraine
- **THEN** the summary counts 2 migraines, and the all-day row shows its date, "All day" and "All day"

### Requirement: PDF language
The report screen SHALL offer "PDF language": English, Deutsch, Español, Français, Özbekça and Português (Brasil), each
in its own language. Until the user picks one, the PDF SHALL be in the app's language; a pick SHALL persist across app language
changes until changed. The pick SHALL travel with Android's backup, stay out of the JSON export and be removed by "Delete
all data". Premium rules SHALL NOT change (BRD D309 (1), D312 (1), EC-REP-15, EC-REP-21, EC-L10N-73).

#### Scenario: Default
- **WHEN** a Premium user with the app in Spanish opens the report screen for the first time
- **THEN** "PDF language" shows Español, and the PDF is in Spanish

#### Scenario: A doctor in another language
- **WHEN** that user picks English and makes the PDF
- **THEN** the PDF is in English, and the next report is English too

#### Scenario: The app language changes later
- **WHEN** a PDF was made in German and the app is then switched to French
- **THEN** the saved PDF is unchanged; with a pick of German the next PDF is German, without a pick it is French
  (EC-REP-15)

#### Scenario: A different language than the app
- **WHEN** the app is Spanish and "PDF language" is English
- **THEN** a helper line under the row says, in Spanish, that what the person typed stays as written; with the same
  language as the app the line does not show

#### Scenario: The credit switch names the line in the PDF's language
- **WHEN** "PDF language" is French
- **THEN** the credit switch's summary quotes the French credit line exactly as the PDF prints it

#### Scenario: Free user
- **WHEN** a Free user taps "Doctor report"
- **THEN** the paywall opens as before, and the PDF they can buy is in the app's language (EC-REP-21)

#### Scenario: The pick cannot be saved
- **WHEN** storage is full when the user picks a language
- **THEN** the report on screen uses the picked language until the process ends, then the app's language again
  (EC-REP-23)

#### Scenario: Accessible control
- **WHEN** TalkBack, a keyboard, 200% font, landscape or Android 8.0 is used on the report screen
- **THEN** the control is read with its name and value, each language name in its own language, reached with Tab, and
  shown whole (EC-REP-19, EC-REP-22)

#### Scenario: Default in Uzbek
- **WHEN** a Premium user with the app in Uzbek opens the report screen for the first time
- **THEN** "PDF language" shows Özbekça after Français, the PDF is Uzbek, and English can still be picked
  (EC-L10N-73)

### Requirement: The PDF speaks the report language
Every fixed text in the PDF SHALL be in the report language: titles, headers, labels, built-in symptoms, triggers,
locations, impacts, medication kinds, effect answers, pain bands, summaries, empty-period lines, page numbers, "All day",
the disclaimer and the credit line. Typed notes, medication names and custom tags SHALL stay as typed. The file name
SHALL stay `migrely-report-<date>.pdf` (BRD D309 (3), EC-REP-16, EC-REP-17).

#### Scenario: A German report
- **WHEN** the report language is German
- **THEN** every fixed word is German, including "Ganzer Tag" for an all-day migraine and the German disclaimer, and the
  person's note "Took ibuprofen" stays as typed (EC-REP-16)

#### Scenario: Nothing in the period
- **WHEN** the period has no migraine and no medication, in French
- **THEN** both empty-period lines are French (EC-REP-17)

#### Scenario: A long period
- **WHEN** the period is since the last visit, 24 months, with more migraines than the details show
- **THEN** the counts are those of the English report, and "latest N of M" and the page numbers are in the report
  language (EC-REP-18)

### Requirement: Report dates in the report language
Dates, times and numbers in the PDF SHALL use the report language. When it is the app's language, the app's formatting
locale SHALL apply; otherwise the report language with the phone's region. The 12- or 24-hour form and the first day of
the week SHALL be the phone's, and no time SHALL break inside (BRD D309 (2), EC-REP-14).

#### Scenario: English report from a Spanish app
- **WHEN** the app is Spanish on a US phone set to 12 hours and the report language is English
- **THEN** times read "2:30 PM", never "p. m." (EC-REP-14)

#### Scenario: Spanish report from an English app
- **WHEN** the app is English on a US phone set to 12 hours and the report language is Spanish
- **THEN** times read "2:30 p. m." with no break inside, and dates are Spanish (EC-REP-14)

### Requirement: Every report language fits
For each report language the PDF SHALL wrap fixed text at word boundaries, cut no word, keep every table column inside the
page and count pages right. The PDF font SHALL draw every letter of every fixed text, including ß, ñ, ç, ã, õ, œ, « », „ “,
Uzbek's set and the no-break space (BRD D309 (5), D312 (4), EC-REP-19, EC-REP-20, EC-L10N-74).

#### Scenario: German in the narrow columns
- **WHEN** a German report holds the longest labels in the medication table
- **THEN** they wrap between words and no column runs past the page

#### Scenario: Every letter has a glyph
- **WHEN** each fixed text of each language is checked against the PDF font
- **THEN** every character has a glyph, and a missing one fails the build (EC-REP-20)

#### Scenario: An Uzbek report
- **WHEN** the report language is Uzbek and the period holds the longest labels, an all-day migraine and a typed note
- **THEN** every fixed word is Uzbek, dates and times use the Uzbek locale, columns stay inside the page, no word is cut,
  every character of the Uzbek set has a glyph in `Typeface.DEFAULT` and its bold, weekdays are in the new letters
  ("payşanba"), and the note stays as typed (EC-L10N-74, EC-L10N-83)

#### Scenario: An Uzbek PDF from another app language, and the reverse
- **WHEN** the app is German and the report language is Uzbek, then the app is Uzbek and the report language English
- **THEN** the first PDF's weekdays are in the new letters, and the second is English with nothing converted
  (EC-L10N-99)

### Requirement: The four languages ship together
The translated PDF SHALL ship only when every fixed text has a medical-reviewer PASS in German, Spanish, Portuguese and
French. Otherwise the release SHALL keep the English PDF and every statement that says so (BRD D309 (7), EC-REP-24).

#### Scenario: One language not passed by the cut
- **WHEN** a French key still has CHANGE at the 1.7.0 cut
- **THEN** 1.7.0 ships with the English PDF, the report-screen and paywall lines, and the old listing text
  (EC-REP-24)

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
