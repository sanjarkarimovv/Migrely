# doctor-report Specification

## Purpose
Defines the report a patient shares with their doctor: the period it covers, what it holds and how it counts, how a
large period is handled, how an all-day migraine shows, and how the file is made and shared without any permission (BRD
REP-F1–F4, EC-REP-01–03, D81–D85, D308).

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
- **THEN** the PDF and the credit line stay English and left to right, as the report is today (EC-REP-10)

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

### Requirement: The report screen names the PDF's language
The PDF report SHALL stay in English in this release, whatever the app's language (D82). When the app's language is not
English, the report screen SHALL say in one line, in the app's language, that the PDF is in English. In English the line
SHALL NOT show. Free and Premium rules SHALL NOT change (BRD EC-L10N-09, D195).

#### Scenario: Making a report in German
- **WHEN** a Premium user with the app in German opens the doctor report screen and makes a PDF
- **THEN** the screen says in German that the PDF is in English, and the PDF's words are English, the same as in the
  English app

#### Scenario: Making a report in English
- **WHEN** the app is in English
- **THEN** the report screen shows no line about the PDF's language

#### Scenario: The line at the largest font
- **WHEN** the app is in German at 200% font on a 360 dp phone, in portrait and in landscape
- **THEN** the line wraps at spaces, is not cut, and TalkBack reads it once with the screen's other text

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
