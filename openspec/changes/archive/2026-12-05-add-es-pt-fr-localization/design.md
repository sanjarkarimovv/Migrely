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

| Language | Folder | Text | Regions served | Voice (confirmed by `ux-designer`, 2026-12-02) |
|---|---|---|---|---|
| Spanish | `values-es` | one neutral text, no regional words | every `es-*` | "tú" |
| Portuguese | `values-pt` | Brazilian | every `pt-*`, pt-PT as a known limit | "você" |
| French | `values-fr` | France | every `fr-*`, fr-CA as a known limit | "vous" |

Why language-level folders: Android matches `es-MX`, `es-419` and `es-US` to `values-es`, so one folder reaches all of
them. A `values-pt-rBR` folder would leave a Portuguese (Portugal) phone in English, which is worse for her than the
Brazilian text. Regional variants wait for evidence.

Voice, confirmed by `ux-designer` (task 1.1, 2026-12-02): Spanish "tú", Portuguese (Brazil) "você", French "vous".
Of 15 migraine apps in each Play store, 14 use that form; TalkBack, Apple and Microsoft's style guides use the same
forms. No language mixes forms: no "usted" or voseo in Spanish, no "tu/teu" in Portuguese, no "tu" in French. Buttons
and menu items use the infinitive with no pronoun (es "Guardar", pt "Salvar", fr "Enregistrer"); running text uses the
imperative of the chosen form (es "Anota", pt "Anote", fr "Notez").

- **No gendered word addresses the user.** Most people with migraine are women, and a masculine default excludes them.
  Rewrite instead: es "¿Estás seguro?" becomes "¿Quieres borrar…?", "No estoy seguro" becomes "No lo sé"; fr "Êtes-vous
  sûr ?" becomes "Voulez-vous vraiment… ?"; no French past participle that agrees with "vous". Never "o(a)", "@", "x",
  "·e" or "-e".
- Calm and adult, as in German: no exclamation marks (so no "¡"), no diminutives, slang, emoji or cheerleading.
- The brand takes no article in es and fr ("en Migrely", "dans Migrely"); pt says "o Migrely".

Regional words (binding for UI words; health words follow D5): Spanish uses only words every es-* region reads the same
way ("teléfono", "archivo", "tocar", "tomar"; never "celular", "móvil", "fichero", "pulsar", "coger", "vale"); if none
exists, the sentence is rewritten. Portuguese follows Google pt-BR terms ("tela", "Salvar", "Compartilhar", "Excluir",
"arquivo", "Configurações", "o app") and says "telefone". French is French of France with "téléphone", "appuyer",
"application", no "week-end" and no écriture inclusive. In each language one verb deletes data (es Borrar, pt Excluir,
fr Supprimer) and another removes an item from a list (Quitar, Remover, Retirer).

Open copy choices, decided by `ux-designer` in each language's copy task (3.1, 4.1, 5.1; lead decision 2026-12-02):
es "Ajustes" or "Configuración" (ux leans "Ajustes", 13 letters is the top-bar budget); "Análisis" or "Estadísticas"
for Insights in all three (medical: "análisis" also means a lab test); fr "De fond" or "Préventif" for the preventive
kind; a gender-neutral "doctor report" in es and pt within the length limits (D5 row "doctor report").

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
PDF. The internal legal draft (2026-12-02) treats the PDF's language as a main characteristic of what Premium sells, so
leaving it out is a misleading-omission risk under EU, Spanish and Brazilian consumer rules and Play's subscription
policy: the line is needed in all four non-English languages, German included.

Placement (`ux-designer`, task 1.1; lead decision 2026-12-02): inside the paywall's headline block, directly under the
lead text, in every paywall entry (onboarding, patterns, report, Insights, Settings, change plan), so it is seen and read
by TalkBack before the plan cards and the buy button. Today's order is headline, plans with the buy button, Restore,
benefits, so a line under the report benefit would come after the buy button. Style as `report_pdf_language_note`
(`bodyMedium`, `onSurfaceVariant`, no icon, not a heading, not a live region, no `maxLines`). It stays in Loading, Ready,
Unavailable and Unreachable and is gone in the success state, which replaces the offer.

