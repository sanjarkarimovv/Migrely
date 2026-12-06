# 1.7.0: doctor report (PDF) strings in 5 languages

Change `add-doctor-report-languages` (D309). The control and formats are in `170-language.md`. Source:
`ReportDocumentMapper.kt` and `ReportRecordsDomainMapper.kt` on `origin/develop` 060afb0d. The English column is the
shipped text, unchanged (medical rule: translate as is).

**Rules that bind every row** (medical-reviewer and legal-finance-analyst, 2026-12-06; glossary
`migrely-work/l10n-150/medical-glossary.md`; voice D304):
- A label that also exists in the app uses the app's shipped string, named in the "App key" column.
- Spanish never uses "período/periodo" for a time span ("estas fechas", "intervalo"). The trigger "Period" is
  menstruation in all four languages.
- Never "crónica, crônica, chronique, chronisch"; never "límite, limite, Grenzwert"; never "alivio, alívio, soulagement,
  Linderung"; never "informe médico, relatório médico, rapport médical".
- Notation: "⍽" is U+00A0. French puts it before `: ; ? ! %` and inside « ». Quotes: de „…“, es and pt “…”, fr «⍽…⍽».
  Hyphen U+002D; ranges use the en dash as English does ("1–3").
- **M** = medical-reviewer reads this row per key (12-08). **L** = legal reads it.

## 1. Page frame

| Key | en | de | es | pt-BR | fr | App key | Rev |
|---|---|---|---|---|---|---|---|
| `pdf_title` | Migraine diary report | Bericht aus dem Migränetagebuch | Informe del diario de migraña | Relatório do diário de enxaqueca | Rapport du journal de migraine | | M |
| `pdf_footer` | Patient-entered data. Not a diagnosis. | Von der Patientin oder dem Patienten selbst eingetragene Daten. Keine Diagnose. | Datos anotados por el paciente. No es un diagnóstico. | Dados anotados pelo paciente. Não é um diagnóstico. | Données saisies par le patient. Ce n’est pas un diagnostic. | | M L |
| `pdf_page` | Page %1$d of %2$d | Seite %1$d von %2$d | Página %1$d de %2$d | Página %1$d de %2$d | Page %1$d sur %2$d | | |
| `pdf_credit` | Made with Migrely, a personal migraine diary app. Not a medical device. migrely.health | Erstellt mit Migrely, einer persönlichen Migränetagebuch-App. Kein Medizinprodukt. migrely.health | Hecho con Migrely, una app personal de diario de migraña. No es un dispositivo médico (producto sanitario). migrely.health | Feito com o Migrely, um app pessoal de diário de enxaqueca. Não é um dispositivo médico. migrely.health | Réalisé avec Migrely, une application personnelle de journal de migraine. Ce n’est pas un dispositif médical. migrely.health | quoted by `report_credit_switch_summary` | M L |
| `pdf_period` | %1$s to %2$s (%3$s). Made with Migrely on %4$s. | %1$s bis %2$s (%3$s). Erstellt mit Migrely am %4$s. | Del %1$s al %2$s (%3$s). Hecho con Migrely el %4$s. | De %1$s a %2$s (%3$s). Feito com o Migrely em %4$s. | Du %1$s au %2$s (%3$s). Réalisé avec Migrely le %4$s. | | |
| `pdf_days` (plural, `%3$s` above) | one: %d day · other: %d days | one: %d Tag · other: %d Tage | one: %d día · other: %d días | one: %d dia · other: %d dias | one: %d jour · other: %d jours | | |

- The footer and credit keep both parts (medical rule 3). The device terms are legal's: de "Medizinprodukt", es
  "dispositivo médico (producto sanitario)", pt "dispositivo médico", fr "dispositif médical". The credit stays one
  line (legal).
- "el paciente / pelo paciente / le patient" is the generic form doctors read in these languages; German names both,
  as the app's German does. Medical may prefer otherwise; the English says "Patient-entered".
- The English "(1 days)" becomes a plural in every language, English included (a format fix, not a wording change).

