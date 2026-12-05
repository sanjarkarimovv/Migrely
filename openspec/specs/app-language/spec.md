# app-language Specification

## Purpose
Defines which language the app speaks (English, German, Spanish, Portuguese (Brazil) or French) and how one rule picks
it. The sources, in order: the language picked in Settings › Language, the system's per-app setting on Android 13 and
newer (the app's own stored pick on Android 8 to 12), then the phone's languages. A pick with no region formats with the
phone's country. Defines how every install carries all five languages, how the pick survives process death, backup and
"Delete all data", and how screens, notifications, TalkBack and the translation gate keep every translation complete,
fitting and as true as the English, while the PDF report and CSV stay English (BRD D195, D304, D310, EC-L10N-01,
EC-L10N-04 to EC-L10N-62).

## Requirements

### Requirement: The app's languages
The app SHALL show every word of its own in its language, English, German, Spanish, Portuguese or French, on every
screen, dialog, message, notification and content description, except the shared message's text and subject, which SHALL
stay English. The static launcher shortcut SHALL follow wherever Android picks the language. Typed words SHALL stay as
typed. No other language and no right-to-left layout SHALL be added (BRD EC-L10N-01, EC-L10N-22, EC-L10N-25, D195, D304).

#### Scenario: A phone in German
- **WHEN** the phone's language is German (Germany) and Migrely is opened
- **THEN** home, attack mode, History, Insights, Settings, the paywall and every other screen show German words

#### Scenario: A phone in Spanish, Portuguese or French
- **WHEN** the phone's language is Spanish (Mexico), Portuguese (Brazil) or French (France) and Migrely is opened
- **THEN** home, attack mode, History, Insights, Settings, the paywall, Warning signs and every other screen show words in
  that language, and none is English

#### Scenario: The launcher shortcut with German first
- **WHEN** the phone's list is German (Germany), Spanish (Spain), Portuguese (Brazil) or French (France) alone and the
  app icon is long-pressed
- **THEN** the shortcut label is in that language

#### Scenario: The launcher shortcut after another language
- **WHEN** the phone's list is Turkish (Turkey) then German (Germany) or Spanish (Spain), or Russian (Russia) then
  German (Germany)
- **THEN** the app is in the second language and the static shortcut label may be English, because Android picks it from
  every language its libraries ship; this is recorded as a known limit, not a pass (seen in 8.2 on 2026-11-23 for
  `[tr-TR, de-DE]`)

#### Scenario: Sharing Migrely from the German app
- **WHEN** the app is German, Spanish, Portuguese or French and the person taps "Share Migrely"
- **THEN** the chooser title, the row and any message are in the app's language, while the shared text and subject stay
  English, one message in one language (D195 (20) (a))

#### Scenario: The person's own words
- **WHEN** the app is in German or Spanish and a migraine has a note, a trigger and a medication typed in English
- **THEN** they show exactly as typed

#### Scenario: A phone in another language
- **WHEN** the phone's language is Russian, Uzbek, Italian or Hebrew with none of English, German, Spanish, Portuguese
  or French in its list
- **THEN** the app is English, dates follow D117 and the layout stays left to right, as before

### Requirement: One rule picks the app's language
The app's language SHALL be the first language in the phone's list that the app supports (en, de, es, pt, fr). When
it is not English, the formatting locale SHALL be that locale, its region kept; a language with no region SHALL take the
country and first day of the week from the next language in the list that has one; otherwise D117 applies. Screens,
notifications, channel names and the default locale SHALL follow this rule (BRD EC-L10N-04, EC-L10N-31, EC-L10N-62,
D117, D195, D304, D310).

#### Scenario: German first
- **WHEN** the phone's list is German (Germany), German (Austria) or German (Switzerland) alone
- **THEN** the app is German, with dates in that locale

#### Scenario: German after an unsupported language
- **WHEN** the phone's list is Russian (Russia), then German (Germany)
- **THEN** the app is German, with dates in German (Germany)

#### Scenario: English before German
- **WHEN** the phone's list is Russian (Russia), English (United States), then German (Germany) or French (France)
- **THEN** the app is English with dates in English (Russia), as before, and its notifications are English too

#### Scenario: English with a German region
- **WHEN** the phone's language is English (Germany)
- **THEN** the app is English with dates in English (Germany), as before

#### Scenario: Spanish with its region
- **WHEN** the phone's list is Spanish (Mexico) alone
- **THEN** the app is Spanish, its dates and numbers are Mexican, and a decimal reads like "2.5"

#### Scenario: Portuguese of Portugal
- **WHEN** the phone's list is Portuguese (Portugal) alone
- **THEN** the app shows the Brazilian Portuguese text with dates and numbers of Portugal

#### Scenario: French of Canada
- **WHEN** the phone's list is French (Canada) alone
- **THEN** the app shows the French text with dates and numbers of Canada

#### Scenario: An unsupported language first
- **WHEN** the phone's list is Catalan (Spain), then Spanish (Spain)
- **THEN** the app is Spanish with dates of Spain, because Catalan is not supported

#### Scenario: A first language with no region
- **WHEN** the phone's list is French with no region, then English (United States), and "Match the phone" is chosen
- **THEN** the app is French with the formats of fr-US, and the week starts on Sunday (EC-L10N-62)

### Requirement: The system's app language on Android 13 and newer
On Android 13 and newer the app SHALL offer English, Deutsch, Español, Português and Français in the system's "App
language" setting, and that choice SHALL win over the phone's language. It SHALL be the same choice as Settings ›
Language. On Android 8 to 12 the app SHALL follow the phone's language unless a language was chosen in Settings (BRD
EC-L10N-05, EC-L10N-31, D195, D304, D310).

