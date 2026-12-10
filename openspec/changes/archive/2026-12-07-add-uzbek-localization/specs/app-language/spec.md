# app-language

## MODIFIED Requirements

### Requirement: The app's languages
The app SHALL show every word of its own in English, German, Spanish, Portuguese, French or Latin Uzbek on every screen,
dialog, message, notification and content description; the shared message's text and subject SHALL stay English. The
static shortcut SHALL follow where Android picks the language. Typed words SHALL stay as typed. No other language or
script and no right-to-left layout SHALL be added (BRD EC-L10N-01, EC-L10N-22, EC-L10N-25, EC-L10N-63, D195, D304,
D312).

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
- **WHEN** the phone's language is Russian, Italian or Hebrew with none of English, German, Spanish, Portuguese, French
  or Uzbek in its list
- **THEN** the app is English, dates follow D117 and the layout stays left to right, as before

#### Scenario: A phone in Uzbek
- **WHEN** the phone's language is Uzbek (Uzbekistan) in Latin script, on Android 8 or Android 16
- **THEN** home, attack mode, History, Insights, Settings, the paywall, Warning signs, notifications, channel names and the
  static shortcut show Uzbek words, and none is English (EC-L10N-63)

### Requirement: One rule picks the app's language
The app's language SHALL be the first in the phone's list that the app supports (en, de, es, pt, fr, uz; Uzbek only in
Latin or no script). When not English, the formatting locale SHALL be that locale, region kept; one with no region SHALL
take country and first weekday from the next listed locale that has one; else D117 applies. Screens, notifications and
channel names SHALL follow it (BRD EC-L10N-04, EC-L10N-31, EC-L10N-62, EC-L10N-64, D117, D195, D304, D310, D312).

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

#### Scenario: Uzbek in Latin script
- **WHEN** the phone's list is uz, uz-UZ or uz-Latn-UZ alone
- **THEN** the app is Uzbek, dates read like "7-dekabr", a decimal reads "2,5", the week starts on Monday and the 12- or
  24-hour form is the phone's (EC-L10N-63)

#### Scenario: Uzbek in Cyrillic or Arabic script
- **WHEN** the phone's list is uz-Cyrl-UZ, uz-Arab-AF or uz-AF alone, or uz-Cyrl-UZ then German (Germany)
- **THEN** Uzbek is skipped as Android's resources skip it: the first list is English with dates in English (Uzbekistan
  or Afghanistan), the second is German, and no screen shows English words with Cyrillic dates (EC-L10N-64)

#### Scenario: A phone in Russian in Uzbekistan
- **WHEN** the phone's list is Russian (Russia) alone, then Russian (Russia) and Uzbek (Uzbekistan), then Russian
  (Russia), English (United States) and Uzbek (Uzbekistan)
- **THEN** the app is English (en-RU), Uzbek, and English, in that order; Russian is not added (EC-L10N-65)

### Requirement: The system's app language on Android 13 and newer
On Android 13 and newer the app SHALL offer English, Deutsch, Español, Português, Français and Uzbek in the system's "App
language" setting, and that choice SHALL win over the phone's language. It SHALL be the same choice as Settings ›
Language. On Android 8 to 12 the app SHALL follow the phone's language unless a language was chosen in Settings (BRD
EC-L10N-05, EC-L10N-31, D195, D304, D310, D312).

#### Scenario: German for Migrely on an English phone
- **WHEN** on Android 13 or newer the phone is in English and Deutsch or Español is chosen for Migrely in the system
  settings
- **THEN** Migrely is in that language and other apps stay English

#### Scenario: English for Migrely on a German phone
- **WHEN** on Android 13 or newer the phone is in German or French and English is chosen for Migrely
- **THEN** Migrely is English, with dates in that English locale

#### Scenario: The list offered
- **WHEN** the system's "App language" page for Migrely is opened
- **THEN** it lists English, Deutsch, Español, Português, Français and Uzbek, by Android's own names, and no other
  language

#### Scenario: Android 8 to 12
- **WHEN** the phone runs Android 8 to 12 in German or Portuguese and Settings › Language is "Match the phone"
- **THEN** Migrely is in that language, and switching the phone to English switches Migrely to English

#### Scenario: The system setting shows in Settings
- **WHEN** Español was chosen in the system's "App language" page and Migrely's Settings is opened
- **THEN** the Language row says Español (EC-L10N-48)

