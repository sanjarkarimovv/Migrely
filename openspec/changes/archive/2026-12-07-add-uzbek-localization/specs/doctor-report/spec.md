# doctor-report

## MODIFIED Requirements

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