#### Scenario: German for Migrely on an English phone
- **WHEN** on Android 13 or newer the phone is in English and Deutsch or Español is chosen for Migrely in the system
  settings
- **THEN** Migrely is in that language and other apps stay English

#### Scenario: English for Migrely on a German phone
- **WHEN** on Android 13 or newer the phone is in German or French and English is chosen for Migrely
- **THEN** Migrely is English, with dates in that English locale

#### Scenario: The list offered
- **WHEN** the system's "App language" page for Migrely is opened
- **THEN** it lists English, Deutsch, Español, Português and Français and no other language

#### Scenario: Android 8 to 12
- **WHEN** the phone runs Android 8 to 12 in German or Portuguese and Settings › Language is "Match the phone"
- **THEN** Migrely is in that language, and switching the phone to English switches Migrely to English

#### Scenario: The system setting shows in Settings
- **WHEN** Español was chosen in the system's "App language" page and Migrely's Settings is opened
- **THEN** the Language row says Español (EC-L10N-48)

### Requirement: A language change keeps what is on screen
When the app's language changes while Migrely is open or in the background, the screen SHALL come back in the new
language and nothing SHALL be lost: a migraine in progress, unsaved typed text with its cursor, the open screen and data
(BRD EC-L10N-06, D195).

#### Scenario: During a migraine
- **WHEN** attack mode is open and the language changes from English to German
- **THEN** attack mode shows again in German with the same start time and the timer still running

#### Scenario: Unsaved typed text
- **WHEN** a note on Attack details has unsaved text and the language changes
- **THEN** the text and its cursor are still there in the new language

#### Scenario: After process death
- **WHEN** the language changes while Migrely is in the background and Android has ended its process
- **THEN** Migrely opens on the same screen in the new language with nothing lost

### Requirement: A per-app language is read fresh and applied on return
On Android 13 and newer the app SHALL read its per-app language from the system, not from a configuration kept across a
process death. A per-app language the platform did not deliver SHALL be applied when Migrely next comes to the front, by
recreating the screen once, with nothing lost and words and dates in one language. Notifications and channel names SHALL
resolve the language fresh each time (BRD EC-L10N-06, D195 (19)).

#### Scenario: A change while the process is dead
- **WHEN** Migrely is German, Android ends its process in the background, and English is chosen for Migrely in the
  system settings before it is opened again
- **THEN** the restored screen shows English words and English dates

#### Scenario: A change back that the platform does not deliver
- **WHEN** after such a restore German is chosen for Migrely again while it is in the background, and no configuration
  change reaches the app
- **THEN** when Migrely next comes to the front it recreates the screen once and shows German words and German dates, on
  the same screen, with typed text and a migraine in progress kept

#### Scenario: Words and dates agree
- **WHEN** a restored screen is rebuilt for a language the platform did not deliver
- **THEN** no screen shows a title in one language and a date in the other

#### Scenario: One recreate per change
- **WHEN** Migrely comes to the front after an undelivered change, or is finishing, or is rotating
- **THEN** the screen is recreated at most once for that language, never while finishing or changing configuration, and
  again after a later process death and restore if the language is stale once more

#### Scenario: A notification after the change
- **WHEN** the per-app language changed while Migrely was not opened and a reminder fires
- **THEN** the reminder and the channel names are in the new language

#### Scenario: A change while Migrely stays in front
- **WHEN** the per-app language changes while Migrely's screen stays started, as side by side in multi-window or by
  `adb` with Migrely in front, and the platform delivers no configuration change
- **THEN** the change applies the next time Migrely starts; this is a recorded limit, not a pass

#### Scenario: Android 8 to 12
- **WHEN** the phone runs Android 8 to 12
- **THEN** the language is read from the configuration, as before, because there is no per-app language

### Requirement: Notifications speak the app's language
Each notification, its dates included, SHALL be in the app's language when shown, and its full text SHALL be readable
when expanded. Android's notification settings SHALL show channel names and descriptions in the app's language after
each app start and language change, updating only channels that already exist (BRD EC-L10N-07, EC-L10N-19, EC-L10N-26,
D195).

#### Scenario: A daily reminder in German
- **WHEN** the app's language is German and the daily reminder fires
- **THEN** its title and text are German

#### Scenario: A notification already shown
- **WHEN** a reminder is in the shade and the language then changes
- **THEN** it stays in the old language until it is replaced or dismissed, and the next one is in the new language

#### Scenario: Channel names
- **WHEN** the language changes to German and Migrely is opened once
- **THEN** Android's notification settings list Migrely's existing channels with German names, and no new channel appears

#### Scenario: Long German text in the shade
- **WHEN** the daily reminder, "Did it help?" or the visit reminder shows in German and is expanded
- **THEN** its whole text is readable, and the collapsed line still carries the meaning

#### Scenario: The visit date on a phone in another language
- **WHEN** the app is English on a phone in Russian (Russia) and the doctor-visit reminder fires
- **THEN** its date is English with the Russian region, like the app's screens, and no longer Russian

#### Scenario: After the update to this version
- **WHEN** a German phone updates from 1.3.x with a reminder planned
- **THEN** the first opening is German, entries and settings are unchanged, and the planned reminder fires in German

