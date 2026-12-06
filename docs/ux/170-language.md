# 1.7.0: in-app language picker and PDF language (ux-designer decisions)

Changes `add-in-app-language-picker` (D310) and `add-doctor-report-languages` (D309). Base `origin/develop` 060afb0d.
Read only: `SettingsScreen.kt` and `SettingsDialogs.kt` (Theme row and `ThemeDialog`), `ReportScreen.kt` (row
order, `report_pdf_language_note`), `ReportDocumentMapper.kt` and `ReportRecordsDomainMapper.kt`, the shipped
strings in 5 languages, BRD D117, D195, D304, EC-L10N-04…09, and `migrely-work/l10n-150/medical-glossary.md`.
Binding: medical-reviewer and legal-finance-analyst rules of 2026-12-06 (relayed by product-manager). The PDF strings
are in `170-pdf-strings.md`. No device was used.

Two people guide this design:
- A Spanish speaker in Texas whose phone is in English for work. She wants Migrely in Spanish, and she wants the PDF in
  English for her neurologist.
- A German speaker who opened the app in the wrong language by mistake. She must find her way back without reading a
  word.

## 1. App language picker (D310)

### Placement and control

**Decision: Settings › "Look" › "Language", directly under "Theme". It is a `LinkRow` whose summary shows the current
choice, and it opens a single-choice dialog. This is product-manager's default, kept.**

- "Look" already holds the one other display choice (Theme), and its row and dialog pattern is known. A new section for
  one row would add a header to read for nothing.
- A dialog, not a new screen: 6 options fit in one dialog at 200% (it scrolls), and Theme uses the same dialog, so it is
  one learned pattern. A dropdown is rejected: it is weak at 200% font and with TalkBack.
- **Make the row findable for someone who cannot read the current language.** The row's leading icon is the platform's
  language (globe) glyph, the symbol every phone uses for language. Its summary names the language in its own name, so
  "Deutsch" stands out on an English screen. No other Settings row has an icon today. Here that is the point: it is
  the one row a lost person must spot by shape.
- **Promote the dialog to `designsystem`** as one single-choice dialog (radio rows, the whole row selectable, Cancel)
  that Theme, App language and PDF language all use. That makes three uses of one pattern; today `ThemeDialog` is
  private to Settings. A shared dialog keeps the three identical in a11y and at 200%.

### Options, order and behaviour

```
Language                                        <- dialog title, current app language
( ) Match the phone                             <- first, then the 5 languages
( ) Deutsch
(o) English
( ) Español
( ) Français
( ) Português (Brasil)
                                     [Cancel]
```

- **"Match the phone"**, not "System default": it is the same words Theme already uses for the same idea
  (`settings_theme_system`), in all 5 languages. "System" is jargon to most people.
- The languages are sorted by their own names, as Android's own language list sorts them, so the order never changes
  with the app language. Each name is written in its own language and wrapped in a `LocaleSpan` (and the matching
  semantics locale), so TalkBack says "Deutsch" with German sounds.
- **Tapping an option applies it at once and closes the dialog**, as Theme does. There is no OK. Cancel or Back changes
  nothing. Picking the current option just closes.
- The row summary shows "Match the phone" or the language's own name ("Español"). When it follows the phone, it does
  not add the resolved language: the screen already shows it.
- **After the activity recreates:** Settings comes back at the same scroll position. TalkBack and keyboard focus go to
  the Language row, so the person lands where they were and hears the new summary. Nothing else is announced.
- **API 33+:** the choice is the platform's per-app language, so it stays in step with Android's "App language" page
  in both directions. **API 26–32:** the same row works through the app's own stored choice (D310 (2): its settings store, read first by PhoneLanguages; no AppCompat). This is
  the first way to choose on these versions (EC-L10N-05 said none existed).
- **During an attack:** not blocked (product-manager's reasoning holds). Attack mode has no Settings entry, so this
  case comes only from Android's own setting. EC-L10N-06 keeps the state.
- "Match the phone" when the phone's language is not one of the 5 follows D195/D117 (English with the phone's
  region). The row still says "Match the phone".
- Dark and light: no new colours. RTL: the icon and the radio buttons mirror. 200%: rows wrap and the dialog scrolls,
  with the title and Cancel fixed.

### Copy (app strings, settings module)

