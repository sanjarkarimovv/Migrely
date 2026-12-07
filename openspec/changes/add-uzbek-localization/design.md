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
required by the alphabet decision.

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

### D2. Character sets and fonts (open for Uzbek)

The gate gets one reviewed set per translated language, `app/src/test/resources/l10n/<lang>/characters.txt` (or beside
today's `l10n/<lang>/` lists): every code point allowed in that language's values. For de, es, pt and fr the engineer
builds the set from today's values, so the gate stays green; ux-designer reviews it. Every code point of every
translated value must be in its set and in the cmap of both brand fonts, read in the JVM test with
`java.awt.Font.createFont(Font.TRUETYPE_FONT, file).canDisplay(codePoint)` or a small cmap reader. Messages name the
language, key, character and `U+XXXX`.

Uzbek's set waits for the alphabet decision (BRD D312 (4), team-lead, 2026-12-07). The inputs are in the Context table.
Three outcomes and what each costs:

| Outcome | Strings | Fonts | Gate |
|---|---|---|---|
| Apostrophe letters drawn with ‘ (U+2018) and ’ (U+2019) | as Android writes most Uzbek | no change | set holds ‘ ’, not ' ʻ ʼ |
| Official ʻ (U+02BB) and ʼ (U+02BC) | correct Unicode letters, word navigation keeps the word | add cmap entries in both fonts mapping U+02BB to the existing ‘ glyph (and U+02BC in Figtree to ’); OFL allows it, no Reserved Font Name; record the change in the licence notes | set holds ʻ ʼ |
| A new alphabet with letters such as Ş, Ç, Ñ, Ó, Ğ (both fonts have them) or Ǵ, Ŏ (missing in one or both) | per the decision | glyphs needed only for missing letters | set holds the new letters |

Whatever the outcome: one form per letter, no look-alike, every character in both fonts, `ReportPdfGlyphsTest` covers
it for the PDF, and the walk shows no fallback glyph. Long-word counting treats the chosen apostrophe letter as part of
the word, because Android does not break a line inside it (UAX #14 QU class for ‘ ’; letters for ʻ ʼ). The engineer
confirms on device that a word with it does not break at 200%.

### D3. Plurals

CLDR Uzbek has "one" (n = 1) and "other". The noun stays singular after a number: "1 kun", "3 kun". Gate rule for
`uz`: each plural has exactly `one` and `other`, both keep the number placeholder. "few", "many" or a missing form fail.
Lint's `MissingQuantity` and `UnusedQuantity` stay as they are.

### D4. Dates and numbers

ICU uz data: "d-MMMM" gives "7-dekabr", weekday "payshanba", decimal comma, grouping U+00A0, week from Monday in UZ.
`capitalizeStart` (D304 (5)) already capitalises by locale; add uz rows to its tests. A date never breaks after the
hyphen of its day number: the formatters that output a digit, "-", then a letter insert U+2060 WORD JOINER after the
hyphen (default-ignorable, not drawn, prohibits a break), applied in one helper in `designsystem/format`, only when a
digit precedes and a letter follows. The engineer proves on device: no break at 200%, no visible mark, TalkBack reads
the date unchanged, copy is not possible anyway. If U+2060 draws anything, use a no-break span in the view instead and
record why. API 26 (ICU 58) and API 36 are walked in Uzbek for month names (no "M12", no English).

### D5. Voice and copy (ux-designer owns)

PM recommendation for ux: "siz" (polite), sentences in "-ing/-ingiz" forms ("Tanlang", "xurujingiz"), buttons and menu
items as action nouns ("Saqlash", "Bekor qilish"), as Android's own Uzbek does. Uzbek has no grammatical gender. ux
picks one quotation-mark pair (“ ” or « », both in the fonts); it goes into the set and no other pair is used. Units:
ux defines the Uzbek abbreviations (for example "daq." and "soat") for the gate's number-and-unit check.

### D6. Health glossary starter (medical-reviewer decides; spellings follow D2)

| English | Starting candidate | Rule |
|---|---|---|
| migraine attack | migren xuruji | never the epileptic-seizure word ("tutqanoq") |
| headache | bosh ogʻrigʻi | |
| aura | aura | |
| painkiller / triptan | ogʻriq qoldiruvchi dori / triptan | kinds as the app names them |
| doctor report | Shifokor uchun hisobot | never "tibbiy hisobot" or "shifokor xulosasi" (D309 (6)) |
| period (menstruation) / this period (dates) | hayz / shu sanalar | never mixed |
| 15 or more migraine days | 15 kun va undan koʻp | never "surunkali" |
| Not a diagnosis / Not a medical device | Tashxis emas / tibbiy buyum emas | legal and medical settle the second |
| your local emergency number | mahalliy tez yordam raqami | 103 or 112 only if medical adds it |
| overuse banned words | chegara, xavfsiz, ruxsat etilgan, meʼyor, maksimum, limit | medical completes the list |

### D7. Reviews and the owner's read

As D304 (7): ux-designer writes `docs/ux/180-uzbek.md` (voice, quotes, units, UI glossary, onboarding row) and passes
every value; medical-reviewer passes every health and safety key (blocking); legal-finance-analyst passes every
subscription and privacy key. Packets carry the banned-word scan with a planted control. After the walk, the main
session runs a 20-minute read by the owner on his phone `14634fa97d7c` with him present, a debug build of the PR 2 head;
notes go to ux-designer; a changed health key needs a new medical PASS; notes after the cut go to the next release. Not
blocking. T31 stays open.

### D8. Onboarding Language row

On step 1, above the disclaimer or where ux places it: a row with the globe icon (D310) and the current value, opening
the designsystem language dialog already used by Settings. The pick goes through the same use case as Settings, so
Android 13+ `LocaleManager` and Android 8–12 storage behave the same; the activity recreates, the step and answers are
restored (onboarding state already survives recreation). New strings: the row's label only if Settings' key cannot be
shared across modules; then one key in six languages. Layers: no new domain logic; presentation gets the current
language and a pick action; UI the row; app wiring passes the settings use cases to onboarding.

### D9. PR order and cut

| PR | Content | Visible change |
|---|---|---|
| 1 `feature/uz-shared` | resolver script rule (test-only language set with uz), character-set and font gate for de/es/pt/fr, uz plural rule in the gate, date hyphen helper | none |
| 2 `feature/uz-strings` | enums and mappers (settings, report), `OwnLanguageName`, `values-uz` ×12, uz lists, `APP_LANGUAGES`, `locales_config`, `localeFilters`, PDF tests | Uzbek |
| 3 `feature/onboarding-language-row` | onboarding row in six languages | the row |

PR 2 waits for the alphabet decision and tasks 1.1 to 1.3. Uzbek is whole or absent at the 1.8.0 cut (team-lead sets the
time in `tracker/tasks.js`); if absent, one commit removes it and it moves a week. PR 3 is independent. The branch
`feature/add-uzbek-localization` holds the plan; the engineer may cut PR branches from it or work on it.

### D10. QA (speed mode, 2 hours)

The diff reaches every screen's text in Uzbek, the resolver, the gate, the pickers and onboarding. QA: English-text
scanner in Uzbek on every state with a control; safety paths, attack mode, paywall and PDF at 200% portrait and
landscape; one short API 26 walk in Uzbek; uz-Cyrl-UZ and ru-RU phones (EC-L10N-64, 65); onboarding row; TalkBack voice
recorded; `:app:checkReleasePermissions`; bundle size against 1.7.0.

## Risks / Trade-offs

- **The alphabet decision lands late** → PR 2 cannot start; Uzbek moves a week. PR 1 and PR 3 proceed.
- **The chosen alphabet needs glyphs the fonts lack** → a font task (cmap or glyph work) joins PR 1; if it is more than
  cmap entries, team-lead decides between a week's delay and a substitute character.
- **Long agglutinative words** → many long-word entries and shorter copy; walk time grows; Uzbek-only failures block.
- **No Uzbek TTS** → TalkBack users hear Uzbek in another voice; limit, not fixable here.
- **Russian-phone users** → English app; the onboarding row only helps new installs who notice it.
- **Low paid conversion** → cards only, no Uzcard or Humo; the aim is installs; pricing is the owner's.
- **No native clinician (T31)** → recorded limit; the owner's read is a native check, not a medical one.
- **Library `b+uz+Cyrl` resources** → possible Cyrillic library labels on Cyrillic phones; recorded, S4.
