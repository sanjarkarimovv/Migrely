## RENAMED Requirements

- FROM: `### Requirement: English and German`
- TO: `### Requirement: The app's languages`

## MODIFIED Requirements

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
The app's language SHALL be the first language in the phone's language list that the app supports: English, German,
Spanish, Portuguese or French. When it is not English, the formatting locale SHALL be that locale, its region kept;
otherwise D117 SHALL apply unchanged. Screens, notifications, channel names and the default locale SHALL follow this one
rule (BRD EC-L10N-04, EC-L10N-31, D117, D195, D304).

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

### Requirement: The system's app language on Android 13 and newer
On Android 13 and newer the app SHALL offer English, Deutsch, Español, Português and Français in the system's "App
language" setting, and that choice SHALL win over the phone's language. On Android 8 to 12 the app SHALL follow the
phone's language and offer no choice inside the app (BRD EC-L10N-05, EC-L10N-31, D195, D304).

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
- **WHEN** the phone runs Android 8 to 12 in German or Portuguese
- **THEN** Migrely is in that language, and switching the phone to English switches Migrely to English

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

## ADDED Requirements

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