### Requirement: No untranslated text passes the gate
Every string, plural and array in every module SHALL have a value in each app language or be `translatable="false"`.
Placeholders and array lengths SHALL match English; a copy of English SHALL come only from that language's reviewed
list. No compiled value SHALL hold a soft hyphen, a zero-width character, U+202F, U+2009, U+2007, U+2010, U+2011 or a
plain space between a number and its unit. The gate SHALL fail otherwise (BRD EC-L10N-12, EC-L10N-13, EC-L10N-35, D195,
D304).

#### Scenario: A new English-only string
- **WHEN** a change adds a string to any module's `values/strings.xml` without a German, Spanish, Portuguese or French
  value
- **THEN** `./gradlew assembleDebug test ktlintCheck detekt lint` fails and names the string and the language

#### Scenario: A module with no German file
- **WHEN** a module has `values/strings.xml` and no `values-de`, `values-es`, `values-pt` or `values-fr` file
- **THEN** the gate fails, although Android Lint alone would not see it

#### Scenario: A broken placeholder
- **WHEN** a German, Spanish, Portuguese or French value drops `%1$d` or turns it into `%1$s`, or an array in one of
  them has another number of items
- **THEN** the gate fails

#### Scenario: A copied English value
- **WHEN** a value is identical to its English one and is not on that language's reviewed list, which holds words such as
  "Migrely", "Premium", "PDF", "CSV", and in French "Migraine" and "Aura"
- **THEN** the gate fails

#### Scenario: An invisible break or a split unit
- **WHEN** a value holds a soft hyphen, a zero-width space, U+202F, U+2009, U+2007, U+2010 or U+2011, or "15 min"
  with a plain space
- **THEN** the gate fails, and passes with a no-break space (U+00A0) between the number and its unit

#### Scenario: An escaped invisible break
- **WHEN** a value writes a soft hyphen as the escape `\u00AD` inside a 17-letter word
- **THEN** the gate decodes the escape and fails, as it does for the character itself

#### Scenario: A long word without a walk date
- **WHEN** after the walk a line of any language's long-word list has no `seen YYYY-MM-DD` date
- **THEN** the gate fails

#### Scenario: Not to translate
- **WHEN** a string is the app's name, a licence or library name, or lives only in the debug build
- **THEN** it is marked `translatable="false"` and the gate passes without a value in any language

#### Scenario: A language half added
- **WHEN** `values-fr` exists in some modules but `fr` is missing from `locales_config.xml` or `APP_LANGUAGES`, or the
  reverse
- **THEN** the gate fails

#### Scenario: French punctuation on a plain space
- **WHEN** a French value has a plain space before "?", "!", ":", ";", "»" or "%", or after "«", or an ASCII `\'`
  apostrophe
- **THEN** the gate fails, and passes with a no-break space (U+00A0) and the apostrophe ’ (U+2019)

### Requirement: German fits at the largest font
German text SHALL keep the no-break rule (D181) at 200% font on a 360 dp phone, portrait and landscape: no word broken,
cut or ellipsized, no smaller type. A German word over 16 characters, counted whole across the joins Android never
breaks at, SHALL be on a reviewed list with the date it was seen in place. A German-only failure SHALL block the merge.
Umlauts, ß and „ “ SHALL use the brand fonts (BRD EC-L10N-02, EC-L10N-14, D181, D195).

#### Scenario: Buttons and chips at 200%
- **WHEN** the app is German at 200% font on a 360 dp phone, in portrait and landscape
- **THEN** every button, chip, tab and attack-mode control shows whole words, and none is cut or ellipsized

#### Scenario: Layouts that switch at a font size
- **WHEN** the app is German at 130% font on a 360 dp phone in portrait, on the "Did it help?" card, Insights bars, the
  doctor visit section and the onboarding header
- **THEN** every word is whole in the layout that size chooses

#### Scenario: A failure English shares
- **WHEN** a layout fails in German and also fails in English at the same settings
- **THEN** it is filed as an issue and does not block this change, unless it is on a safety path, where it blocks

#### Scenario: A failure only German has
- **WHEN** a layout fails in German and passes in English at the same settings
- **THEN** the change does not merge until it is fixed, by shorter copy first and never by smaller type

#### Scenario: A long compound word
- **WHEN** a German value contains a word over 16 characters, such as "Lichtempfindlichkeit", that is not on the list
- **THEN** the gate fails, and the word joins the list only after it was seen whole in its place at 200% on 360 dp

#### Scenario: A hyphenated compound
- **WHEN** a German value holds "Open-Source-Bibliotheken", 24 characters with its hyphens and no part over 16, and the
  word is not on the list
- **THEN** the gate counts it as one word and fails, because Android does not break a line at a written hyphen

#### Scenario: Umlauts written decomposed
- **WHEN** a German value writes "Migränetagebücher" with each umlaut as a base letter and a combining diaeresis
- **THEN** the gate composes the value first (NFC), counts one 17-character word and fails

#### Scenario: A non-breaking hyphen or a no-break space
- **WHEN** a German value joins letters with U+2011, as "Ende‑zu‑Ende‑Schutz", or joins "Kopfschmerz" and "Tagebuch"
  with a no-break space (U+00A0)
- **THEN** the gate counts the joined letters as one word, over 16, and fails

#### Scenario: A placeholder joined to a word
- **WHEN** a German value holds "%1$s-Sicherungsdatei"
- **THEN** the placeholder counts as letters of its own length, the gate sees one 20-character word and fails unless that
  word is on the list as written