When it shows: only when the app's language, as resolved by D2, is not English. Not `locales[0]`: on `[ru-RU, en-US]` the
app is English while `locales[0]` is Russian (flagged by the legal draft). Task 2.3 proves it with a test, and the report
screen's own check at `ReportScreen.kt:446` gets the same fix if it differs.

Copy, key `subscription_pdf_language_note` (no "for now", no "yet": that would promise a translation):

| Lang | Text | Status |
|---|---|---|
| en | The PDF report for your doctor is in English. | Final; kept for the gate, never shown |
| de | Der PDF-Bericht für deine Arztpraxis ist auf Englisch. | Final from `ux-designer` |
| es | El informe en PDF para tu médico está en inglés. | Draft; follows D5 row "doctor report" |
| pt | O relatório em PDF para o médico está em inglês. | Draft; same |
| fr | Le rapport PDF pour votre médecin est en anglais. | Draft |

`legal-finance-analyst` reads the final text in all five. The same disclosure goes on the Play product benefit and the
full description of each listing (D10).

## D5. Translation and glossary

Who and how: as D195 (8) and the German design D5. `android-engineer` drafts each language from the glossary below and
the English source (never from the German); `ux-designer` owns the copy; `medical-reviewer` passes every health and
safety key per language; `legal-finance-analyst` checks subscription and privacy keys. No outside translation service.

**Health terms: reviewed (medical-reviewer, non-clinician, 2026-12-02).** Sources: the official ICHD-3 translations
(Spanish, Brazilian Portuguese by the Sociedade Brasileira de Cefaleia, French by SFEMC), the Spanish Neurology
Society's medication-overuse paper, MedlinePlus en español, sante.fr, Brazil's Ministry of Health, the NHS migraine page
for the safety lists. No clinician and no native speaker has read them (T31). Nothing here is "medically reviewed".
The glossary decides terms; every health key still needs its own PASS (tasks 3.2, 4.2, 5.2).