## 2. Summary

| Key | en | de | es | pt-BR | fr | App key | Rev |
|---|---|---|---|---|---|---|---|
| `pdf_heading_summary` | Summary | Übersicht | Resumen | Resumo | Résumé | (`report_about` says "the summary") | |
| `pdf_migraine_days` | Migraine days | Migränetage | Días con migraña | Dias com enxaqueca | Jours de migraine | `stat_migraine_days` | M |
| `pdf_migraine_days_month` | Migraine days a month, on average | Migränetage pro Monat im Schnitt | Días con migraña al mes, en promedio | Dias com enxaqueca por mês, em média | Jours de migraine par mois, en moyenne | | M |
| `pdf_days_in_all` (plural) | one: %d day in all · other: %d days in all | one: %d Tag insgesamt · other: %d Tage insgesamt | one: %d día en total · other: %d días en total | one: %d dia no total · other: %d dias no total | one: %d jour au total · other: %d jours au total | | |
| `pdf_days_in_all_zero` (used when the total is 0) | 0 days in all | 0 Tage insgesamt | 0 días en total | 0 dias no total | 0 jour au total | | |
| `pdf_average_with_total` | %1$s (%2$s) | %1$s (%2$s) | %1$s (%2$s) | %1$s (%2$s) | %1$s (%2$s) | `%2$s` is `pdf_days_in_all` | |
| `pdf_migraines_started` | Migraines started | Begonnene Attacken | Migrañas que empezaron | Enxaquecas que começaram | Migraines commencées | `stat_migraines` | M |
| `pdf_medication_days` | Days with attack medication | Tage mit Akutmedikation | Días con medicación para las crisis | Dias com medicamento para crise | Jours avec traitement de crise | `stat_attack_medication_days` | M |
| `pdf_medication_days_month` | Days with attack medication a month, on average | Tage mit Akutmedikation pro Monat im Schnitt | Días con medicación para las crisis al mes, en promedio | Dias com medicamento para crise por mês, em média | Jours avec traitement de crise par mois, en moyenne | | M |
| `pdf_ichd_spans` | 30-day spans reaching an ICHD-3 8.2 medication-day threshold | 30-Tage-Zeiträume, die eine Schwelle für Medikamententage nach ICHD-3 8.2 erreichen | Intervalos de 30 días que alcanzan un umbral de días con medicación de la ICHD-3 8.2 | Períodos de 30 dias que alcançam um limiar de dias com medicamento da ICHD-3 8.2 | Périodes de 30 jours atteignant un seuil ICHD-3 8.2 de jours de prise médicamenteuse | | **M** |
| `pdf_span` | %1$s to %2$s | %1$s bis %2$s | del %1$s al %2$s | de %1$s a %2$s | du %1$s au %2$s | | |
| `pdf_none` (no span) | None | Keine | Ninguno | Nenhum | Aucune | | |
| `pdf_bed_rest` | Migraines with bed rest | Migräneattacken mit Bettruhe | Migrañas con reposo en cama | Enxaquecas com repouso na cama | Migraines avec repos au lit | `insights_bed_rest` wording | M |
| `pdf_average_peak` | Average peak pain | Stärkster Schmerz im Schnitt | Dolor máximo medio | Dor máxima média | Douleur maximale moyenne | `stat_average_peak` | M |
| `pdf_peak_not_logged` | Not logged | Nicht notiert | Sin anotar | Sem anotação | Non notée | `legend_not_logged` (fr agrees with "douleur") | |
| `pdf_fifteen_days` | A month with 15 or more migraine days | Ein Monat mit 15 oder mehr Migränetagen | Un mes con 15 o más días con migraña | Um mês com 15 ou mais dias com enxaqueca | Un mois avec 15 jours de migraine ou plus | follows `chronic_notice` | **M** |
| `pdf_yes` / `pdf_no` | Yes / No | Ja / Nein | Sí / No | Sim / Não | Oui / Non | | |