#### Scenario: At the limit
- **WHEN** a German word has exactly 16 characters, such as "Kopfschmerztagen", or a number stands before its unit
  with a no-break space, as "12 Min."
- **THEN** the gate passes it without a list entry

#### Scenario: A number and its unit
- **WHEN** a duration, percent, pain score or price wraps at 200% in German
- **THEN** the number and its unit stay on one line

#### Scenario: German letters
- **WHEN** a title in Fraunces or a label in Figtree contains ä, ö, ü, ß or „ “
- **THEN** they are drawn in that font, with no fallback glyph and no empty box

### Requirement: German health and safety words say what the English says
Every German health or safety sentence SHALL carry the meaning of its English source and add no claim, time frame or
number. The emergency line SHALL name the emergency services without a number. Insights SHALL describe what was logged,
never a cause. `medical-reviewer` SHALL pass every such key before release (BRD EC-L10N-15, D95, D171, D174, D195).

#### Scenario: Warning signs in German
- **WHEN** the app is German and the Warning signs page is opened
- **THEN** it lists the same emergency and urgent signs as English, in the same order, and tells the person to call the
  emergency services, with no phone number

#### Scenario: The overuse warning in German
- **WHEN** the medication overuse card shows in German
- **THEN** it says what the English card says about days with attack medication, using the glossary term, and adds no
  claim

#### Scenario: Overuse wording is not a limit
- **WHEN** any German overuse or indicator string is read
- **THEN** it holds none of Grenze, Grenzwert, Limit, erlaubt, sicher, Höchstmenge, zu viel, Übergebrauch, absetzen,
  reduzieren or Pause, and says "kann" where English says "can"

#### Scenario: The report is for a doctor
- **WHEN** a German string names the doctor report
- **THEN** it says the report is for a doctor's practice, never "Arztbericht", and the lock-screen visit reminder never
  says "Arzt"

#### Scenario: A key without a pass
- **WHEN** any German health or safety key has no `medical-reviewer` PASS
- **THEN** the release is No-Go until it is rewritten and passes

#### Scenario: Clinician review still open
- **WHEN** the German text ships without a German-speaking clinician's review (T31)
- **THEN** the BRD records it as a limit, and no screen, listing or page calls the text medically reviewed

### Requirement: German subscription words match English
The German paywall, trial, renewal, cancellation and privacy words SHALL carry the meaning of the English ones. Prices and
periods SHALL come from Google Play, and Google's own sheets SHALL show in Google's language (BRD EC-L10N-16, EC-L10N-23,
D195).

#### Scenario: The paywall in German
- **WHEN** the app is German and the paywall opens with products loaded
- **THEN** its words are German, prices and periods are the ones Google returns, and `legal-finance-analyst` has checked
  the renewal and cancellation words against English

#### Scenario: Google's purchase sheet
- **WHEN** buy is tapped in the German app
- **THEN** Google Play's sheet shows in Google's own language and the app adds no text to it

### Requirement: TalkBack in German
Every content description, state and action label SHALL be German when the app is German. Each click label SHALL have
a key of its own, never the visible text reused, and its German SHALL be a noun form that fits TalkBack's "Zum %s
doppeltippen". On a phone whose language is German, TalkBack SHALL read Migrely in German (BRD EC-L10N-17, D195).

#### Scenario: A German phone with TalkBack
- **WHEN** the phone is in German and TalkBack moves through home, attack mode and Log medication
- **THEN** every control's name, state and hint is read in German, and none is English

#### Scenario: German for Migrely on an English phone
- **WHEN** on Android 13 or newer the phone is English, Migrely is German and TalkBack is on
- **THEN** QA records which voice reads Migrely's text, and an English voice is a known limit, not a pass

#### Scenario: A click label in German
- **WHEN** the phone is in German and TalkBack focuses the privacy policy link in Settings
- **THEN** it says "Zum Lesen der ganzen Datenschutzerklärung doppeltippen", from the label's own key, not the link's
  visible words

#### Scenario: English frame around a German label
- **WHEN** on Android 13 or newer the phone is English, Migrely is German and TalkBack focuses a control with a click
  label
- **THEN** TalkBack's English frame wraps the German label ("Double-tap to …"), and QA records it as a known limit that
  no label can fix, not a pass

### Requirement: German letters in typed names
Triggers, medications and notes typed with umlauts or ß SHALL be saved and shown unchanged within the existing length
limits. The duplicate check and the "DELETE" keyword SHALL stay as they are (BRD EC-L10N-18, EC-L10N-27, D195).

#### Scenario: A trigger with umlauts
- **WHEN** the person adds the trigger "Rotwein & Käse" and a medication "Ibuprofen 400"
- **THEN** both are saved and shown exactly as typed

#### Scenario: The delete keyword in German
- **WHEN** the app is German and the person opens Delete all data
- **THEN** the keyword to type is still "DELETE", the German label says so, and typing it works on a German keyboard

#### Scenario: ß and SS
- **WHEN** the person has a trigger "Straße" and adds "STRASSE"
- **THEN** they are two names, as the duplicate check ignores case only with `Locale.ROOT`

### Requirement: German outside the app follows the app
The German store listing SHALL be a de-DE translation of the main listing and SHALL promise only what the German app
does. The site's German page SHALL open only after the German app is live (D148). Swiss German SHALL use the German text.
No permission SHALL be added (BRD EC-L10N-20, EC-L10N-21, EC-L10N-24, D148, D195).

#### Scenario: The doctor report in the listing
- **WHEN** the German listing mentions the doctor report
- **THEN** it does not say the PDF is in German