| English (app) | Spanish | Portuguese (Brazil) | French | Rule |
|---|---|---|---|---|
| migraine (condition) | migraña | enxaqueca | migraine | Never "jaqueca" or "migrânea" in the app. FR on the same-as-English list |
| one migraine (episode) | migraña; "crisis de migraña" in full on the safety page | enxaqueca; "crise de enxaqueca" | migraine; "crise de migraine" | Never "ataque" or "attaque" (read as seizure or stroke). Bare "crisis/crise" is fine away from the safety page ("Para una crisis") |
| seizure or fit (warning sign) | una convulsión | uma convulsão | des convulsions | **Seizure rule:** on the safety page never "crisis", "crise", "crise convulsiva/convulsive" or "crise d'épilepsie", so a seizure cannot be read as a migraine episode |
| headache | dolor de cabeza (app); cefalea (store, site) | dor de cabeça (app); cefaleia (store, site) | mal/maux de tête (app); céphalée (store, site) | Plain word in the app |
| aura | aura | aura | aura | Same-as-English list in all three |
| trigger | desencadenante | gatilho | déclencheur ("facteurs déclenchants" in a title) | Co-occurrence only (D174); never "causa", "provoca", "cause", "provoque" in Insights |
| simple painkiller | analgésico simple | analgésico simples | **antalgique simple** | One term everywhere; the "simple(s)" qualifier stays in the overuse titles too (never bare "analgésicos/antalgiques"); triptans are always named on their own |
| examples (Ibuprofen, paracetamol, aspirin) | **Ibuprofeno, paracetamol (acetaminofeno), ácido acetilsalicílico** | **Ibuprofeno, paracetamol, ácido acetilsalicílico** | Ibuprofène, paracétamol, aspirine | No brand, as German avoided "Aspirin" |
| triptan | triptán, plural **triptanes** | **triptana, plural triptanas** | triptan, triptans | Examples: es "Sumatriptán, rizatriptán, zolmitriptán"; pt "Sumatriptana, rizatriptana, zolmitriptana"; fr as English (list) |
| combination or other | Combinación u otro | Combinação ou outro | Combiné ou autre | |
| attack medication | medicación para las crisis | medicamentos para crise | traitement de crise | Never "contra la migraña / contra a enxaqueca / contre la migraine" (D174) |
| kind: For an attack / Preventive | Para una crisis / Preventivo | Para uma crise / Preventivo | Pour une crise / De fond or Préventif | FR choice: `ux-designer` (D1) |
| medication overuse headache (store, site only) | cefalea por uso excesivo de medicación | cefaleia por uso excessivo de medicamentos | céphalée par abus médicamenteux | Never in app strings, no acronyms (CUEM, CEM, MOH) |
| mild / moderate / severe | Leve / Moderado / Intenso | Leve / Moderada / Forte | Légère / Modérée / Sévère | ES not "grave" (also means dangerous) |
| your local emergency number | **el número local de emergencias** | **o número de emergência** | **le numéro d'urgence** | No digits (D95, D171); keeps "number" as English does so card and page match (D173). Never "urgencias", "pronto-socorro", "les urgences" (the hospital department) |
| Don't drive yourself to hospital | No conduzcas tú al hospital… | Não dirija até o hospital… | Ne prenez pas le volant pour aller à l'hôpital… | Always ends on calling the number |
| get urgent medical advice | busca atención médica urgente | procure atendimento médico urgente | consultez un médecin en urgence | No "today", "now", "immediately" unless English says it |
| not a medical device | **no es un dispositivo médico (producto sanitario)** | não é um dispositivo médico | n'est pas un dispositif médical | Lead decision 2026-12-02, below. Never "producto sanitario" alone. The "doesn't diagnose, treat or prevent" sentence stays in every language |
| doctor report | informe para tu médico | relatório para o médico | rapport pour votre médecin | Lead decision: medical row 16. Never "informe médico", "relatório médico", "rapport médical", "compte rendu médical". `ux-designer` may propose a gender-neutral es/pt form within the length limits (not a blocker) |
| doctor visit (lock screen) | "Tu cita es el %1$s" | "Seu compromisso é em %1$s" | "Votre rendez-vous est le %1$s" | Lock-screen test words (case-insensitive): es médic, doctor, consulta, migraña, cefalea, cabeza, premium; pt médic, doutor, consulta, enxaqueca, cefaleia, cabeça, premium; fr médecin, docteur, consultation, migraine, céphalée, tête, premium (D168, D169) |
| Insights | Análisis or Estadísticas | Análises or Estatísticas | Analyse or Statistiques | `ux-designer` chooses (D1); never "Hallazgos", "Descobertas", "Découvertes" |
| period (menstrual) | menstruación | menstruação | règles | Never "regla" or "período" for menstruation |
| period (time span) | **"Fechas" or "Intervalo" as a label; "en estas fechas" in text** | período | période | ES never "período/periodo": everyday Spanish for menstruation |
| stiff neck (meningitis sign) | rigidez en el cuello | rigidez no pescoço | raideur de la nuque | Only with the high temperature and meningitis signs |
| neck pain (symptom chip) | Dolor de cuello | Dor no pescoço | Douleur au cou | Never rigidez, rígido, raideur, raide |
| meningitis; very high temperature | meningitis; fiebre muy alta | meningite; febre muito alta | méningite; très forte fièvre | |
| nausea / vomiting | Náuseas / Vómitos | Náusea / Vômitos | Nausées / Vomissements | |
| sensitivity to light / sound / smell | Sensibilidad a la luz / al sonido / a los olores | Sensibilidade à luz / ao som / a cheiros | Sensibilité à la lumière / au bruit / aux odeurs | |
| dizziness | Mareo | Tontura | **Étourdissements** | FR never "vertiges" (vertigo) |
| aura symptoms over 1 hour | síntomas del aura | sintomas da aura | symptômes de l'aura | Keep "at a time" |
| rash not fading under a glass | …manchas en la piel que no desaparecen al presionar un vaso | manchas na pele que não somem ao pressionar um copo | taches sur la peau qui ne s'effacent pas sous un verre | Skin-colour note word for word (D173) |
| Did it help? and answers | ¿Te ayudó? No ayudó / Un poco / Mucho / Por completo | Ajudou? Não ajudou / Um pouco / Muito / Completamente | Cela vous a-t-il aidé ? Pas du tout / Un peu / Beaucoup / Complètement | Same words in `medication_helped_*` and `insights_helped`; never "alivio", "alívio", "soulagement" |
| chronic_notice | "15 o más días con migraña en %1$s. Son muchos. Háblalo con tu médico." | "15 ou mais dias com enxaqueca em %1$s. É bastante. Converse com seu médico." | "15 jours de migraine ou plus en %1$s. C'est beaucoup. Parlez-en à votre médecin." | Never "crónica", "crônica", "chronique" (a diagnosis) |
| progress_* | neutral counts | neutral counts | neutral counts | Never "mejor", "éxito", "solo"; "melhor", "sucesso", "só", "apenas"; "mieux", "succès", "seulement", "ne … que" (D55) |
| settings_about_doctor | "…y antes de empezar, dejar o cambiar un medicamento." | "…e antes de começar, parar ou trocar um medicamento." | "…et avant de commencer, d'arrêter ou de modifier un traitement." | The "before" is mandatory |
| Premium, Free | Premium, Gratis | Premium, Grátis | Premium, Gratuit | In-app labels; the listing avoids "free" words (D304 (12)) |
| DELETE keyword | DELETE; label "Escribe DELETE" | DELETE; "Digite DELETE" | DELETE; "Tapez DELETE" | Unchanged ASCII |

