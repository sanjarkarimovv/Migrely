# Design

## Context

Migrely speaks en, de, es, pt and fr (D195, D304), prints the PDF in those five (D309) and lets the person pick the app
and PDF language (D310). The owner asked for Uzbek on 2026-12-07 for growth in Uzbekistan. The process is the one of
`archive/2026-12-05-add-es-pt-fr-localization`: shared code first, one language PR, reviews per key, a walk, outside work.
This document records only what Uzbek changes.

Facts checked on 2026-12-07:

| Fact | Evidence |
|---|---|
| `figtree.ttf` lacks U+02BB ʻ, U+02BC ʼ, Ǵ ǵ, Ŏ ŏ; `fraunces.ttf` lacks U+02BB and Ǵ ǵ, has U+02BC and Ŏ ŏ; both have ‘ ’ ' Ş ş Ç ç Ñ ñ Ó ó Ğ ğ Ö ö Ō ō Ŋ ŋ | fontTools 4.60.2 `getBestCmap()` on `designsystem/src/main/res/font/*.ttf` |
| Android's own Uzbek (SDK android-36 `values-uz/strings.xml`), apostrophes between letters: U+2018 683, U+02BB 245, U+2019 67, U+02BC 53 | Python count over the SDK file |
| Android matches `values-uz` only to a locale whose script equals the computed script (Latn): uz-Cyrl gets no `values-uz` | `ResTable_config::match`, frameworks/base `libs/androidfw/ResourceTypes.cpp` (main, read 2026-12-07) |
| Google TTS languages for TalkBack have no Uzbek | support.google.com/accessibility/android/answer/11101402, read 2026-12-07 |
| Uzbek is not a Play listing language; Uzbekistan supports paid content (payout USD, buyer prices seen in UZS) | `marketing/research/2026-12-07-uzbek-play-research.md` |
| Uzbekistan is not named in Play's payment-methods page, so "Other countries" applies: Visa, Mastercard, Amex, Discover | support.google.com/googleplay/answer/2651410, read 2026-12-07 |
| The PDF draws with `Typeface.DEFAULT`; `ReportPdfGlyphsTest` checks every character with `Paint.hasGlyph` | `app/src/testDebug/.../ReportPdfGlyphsTest.kt` |
| `values-fr` holds 840 entries over 12 modules, the PDF texts included | `grep -c` per module |

## Goals / Non-Goals

**Goals:** a complete, reviewed Latin Uzbek app and PDF in 1.8.0; the right language on Cyrillic and Russian phones;
a way for a new user on a Russian phone to switch at first start; a gate that keeps every language inside one character
set its fonts can draw.

**Non-Goals:** Cyrillic or Arabic Uzbek, Russian, an Uzbek listing, a `/uz/` site page, pricing, iOS, font edits not
required by the alphabet decision (none: both fonts draw Ö Ğ Ş Ç ’).

## Decisions

### D1. Language rule with a script condition

`FormattingLocaleResolver` treats a locale as Uzbek only when `script` is `Latn`, or empty and the likely script is
Latin. The likely-script rule must match Android's: `uz` and `uz-UZ` are Latin, `uz-AF` is Arabic. Use
`android.icu.util.ULocale.addLikelySubtags` where the code runs on Android, or a fixed table in the JVM resolver
(`uz` → Latn, `uz-AF` → Arab) with a test that compares it to ICU for the rows below. Other languages keep today's rule.

| Phone list | App | Formatting locale |
|---|---|---|
| uz-UZ | Uzbek | uz-UZ |
| uz-Latn-UZ | Uzbek | uz-Latn-UZ |
| uz | Uzbek | uz, region from the next listed locale (D310 (9)) |
| uz-Cyrl-UZ | English | en-UZ (D117) |
| uz-Cyrl-UZ, de-DE | German | de-DE |
| uz-AF / uz-Arab-AF | English | en-AF |
| ru-RU | English | en-RU, as before |
| ru-RU, uz-UZ | Uzbek | uz-UZ |
| ru-RU, en-US, uz-UZ | English | en-RU, as before |
| picked "uz" on ru-RU | Uzbek | uz-RU (Monday first) |

Reason: notifications and channel names use the resolver's context (D195); if it said "Uzbek" where Android's resources
say "English", a Cyrillic phone would read English words with Cyrillic dates.

