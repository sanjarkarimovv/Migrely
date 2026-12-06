## ADDED Requirements

### Requirement: PDF language
The report screen SHALL offer "PDF language": English, Deutsch, Español, Português (Brasil) and Français, each in its
own language. Until the user picks one, the PDF SHALL be in the app's language; a pick SHALL persist across app language
changes until changed. The pick SHALL travel with Android's backup, stay out of the JSON export and be removed by "Delete
all data". Premium rules SHALL NOT change (BRD D309 (1), EC-REP-15, EC-REP-21).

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
page and count pages right. The PDF font SHALL draw every letter of every fixed text, including ß, ñ, ç, ã, õ, œ, « », „ “
and the no-break space (BRD D309 (5), EC-REP-19, EC-REP-20).

#### Scenario: German in the narrow columns
- **WHEN** a German report holds the longest labels in the medication table
- **THEN** they wrap between words and no column runs past the page

#### Scenario: Every letter has a glyph
- **WHEN** each fixed text of each language is checked against the PDF font
- **THEN** every character has a glyph, and a missing one fails the build (EC-REP-20)

### Requirement: The four languages ship together
The translated PDF SHALL ship only when every fixed text has a medical-reviewer PASS in German, Spanish, Portuguese and
French. Otherwise the release SHALL keep the English PDF and every statement that says so (BRD D309 (7), EC-REP-24).

#### Scenario: One language not passed by the cut
- **WHEN** a French key still has CHANGE at the 1.7.0 cut
- **THEN** 1.7.0 ships with the English PDF, the report-screen and paywall lines, and the old listing text
  (EC-REP-24)

## REMOVED Requirements

### Requirement: The report screen names the PDF's language
**Reason**: The PDF is now made in the report language, and "PDF language" shows that language on the screen
(BRD D309 (8)).
**Migration**: The `report_pdf_language_note` line is removed in every language; "PDF language" takes its place.