**Spanish "not a medical device" (lead decision 2026-12-02):** "no es un dispositivo médico (producto sanitario)". The
internal legal draft wants Spain's statutory term present (EU MDR and Real Decreto 192/2023 say "producto sanitario");
`medical-reviewer` found that "sanitario" alone reads as a public toilet in parts of Latin America (RAE), where
"dispositivo médico" is the regulator's word. The parenthesis serves both. The same formula goes in the app, the listing
and any Spanish page; `legal-finance-analyst` reads the final copy.

**Overuse and indicator strings** (`overuse_title_*`, `overuse_body_*`, `indicator_*`). Every body says "puede", "pode"
or "peut" where English says "can". The counts are ICHD-3 numbers, not safe limits (D151). Reference meaning, ux owns
the final copy and any word change goes back to `medical-reviewer`: titles es "Analgésicos simples / Triptanes /
Combinaciones u otros medicamentos / Medicación para las crisis en %1$d de los últimos 30 días"; pt "Analgésicos simples /
Triptanas / Combinações ou outros medicamentos / Medicamentos para crise em %1$d dos últimos 30 dias"; fr "Antalgiques
simples / Triptans / Associations ou autres médicaments / Traitements de crise pris %1$d jours sur les 30 derniers".
Banned in these keys only (case- and accent-insensitive, whole word; full lists in `medical-reviewer`'s glossary of
2026-12-02, which the engineer copies into each language's review packet):

- **ES:** límite, limitar, máximo/a, tope, umbral, permitido/a, aceptable, tolerable, seguro/a, sin riesgo, sin peligro,
  inofensivo, peligro, peligroso, demasiado(s), exceso, excesivo/a, uso excesivo, sobreuso, de más, abuso, abusar,
  cefalea por, CUEM, crónica/o, rebote, adicción, dependencia, diagnóstico, suspender, suspende, dejar de, deja de,
  interrumpir, retirar, reducir, reduce, disminuir, bajar la dosis, pausa, descanso, evitar, evita, no tomes, debes,
  deberías, tienes que, hay que, recomendado, recomendación, se recomienda, pauta, guía, directriz, referencia, dentro de,
  por debajo de, hasta + number, alcanzado, alcanzaste, superado, superaste, normal.
- **PT:** limite, limitar, máximo/a, teto, permitido/a, aceitável, tolerável, seguro/a, sem risco, sem perigo,
  inofensivo, perigo, perigoso, demais, em excesso, excesso, excessivo/a, uso excessivo, abuso, abusar, cefaleia por, CEM,
  crônica/o, rebote, vício, viciar, dependência, diagnóstico, suspender, parar, pare, interromper, retirar, largar,
  reduzir, reduza, diminuir, pausa, descanso, evitar, evite, não tome, você deve, deveria, precisa, recomendado,
  recomendação, diretriz, referência, dentro de, abaixo de, até + number, atingido, atingiu, ultrapassou, normal.
- **FR:** limite, limiter, seuil, maximum, maximal/e, plafond, autorisé/e, permis, toléré, acceptable, sûr/e, sans
  danger, sans risque, sécurité, inoffensif, danger, dangereux, trop, excès, excessif/ve, surconsommation, surutilisation,
  mésusage, abus, céphalée par, CPAM, chronique, rebond, dépendance, accoutumance, addiction, diagnostic, arrêter,
  arrêtez, arrêt, cesser, sevrage, réduire, réduisez, diminuer, pause, éviter, évitez, ne prenez pas, vous devez, vous
  devriez, il faut, recommandé, recommandation, référence, en dessous de, sous + number, jusqu'à + number, atteint,
  dépassé, normal.

Scope: "dejar, parar, arrêter" are allowed in `settings_about_doctor`, where "before" frames them; trigger names such as
"Demasiado sueño" are outside. On the safety page bare "crisis/crise" and "urgencias", "pronto-socorro", "les urgences"
are banned too.

Typography (`ux-designer`, task 1.1): Spanish and Portuguese “…” with ‘…’ inside; French « … » with U+00A0 inside and
“…” within. French apostrophe ’ (U+2019). The ellipsis is "…". The only no-break space is U+00A0: before French ? ! : ;
» and after «, between every number and its unit, and before % in Spanish and French ("25 %"); Portuguese writes "25%".
The only hyphen is U+002D; avoid hyphenated compounds in titles, buttons and chips where another form exists. Never
U+202F, U+2011, U+2010, U+2009, U+2007, U+00AD or a zero-width character: Figtree lacks all of the first five and
Fraunces all but U+2010 (fontTools, 2026-12-02). Sentence case in titles; weekday and month names lower case in running text,
capitalised only at the start of a line (D3).

Plurals: every `plurals` in es, pt and fr has "one", "many" and "other". **"many" is the "other" text, byte for byte**:
the app's counts never reach a million. French and Brazilian Portuguese put 0 into "one", which is correct in both
("0 jour", OQLF; "0 dia", Brazilian norm). So a "one" value always keeps its `%d`, never spells out "un/une/um/uma",
and contains nothing that agrees with the user or a typed name. A Portuguese (Portugal) phone puts 0 into "other" (CLDR
`pt_PT`), which also reads correctly. `ux-designer` reads every pt and fr "one" value with 0 and 1.

Click labels: TalkBack's frames (google/talkback `strings_compositor.xml`) are es "Toca dos veces para %s", pt "Tocar duas
vezes para %s" and fr "Appuyer deux fois pour %s"; long press adds "y mantén pulsado", "e mantenha pressionado", "et
maintenir enfoncé". Each label keeps its own key and is a lower-case infinitive phrase with no final punctuation, for
example `settings_privacy_policy_action` es "leer la política de privacidad completa", pt "ler a política de
privacidade completa", fr "lire toute la politique de confidentialité". The walk confirms the frames on the device's
TalkBack. An English frame around a per-app language is the known limit.

## D6. The gate per language

`LocalizationCompletenessTest` runs every D195 check once per language in `APP_LANGUAGES` minus English:

1. sibling `values-<lang>/strings.xml` for every module; 2. same names after `translatable="false"`; 3. placeholders and
   array lengths; 4. same-as-English values only from `l10n/<lang>/same-as-english.txt`; 5. words over 16 only from
   `l10n/<lang>/long-words.txt` with `seen YYYY-MM-DD`; 6. `locales_config` equals `APP_LANGUAGES` equals the folders;
   7. no invisible breaks, no plain space between a number and its unit (units per language: min, h, %, mg, and the
   German list).

New for this change:

8. no U+202F, U+2011, U+2010, U+2009 or U+2007 in any value of any language (German included; `values-de` had no
   U+202F or U+2011 on 2026-12-02, the engineer checks the rest);
9. French only: no plain space before "?", "!", ":", ";", "»" or "%" and none after "«" (each needs U+00A0), and no
   ASCII `\'` apostrophe (’ U+2019 instead);
10. every es, pt and fr `plurals` has "one", "many" and "other", and "many" equals "other" byte for byte (Android Lint
    `MissingQuantity` may already require "many"; the test makes it explicit either way).

The German lists move to `l10n/de/` unchanged. Failure messages name the language. Negative controls, each shown red and
reverted: a missing Spanish string; a Portuguese `%1$d` turned into `%1$s`; a French value copied from English not on
the list; a 17-letter Spanish word not on the list; `values-fr` deleted in one module; `fr` removed from
`locales_config` only; a U+202F in a Portuguese value; a U+2010 in a German value; a French "?" after a plain space; a French
`\'`; a Spanish plural without "many"; a Portuguese "many" that differs from its "other".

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
- `ux-designer`'s predicted hot spots (task 1.1, from the code and the German walk, no device yet): attack mode, top
  bar titles, the paywall, Delete all data and dialog titles are expected longest in French; "Did it help?" at 130% and
  the licences title in Spanish; the home date header in Portuguese. Where the ranking script disagrees, walk both.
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
  research's proposals, at least 4 screenshots per language with the de-DE method (the first should carry the privacy
  point), feature graphic, and the site's language statements on the day 1.5.0 is live. `medical-reviewer` and
  `legal-finance-analyst` read every listing and caption.