### D2. Character sets, the new alphabet and the converter (decided 2026-12-07)

The gate holds one reviewed set per translated language in `app/src/test/resources/l10n/<lang>/characters.txt`. Every
code point of every translated value must be in its set and in the cmap of both brand fonts (`FontCmap`, cross-checked
with fontTools). Messages name the language, key, character and `U+XXXX`. Built in PR 1 (188e466c).

**Uzbek alphabet (team-lead decision, owner's request; `reports/Lotin alifbosi islohoti 2026.md`):** the UI uses the
alphabet of Law OʻRQ-1184 (signed 2026-10-21, in force 2027-04-22, lex.uz/uz/docs/8548754).

| Letter | Code points | Replaces (1995) | Note |
|---|---|---|---|
| Ö ö | U+00D6, U+00F6 | Oʻ oʻ | precomposed (NFC) |
| Ğ ğ | U+011E, U+011F | Gʻ gʻ | precomposed |
| Ş ş | U+015E, U+015F | Sh sh | cedilla, never U+0218/U+0219 |
| Ç ç | U+00C7, U+00E7 | Ch ch | |
| tutuq ’ | U+2019 | ʼ | the law's U+02BC is missing in Figtree; a later swap is mechanical once Figtree maps it |
| ng | n + g | ng | stays two letters |
| other letters | a–z, A–Z | | no ı |

The picker name is "Özbekça". Gate files: `l10n/uz/characters.txt` (the set; the quotation-mark pair joins after task
1.1), `banned-in-words.txt` (sh, ch, any case, inside a word), `allowed-words.txt` (brand and foreign words, reviewed by
ux-designer). Rejected in uz values: U+02BB, U+2018, U+0027 and the backtick between letters; ō ḡ ñ ŏ õ ı ș Ș; NFD forms;
U+02BC (font). The tutuq counts inside a word for the long-word rule.

**Converter:** Android's ICU still writes the 1995 alphabet ("dushanba", "chorshanba", "Dush", "Chor", initials C and
S) and API 26 never gets new data, so `UzbekLetters.of` rewrites oʻ and gʻ (with ʻ, ‘ or '), sh and ch for an Uzbek
locale, idempotent, months untouched; `UzbekLetters.initial` gives Ç and Ş for calendar heads. `dateForScreen` runs it
with the day-month joiner (D4) for every screen date; the PDF runs it through `ReportDateTimeFormatter`. Tested: 7
weekdays full and short, 12 months, a double application, ICU on API 26 and 35, and other languages byte for byte. Not
covered: Material's date picker weekday row and month header, and time zone names, which Android draws (EC-L10N-86,
recorded as S4). Recheck the converter when CLDR 50 reaches Android.

**Conditions (D312 (4)):** a reader over 50 joins the owner's read (task 5.3); legal-finance-analyst reads the Cabinet
programme when adopted (about 2026-12-21); ux-designer compares strings with the new spelling rules (January 2027),
changed health keys go to medical-reviewer. Folding old and new spellings of typed tag names is a later
product-manager decision: 1.8.0 has no search box, and a new key needs a migration for every language. The BRD keeps
the handbook's oʻ/gʻ until team-lead reviews the rule on 2027-04-22.

### D3. Plurals

CLDR Uzbek has "one" (n = 1) and "other". The noun stays singular after a number: "1 kun", "3 kun". Gate rule for
`uz`: each plural has exactly `one` and `other`, both keep the number placeholder. "few", "many" or a missing form fail.
Lint's `MissingQuantity` and `UnusedQuantity` stay as they are.

### D4. Dates and numbers

