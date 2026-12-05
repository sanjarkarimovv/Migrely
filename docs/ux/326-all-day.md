# #326: "All day" switch, copy and layout (ux-designer decisions)

Change `add-all-day-attack` (change 69), BRD D308, EC-ATK-26 to EC-ATK-34, design D3 to D5, task 4.1 input. Base
`origin/develop` 258babb6. Read only: `AddPastAttackScreen.kt`, `AttackTimeSection.kt`, `HistoryScreen.kt` (attack
row), `InsightsSections.kt` (time of day), `ReportDocumentMapper.kt` (columns), `MigrelyDatePicker`, and the existing
strings in en, de, es, pt and fr. No device was used.

The person: the day after a long attack, slow, one hand, often in a dim room. They spent yesterday in the dark and do
not know when it started or ended. They want to say "the whole day" in one tap and go.

## 1. What changes from the design as written

- **There is no date row today.** "Started" and "Ended" each hold a date and a time ("Thu 3 Dec, 14:00"). D3 says "the
  date row stays": so when "All day" is on, the two rows are **replaced by one "Date" row**. It reuses `TimeRow` (label,
  value, tap to change, inline error and "Merge them" under it) and opens `MigrelyDatePicker` (designsystem, already
  used by Reminders), from 1 Jan 2000 to **yesterday** in the attack's zone. No new component.
- **Details: turning the switch on must be undoable (CHANGE to D308 (9), for product-manager).** "On" overwrites the
  attack's real start and end. "Off" brings back the D30 defaults, not the old times, so a wrong tap loses the times the
  person once entered, which falls under data loss. Show the same message with Undo that a time change in details
  shows today (`snackbar_undo_times_description`, "Undo the time change"), restoring the previous start and end, and
  any pain entries the pain-entries rule removed. Accepted in #331, which extends it to every flip, off and a date
  change included (EC-ATK-35…37); the message text is in section 3.
- **Details: the date can be changed while "All day" is on.** The Date row is tappable (an untappable row next to
  tappable ones reads as broken). Picking a date stores that date's whole day through the existing overlap and merge
  path. An addition to tasks 2.2 for product-manager to accept.
- **The overlap card's "Change the times" says "Change the date" while "All day" is on**, and focus goes to the Date
  row (today it goes to Started, which is then not on screen).

## 2. Add a past migraine

```
[<-]  Past migraine
When was it? You can add the pain level and the rest next.

All day                                        ( o)   <- one row, whole row toggles, 56 dp min
For when you don't know the times.

Started      Thu 3 Dec, 14:00                          (switch off: as today)
Ended        Thu 3 Dec, 16:00
Duration 2 h 0 min

[            Add migraine            ]
```

Switch on:

```
All day                                        (o )
For when you don't know the times.

Date         Wed 2 December                            (one row; tap opens the day picker)

[            Add migraine            ]
```

- Order (keyboard and TalkBack): top bar, intro, the switch row, Date (or Started, Ended), Duration, the overlap card or
  "Add migraine". The switch row is one Tab stop; Space or Enter toggles it.
- Default date when it turns on: the start's date if it is before today, otherwise yesterday (D3; EC-ATK-26). From
  History with a past day chosen (D30), that day stays. Turning it off gives the D26/D30 times for the date shown.
- "Duration" is hidden while on; the switch already says it.
- The rows below the switch change with a gentle height ease of about 200 ms (`animateContentSize`); with reduced
  motion they change at once. No other movement.
- Saved state: the switch and the date survive rotation and process death with the picked times (EC-ATK-34).
- "Add migraine" with the switch on stores `allDayRange(date, zone)`; the double-tap guard is unchanged.

## 3. Attack details, "Time" section

| Attack | What shows |
|---|---|
| In progress | No switch. Started and "In progress" as today (D308 (2): the switch is not for a running attack) |
| Ended, started before today, timed | Switch off with the helper, then Started, Ended, Duration as today |
| Ended, started before today, all day | Switch on with the helper, then the Date row; no Duration |
| Ended, started today | Switch off and **disabled**; under it, in place of the helper, the reason "Today isn't over yet. You can choose “All day” from tomorrow." Then Started, Ended, Duration |

- The switch row sits first in the section, under the title "Time" (es "Horas", pt "Horários", fr "Horaires", de
  "Zeit").
- On: the attack becomes its start date's whole day (D308 (9)). The message with Undo shows (section 1). If pain entries
  fall outside, the existing rule and its message run.
