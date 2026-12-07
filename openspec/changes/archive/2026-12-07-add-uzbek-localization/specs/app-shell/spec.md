# app-shell

## MODIFIED Requirements

### Requirement: Dates and times in the app's language
Every name a date or time shows, months, weekdays and AM or PM, SHALL be in the app's language. In German, Spanish,
Portuguese, French or Uzbek, dates SHALL use the chosen locale, region kept; in English, the phone's locale when its
language is English, else English with the phone's country, or plain English. The first day of the week and the 12- or
24-hour setting SHALL come from the phone (BRD EC-L10N-03, EC-L10N-08, EC-L10N-71, EC-TIM-05, D117, D195, D304, D312).

#### Scenario: A phone in Russian
- **WHEN** the phone's locale is Russian (Russia) with the 24-hour setting
- **THEN** home's date names its weekday and month in English, such as "Sunday" and "October", History's weeks start on
  Monday, and times read like "14:30"

#### Scenario: A phone in English (United States)
- **WHEN** the phone's locale is English (United States) with the 12-hour setting
- **THEN** the weeks start on Sunday and times read like "2:30 PM"

#### Scenario: A phone in German (Germany)
- **WHEN** the phone's locale is German (Germany) with the 24-hour setting
- **THEN** home's date reads like "Sonntag, 22. November", History's weeks start on Monday, times read like "14:30" and a
  decimal reads like "2,5"

#### Scenario: German with the 12-hour setting
- **WHEN** the phone's locale is German (Germany) or Spanish (United States) and the system is set to the 12-hour clock
- **THEN** times follow the 12-hour setting, and the month and weekday names stay in the app's language

#### Scenario: A phone in German (Austria)
- **WHEN** the phone's locale is German (Austria)
- **THEN** month names are the system's own Austrian ones, such as "Jänner", and the app does not replace them

#### Scenario: The language changes while the app runs
- **WHEN** the phone's language is changed from English to Russian while Migrely is open
- **THEN** on returning to Migrely its dates are still English, and its weeks start on Monday

#### Scenario: Changing to German while the app runs
- **WHEN** the phone's language is changed from English to German or to French while Migrely is open
- **THEN** on returning to Migrely its words and dates are in the new language

#### Scenario: A first day chosen in the phone's settings
- **WHEN** a phone in Russian, German or Portuguese (Brazil) has Monday or Sunday chosen as the first day of the week in
  its regional preferences, against its locale's default
- **THEN** Migrely's weeks start on the chosen day

#### Scenario: The CSV on a phone in Russian
- **WHEN** a phone in Russian exports the CSV
- **THEN** its columns are still separated by semicolons, by the phone's own language (D72)

#### Scenario: A phone in Spanish (Mexico)
- **WHEN** the phone's locale is Spanish (Mexico)
- **THEN** home's date reads like "Miércoles, 2 de diciembre", History's weeks start where Mexico's do, and a decimal
  reads like "2.5"

#### Scenario: A phone in Portuguese (Brazil)
- **WHEN** the phone's locale is Portuguese (Brazil)
- **THEN** home's date reads like "Quarta-feira, 2 de dezembro", History's weeks start on Sunday, and a decimal reads like
  "2,5"

#### Scenario: A phone in French (Canada)
- **WHEN** the phone's locale is French (Canada)
- **THEN** month and weekday names are French, the order and the time format are Canada's, and a decimal reads like "2,5"

#### Scenario: A phone in Uzbek (Uzbekistan)
- **WHEN** the phone's locale is Uzbek (Uzbekistan) with the 24-hour setting, on Android 8.0 and on Android 16
- **THEN** month and weekday names are Uzbek, such as "dekabr" and "payşanba", never "M12" or English, History's weeks
  start on Monday, times read like "14:30", a decimal reads "2,5" and a grouped number "1 234" with no empty box
  (EC-L10N-71)

### Requirement: A date that starts a line starts with a capital
A formatted date or month that starts a line, a title, a heading or a button SHALL start with a capital letter, by the
rule of the app's language. A date inside a sentence SHALL keep the case its language gives it. English and German SHALL
read as before (BRD EC-L10N-34, EC-L10N-70, D304 (5), D312 (6)).

#### Scenario: Home's date in Spanish
- **WHEN** the app is Spanish and home shows today's date at the top
- **THEN** it reads "Miércoles, 2 de diciembre", not "miércoles, 2 de diciembre"

#### Scenario: A month title in French
- **WHEN** the app is French and Insights or History shows a month as a title
- **THEN** it reads like "Décembre 2026", with the accent kept on the capital

#### Scenario: A date inside a sentence
- **WHEN** a Portuguese sentence holds a date in its middle
- **THEN** the date keeps its lower-case month and weekday

#### Scenario: English and German unchanged
- **WHEN** the app is English or German
- **THEN** every date reads exactly as in 1.4.1

#### Scenario: TalkBack reads the date
- **WHEN** TalkBack focuses home's date in French
- **THEN** it reads the same words as shown, once

#### Scenario: Home's date in Uzbek
- **WHEN** the app is Uzbek and home shows today's date at the top
- **THEN** it reads "Payşanba, 7-dekabr", not "payşanba, 7-dekabr", and a date inside an Uzbek sentence keeps
  "dekabr" in lower case (EC-L10N-70)

#### Scenario: Android's old Uzbek letters
- **WHEN** Android's date data writes "payshanba", "chorshanba", "Dush" or "Chor", or the calendar's initials C and S,
  on Android 8.0 and Android 16
- **THEN** the screen shows "payşanba", "çorşanba", "Duş", "Çor" and the initials Ç and Ş, months are unchanged, a
  second conversion changes nothing, and other languages are byte for byte unchanged (EC-L10N-83)

#### Scenario: Uzbek numbers and the 12-hour clock
- **WHEN** an Uzbek phone formats 1234.5 and, with the 12-hour setting, 14:30, on Android 8.0 and Android 16
- **THEN** the bytes are recorded: a no-break space U+00A0 groups the number; a U+202F before "TK" shows as a system
  space, never an empty box (EC-L10N-93)

#### Scenario: A city away from home
- **WHEN** the app is Uzbek and an attack logged in Tashkent's zone is shown on a phone in another zone
- **THEN** the label reads "(Tashkent)" from the zone's id, as in every language, untouched by the converter; a
  localised city name is later (EC-L10N-100)

#### Scenario: Android's date picker
- **WHEN** the date picker opens in Uzbek
- **THEN** Migrely's own headline is in the new letters, and an old letter in the weekday row, month header or a time
  zone name that Android draws is recorded as S4 (EC-L10N-86)

#### Scenario: A capital new letter
- **WHEN** an Uzbek date that opens a line starts with ç, ş, ğ, ö or i, also on a phone whose language is Turkish
- **THEN** it starts with Ç, Ş, Ğ, Ö or I, never the Turkish İ (EC-L10N-95)