### Requirement: Plurals follow each language's rules
Every plural SHALL have "one", "many" and "other" values in Spanish, Portuguese and French, "many" equal to
"other", and only "one" and "other" in Uzbek. Its "one" value SHALL keep the number and read correctly for 0 and 1 where the language puts 0 there. Android's own plural rules for the formatting locale SHALL
choose the form (BRD EC-L10N-33, EC-L10N-69, D304 (8), D312 (5)).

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

#### Scenario: Counts in Uzbek
- **WHEN** the app is Uzbek and a count of days is 0, 1, 3 or 21
- **THEN** it reads "0 kun", "1 kun", "3 kun" and "21 kun": the noun stays singular after a number, and the "one" form
  shows the number too (EC-L10N-69)

#### Scenario: An Uzbek plural with another form
- **WHEN** an Uzbek plural has a "few" or "many" value, or lacks "one" or "other", or its "one" drops the number
- **THEN** the gate fails and names the plural (EC-L10N-69)

### Requirement: Each language ships whole or not at all
A language SHALL enter a release only when every string has its value, `ux-designer` passed its copy,
`medical-reviewer` passed every health and safety key and `legal-finance-analyst` passed every subscription and privacy
key. Uzbek's PDF texts SHALL ship with it or not at all. A language without them SHALL leave the release whole, its folders,
`locales_config`, `APP_LANGUAGES` and `localeFilters` entries and list names, while the others ship (BRD EC-L10N-37,
EC-L10N-76, D304 (4), D312 (13)).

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

#### Scenario: Uzbek misses the 1.8.0 cut
- **WHEN** at the 1.8.0 cut one Uzbek safety key still has no `medical-reviewer` PASS
- **THEN** one commit removes Uzbek with its PDF texts and its names in Settings › Language and "PDF language", the
  listing's languages line is not changed, Uzbek goes to the next weekly release, and the onboarding Language row may
  still ship (EC-L10N-76)

### Requirement: Choosing the language in Settings
Settings › Language SHALL open a single choice of "Match the phone" and English, Deutsch, Español, Français, Özbekça and
Português (Brasil), each name in its own language and marked with its own language for screen readers. A pick SHALL apply at once and keep the screen's
state. "Match the phone" SHALL follow the phone as before (BRD D310 (1), (5), EC-L10N-47, EC-L10N-50, EC-L10N-52, EC-L10N-73, D312).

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

#### Scenario: Uzbek on a phone in Russian
- **WHEN** on a phone in Russian (Russia) with Android 10 or Android 14 the user picks Özbekça
- **THEN** Migrely is Uzbek with the formats of uz-RU, its week starting on Monday, and stays Uzbek after a process death
  (EC-L10N-65)

#### Scenario: Where Uzbek stands in the list
- **WHEN** the Language dialog opens in any app language
- **THEN** Özbekça stands after Français and before Português (Brasil), and marked as Uzbek for screen readers (EC-L10N-73)

## ADDED Requirements

### Requirement: Every character is in its language's set and the brand fonts
Each translated language SHALL have one reviewed character set, and every character of its values SHALL be in that set
and in both Fraunces and Figtree, or the gate SHALL fail naming key, character and code point. Uzbek SHALL use the
alphabet of Law OʻRQ-1184: a–z, A–Z, Ö ö, Ğ ğ, Ş ş, Ç ç in NFC, the tutuq ’ (U+2019) only between letters, no "sh" or
"ch" in a word outside a reviewed list (BRD EC-L10N-66, EC-L10N-67, EC-L10N-84, EC-L10N-85, D304 (9), D312 (4)).

#### Scenario: An old or look-alike letter in Uzbek
- **WHEN** an Uzbek value holds ʻ (U+02BB), ‘ (U+2018), a plain `'` or a backtick between letters, or ō, ḡ, ñ, ŏ, õ, ı,
  ș or Ș
- **THEN** the gate fails and names the key, the character and its code point (EC-L10N-66)

#### Scenario: The 1995 digraphs
- **WHEN** an Uzbek value writes "dushanba" or "Chorsanba"
- **THEN** the gate fails; a brand or foreign word such as "Washington" passes only from the reviewed allow list
  (EC-L10N-84)

#### Scenario: A decomposed letter
- **WHEN** an Uzbek value writes ö as o followed by U+0308, or ş as s followed by U+0327
- **THEN** the gate fails, because values are NFC (EC-L10N-84)