- ICHD row (medical rule 5): "ICHD-3 8.2" kept; threshold is Schwelle, umbral, limiar, seuil; no disease name and no
  advice. "alcançam" in pt, not "atingem": "atingido/atingiu" is on the app's overuse banned list. Note for medical:
  "umbral" and "seuil" are banned in the app's overuse keys; your PDF rule names them for this row only, and this
  table uses them only here.
- `pdf_none` agrees with the row's noun: es "intervalo" (m), pt "período" (m), fr "période" (f), de plural.
- The 15-days row has no "chronic" word in any language (rule 4).
- **Zero.** Which counts can be 0 when printed:
  - `pdf_days_in_all` can be 0. Migraine days and attack-medication days are often 0 in a quiet period, and the
    summary always prints both rows (`averageOf` has no empty case).
  - `pdf_days` (the period length) is never 0, because a period is at least one day.
  - `pdf_answers` is never 0, because `Not asked` shows instead.
- **How zero is written.** CLDR puts 0 in "one" for fr and pt, and Android has no "zero" form for these languages
  (`quantity="zero"` is ignored). So the code takes `pdf_days_in_all_zero` when the total is 0, in every language:
  - fr keeps "0 jour", which is standard French.
  - pt-BR needs "0 dias", because Brazilian usage puts zero in the plural and "0 dia" reads as a typo to a Brazilian
    doctor.
  - The digit stays, not "nenhum dia", so the column of numbers reads alike row to row.
  - The average next to it still prints in the PDF locale ("0,0 (0 dias no total)").

## 3. Calendar

| Key | en | de | es | pt-BR | fr | App key | Rev |
|---|---|---|---|---|---|---|---|
| `pdf_heading_calendar` | Calendar | Kalender | Calendario | Calendário | Calendrier | | |
| `pdf_legend_nothing` | Nothing logged | Nichts notiert | Nada anotado | Nada anotado | Rien de noté | | |
| `pdf_legend_pain_free` | Pain-free | Schmerzfrei | Sin dolor | Sem dor | Sans douleur | `legend_pain_free` | |
| `pdf_legend_mild` | Mild, 1–3 | Leicht, 1–3 | Leve, 1–3 | Leve, 1–3 | Légère, 1–3 | `legend_mild` | M |
| `pdf_legend_moderate` | Moderate, 4–6, or not logged | Mäßig, 4–6, oder nicht notiert | Moderado, 4–6, o sin anotar | Moderada, 4–6, ou sem anotação | Modérée, 4–6, ou non notée | `legend_moderate`, `legend_not_logged` | M |
| `pdf_legend_severe` | Severe, 7–10 | Stark, 7–10 | Intenso, 7–10 | Forte, 7–10 | Sévère, 7–10 | `legend_severe` | M |

Month titles and weekday initials come from the PDF locale (`170-language.md`), month titles with a capital first
letter.

## 4. Migraines table