#### Scenario: The site before the German app is live
- **WHEN** the German build is not yet live on Google Play
- **THEN** migrely.health has no German page

#### Scenario: A phone in Swiss German
- **WHEN** the phone's language is German (Switzerland)
- **THEN** the app shows the German text, with ß, and dates in the Swiss locale

#### Scenario: Permissions of the German build
- **WHEN** `./gradlew :app:checkReleasePermissions` runs on this change
- **THEN** it passes with the same permissions as 1.3.3, and the merged manifest has no INTERNET

### Requirement: Each language ships whole or not at all
A language SHALL enter a release only when every string has its value, `ux-designer` passed its copy,
`medical-reviewer` passed every health and safety key and `legal-finance-analyst` passed every subscription and privacy
key. A language without them SHALL leave the release whole, its folders, `locales_config` line and `APP_LANGUAGES` code,
while the others ship (BRD EC-L10N-37, D304 (4)).

#### Scenario: Medical review misses the cut
- **WHEN** on 2026-12-30 one French safety key still has no `medical-reviewer` PASS, and Spanish and Portuguese have all
  their passes
- **THEN** 1.5.0 ships Spanish and Portuguese, French is absent from the APK and the system's language list, its listing
  is not published, and French goes to the next growth release

#### Scenario: Never English safety text in a translated app
- **WHEN** a build would show a Spanish screen with an English Warning signs line, because one key has no Spanish value
- **THEN** the gate fails, so no such build is made

#### Scenario: A language removed late
- **WHEN** a language is taken out of a release branch
- **THEN** one commit removes its folders, its `locales_config` line and its `APP_LANGUAGES` code, and the gate passes
  with the remaining languages

### Requirement: One text serves every region of its language
Spanish SHALL be one neutral text for every Spanish region, Portuguese one Brazilian text, French one text of France.
None SHALL use a word only one region uses where a shared one exists. The voice SHALL be "tú", "você" and "vous",
never mixed, and no word SHALL address the user by gender (BRD EC-L10N-32, D304 (1)).

#### Scenario: A Spanish phone in Argentina
- **WHEN** the phone's language is Spanish (Argentina)
- **THEN** the app shows the one Spanish text, which says "teléfono" and never "celular" or "móvil"

#### Scenario: Asking the user to confirm
- **WHEN** a Spanish or French dialog asks the person to confirm deleting something
- **THEN** it asks with a verb ("¿Quieres borrar…?", "Voulez-vous vraiment… ?"), never with "seguro/segura" or "sûr/sûre"
  agreeing with the person

#### Scenario: A Portuguese phone in Portugal
- **WHEN** the phone's language is Portuguese (Portugal)
- **THEN** the app shows the Brazilian text, recorded as a known limit, not as a pt-PT translation

### Requirement: Plurals follow each language's rules
Every plural SHALL have "one", "many" and "other" values in Spanish, Portuguese and French, "many" equal to "other". Its
"one" value SHALL keep the number and read correctly for 0 and 1 where the language puts 0 there. Android's own plural rules for the formatting locale SHALL
choose the form (BRD EC-L10N-33, D304 (8)).

#### Scenario: Zero days in French
- **WHEN** the app is French and a count of days is 0
- **THEN** the "one" form is shown and reads correctly, such as "0 jour"

#### Scenario: Zero in Portuguese on a phone of Portugal
- **WHEN** the app is Portuguese on a phone in Portuguese (Portugal) and a count is 0
- **THEN** Android picks the "other" form, and it reads correctly

#### Scenario: A many value that differs
- **WHEN** a Portuguese "many" value is not byte for byte its "other" value
- **THEN** the gate fails

#### Scenario: Many on an old phone
- **WHEN** a count would take "many" and the phone's plural rules do not know "many"
- **THEN** Android shows "other", which reads correctly

### Requirement: Spanish, Portuguese and French fit at the largest font
Spanish, Portuguese and French SHALL keep the no-break rule (D181) at 200% font on a 360 dp phone, portrait and
landscape. A word over 16 characters SHALL be on its language's reviewed list with the date it was seen in place. A
failure only that language has SHALL block the merge. Their letters and punctuation SHALL draw in the brand fonts (BRD
EC-L10N-35, EC-L10N-36, D181, D304 (9), (10)).

#### Scenario: Attack mode at 200%
- **WHEN** the app is Spanish, Portuguese or French at 200% font on a 360 dp phone, portrait and landscape, in attack mode
- **THEN** every button keeps whole words and its 64 or 72 dp target, and none is cut or ellipsized

#### Scenario: The longest language per screen
- **WHEN** the walk covers a screen
- **THEN** it uses whichever of Spanish, Portuguese and French has the longest text there, and walks the safety paths and
  the paywall in all three

#### Scenario: A failure only French has
- **WHEN** a layout fails in French and passes in English at the same settings
- **THEN** the change does not merge until it is fixed, by shorter copy first and never by smaller type

#### Scenario: A question mark at the end of a line
- **WHEN** a French question wraps at 200%
- **THEN** the "?" stays on the line of the word before it

#### Scenario: Accented letters in the brand fonts
- **WHEN** a title in Fraunces or a label in Figtree contains ñ, ¿, ¡, ã, õ, ç, é, œ or « »
- **THEN** they are drawn in that font, with no fallback glyph and no empty box

#### Scenario: A grouped number in French
- **WHEN** a French number is formatted with a thousands separator, such as "1 234"
- **THEN** it shows a space and never an empty box