#### Scenario: The tutuq
- **WHEN** an Uzbek value writes "ma’lumot" with U+2019, or uses ’ as a closing quotation mark, or writes ʼ (U+02BC)
- **THEN** the first passes and counts ’ inside the word; the second and third fail, the third because Figtree lacks
  U+02BC (EC-L10N-85)

#### Scenario: A letter the brand fonts lack
- **WHEN** a value of any language holds a character that Fraunces or Figtree does not map, such as U+02BB
- **THEN** the gate fails, whether or not Android could draw it from a system font

#### Scenario: Drawn in the brand fonts
- **WHEN** an Uzbek title in Fraunces and an Uzbek label in Figtree show Ö, Ğ, Ş, Ç, their small letters and ’
- **THEN** each is drawn in that font, with no fallback glyph and no empty box (EC-L10N-66)

#### Scenario: A sign the fonts lack in typed text
- **WHEN** a typed trigger holds U+02BB and a note holds U+02BC, on Android 8.0 and Android 16
- **THEN** Android draws them from a system font in chips, History, Attack details and the PDF, with no empty box, and
  the gate is not involved because the text is the user's (EC-L10N-93)

#### Scenario: A character that comes from Android's date data
- **WHEN** after the old-to-new conversion a date, weekday or zone name formatted by Android still holds a character
  outside the Uzbek set
- **THEN** Android draws it from a system font and never as an empty box, and the walk records it as S4 (EC-L10N-67)

#### Scenario: The gate can fail
- **WHEN** a test adds one character outside the set to one Uzbek value
- **THEN** the gate fails, and passes again once it is removed

### Requirement: Uzbek fits at the largest font
Uzbek SHALL keep the no-break rule (D181) at 200% font on a 360 dp phone, portrait and landscape. A word over 16
characters, its apostrophe letters counted inside it, SHALL be on Uzbek's reviewed list with the date it was seen in
place. A date SHALL not break after the hyphen of its day number. A failure only Uzbek has SHALL block the merge (BRD
EC-L10N-68, EC-L10N-70, D181, D312 (5), (6)).

#### Scenario: A long Uzbek word
- **WHEN** an Uzbek value holds an 18-character word such as "ma’lumotlarimizning" with its tutuq, 19
  characters, that is not on the list
- **THEN** the gate counts the tutuq as part of the word, fails, and the word joins the list only after it
  was seen whole at 200% on 360 dp (EC-L10N-68)

#### Scenario: Attack mode at 200% in Uzbek
- **WHEN** the app is Uzbek at 200% font on a 360 dp phone, portrait and landscape, in attack mode
- **THEN** every button keeps whole words and its 64 or 72 dp target, and none is cut or ellipsized

#### Scenario: A date in a narrow place
- **WHEN** home's date "Payshanba, 7-dekabr" wraps at 200% font
- **THEN** "7-dekabr" stays on one line and never breaks after "7-" (EC-L10N-70)

#### Scenario: A failure only Uzbek has
- **WHEN** a layout fails in Uzbek and passes in English at the same settings
- **THEN** the change does not merge until it is fixed, by shorter copy first and never by smaller type

### Requirement: Uzbek health and safety words say what the English says
Every Uzbek health or safety sentence SHALL carry the meaning of its English source and add no claim, time frame or
number. The emergency line SHALL say "tez yordam raqami" with no digits and no "mahalliy"; "Not a medical device"
SHALL be "tibbiy jihoz emas". `medical-reviewer` SHALL pass every such key before release, and a key changed later
SHALL pass again (BRD EC-L10N-80, D95, D171, D309 (6), D312 (8), (9)).

#### Scenario: Warning signs in Uzbek
- **WHEN** the app is Uzbek and the Warning signs page is opened
- **THEN** it lists the same emergency and urgent signs as English, in the same order, with the same two tiers, and
  says "… tez yordam raqamiga qönğiroq qiling" without 103 or 112

#### Scenario: Not a medical device in Uzbek
- **WHEN** Settings › About or onboarding says what Migrely is not
- **THEN** it uses "tibbiy jihoz emas" and "Taşxis" forms, never "tibbiy buyum"

#### Scenario: A migraine and a seizure
- **WHEN** an Uzbek string names a migraine attack
- **THEN** it uses the glossary's attack word, never the word for an epileptic seizure