| Key | en | de | es | pt-BR | fr | App key | Rev |
|---|---|---|---|---|---|---|---|
| `pdf_heading_migraines` | Migraines | Migräneattacken | Migrañas | Enxaquecas | Migraines | | |
| `pdf_no_migraines` | No migraine was logged in this period. | In diesem Zeitraum wurde keine Migräne notiert. | No se anotó ninguna migraña en estas fechas. | Nenhuma enxaqueca foi anotada neste período. | Aucune migraine n’a été notée sur cette période. | | |
| `pdf_col_start` | Start | Beginn | Inicio | Começo | Début | `time_started` | |
| `pdf_col_duration` | Duration | Dauer | Duración | Duração | Durée | `time_duration` | |
| `pdf_col_peak` | Peak | Stärkster Schmerz | Dolor máximo | Dor máxima | Douleur maximale | `pain_peak` | M |
| `pdf_col_impact` | Impact | Auswirkung | Impacto | Impacto | Impact | `section_impact` (short) | |
| `pdf_col_where` | Where it hurts | Wo es wehtut | Dónde duele | Onde dói | Localisation | `section_location` (fr: see below) | M |
| `pdf_col_symptoms` | Symptoms | Symptome | Síntomas | Sintomas | Symptômes | `section_symptoms` | |
| `pdf_col_triggers` | Triggers | Auslöser | Desencadenantes | Gatilhos | Déclencheurs | `section_triggers` without "possible" | M |
| `pdf_col_medications` | Medications | Medikamente | Medicamentos | Medicamentos | Médicaments | `section_medications` | |
| `pdf_start_cell` | %1$s, %2$s | %1$s, %2$s | %1$s, %2$s | %1$s, %2$s | %1$s, %2$s | date, then time or `pdf_all_day_start` | |
| `pdf_all_day_start` | all day | ganzer Tag | todo el día | o dia todo | toute la journée | `time_all_day`, lower case | |
| `pdf_all_day_duration` | All day | Ganzer Tag | Todo el día | O dia todo | Toute la journée | `time_all_day` | |
| `pdf_began_before` | , began before the period | , begann vor dem Zeitraum | , empezó antes de estas fechas | , começou antes do período | , a commencé avant la période | | |
| `pdf_zone_unknown` | ␠(%1$s, shown in UTC) | ␠(%1$s, in UTC angezeigt) | ␠(%1$s, se muestra en UTC) | ␠(%1$s, exibido em UTC) | ␠(%1$s, affiché en UTC) | | |
| `pdf_in_progress` | In progress | Läuft noch | En curso | Em andamento | En cours | `attack_in_progress` | |
| `pdf_minutes` | %1$d min | %1$d⍽Min. | %1$d⍽min | %1$d⍽min | %1$d⍽min | `duration_minutes` | |
| `pdf_hours_minutes` | %1$d h %2$d min | %1$d⍽Std.⍽%2$d⍽Min. | %1$d⍽h %2$d⍽min | %1$d⍽h %2$d⍽min | %1$d⍽h %2$d⍽min | `duration_hours_minutes` | |
| `pdf_peak_cell` | %1$d · %2$s | same | same | same | same | `%2$s` = pain level | |
| `pdf_level_mild` / `_moderate` / `_severe` | Mild / Moderate / Severe | Leicht / Mäßig / Stark | Leve / Moderado / Intenso | Leve / Moderada / Forte | Légère / Modérée / Sévère | `intensity_*` | M |
| `pdf_impact_none` | No impact | Keine Einschränkung | Sin impacto | Sem impacto | Aucun impact | `impact_none` | M |
| `pdf_impact_less_active` | Less active | Weniger aktiv | Menos actividad | Menos atividade | Activité réduite | `impact_less_active` | M |
| `pdf_impact_had_to_stop` | Had to stop | Musste aufhören | Tuve que parar | Tive que parar | J’ai dû arrêter | `impact_had_to_stop` | M |
| `pdf_impact_bed_rest` | Bed rest | Bettruhe | Reposo en cama | Repouso na cama | Repos au lit | `impact_bed_rest` | M |

"␠" is a normal leading space (U+0020), kept from the English.

- **French "Where it hurts":** the app's French is the question "Où avez-vous mal⍽?", which speaks to the patient. In a
  table the doctor reads, "Localisation" is the clinical column word and fits the narrow column. This is the one
  departure from medical rule 1; medical decides.
- "Triggers" drops "possible" as the English column does; the English is unchanged.
- `pdf_impact_had_to_stop` fr "J’ai dû arrêter" stays first person, as the app's answer is quoted. Same for es "Tuve
  que parar" and pt "Tive que parar".

## 5. Medications table