ICU uz data: "d-MMMM" gives "7-dekabr", weekday "payshanba" (shown "payşanba" after D2's converter), decimal comma, grouping U+00A0, week from Monday in UZ.
`capitalizeStart` (D304 (5)) already capitalises by locale; add uz rows to its tests. A date never breaks after the
hyphen of its day number: the formatters that output a digit, "-", then a letter insert U+2060 WORD JOINER after the
hyphen (default-ignorable, not drawn, prohibits a break), applied in one helper in `designsystem/format`, only when a
digit precedes and a letter follows. The engineer proves on device: no break at 200%, no visible mark, TalkBack reads
the date unchanged, copy is not possible anyway. If U+2060 draws anything, use a no-break span in the view instead and
record why. API 26 (ICU 58) and API 36 are walked in Uzbek for month names (no "M12", no English).

### D5. Voice and copy (ux-designer owns)

PM recommendation for ux: "siz" (polite), sentences in "-ing/-ingiz" forms ("Tanlang", "xurujingiz"), buttons and menu
items as action nouns ("Saqlaş", "Bekor qiliş"), as Android's own Uzbek does. Uzbek has no grammatical gender. ux
picks one quotation-mark pair (“ ” or « », both in the fonts); it goes into the set and no other pair is used. Units:
ux defines the Uzbek abbreviations (for example "daq." and "soat") for the gate's number-and-unit check.

### D6. Health glossary starter (medical-reviewer decides; new alphabet, D2)

Reviewed 2026-12-07 by medical-reviewer (task 1.2): `migrely-work/l10n-180/medical-glossary.md` is binding and wins over
this starter; every health key then got its own verdict (472 keys: 466 PASS, 6 FIX applied). Not a clinician sign-off
(T31 open).

| English | Starting candidate | Rule |
|---|---|---|
| migraine attack | migren xuruji | never the epileptic-seizure word ("tutqanoq") |
| headache | boş oğriği | |
| aura | aura | |
| painkiller / triptan | oğriq qoldiruvçi dori / triptan | kinds as the app names them |
| doctor report | Şifokor uçun hisobot | never "tibbiy hisobot" or "şifokor xulosasi" (D309 (6)) |
| period (menstruation) / this period (dates) | hayz / shu sanalar | never mixed |
| 15 or more migraine days | 15 kun va undan köp | never "surunkali" |
| Not a diagnosis / Not a medical device | Taşxis emas / tibbiy jihoz emas | decided: legal, Resolution 738 (not "tibbiy buyum") |
| your local emergency number | tez yordam raqami | decided (medical (a), lead): no digits, no "mahalliy" |
| overuse banned words | çegara, xavfsiz, ruxsat etilgan, me’yor, maksimum, limit | medical completes the list |

### D7. Reviews and the owner's read

As D304 (7): ux-designer writes `docs/ux/180-uzbek.md` (voice, quotes, units, UI glossary, onboarding row) and passes
every value; medical-reviewer passes every health and safety key (blocking); legal-finance-analyst passes every
subscription and privacy key. Packets carry the banned-word scan with a planted control. After the walk, the main
session runs a 20-minute read by the owner on his phone `14634fa97d7c` with him present, a debug build of the PR 2 head;
notes go to ux-designer; a changed health key needs a new medical PASS; notes after the cut go to the next release. Not
blocking. T31 stays open.

### D8. Onboarding Language row

ux U6 (`docs/ux/180-uzbek.md`): a full-width row at the top of step 1, between the step header and the question, with
the globe icon (D310) and the current value, opening the designsystem language dialog already used by Settings. The pick
behaves as in Settings, so Android 13+ `LocaleManager` and Android 8–12 storage behave the same; the activity recreates,
the step and answers are restored (onboarding state already survives recreation). New strings: `onboarding_language`,
`onboarding_language_system` and `onboarding_cancel` in six languages, because the onboarding module cannot read
Settings' strings; they carry the reviewed values of `settings_language`, `settings_language_system` and
`settings_cancel` word for word, so they need no new review (lead, 2026-12-07). `LanguageRow` and `LanguagePickFocus`
live in `designsystem/language/`, shared by Settings and onboarding.

**Amended 2026-12-07 (lead, as built in PR #373):** onboarding does not call Settings' use cases. It has its own
`GetAppLanguageUseCase` and `SaveAppLanguageUseCase` over the shared `AppLanguageDataSource` and
`ScreenLanguageDataSource` (`:datasource:source`), because `docs/ARCHITECTURE.md` forbids one feature depending on
another, and Settings reads the language inside `GetSettingsUseCase`, so it has no read use case to share. Behaviour is
the same as Settings. Cost: about 25 lines repeated in onboarding's data layer (the tag mapper and the "same language,
write nothing" rule), each with its own tests, uz-Arab-AF included. Layers: domain the two use cases; data the repository
and mapper; presentation the current language (read on enter and on resume, the latest read wins) and a pick action;
UI the row; app wiring binds the shared datasources.

### D9. PR order and cut

| PR | Content | Visible change |
|---|---|---|
| 1 `feature/uz-shared` | resolver script rule (test-only language set with uz), character-set and font gate for de/es/pt/fr, uz plural rule in the gate, date hyphen helper | none |
| 2 `feature/uz-strings` | enums and mappers (settings, report), `OwnLanguageName`, `values-uz` ×12, uz lists, `APP_LANGUAGES`, `locales_config`, `localeFilters`, PDF tests | Uzbek |
| 3 `feature/onboarding-language-row` | onboarding row in six languages | the row |

PR 2 waits for tasks 1.1 to 1.3 (the alphabet is decided). Uzbek is whole or absent at the 1.8.0 cut (team-lead sets the
time in `tracker/tasks.js`); if absent, one commit removes it and it moves a week. PR 3 is independent. The branch
`feature/add-uzbek-localization` holds the plan; the engineer may cut PR branches from it or work on it.

### D10. QA (speed mode, 2 hours)

The diff reaches every screen's text in Uzbek, the resolver, the gate, the pickers and onboarding. QA: English-text
scanner in Uzbek on every state with a control; safety paths, attack mode, paywall and PDF at 200% portrait and
landscape; one short API 26 walk in Uzbek; uz-Cyrl-UZ and ru-RU phones (EC-L10N-64, 65); onboarding row; TalkBack voice
recorded; `:app:checkReleasePermissions`; bundle size against 1.7.0.

### D11. New-alphabet edge sweep (BRD D312 (17))

Full evidence with file:line: `reports/2026-12-07-t98-uzbek-edge-sweep.md`.

| Path | Decision | Where |
|---|---|---|
| Library strings (M3, AndroidX) in 1995 spelling: 111 of 222 | override all in `app/src/main/res/values-uz/library_overrides.xml`, text from `UzbekLetters.of`, ux reviews, `tools:ignore="PrivateResource"`; gate over the merged release values-uz | task 3.8 |
| Duplicate check | after the exact `name_key` lookup, compare check keys of the new and every existing name of that kind (active and archived); NFC and apostrophe signs as one everywhere; in the uz app also ö/ğ/ş/ç = oʻ/gʻ/sh/ch, İ/ı = i, apostrophes dropped; never rewrite, no migration; the app language comes from the same resolved locale as the screens | `AddCustomTagUseCase`, `SaveMedicationUseCase` (domain; a pure `NameCheckKey` in domain with tests); task 3.9 |
| Converter and typed text | `UzbekLetters.of` only on formatter output; guard test lists its callers | task 3.10 |
| Case mapping | already right (titlecase/uppercase with the uz locale); add rows | task 3.11 |
| CSV / JSON | already UTF-8 (CSV with BOM); add a round-trip test | task 3.12 |
| Banned stems | `l10n/uz/banned-stems.tsv` (key glob, stem, source) + one gate test, planted control per group | task 3.13 |
| Device checks | glyph fallback for U+02BB/U+02BC in typed text, U+00A0/U+202F bytes, CSV in a spreadsheet, TalkBack marks, old-letter scanner | task 5.4 |
| Sorting | later: SQLite NOCASE is ASCII-only, as for de/es/pt/fr today; the law's order needs a rule collator | task 7.7 (S4 issue) |
| System UI, DatePicker weekday names, zone city labels | limits | EC-L10N-86, 90, 100 |

## Risks / Trade-offs

- **Older readers and the 1995 alphabet** → the new letters are law but not yet in force, and Android, keyboards and
  most apps still use the old ones; a reader over 50 checks the safety screens; the way back is a script.
- **The law's rules move** (Cabinet programme, spelling rules) → rechecks in D2; only changed health keys re-pass.
- **The chosen alphabet needs glyphs the fonts lack** → a font task (cmap or glyph work) joins PR 1; if it is more than
  cmap entries, team-lead decides between a week's delay and a substitute character.
- **Long agglutinative words** → many long-word entries and shorter copy; walk time grows; Uzbek-only failures block.
- **No Uzbek TTS** → TalkBack users hear Uzbek in another voice; limit, not fixable here.
- **Russian-phone users** → English app; the onboarding row only helps new installs who notice it.
- **Low paid conversion** → cards only, no Uzcard or Humo; the aim is installs; pricing is the owner's.
- **No native clinician (T31)** → recorded limit; the owner's read is a native check, not a medical one.
- **Library `b+uz+Cyrl` resources** → possible Cyrillic library labels on Cyrillic phones; recorded, S4.