#### Scenario: Overuse wording is not a limit
- **WHEN** the overuse indicator or its explanation shows in Uzbek
- **THEN** it holds none of Uzbek's banned words, such as "çegara", "xavfsiz", "ruxsat etilgan", "me’yor",
  "maksimum" or "limit", and never "surunkali" for 15 or more days

#### Scenario: The report is for a doctor
- **WHEN** Uzbek text names the PDF report
- **THEN** it is a report for the doctor ("Şifokor uçun hisobot" or the glossary's choice), never "tibbiy hisobot" or a
  doctor's conclusion

#### Scenario: A change after the owner's read
- **WHEN** after the owner's 20-minute read ux-designer changes a health or safety key
- **THEN** that key needs a new `medical-reviewer` PASS before release, and a note that arrives after the cut goes to
  the next release (EC-L10N-80)

#### Scenario: A reader over 50
- **WHEN** a reader over 50 reads Warning signs and attack mode in the new alphabet and cannot read a safety sentence
  unaided
- **THEN** it goes to team-lead as a finding, and the way back is the script that writes ö, ğ, ş, ç as oʻ, gʻ, sh, ch
  (EC-L10N-87)

#### Scenario: The alphabet's rules move
- **WHEN** the Cabinet programme is adopted (about 2026-12-21), the new spelling rules appear (January 2027) or CLDR 50
  reaches Android
- **THEN** legal-finance-analyst, ux-designer or android-engineer rechecks in turn, and only changed health keys go back
  to `medical-reviewer` (EC-L10N-87)

#### Scenario: Clinician review still open
- **WHEN** Uzbek ships without a clinician who speaks it (T31)
- **THEN** the BRD records it as a limit, and no screen, listing or page calls the text medically reviewed

### Requirement: Uzbek subscription words match English
The Uzbek paywall, trial, renewal, cancellation and privacy words SHALL carry the meaning of the English ones, checked by
`legal-finance-analyst`. Prices, currency and periods SHALL come from Google Play, Google's sheets SHALL show in Google's
language, and a payment that fails SHALL show the existing state (BRD EC-L10N-78, D304 (7), D312 (11)).

#### Scenario: The paywall in Uzbek
- **WHEN** the app is Uzbek and the paywall opens with products loaded
- **THEN** its words are Uzbek, prices and periods are the ones Google returns, in UZS or USD as Google gives them, and
  renewal and cancellation words match English

#### Scenario: A card Google Play does not take
- **WHEN** a user in Uzbekistan has only a local card that Google Play does not accept and taps buy
- **THEN** Google's sheet handles the payment, the app adds no text to it, and a purchase not completed shows the
  existing "not completed" state with Premium unchanged (EC-L10N-78)

#### Scenario: A pending purchase in Uzbek
- **WHEN** the purchase is pending
- **THEN** the existing pending state shows in Uzbek and Premium is not granted until Google confirms it

### Requirement: TalkBack in Uzbek
Every Uzbek content description, state and action label SHALL be in Uzbek and read naturally inside TalkBack's frame.
When the phone has no Uzbek text-to-speech voice, the voice TalkBack uses SHALL be recorded as a known limit, not a pass
(BRD EC-L10N-72, D312 (10)).

#### Scenario: An Uzbek phone with TalkBack
- **WHEN** the phone is in Uzbek and TalkBack moves through home, attack mode and Log medication
- **THEN** every control's name, state and hint is the Uzbek text, and none is English

#### Scenario: Marks and the joiner read aloud
- **WHEN** TalkBack reads "Özbekça" in the Language list, "ma’lumot" and a date "7-dekabr" on API 26 and 36
- **THEN** "Özbekça" carries a `LocaleSpan` uz, ’ is read as part of the word and never as "apostrophe", the joiner is
  silent, and what TalkBack actually says is recorded (EC-L10N-97)

#### Scenario: No Uzbek voice
- **WHEN** Google's text-to-speech has no Uzbek voice, as its TalkBack language list showed on 2026-12-07
- **THEN** QA records which voice reads the Uzbek text, and the BRD keeps it as a known limit (EC-L10N-72)

### Requirement: Uzbek in typed names, exports and updates
Typed names SHALL be saved and shown as typed. The duplicate check SHALL compare a check key, never rewrite a name or
its stored key: apostrophe signs count as one in every language; in the Uzbek app ö, ğ, ş, ç also equal oʻ, gʻ, sh, ch
and apostrophes drop. The converter SHALL never touch typed text. CSV and JSON SHALL keep Uzbek letters, and an update
SHALL need no migration (BRD EC-L10N-75, EC-L10N-77, EC-L10N-91, EC-L10N-92, EC-L10N-94, EC-L10N-96, D312 (14), (17)).

#### Scenario: Two spellings in the Uzbek app
- **WHEN** the app is Uzbek, the trigger "Oʻzbek choyi" exists, and the person adds "Özbek çoyi", "O'zbek choyi",
  "Ozbek choyi", the same words with Gboard's U+02BB, or a pasted decomposed form
- **THEN** the existing trigger is selected, its name unchanged, and no new trigger is made (EC-L10N-75, EC-L10N-91)

#### Scenario: A medication typed in the other spelling
- **WHEN** the app is Uzbek, the medication "Og'riq dori" exists and the person saves
  "Oğriq dori"
- **THEN** the existing name is reported as a duplicate, as an exact match is

#### Scenario: German keeps its letters apart
- **WHEN** the app is German, "schön" exists and the person adds "schon", or adds "Bob’s" where "Bob's" exists
- **THEN** "schon" is a second trigger, and "Bob’s" selects "Bob's", because only apostrophe signs fold outside Uzbek

#### Scenario: No rewrite and no migration
- **WHEN** 1.8.0 opens a diary with "O'zbek choyi" and "Özbek çoyi" made before it, or imports them from a JSON file
- **THEN** both stay as two names with their stored keys, a recorded limit (EC-L10N-91)

#### Scenario: The converter leaves typed words alone
- **WHEN** a note, a trigger and a medication name hold "Shokolad", "Choy" and "o'z" and show in a History row,
  Attack details, a notification and the PDF in Uzbek
- **THEN** each shows exactly as typed, and only formatted dates are converted (EC-L10N-92)

#### Scenario: Names starting with a new letter
- **WHEN** custom triggers "Şamol", "Anor" and "Zarb" are listed
- **THEN** "Şamol" may stand after "Zarb", because the list sorts by SQLite's ASCII-only NOCASE, as German Ä Ö Ü do; a
  recorded S4 limit (EC-L10N-94)

#### Scenario: Export and backup
- **WHEN** the CSV is opened in a spreadsheet and the JSON is exported and imported with names holding Ö Ğ Ş Ç ’,
  U+02BB and a decomposed ö
- **THEN** the CSV shows the letters (UTF-8 with a BOM, ";" on an Uzbek system) and the JSON keeps every name byte for
  byte (EC-L10N-96)

#### Scenario: Restored on an older version
- **WHEN** Android's backup restores the "uz" pick to Migrely 1.7.0
- **THEN** 1.7.0 reads it as "Match the phone" and no PDF pick, shows English and does not crash (EC-L10N-96)

#### Scenario: The delete keyword in Uzbek
- **WHEN** the app is Uzbek and the person opens Delete all data
- **THEN** the keyword is still "DELETE", the Uzbek label says so, and typing it on an Uzbek keyboard works

#### Scenario: Update on an Uzbek phone
- **WHEN** a phone in Uzbek (Uzbekistan) with "PDF language" English and a reminder planned updates from 1.7.x
- **THEN** the first opening is Uzbek, entries are unchanged, the PDF language stays English and the reminder fires in
  Uzbek (EC-L10N-77)

### Requirement: Uzbek outside the app follows the app
No Uzbek store listing SHALL be made, as Google Play has no Uzbek listing language. The existing listings' languages
line SHALL name Uzbek only once 1.8.0 reaches every user, after `medical-reviewer` and `legal-finance-analyst` read it.
No Russian listing SHALL be made while the app has no Russian. No permission SHALL be added, and the bundle SHALL carry
Uzbek on every install (BRD EC-L10N-81, EC-L10N-82, D309 (8), D310 (4), D312 (12)).

#### Scenario: An Uzbek phone in the store
- **WHEN** a phone in Uzbek or in Russian opens Migrely's Play page
- **THEN** it sees the default English listing, and no `listing-uz.md` or Russian listing exists (EC-L10N-81)

#### Scenario: The languages line before 1.8.0 reaches everyone
- **WHEN** 1.8.0 is not yet at 100% on Google Play
- **THEN** no listing, site page or Play Console text says the app speaks Uzbek

#### Scenario: Every install carries Uzbek
- **WHEN** the release bundle is built and installed from it on an English-only phone, then Özbekça is picked
- **THEN** every Uzbek string is there, and `bundletool get-size total` growth against 1.7.0 is recorded and stays under
  the 1 MB ceiling of D310 (4) (EC-L10N-82)

#### Scenario: Cyrillic library strings
- **WHEN** the merged resources of the release hold `b+uz+Cyrl` folders from libraries
- **THEN** it is recorded, and on a Cyrillic Uzbek phone only those library labels may show in Cyrillic, an S4 limit
  (EC-L10N-82)

#### Scenario: Permissions of the 1.8.0 build
- **WHEN** `./gradlew :app:checkReleasePermissions` runs on this change
- **THEN** it passes with the same permissions as 1.7.0, and the merged manifest has no INTERNET

### Requirement: Words from Android and libraries in Uzbek
Text Android or a library puts on an Uzbek screen SHALL be in the new letters where Migrely can supply it: dates pass
the converter, and library strings with old letters SHALL be overridden in the app's `values-uz`. The gate SHALL fail on
an old letter in the merged release `values-uz`. What Migrely cannot reach SHALL be recorded as a limit (BRD
EC-L10N-86, EC-L10N-88, EC-L10N-89, EC-L10N-90, EC-L10N-101, D312 (17)).

#### Scenario: A switch read by TalkBack
- **WHEN** the app is Uzbek and TalkBack focuses a switch that is off, or a snackbar's dismiss action
- **THEN** it says "Öçiq" or the new-letter dismiss word from the app's override, not the library's "Oʻchiq"
  (EC-L10N-89)

#### Scenario: A library upgrade adds an old-letter string
- **WHEN** a dependency update brings a new values-uz string written with sh, ch or oʻ
- **THEN** the gate fails on the merged release resources and names it, until it is overridden or listed as reviewed
  (EC-L10N-89)

#### Scenario: The old-letter scan
- **WHEN** QA dumps every Uzbek screen state and removes the user's own text
- **THEN** no sh, ch, oʻ or gʻ (with any apostrophe) remains, and a planted old-letter string is found (EC-L10N-88)

#### Scenario: Screens Migrely does not draw
- **WHEN** the notification permission dialog, the share sheet, Google Play's purchase or review sheet, Android's App
  language page or TalkBack's own frame shows in Uzbek
- **THEN** it may use the 1995 letters; this is recorded as a limit, not a defect (EC-L10N-90)

#### Scenario: Google Play's price text on the paywall
- **WHEN** the app is Uzbek and the paywall shows a price Google Play formatted with the 1995 letters (for example "soʻm")
- **THEN** Migrely shows Google's text as given, the converter does not touch it, and it is recorded as a limit of the
  EC-L10N-90 kind, not a defect (EC-L10N-101)

### Requirement: Uzbek banned words in the gate
The gate SHALL scan Uzbek values for banned stems by key scope: medical-reviewer's overuse, diagnosis and claim stems,
the monitoring words in every value, and legal's lifetime words in subscription keys. It SHALL match after NFC, with
apostrophe signs as one and case ignored, at the start of a word, allow only reviewed exceptions, and have a planted
control per group (BRD EC-L10N-98, D151, D312 (8), (17)).

#### Scenario: A limit word in an overuse key
- **WHEN** an Uzbek overuse or indicator value holds "çegara", "me'yori" written with any apostrophe, or "15 kungaça"
- **THEN** the gate fails and names the key, the stem and its source (EC-L10N-98)

#### Scenario: Monitoring anywhere
- **WHEN** any Uzbek value says "kuzatuv", "nazorat qiladi" or "kuzatib boradi"
- **THEN** the gate fails

#### Scenario: Lifetime in a subscription key
- **WHEN** an Uzbek subscription value holds "umrbod", "abadiy" or "mangu"
- **THEN** the gate fails

#### Scenario: A reviewed exception
- **WHEN** an overuse value holds "va undan köp", or `settings_about_doctor` holds "Töxtatiş"
- **THEN** the gate passes, because both are on the reviewed list

#### Scenario: Each scan can fail
- **WHEN** a test plants one banned stem per group in a copy of the Uzbek values
- **THEN** each group's scan fails, and passes again without it