| Key | en | de | es | pt-BR | fr | App key | Rev |
|---|---|---|---|---|---|---|---|
| `pdf_heading_medications` | Medications | Medikamente | Medicamentos | Medicamentos | Médicaments | `section_medications` | |
| `pdf_no_medications` | No medication was logged in this period. | In diesem Zeitraum wurde kein Medikament notiert. | No se anotó ningún medicamento en estas fechas. | Nenhum medicamento foi anotado neste período. | Aucun médicament n’a été noté sur cette période. | | |
| `pdf_col_medication` | Medication | Medikament | Medicamento | Medicamento | Médicament | | |
| `pdf_col_type` | Type | Typ | Tipo | Tipo | Catégorie | `edit_category` | |
| `pdf_col_intakes` | Intakes | Einnahmen | Tomas | Tomadas | Prises | | M |
| `pdf_col_days_used` | Days used | Tage mit Einnahme | Días de uso | Dias de uso | Jours de prise | | M |
| `pdf_col_helped` | Helped a lot or completely | Deutlich oder vollständig geholfen | Ayudó mucho o por completo | Ajudou muito ou totalmente | A beaucoup ou totalement aidé | `insights_helped`; fr from `medication_helped_a_lot` / `_completely` | **M** |
| `pdf_not_asked` | Not asked | Nicht gefragt | No se preguntó | Não perguntado | Non demandé | | |
| `pdf_answers` (plural on `%2$d`) | one: %1$d of %2$d answer · other: %1$d of %2$d answers | one: %1$d von %2$d Antwort · other: %1$d von %2$d Antworten | one: %1$d de %2$d respuesta · other: %1$d de %2$d respuestas | one: %1$d de %2$d resposta · other: %1$d de %2$d respostas | one: %1$d sur %2$d réponse · other: %1$d sur %2$d réponses | `insights_helped` | |
| `pdf_type_preventive` | Preventive | Vorbeugend | Preventivo | Preventivo | Préventif | `kind_preventive` | M |
| `pdf_type_simple` | Simple painkiller | Einfaches Schmerzmittel | Analgésico simple | Analgésico simples | Antalgique simple | `category_simple` | M |
| `pdf_type_triptan` | Triptan | Triptan | Triptán | Triptana | Triptan | `category_triptan` | M |
| `pdf_type_combination` | Combination or other | Kombipräparat oder anderes | Combinación u otro | Combinação ou outro | Combiné ou autre | `category_combination` | M |
| `pdf_type_acute_not_sure` | For attacks, type not sure | Bei Attacken, Typ: nicht sicher | Para una crisis, tipo: no lo sé | Para uma crise, tipo: não sei | Pour une crise, catégorie⍽: je ne sais pas | `kind_acute` + `category_not_sure` | M |

- `pdf_col_helped` is the app's own wording for the same count (rule 7). fr is medical's CHANGE of 2026-12-06,
  exact text "A beaucoup ou totalement aidé": the quoted answers alone did not say what "Beaucoup" answers. Fit, measured
  with Roboto Bold 8.5 pt (the header cell paint): 119.0 pt against 115.2 pt usable on A4 (1.6 of 6.8 weights of 515 pt,
  less 6 pt padding) and 119.2 pt on Letter. On A4 it wraps at a word boundary into two lines ("A beaucoup ou totalement"
  100.7 pt, then "aidé"); the longest word, "totalement", is 41.5 pt. Two-line headers are normal here: de (130.8 pt)
  and es (112.3 pt, near the edge) wrap too, and the header row grows to its tallest cell. No layout change and no
  word change.
- The plural fixes "1 of 1 answers" in English too. fr and pt "one" also covers 0, but 0 never reaches it: with no
  answers the cell says `Not asked`.

## 6. Notes

| Key | en | de | es | pt-BR | fr | App key | Rev |
|---|---|---|---|---|---|---|---|
| `pdf_heading_notes` | Notes | Notizen | Notas | Notas | Notes | `section_note` | |
| `pdf_col_date` | Date | Datum | Fecha | Data | Date | `time_date` (D308) | |
| `pdf_col_note` | Note | Notiz | Nota | Nota | Note | | |
| `pdf_shortened` | Showing the latest %1$d of %2$d migraines. The summary counts all of them. | Hier stehen die letzten %1$d von %2$d Migräneattacken. Die Übersicht zählt alle. | Se muestran las %1$d migrañas más recientes de %2$d. El resumen las cuenta todas. | Mostrando as %1$d enxaquecas mais recentes de %2$d. O resumo conta todas. | Affichage des %1$d migraines les plus récentes sur %2$d. Le résumé les compte toutes. | | |
| `pdf_notes_shortened` | Notes from the latest %1$d migraines. | Notizen der letzten %1$d Migräneattacken. | Notas de las %1$d migrañas más recientes. | Notas das %1$d enxaquecas mais recentes. | Notes des %1$d migraines les plus récentes. | | |