| Key | en | de | es | pt-BR | fr |
|---|---|---|---|---|---|
| `settings_language` (row label and dialog title) | Language | Sprache | Idioma | Idioma | Langue |
| `settings_language_system` (option and summary) | Match the phone | Wie das Handy | Igual que el teléfono | Igual ao telefone | Comme le téléphone |
| language names (not translated; one constant set) | English | Deutsch | Español | Português (Brasil) | Français |

- No helper text. The row, its icon and its summary say everything; a helper line would be one more thing to read in
  the wrong language.
- The "Match the phone" strings are identical to `settings_theme_system` on purpose. Keep them as a separate key so one
  can change without the other.

## 2. PDF language on the report screen (D309)

### Control

**Decision: a row "PDF language", placed after "Period" and before the two switches ("Include notes", "Mention Migrely
in the report"). It shows the current choice and opens the same single-choice dialog. It replaces
`report_pdf_language_note`.**

```
Doctor report
Period                         Last 3 months
PDF language                   English              <- new row; tap opens the dialog
  Anything you typed yourself, such as notes, your own symptoms and triggers and medication names,
  stays as you wrote it.                           <- only when the PDF language differs from the app language
Include notes                              [ o]
Mention Migrely in the report              [o ]
  One small line on the last page: "Made with Migrely, ..."   <- quotes the line in the PDF language
[            Create report            ]
```

- **Why a row, not a switch "PDF in English":** a switch serves only the Spanish user with an English doctor. A German
  living in France with a French doctor needs French. All 5 languages are offered, the same set as the app.
- **Why there:** the language belongs to "what the PDF will look like". It must come before the credit switch, because
  that switch's summary quotes the line in the chosen language, and the person sees the change right below the choice.
- **Default:** the app language. It is stored only when the person picks. Until then the row follows the app language
  (if the app language changes, so does the PDF). Once picked, the choice stays across app-language changes and
  restarts. It is a setting kept in `migrely_preferences.xml`: Android's own backup and device transfer carry it, the exported JSON backup does not, and "Delete all data" clears it.
- **Options:** the same 5 names in their own names and the same order, with `LocaleSpan`, the current one selected. No
  "Match the phone": the doctor's language is not the phone's.
- **The helper line** shows only when the PDF language differs from the app language, as a plain `onSurfaceVariant`
  line under the row. It answers the real worry: "will my Spanish notes be translated?" They will not, and the PDF
  should not pretend they are.
- **Free users:** the report screen is Premium; Free users never reach the row. The paywall no longer says the PDF is
  in English (section 3).
- TalkBack: one merged node, "PDF language, English, button" (the row's role), then the helper when shown. Keyboard: one
  Tab stop. 200% font: label and value stack, as the "Period" row does.

### Formats inside the PDF

- **Words:** the table in `170-pdf-strings.md`. Typed text (notes, your own symptoms and triggers, medication names and
  doses) is never translated.
- **Dates:** the PDF language with the phone's region, at the locale's medium length (skeleton `yMMMd`). en-US: "Dec 3,
  2026"; en-GB: "3 Dec 2026"; de-DE: "3. Dez. 2026"; es: "3 dic 2026"; pt-BR: "3 de dez. de 2026"; fr-FR: "3 déc. 2026".
  The Texas user's English PDF therefore reads the US way. Month titles in the calendar use the skeleton `yMMMM`, with a
  capital first letter (D3: "Diciembre de 2026", "Dezember 2026", "Décembre 2026"). Weekday initials come from the same
  locale.
- **Times:** the phone's 12/24-hour setting (unchanged). **Decimals:** the PDF language with the phone's region, like dates: "2,5" in de, pt, fr and es-ES; "2.5" in es-US and es-MX, as those regions write it (walk p03, p08).
- **File name:** stays `migrely-report-<date>.pdf`, ASCII, in every language (a shared file name should never hold
  accents).
- **CSV and the privacy policy stay English** (legal's model sentence; aso-seo-specialist owns the listing).

## 3. App strings that become false, and their replacements

| Key | Decision | en | de | es | pt-BR | fr |
|---|---|---|---|---|---|---|
| `report_pdf_language_note` | **Remove** (the row replaces it) | — | — | — | — | — |
| `subscription_pdf_language_note` | **Remove**: the limit no longer exists, and the benefit line "A PDF report for your doctor" stays. Legal reads the paywall | — | — | — | — | — |
| `report_credit_switch_summary` | **Replace**: quotes the credit line in the chosen PDF language; `%1$s` is `pdf_credit` in that language. A test keeps the quote equal to the PDF line in all 5 | One small line on the last page: “%1$s” | Eine kleine Zeile auf der letzten Seite: „%1$s“ | Una línea pequeña en la última página: “%1$s” | Uma linha pequena na última página: “%1$s” | Une petite ligne sur la dernière page⍽: «⍽%1$s⍽» |
| `report_language` (new row label and dialog title) | New | PDF language | Sprache des PDFs | Idioma del PDF | Idioma do PDF | Langue du PDF |
| `report_language_typed_note` (new helper) | New, shown only when the languages differ | Anything you typed yourself, such as notes, your own symptoms and triggers and medication names, stays as you wrote it. | Was du selbst eingegeben hast, etwa Notizen, eigene Symptome und Auslöser oder Medikamentennamen, bleibt so, wie du es geschrieben hast. | Lo que escribiste tú, como notas, síntomas y desencadenantes propios o nombres de medicamentos, queda tal como lo escribiste. | O que você digitou, como notas, sintomas e gatilhos próprios ou nomes de medicamentos, fica do jeito que foi escrito. | Ce que vous avez saisi vous-même, comme les notes, vos propres symptômes et déclencheurs ou les noms de médicaments, reste tel quel. |

"⍽" means U+00A0 here and in `170-pdf-strings.md`. Quotes follow D304: de „…“, es and pt “…”, fr «⍽…⍽».

- `report_about` stays true ("…Each page says it is patient-entered data, not a diagnosis") in all 5. Keep it.
- No health wording in this file's new strings. medical-reviewer reads the PDF table; legal reads the credit line,
  the footer and the paywall removal.

### "Your data": the CSV stays English (EC-REP-25, D309 (9))

**Placement:** the summary line of the existing "Export for Excel (CSV)" row. The new key replaces
`your_data_export_csv_summary` whenever the app language is not English. In English the row stays as it is: there,
saying "in English" tells nobody anything.
- The person reads it at the moment of choosing, before the file exists.
- TalkBack reads it inside the row's one merged label: "Export for Excel (CSV), One row per migraine… The file is in
  English, except what you typed.", then the role "button".
- A separate line would be one more focus stop and could be separated from the row at 200% font.
- At 200% the summary wraps to 3 or 4 lines and the row grows; nothing is cut.
- The whole sentence is one string, so no translator has to join pieces. The English value exists only because every
  key needs a default.

| Key | en | de | es | pt-BR | fr |
|---|---|---|---|---|---|
| `your_data_export_csv_summary_in_english` | One row per migraine, to read or share. The file is in English, except what you typed. | Eine Zeile pro Migräne, zum Lesen oder Teilen. Die Datei ist auf Englisch, außer dem, was du selbst eingegeben hast. | Una fila por migraña, para leer o compartir. El archivo está en inglés, salvo lo que escribiste tú. | Uma linha por enxaqueca, para ler ou compartilhar. O arquivo fica em inglês, exceto o que você digitou. | Une ligne par migraine, à lire ou à partager. Le fichier est en anglais, sauf ce que vous avez saisi. |

- The first sentence is the shipped `your_data_export_csv_summary`, word for word, with a full stop added.
- "except what you typed" is true and short. Column headings and value words (for example "Severe", "Nausea") are
  English. Notes, your own symptoms and triggers, and medication names stay as written, the same idea as the report's
  `report_language_typed_note`.
- No health words, no colon and no quotes, so French needs no U+00A0. Legal reads it with the privacy diff.

## 4. What I could not judge without a device

- TalkBack's pronunciation of the five names with `LocaleSpan` on API 26 and 36 (it depends on the installed TTS
  voices; without a German voice it falls back to the default voice).
- Focus landing on the Language row after the recreate, on API 26 and 36.
- The report screen at 200% with the helper line shown (expected: 3 to 4 lines in de and fr).
- The PDF itself in de and fr: column headers in narrow columns ("Stärkster Schmerz", "Jours de prise") must wrap, not
  clip. The renderer's wrapping should be checked on one generated PDF per language.