### Requirement: Spanish, Portuguese and French health and safety words say what the English says
Each health or safety sentence SHALL carry the meaning of its English source and add no claim, time frame or number.
The emergency line SHALL name the emergency services without a number. The word for one migraine SHALL differ from the
seizure warning sign's word. `medical-reviewer` SHALL pass every such key in each language (BRD EC-L10N-38, D95, D151,
D171, D174, D304 (7)).

#### Scenario: Warning signs in Spanish
- **WHEN** the app is Spanish and the Warning signs page is opened
- **THEN** it lists the same signs as English, in the same order, and tells the person to call "el número local de
  emergencias", with no digits and never "urgencias"

#### Scenario: A migraine and a seizure
- **WHEN** the French Warning signs page names a seizure and the app names one migraine elsewhere
- **THEN** the two words differ, so the seizure sign cannot be read as a migraine

#### Scenario: Not a medical device in Spanish
- **WHEN** the Spanish app, listing or page says Migrely is not a medical device
- **THEN** it says "no es un dispositivo médico (producto sanitario)", the same everywhere, never "producto sanitario"
  alone, followed by the sentence that it does not diagnose, treat or prevent

#### Scenario: Painkillers and triptans apart
- **WHEN** a Spanish, Portuguese or French overuse title names simple painkillers
- **THEN** it says "Analgésicos simples", "Analgésicos simples" or "Antalgiques simples", never the bare word, and
  triptans ("Triptanes", "Triptanas", "Triptans") have their own title

#### Scenario: Overuse wording is not a limit
- **WHEN** a Spanish, Portuguese or French overuse or indicator string is read
- **THEN** it holds no word on that language's `medical-reviewer` list of limit, safety, permission, excess, abuse, stop
  or reduce words, and says "can" where English says "can"

#### Scenario: The report is for a doctor
- **WHEN** a string in one of the three languages names the doctor report
- **THEN** it says the report is for a doctor, never a phrase that means a report written by a doctor, and the lock-screen
  visit reminder never names a doctor, a migraine or a headache

#### Scenario: A key without a pass
- **WHEN** any health or safety key in one language has no `medical-reviewer` PASS by the cut
- **THEN** that language leaves the release

#### Scenario: Clinician review still open
- **WHEN** the three languages ship without a clinician who speaks them (T31) or a native linguist
- **THEN** the BRD records it as a limit, and no screen, listing or page calls the text medically reviewed

### Requirement: Spanish, Portuguese and French subscription words match English
The paywall, trial, renewal, cancellation and privacy words in each language SHALL carry the meaning of the English
ones, checked by `legal-finance-analyst`. Prices and periods SHALL come from Google Play, and Google's sheets SHALL show in
Google's language (BRD EC-L10N-23, D304 (7)).

#### Scenario: The paywall in Portuguese
- **WHEN** the app is Portuguese and the paywall opens with products loaded
- **THEN** its words are Portuguese, prices and periods are the ones Google returns, and renewal and cancellation words
  match English

#### Scenario: Google's purchase sheet
- **WHEN** buy is tapped in the Spanish app
- **THEN** Google Play's sheet shows in Google's own language and the app adds no text to it

### Requirement: The paywall names the PDF's language
While the PDF report is English, every paywall entry SHALL say under its lead text, before the plan cards, in the app's
language, that the PDF is in English, whenever the app's language as the language rule resolves it is not English. In
English it SHALL NOT say so. Free and Premium SHALL NOT change (BRD EC-L10N-39, D195 (4), D304 (11)).

#### Scenario: Buying in Portuguese
- **WHEN** the app is Portuguese and a Free user opens the paywall from the doctor report
- **THEN** the paywall says in Portuguese that the PDF is in English before the buy button is reached

#### Scenario: Buying in German
- **WHEN** the app is German and the paywall opens
- **THEN** it says in German that the PDF is in English, a change from 1.4.x

#### Scenario: Buying from Settings
- **WHEN** the app is French and the paywall opens from Settings, onboarding or Insights
- **THEN** the line shows under the lead text, and TalkBack reads it before the first plan card

#### Scenario: An English app on a Russian phone
- **WHEN** the phone's list is Russian (Russia), then English (United States), so the app is English
- **THEN** the paywall shows no PDF-language line, although the phone's first language is not English

#### Scenario: Buying in English
- **WHEN** the app is English
- **THEN** the paywall says nothing about the PDF's language

### Requirement: TalkBack in Spanish, Portuguese and French
Every content description, state and action label SHALL be in the app's language. Each click label SHALL have a key of
its own and SHALL read naturally inside TalkBack's own frame for that language (BRD EC-L10N-17, EC-L10N-42, D304 (10)).

#### Scenario: A French phone with TalkBack
- **WHEN** the phone is in French and TalkBack moves through home, attack mode and Log medication
- **THEN** every control's name, state and hint is read in French, and none is English

#### Scenario: A click label in Spanish
- **WHEN** the phone is in Spanish and TalkBack focuses the privacy policy link in Settings
- **THEN** it reads "Toca dos veces para leer la política de privacidad completa", the label's own key as a lower-case
  infinitive phrase inside TalkBack's Spanish frame

#### Scenario: Spanish for Migrely on an English phone
- **WHEN** on Android 13 or newer the phone is English, Migrely is Spanish and TalkBack is on
- **THEN** QA records the voice and frame TalkBack uses, and English ones are a known limit, not a pass