- **Names (lead decision 2026-12-02, internal legal draft):** "Migrely: Registro de migrañas", "Migrely: Registro de
  enxaqueca" (30 characters, no slack; "Migrely: Enxaqueca e cefaleia" is the accepted fallback) and "Migrely: Journal de
  migraine" stay drafts (French typography puts U+00A0 before ":"; `aso-seo-specialist` decides it for the title, 29
  characters then). "Diario", "Diário" and "Suivi" are descriptive and free to use, but never as the first word
  after the colon, because a similarly named competitor's titles start that way; they may appear in the descriptions.
  No competitor is named in any public text.
- **Register search before any listing publish:** automated access to the official trademark registers (EUIPO/TMview,
  OEPM, INPI BR, INPI FR) was blocked on 2026-12-02, so no name is cleared. A human runs that search (about 20 minutes)
  before the listings go live; the owner decides who. The brand question against the similarly named competitor stays open, possibly closer in
  Spanish and Portuguese than in German.
- **Same disclosure in each listing:** Play product benefit 1 names the English PDF, as the German one does (candidates
  es "Informe PDF para tu médico (inglés)", pt "Relatório PDF para o médico (inglês)", fr "Rapport PDF pour votre
  médecin (anglais)", 40-character limit), and the full description has one line that the PDF, the CSV and the privacy
  policy are in English.
- Store wording from `medical-reviewer`: "cefalea por uso excesivo de medicación", "cefaleia por uso excessivo de
  medicamentos", "céphalée par abus médicamenteux"; "migraña y menstruación / enxaqueca e menstruação / migraine et
  règles", never "migraña menstrual" as something the app tracks.
- The owner: Play uploads and listings, never during an open Play review.

## Known limits (recorded, not fixed here)

- The privacy policy page stays English for Spanish, Portuguese and French users, as for German; the app says so in each
  language. Whether that suffices (GDPR art. 12, LGPD) is on the lawyer's list.
- Spain's new withdrawal-function rule (consumer law art. 106 bis, in force 2027-01-25) is out of scope; the lawyer
  decides whether it touches a purchase in Google's checkout.
- Policy citation: Google Play's Impersonation policy is answer/9888374; answer/9888077 is the Deceptive Behavior policy
  (earlier internal notes cited it for impersonation).
- fr-CA may expect "instrument médical" (Health Canada) rather than "dispositif médical": not verified, part of the
  fr-CA known limit.
- No native speaker, linguist or clinician has read any of the three languages (T31).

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
