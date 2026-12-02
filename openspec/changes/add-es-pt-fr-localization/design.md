# Design

BRD D304, EC-L10N-31 to EC-L10N-46, section 13 row 67. Base: `origin/develop` 77e3f204 (713 strings, 40 plurals, 8 not
translatable, `values-de` in all 12 modules). Release 1.5.0, target window 2027-01-05..12. The German change
(`archive/2026-11-25-add-german-localization`, design D1 to D10) is the reference: everything not named here works as
it does there.

## The person

A woman in São Paulo, in a dark room, opens Migrely with one hand. Today the button says "Migraine started". After this
change it says it in Portuguese, the warning signs tell her to call the emergency services in Portuguese, and nothing
else changes: no new screen, no new setting, no new tap. The same holds in Mexico City, Madrid, Lyon and Montréal.

## D1. Languages, folders and regions

| Language | Folder | Text | Regions served | Voice (proposed, `ux-designer` confirms) |
|---|---|---|---|---|
| Spanish | `values-es` | one neutral text, no regional words | every `es-*` | "tú" |
| Portuguese | `values-pt` | Brazilian | every `pt-*`, pt-PT as a known limit | "você" |
| French | `values-fr` | France | every `fr-*`, fr-CA as a known limit | "vous" |

Why language-level folders: Android matches `es-MX`, `es-419` and `es-US` to `values-es`, so one folder reaches all of
them. A `values-pt-rBR` folder would leave a Portuguese (Portugal) phone in English, which is worse for her than the
Brazilian text. Regional variants wait for evidence.

Why these voices: a private diary speaks to one person, and these are the everyday forms of address; the listing
proposals in the internal keyword research (2026-12-02) already use them ("Anota", "Anote", "Notez"). Nobody has checked
them against the market yet: `ux-designer` does, as it did for German "du" (18 apps counted), and may change them with
evidence. Once decided, a voice is binding and never mixed within a language.

## D2. The language rule (`:app`, `locale/FormattingLocaleResolver.kt`)

`APP_LANGUAGES = {en, de, es, pt, fr}`. The resolver keeps its shape: the first locale in the list whose language is in
`APP_LANGUAGES` decides; if it is not English, the formatting locale is that locale (the `fw` keyword as today);
otherwise D117 runs on `locales[0]` unchanged. The German-only branch (`GERMAN`) becomes "any supported non-English
language".

| Phone list | App language | Formatting locale |
|---|---|---|
| es-MX | Spanish | es-MX |
| es-419 | Spanish | es-419 |
| pt-BR | Portuguese | pt-BR |
| pt-PT | Portuguese (Brazilian text) | pt-PT |
| fr-CA | French | fr-CA |
| ca-ES, es-ES | Spanish | es-ES |
| ru-RU, es-ES | Spanish | es-ES (first day from ru-RU, the same Monday) |
| ru-RU, en-US, fr-FR | English | en-RU (unchanged) |
| it-IT, pt-BR | Portuguese | pt-BR (first day carried from it-IT, Monday) |
| en-US with per-app Español, API 33+ | Spanish | es (the per-app tag as given) |

`res/xml/locales_config.xml` lists en, de, es, pt, fr. Its equality check against `APP_LANGUAGES` and the `values-<lang>`
folders (D195 design D6 check 6) already exists and must keep failing for a half-added language.

Notifications, channel names, `PhoneLanguages`, `StaleLocaleRecreation` and the CSV's `SystemLocale` need no change:
they read the resolver. The engineer confirms with `git grep -n 'GERMAN\|"de"' -- app/src/main` that no other
German-only branch exists.

## D3. Capital at the start of a line (`designsystem/format`)

Spanish, Portuguese and French month and weekday names are lower case in CLDR. `java.time` gives "miércoles, 2 de
diciembre" for home's "EEEEdMMMM" (`features/home/ui/.../TimeUiFormatter.kt:47`) and "décembre 2026" for Insights'
"MMMMy" (`features/insights/ui/.../InsightsSections.kt:311`).

- One helper, `capitalizeStart(text, locale)`: upper-cases the first letter by `locale` (`titlecase(locale)` on the
  first code point), leaves the rest alone. It does nothing when the first character is already upper case or not a
  letter, so English and German output is byte-identical.
- Called only where a formatted date or month is the start of a line, title, heading or button. The engineer lists each
  call site with file:line in tasks 2.2, from `git grep -n 'bestDateTimePattern\|getBestDateTimePattern'`. A date placed into a sentence through a `%s` placeholder is not capitalised.
- TalkBack reads the visible text; spoken forms built separately follow the same rule.

## D4. The paywall names the PDF's language (`features/subscription/ui`)

The report screen already shows `report_pdf_language_note` when the app's language is not English
(`ReportScreen.kt:446`). The paywall does not: a Free user can buy on "relatório para o médico" and receive an English
PDF. New: the paywall shows one line that the PDF is in English, under the report headline or benefit, when the app's
language is not English (the same check as the report screen). `ux-designer` places it; the copy is a new key
`subscription_pdf_language_note` in en (never shown in English, kept for the gate) and de, es, pt, fr. German users see
it from 1.5.0; `legal-finance-analyst` reads it in all four.