### Requirement: Accented letters in typed names
Triggers, medications and notes typed with accents, ñ, ç or œ SHALL be saved and shown unchanged within the existing
length limits. The duplicate check and the "DELETE" keyword SHALL stay as they are (BRD EC-L10N-40, D195 (6), D304 (6)).

#### Scenario: A trigger with accents
- **WHEN** the person adds the trigger "Café" and the medication "Paracétamol 500"
- **THEN** both are saved and shown exactly as typed

#### Scenario: Same name in other case
- **WHEN** the person has the trigger "Café" and adds "CAFÉ"
- **THEN** the existing trigger is used, because the check ignores case with `Locale.ROOT`

#### Scenario: Same letters without the accent
- **WHEN** the person has the trigger "Café" and adds "Cafe"
- **THEN** they are two names, as before

#### Scenario: A built-in name typed again
- **WHEN** the app is Spanish and the person types "Estrés" though the built-in trigger shows "Estrés"
- **THEN** the typed one is a custom trigger beside the built-in one, as in English and German

#### Scenario: The delete keyword on a French keyboard
- **WHEN** the app is French and the person opens Delete all data
- **THEN** the keyword to type is still "DELETE", the French label says so, and typing it works on an AZERTY keyboard

### Requirement: An update brings the phone's language
Updating from 1.4.x SHALL show the app in the phone's language at the first opening, with entries, settings and planned
reminders unchanged and no migration. On Android 8 to 12 English SHALL be reachable only by the phone's language, a
recorded limit (BRD EC-L10N-41, D304 (15)).

#### Scenario: Update on a Brazilian phone
- **WHEN** a phone in Portuguese (Brazil) updates from 1.4.1 with a reminder planned
- **THEN** the first opening is Portuguese, entries and settings are unchanged, and the reminder fires in Portuguese

#### Scenario: Keeping English on Android 13
- **WHEN** after the update a Spanish phone's user wants English on Android 13 or newer
- **THEN** English can be chosen for Migrely in the system's "App language" page

#### Scenario: Keeping English on Android 10
- **WHEN** after the update a French phone's user on Android 10 wants English
- **THEN** only changing the phone's language does it; this is recorded as a known limit

### Requirement: Spanish, Portuguese and French outside the app follow the app
Each listing SHALL translate the main listing, promise only what the app does, say the PDF is English, name no
competitor, show screenshots in its own language only, and go live only after a human search of the trademark registers.
The site SHALL change its statement of the app's languages only once 1.5.0 is live, with no Spanish or Portuguese page
here. No permission SHALL be added (BRD EC-L10N-44 to EC-L10N-46, D148, D304).

#### Scenario: The Spanish listing in three codes
- **WHEN** the Spanish listing is entered in Play Console
- **THEN** the same text stands under es-419, es-ES and es-US, and no name has "Diario", "Diário" or "Suivi" as the
  first word after the colon, though the descriptions may use them

#### Scenario: A name before the register search
- **WHEN** a Spanish, Portuguese or French listing is ready but nobody has searched EUIPO/TMview, OEPM, INPI BR and
  INPI FR for its name
- **THEN** it is not published

#### Scenario: Screenshots in the listing's language
- **WHEN** the Portuguese listing is published
- **THEN** it has at least 4 screenshots of the Portuguese app and no English screenshot

#### Scenario: The doctor report in the listing
- **WHEN** a Spanish, Portuguese or French listing mentions the doctor report
- **THEN** it says the PDF is in English

#### Scenario: The site before 1.5.0 is live
- **WHEN** 1.5.0 is not yet live on Google Play
- **THEN** migrely.health still says the app is in English and German, and has no Spanish, Portuguese or French page

#### Scenario: The CSV on a Mexican phone
- **WHEN** the system language is Spanish (Mexico) and the CSV is exported
- **THEN** its columns are English and separated by commas, and on a Spanish (Spain) system by semicolons

#### Scenario: Permissions of the 1.5.0 build
- **WHEN** `./gradlew :app:checkReleasePermissions` runs on this change
- **THEN** it passes with the same permissions as 1.4.1, and the merged manifest has no INTERNET

### Requirement: Choosing the language in Settings
Settings › Language SHALL open a single choice of "Match the phone" and English, Deutsch, Español, Português (Brasil) and
Français, each name in its own language and marked with its own language for screen readers. A pick SHALL apply at once and keep the screen's
state. "Match the phone" SHALL follow the phone as before (BRD D310 (1), (5), EC-L10N-47, EC-L10N-50, EC-L10N-52).

#### Scenario: German on Android 13 or newer
- **WHEN** the user picks Deutsch
- **THEN** Migrely recreates in German, the system's "App language" page for Migrely shows Deutsch, and Settings stays
  open (EC-L10N-47)

#### Scenario: Back to the phone's language
- **WHEN** the user picks "Match the phone" on a French phone
- **THEN** Migrely follows the phone again and is French (EC-L10N-50)

#### Scenario: Focus after the change
- **WHEN** a TalkBack or keyboard user picks Deutsch
- **THEN** after the recreation focus is on the Language row, which says Deutsch; Cancel in the dialog changes nothing

#### Scenario: Found in a language one cannot read
- **WHEN** the app is in a language the person cannot read
- **THEN** the Language row is found by its globe icon under Theme, and every option is written in its own language

#### Scenario: During an attack
- **WHEN** an attack is in progress and the user picks Español
- **THEN** attack mode comes back in Spanish with the same start, pain, medications and running timer (EC-L10N-52)