Both counts are always above 1 (they show only when the list is cut), so they need no plural.

## 7. Records (built-in names; `ReportRecordsDomainMapper.kt`)

All are the app's shipped strings, keys `symptom_*`, `trigger_*`, `location_*` (feature `attack`). Typed custom names
are never translated.

| en | de | es | pt-BR | fr | Rev |
|---|---|---|---|---|---|
| Aura | Aura | Aura | Aura | Aura | M |
| Nausea | Übelkeit | Náuseas | Náusea | Nausées | M |
| Vomiting | Erbrechen | Vómitos | Vômitos | Vomissements | M |
| Sensitivity to light | Lichtempfindlich | Sensibilidad a la luz | Sensibilidade à luz | Sensibilité à la lumière | M |
| Sensitivity to sound | Lärmempfindlich | Sensibilidad al sonido | Sensibilidade ao som | Sensibilité au bruit | M |
| Sensitivity to smell | Geruchsempfindlich | Sensibilidad a los olores | Sensibilidade a cheiros | Sensibilité aux odeurs | M |
| Dizziness | Schwindel | Mareo | Tontura | Étourdissements | M |
| Neck pain | Nackenschmerzen | Dolor de cuello | Dor no pescoço | Douleur au cou | M |
| Stress | Stress | Estrés | Estresse | Stress | |
| Too little sleep | Zu wenig Schlaf | Poco sueño | Pouco sono | Manque de sommeil | |
| Too much sleep | Zu viel Schlaf | Demasiado sueño | Sono demais | Trop de sommeil | |
| Skipped meal | Mahlzeit ausgelassen | Saltarse una comida | Refeição pulada | Repas sauté | |
| Dehydration | Zu wenig getrunken | Deshidratación | Desidratação | Déshydratation | |
| Alcohol | Alkohol | Alcohol | Álcool | Alcool | |
| Caffeine | Koffein | Cafeína | Cafeína | Caféine | |
| Period | Periode | Menstruación | Menstruação | Règles | M |
| Weather | Wetter | Clima | Clima | Météo | |
| Bright light or screens | Helles Licht oder Bildschirme | Luz intensa o pantallas | Luz forte ou telas | Lumière vive ou écrans | |
| Smell | Geruch | Olores | Cheiros | Odeurs | |
| Physical effort | Körperliche Anstrengung | Esfuerzo físico | Esforço físico | Effort physique | |
| Travel | Reisen | Viajes | Viagens | Voyages | |
| Left side | Linke Seite | Lado izquierdo | Lado esquerdo | Côté gauche | |
| Right side | Rechte Seite | Lado derecho | Lado direito | Côté droit | |
| Both sides | Beide Seiten | Ambos lados | Os dois lados | Des deux côtés | |
| Forehead | Stirn | Frente | Testa | Front | |
| Back of the head | Hinterkopf | Parte de atrás de la cabeza | Parte de trás da cabeça | Arrière de la tête | |
| Around the eyes | Um die Augen | Alrededor de los ojos | Ao redor dos olhos | Autour des yeux | |
| Whole head | Ganzer Kopf | Toda la cabeza | A cabeça toda | Toute la tête | |

## 8. For the engineer (format, not words)

- Read these names from the app's resources in the PDF locale, so one word never has two translations. The `pdf_*`
  keys are new; where an App key is named, reuse that key rather than copying its text.
- The averages ("2.5") are `Double.toString()` today; format them with the PDF locale, one decimal ("2,5").
- `ReportDateTimeFormatter` times stay on the phone's 12/24-hour setting.
- A test keeps `report_credit_switch_summary`'s quote equal to `pdf_credit` in all 5 languages (replaces W6).
- The file name stays `migrely-report-<date>.pdf` (ASCII).