- Off: the D30 times for that date appear in Started and Ended, ready to change.
- Every flip (on, off, or a date change while on) shows a message with Undo (D308 (9) as amended in #331, EC-ATK-35).
  If pain entries were removed, the existing `message_points_removed` shows. If none were, `message_time_changed`
  ("Time changed.") shows. Both use the existing action `attack_snackbar_undo` ("Undo") and the TalkBack label
  `snackbar_undo_times_description` ("Undo the time change"). Choosing the same date again changes nothing and shows
  no message (EC-ATK-37).
- An overlap on "On" or on a date change shows inline under the Date row with "Merge them", as time rows do today.
- Disabled switch: its label keeps full text contrast (only the switch track uses the disabled colour), and the reason
  uses `onSurfaceVariant`, as the helper does. Both are checked on dark and light.

## 4. TalkBack

- Switch row, one merged node: "All day, For when you don't know the times, switch, off" (the role and state come from
  `toggleable(role = Role.Switch)` on the row; the label and helper are its text). Disabled: "All day, Today isn't over
  yet. You can choose All day from tomorrow, switch, off, disabled".
- Date row: "Date, Wed 2 December. Change the date, now Wed 2 December" (the `TimeRow` pattern: label, then the
  description).
- History row: "<date>, all day, <peak>. Opens its details." (`attack_all_day_description`). The date is spoken in
  full, as the start is today.
- When the switch turns on and the date moves from today to yesterday, nothing extra is announced: the Date row is the
  next stop and says the new date.

## 5. Read surfaces

- **History row and day list:** visible "<date> · All day" (`attack_all_day_row`), with the peak on the right as
  today. The date uses the row's own short date (as in "Wed 2 Dec"), with the weekday capitalised at the start (D3).
- **Insights, "By time of day":** after the bars, and before the zone note, the line `insights_all_day_note` shows when
  at least one migraine in the period is all day. If every migraine in the period is all day, the section shows its
  title and this line only: no "Most often…", no "No single time of day stands out", no bars (EC-ATK-30). "X of N"
  counts only timed migraines.
- **PDF (English only):** Start "<date>, all day" in the report's date style; Duration "All day". CSV unchanged.

## 6. Copy

All five languages follow each file's existing voice: du, tú, você, vous; sentence case; button and row labels as
nouns, actions in the infinitive. Quotes: de „…“, es and pt “…”, fr «⍽…⍽». "⍽" here means U+00A0 (fr: before ? : and
inside « »). Module: attack unless noted.

| Key | en | de | es | pt-BR | fr |
|---|---|---|---|---|---|
| `time_all_day` (switch label) | All day | Ganzer Tag | Todo el día | O dia todo | Toute la journée |
| `time_all_day_summary` (helper) | For when you don't know the times. | Wenn du die Uhrzeiten nicht weißt. | Para cuando no sabes las horas. | Para quando você não sabe os horários. | Si vous ne connaissez pas les horaires. |
| `time_all_day_not_today` (reason) | Today isn't over yet. You can choose “All day” from tomorrow. | Heute ist noch nicht vorbei. Ab morgen kannst du „Ganzer Tag“ wählen. | Hoy todavía está en curso. Podrás elegir “Todo el día” a partir de mañana. | Hoje ainda não terminou. Você poderá escolher “O dia todo” a partir de amanhã. | La journée n’est pas encore terminée. Vous pourrez choisir «⍽Toute la journée⍽» dès demain. |
| `time_date` (row label) | Date | Datum | Fecha | Data | Date |
| `time_change_date` (row description) | Change the date, now %1$s | Datum ändern, jetzt %1$s | Cambiar la fecha, ahora %1$s | Mudar a data, agora %1$s | Modifier la date, actuellement %1$s |
| `picker_date_title` | Which day was it? | Welcher Tag war es? | ¿Qué día fue? | Que dia foi? | Quel jour était-ce⍽? |
| `picker_date_none` | Pick a day | Tag auswählen | Elige un día | Escolha um dia | Choisissez un jour |
| `past_change_date` (overlap card, all-day mode) | Change the date | Datum ändern | Cambiar la fecha | Mudar a data | Modifier la date |
| `attack_all_day_row` (history) | %1$s · All day | %1$s · Ganzer Tag | %1$s · Todo el día | %1$s · O dia todo | %1$s · Toute la journée |
| `attack_all_day_description` (history) | %1$s, all day, %2$s. Opens its details. | %1$s, ganzer Tag, %2$s. Öffnet die Details. | %1$s, todo el día, %2$s. Abre los detalles. | %1$s, o dia todo, %2$s. Abre os detalhes. | %1$s, toute la journée, %2$s. Ouvre les détails. |
| `insights_all_day_note` (insights) | All-day migraines are not counted by time of day. | Migränen mit „Ganzer Tag“ zählen nicht nach Tageszeit. | Las migrañas marcadas como “Todo el día” no se cuentan por momento del día. | As enxaquecas marcadas como “O dia todo” não entram na contagem por período do dia. | Les migraines notées «⍽Toute la journée⍽» ne sont pas comptées par moment de la journée. |
| `message_time_changed` (details message after a flip that removed no pain entries) | Time changed. | Zeit geändert. | Horas cambiadas. | Horários alterados. | Horaires modifiés. |

- The picker's Cancel and OK reuse `attack_picker_cancel` and `attack_picker_confirm`.
- The flip message reuses the existing Undo action and its TalkBack label in each language: en "Undo" / "Undo the time
  change", de "Rückgängig" / "Zeitänderung rückgängig machen", es "Deshacer" / "Deshacer el cambio de hora", pt
  "Desfazer" / "Desfazer a mudança de horário", fr "Annuler" / "Annuler le changement d’horaire". No new key. "Time
  changed." uses each language's word for the section the switch sits in (Zeit, Horas, Horários, Horaires), so the
  message, the section and the Undo label say the same thing. It matches the short past form of "Saved." and
  "Undone.".
- PDF strings are English only, in the report mapper: "all day" (after the date in Start) and "All day" (Duration).
- Why each choice:
  - The label is the reviewer's own words in English. In the other languages it is the everyday phrase, and the same
    phrase is quoted in the reason and in the Insights note, so the reader recognises the switch.
  - The helper names the person's reason (#326: they do not know the times), not the stored 00:00–23:59, which is
    internal.
  - The reason says when the switch will work, so it is not a dead end. "Hoy todavía está en curso" avoids the Spain
    and Latin America split between "no ha terminado" and "no termina". pt-BR "Hoje ainda não terminou" is the plain
    Brazilian form.
  - The Insights note quotes the label in de, es, pt and fr: the adjective forms ("ganztägig", "de todo el día") read
    as a different thing. The English sentence is D308's own.
  - "Date" and "Change the date, now %1$s" mirror the existing "Started" row ("Change when it started, now %1$s") in
    each language.
- **Health wording:** none. No line names a symptom, a cause, a risk or advice. medical-reviewer is not needed
  (D308 (11)), unless they want to read the Insights note, which is a counting rule.
- **Length** (longest in the five): the switch label fr 16 (en 7), the helper pt 38 (en 34), the reason fr 90 (en 61),
  the Insights note fr 88 (en 49). All are in rows that wrap; none is in a top bar, chip or two-per-row button.

## 7. Font, orientation, API 26

- **200% font, portrait:** the switch row is a `Row` with the texts `weight(1f)` and the switch at the end, aligned to
  the label's first line. The label and helper wrap at spaces, the switch keeps its 48 dp target, and the whole row is
  the touch target (56 dp minimum). The Date row wraps like the time rows ("Wed 2 December" fits; longer locales wrap
  under the label as Started does today).
- **Landscape:** the page keeps its 640 dp maximum width and scrolls. The row needs no special case.
- **Day picker at 200% and landscape:** `MigrelyDatePicker`'s own rules (D127): the fixed top row with Cancel, title and
  OK, the calendar scrolling under it. Days after yesterday are drawn disabled and cannot be focused.
- **API 26:** Material 3 `Switch` and the date picker already ship on API 26 (Reminders uses the same picker). Nothing
  specific to API 26.
- **Dark and light:** no new colours. The switch uses the theme's switch colours, as in Settings. Attack details and
  the add screen are not attack mode, so both themes apply.
- **RTL:** the switch moves to the start edge; "·" separators and the date read in the locale's order.

## 8. What I could not judge without a device

- The switch row and the reason at 200% in fr on a 360 dp wide phone (expected: label 1 line, reason 3 to 4 lines).
- TalkBack's actual reading of the merged switch row on API 26 and 36 (order: name, helper, role, state).
- Whether the height ease, when the time rows hide, keeps the "Add migraine" button under a thumb that just tapped the
  switch. The rows below the switch move, and the button sits lower: a quick second tap should land on nothing. Check
  it in the walk (6.2).