#### Scenario: Accessible list
- **WHEN** TalkBack, a keyboard, 200% font, landscape or Android 8.0 is used
- **THEN** each name carries a `LocaleSpan` of its own language, and the language it is spoken in depends on the screen
  reader (TalkBack 16 uses the app's voice, a known limit); "selected" is on the current one, the list scrolls, no name
  is cut, and Tab and Enter pick (EC-L10N-59)

#### Scenario: A pick that cannot be saved
- **WHEN** on Android 8 to 12 storage is full when the user picks a language, or the user taps twice quickly
- **THEN** "Couldn't save" shows and the language stays; a double tap makes one change (EC-L10N-60)

### Requirement: The choice on Android 8 to 12
On Android 8 to 12 a pick SHALL be stored in the app's settings file and put first in the language list the language
rule reads, so words, dates and formats follow it; "Match the phone" SHALL remove it. It SHALL survive process death. The
CSV separator SHALL still follow the phone (BRD D310 (2), EC-L10N-49, EC-L10N-55).

#### Scenario: French on Android 10
- **WHEN** on an English phone with Android 10 the user picks Français
- **THEN** Migrely and its dates are French, and stay French after the phone's language changes (EC-L10N-49)

#### Scenario: Process death
- **WHEN** Android ends the process and the user opens Migrely again
- **THEN** the first screen is already in the chosen language (EC-L10N-55)

#### Scenario: CSV separator
- **WHEN** the phone is in English (United States), German is picked on Android 10 and the CSV is exported
- **THEN** the columns are separated by commas, as on that phone before

### Requirement: A picked language keeps the phone's region
A language picked in Settings SHALL be stored without a region and SHALL format dates, times, numbers and the week with
the phone's region, as D309 does for the PDF. A regional tag set on the system page SHALL be kept as it is, and picking
the language already checked SHALL change nothing (BRD D310 (9), EC-L10N-61).

#### Scenario: English on a Russian phone
- **WHEN** the phone is ru-RU and the user picks English
- **THEN** Migrely is English with ru-RU formats, en-RU: the week starts on Monday and a date reads "6 Dec", the same as
  "Match the phone" gives (EC-L10N-61)

#### Scenario: German on a Russian phone
- **WHEN** the phone is ru-RU and the user picks Deutsch
- **THEN** Migrely is German with the formats of de-RU (EC-L10N-61)

#### Scenario: A regional tag from the system page
- **WHEN** English (United Kingdom) was set for Migrely on the system page and Settings › Language shows English checked
- **THEN** en-GB stays, and tapping the checked English changes nothing and recreates nothing (EC-L10N-61)

### Requirement: Every language is installed
The app bundle SHALL not split resources by language and SHALL keep only English, German, Spanish, Portuguese and French
resources, so a language picked in the app is always complete after a Play install (BRD D310 (4), EC-L10N-51).

#### Scenario: Portuguese on an English-only phone
- **WHEN** Migrely is installed from the release bundle on a phone whose only language is English, and Português is
  picked
- **THEN** every screen is in Portuguese, with no English fallback

#### Scenario: Size check
- **WHEN** the release bundle is built
- **THEN** its download size grows by less than 1 MB over 1.6.0, measured with bundletool

### Requirement: Text outside the screen follows the choice
Notifications, channel names, reminders and the PDF's default language SHALL follow the chosen language on every Android
version; a notification already shown SHALL keep its words. The static shortcut SHALL be checked on a device (BRD D310
(3), EC-L10N-53, EC-L10N-54, EC-L10N-58).

#### Scenario: The next reminder
- **WHEN** a daily reminder is scheduled, the user picks Deutsch on Android 10, and the reminder fires
- **THEN** its title and text are German, and the channel names in Android's settings are German (EC-L10N-53)

#### Scenario: The launcher shortcut
- **WHEN** the language changes and the user long-presses the Migrely icon
- **THEN** the shortcut's label is in the app's language on Android 13 or newer; if the launcher keeps the phone's
  language, that is recorded as a known limit (EC-L10N-54)

#### Scenario: Warning signs and the paywall
- **WHEN** Warning signs or the paywall is open when the language changes
- **THEN** both tiers of Warning signs show in the new language at once, and the paywall's words change while the price
  stays as Google Play formats it (EC-L10N-58)

### Requirement: The language across backup and deletion
The language SHALL stay out of the JSON export. Android's backup SHALL carry the Android 8 to 12 pick; on Android 13 or
newer a restored pick SHALL be written to the system once if it has none. "Delete all data" SHALL reset the language to
"Match the phone" on every version (BRD D310 (6), EC-L10N-56, EC-L10N-57).

#### Scenario: A new Android 14 phone
- **WHEN** Android's backup from an Android 12 phone with Deutsch picked is restored on an Android 14 phone with no
  language set for Migrely
- **THEN** Migrely is German, the system page shows Deutsch, and the stored copy is removed (EC-L10N-56)

#### Scenario: Phone updated to Android 13
- **WHEN** a phone with Français picked updates from Android 12 to 13
- **THEN** Migrely stays French through the system setting (EC-L10N-56)

#### Scenario: JSON backup
- **WHEN** a JSON backup is made and imported on another phone
- **THEN** that phone's language is not changed (EC-L10N-56)

#### Scenario: Delete all data
- **WHEN** a user with Español picked deletes all data
- **THEN** the app starts onboarding in the phone's language, and on Android 13 or newer the system page shows the
  default (EC-L10N-57)