## D5. Translation and glossary

Who and how: as D195 (8) and the German design D5. `android-engineer` drafts each language from the glossary below and
the English source (never from the German); `ux-designer` owns the copy; `medical-reviewer` passes every health and
safety key per language; `legal-finance-analyst` checks subscription and privacy keys. No outside translation service.
The candidates below come from the internal keyword research and are **not yet reviewed**: `medical-reviewer` decides
each health term in task 1.2 and the table becomes binding then.

| English (app) | Spanish (candidate) | Portuguese, BR (candidate) | French (candidate) | Rule |
|---|---|---|---|---|
| migraine (condition) | migraña | enxaqueca | migraine | FR equals English: same-as-English list |
| one migraine (episode) | crisis de migraña / migraña | crise de enxaqueca / enxaqueca | crise de migraine / migraine | Must differ from the seizure word |
| seizure (warning sign) | convulsiones | convulsões | convulsions | Never "crisis"/"crise" alone |
| headache | dolor de cabeza; cefalea | dor de cabeça; cefaleia | maux de tête; céphalée | |
| trigger | desencadenante | gatilho | déclencheur | Co-occurrence wording only (D174) |
| simple painkiller | analgésico simple | analgésico simples | antalgique / analgésique simple | One word per language, everywhere |
| triptan | triptán | triptano | triptan | FR equals English: list |
| attack medication | medicación para las crisis | medicação para as crises | traitement de crise | Never "medicine against X" (D174) |
| medication overuse headache (store, site only) | cefalea por uso excesivo de medicación | cefaleia por uso excessivo de medicamentos | céphalée par abus médicamenteux | Clinician's term; never in app strings |
| mild / moderate / severe | leve / moderado / intenso | leve / moderada / forte | légère / modérée / sévère | |
| Did it help? | ¿Te ayudó? | Ajudou? | Ça a aidé ? | Same answer words in every key |
| your local emergency number | los servicios de emergencia | o serviço de emergência | les secours / les urgences | No digits (D95, D171) |
| get urgent medical advice | busca atención médica urgente | procure atendimento médico urgente | consultez un médecin en urgence | No "today", "now" unless English says it |
| not a medical device | no es un dispositivo médico / producto sanitario | não é um dispositivo médico | n'est pas un dispositif médical | ES: one term for Spain and Latin America, medical and legal decide |
| doctor report | informe para tu médico | relatório para o médico | rapport pour votre médecin | Never "informe médico", "relatório médico", "rapport médical" (a report written by a doctor) |
| doctor visit (lock screen) | n/a | n/a | n/a | The lock-screen visit text never names a doctor, migraine or headache (D168, D169) |
| Insights | Análisis | Análises | Analyse | Never a word that promises findings |
| period (menstrual) / period (time span) | menstruación / período | menstruação / período | règles / période | Keep the two apart |
| Premium, Free | Premium, Gratis | Premium, Grátis | Premium, Gratuit | In-app labels only; the listing avoids "free" words (D304 (12)) |
| DELETE keyword | DELETE | DELETE | DELETE | Unchanged ASCII; label translated |

Banned in every overuse and indicator string (D151; `medical-reviewer` completes each list in task 1.2): words for limit,
maximum, allowed, safe, too much, abuse, excess, stop, reduce and pause, such as ES "límite", "máximo", "permitido",
"seguro", "demasiado", "abuso", "exceso", "suspender", "reducir"; PT "limite", "máximo", "permitido", "seguro",
"demais", "abuso", "excesso", "suspender", "reduzir"; FR "limite", "seuil", "maximum", "autorisé", "sans danger",
"trop", "abus", "excès", "arrêter", "réduire". "Can" stays "puede", "pode", "peut".

Typography: Spanish opens questions and exclamations with "¿" and "¡". French puts U+00A0 before "?", "!", ":", ";" and
"»" and after "«". Every number and unit is joined by U+00A0. Quotation marks per language are `ux-designer`'s choice.
Sentence case in titles (no English Title Case). No U+00AD, zero-width characters, U+202F or U+2011: Fraunces and Figtree
lack U+202F and U+2011 (fontTools on `designsystem/src/main/res/font/*.ttf`, 2026-12-02); every other letter the three
languages need, œ and « » included, is in both fonts.

Plurals: every `plurals` in es, pt and fr has "one", "many" and "other". "many" is the "other" text with "de" where the
language needs it before a noun after a large round number ("1 000 000 de días"); it is almost never shown, and Android
falls back to "other" when the phone's ICU has no "many". French and Brazilian Portuguese put 0 into "one", so each "one"
value is read with 0 and 1 by `ux-designer`.

Click labels: TalkBack wraps them in its own frame per language. Each label keeps its own key (D195 (20) (b)) and is
written so the frame reads as one sentence; `ux-designer` checks the frames on the device, since their exact words come
from TalkBack, not from Migrely.

## D6. The gate per language

`LocalizationCompletenessTest` runs every D195 check once per language in `APP_LANGUAGES` minus English:

1. sibling `values-<lang>/strings.xml` for every module; 2. same names after `translatable="false"`; 3. placeholders and
   array lengths; 4. same-as-English values only from `l10n/<lang>/same-as-english.txt`; 5. words over 16 only from
   `l10n/<lang>/long-words.txt` with `seen YYYY-MM-DD`; 6. `locales_config` equals `APP_LANGUAGES` equals the folders;
   7. no invisible breaks, no plain space between a number and its unit (units per language: min, h, %, mg, and the
   German list).

New for this change:

8. no U+202F or U+2011 in any value of any language (German included; `values-de` has none today, the engineer checks);
9. French only: no plain space before "?", "!", ":", ";", "»" or after "«";
10. every es, pt and fr `plurals` has "one", "many" and "other" (Android Lint `MissingQuantity` may already require
    "many"; the test makes it explicit either way).

The German lists move to `l10n/de/` unchanged. Failure messages name the language. Negative controls, each shown red and
reverted: a missing Spanish string; a Portuguese `%1$d` turned into `%1$s`; a French value copied from English not on
the list; a 17-letter Spanish word not on the list; `values-fr` deleted in one module; `fr` removed from
`locales_config` only; a U+202F in a Portuguese value; a French "?" after a plain space; a Spanish plural without
"many".

## D7. Layout, accessibility and the walk (speed mode)

Rules of the German design D7 apply per language: 200% at 360 x 640 dp portrait and 640 x 360 dp landscape, 130% for the
font-threshold layouts, English comparison at the same settings, dark theme first, number and unit together, no
smaller type. A failure only one language has blocks the merge; a shared one is an issue unless on a safety path.

To stay inside speed mode, the walk does not triple:

- **The longest language per screen.** A script ranks, per screen's keys, the rendered length of es, pt and fr (the
  engineer writes it in task 6.1, outside the repo). Each screen is walked once, in its longest language.
- **All three on the safety paths and the money path:** attack mode, Warning signs, the first-10 card, "Still going?",
  the overuse card and indicators, the paywall with the PDF line, Delete all data.
- **The English-text scan in all three:** QA's `qa/a11y_audit.py` on every state with per-app locale switching, plus
  an `en-US` control that must report hits.
- `ux-designer` scans titles, buttons, chips and dialog titles for words of 13 to 16 letters per language before the
  walk, as in German.

## D8. Review packets

As D195 design D8, one pair per language: `migrely-work/l10n-150/<lang>/review-medical.tsv` and
`review-legal.tsv` (key, file, English, translation, back-translation), outside the repo. Medical keys as in German, plus
`subscription_pdf_language_note` for legal. The release is No-Go for a language while any of its medical keys lacks a
PASS (D304 (4)).

## D9. Branches, PRs and the language cut

- PR 1 `feature/add-es-pt-fr-localization` (this plan, then the shared code): resolver, capital helper and call sites,
  the paywall line in en and de, the gate's per-language form and checks 8 to 10, lists moved to `l10n/de/`. No new
  language is visible yet: `APP_LANGUAGES` and `locales_config` stay en, de.
- PR 2 to PR 4, one per language (`feature/add-es-strings`, `feature/add-pt-strings`, `feature/add-fr-strings`), each
  adding its 12 folders, its lists, its `APP_LANGUAGES` code and its `locales_config` line together, merged only after
  its ux, medical and legal PASS. Each runs the gate and its own walk rows.
- A language not merged by 2026-12-30 waits for the next growth release. If it is merged and must leave the release
  branch, one commit reverts its PR.
- The change is archived with the last language PR that makes 1.5.0, or on 2026-12-30 with a note of the languages
  that moved.
- D304 and row 67 were free on every remote branch on 2026-12-02 (scan of `refs/remotes/origin/*`).

## D10. Outside the app (owners other than engineering)

- `aso-seo-specialist`: `docs/release/listing-es.md`, `listing-pt-BR.md`, `listing-fr.md` from the internal keyword
  research's proposals (names, short descriptions, keyword sets), at least 4 screenshots per language with the de-DE
  method (the first should carry the privacy point), feature graphic, and the site's language statements on the day
  1.5.0 is live. `medical-reviewer` and `legal-finance-analyst` read every listing and caption.
- `legal-finance-analyst`: whether "Diario", "Diário" and "Suivi" may appear in a name next to a similarly named
  competitor; the Spanish term for "not a medical device".
- The owner: Play uploads and listings, never during an open Play review.

## Risks

- No native speaker or clinician reads any of the three languages (T31): mitigated by glossary, per-key medical PASS,
  back-translation in the packets and `ux-designer`'s copy review; residual, recorded, never called "medically
  reviewed".
- One Spanish text may read foreign in Spain or Argentina, Brazilian Portuguese in Portugal, French of France in Quebec:
  accepted for speed; reviews in those stores go to `support-agent`.
- Three languages at once triple the review load in December; the language cut (D9) keeps one slow review from holding
  the others.
- Every later change pays for five values per string. Accepted, as with German.
- The capital helper touches English and German formatters: its test proves byte-identical output for both.
- The paywall line is a visible change for German users: copy reviewed by `ux-designer` and `legal-finance-analyst`.
