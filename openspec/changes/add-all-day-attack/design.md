# Design

## Context

- An attack has a start, an optional end and its zone (`start_zone_id`). The Room DB is at version 7.
- Add-past defaults: D26, and D30 for a chosen day. Times are picked in the attack's own zone.
- The PDF Duration column shows `durationOf(Duration.between(start, end))` (`ReportDocumentMapper.kt`).
- The CSV shows minutes (D72).
- Insights buckets each migraine's start hour in its own zone.

## Decisions

### D1. Shape, not flag
"All day" means `start == date.atStartOfDay(zone)` and `end == nextDate.atStartOfDay(zone) - 1 minute`.
- This needs no migration and no format change, so backup, restore, CSV and old versions keep working. 1.5.0 would
  simply show 00:00–23:59.
- The end sits 1 minute before midnight so that the attack stays on one date in every count that works by day, and so
  that the next date's all-day migraine does not overlap it.
- A user who picks 00:00 and 23:59 by hand gets "All day", which is what those times mean.
- One pure function in the attack domain (`isAllDay(start, end, zone)`) is used by History, details, Insights and the
  report. Each layer maps it into its own model; no UI layer computes it.

### D2. Zones and DST
- `atStartOfDay(zone)` gives the first valid instant of a date. Where a DST change happens at midnight, that is 01:00.
- The end is the next date's first instant minus 1 minute. The test is done in the attack's stored zone, so travel does
  not change the answer.

### D3. Add screen
- One switch above the times. When it is on, one "Date" row (`TimeRow` plus `MigrelyDatePicker`, from 1 Jan 2000 to
  yesterday in the attack's zone) replaces Started and Ended. The overlap card's "Change the times" reads "Change the
  date" and moves focus to the Date row. Layout and copy: `docs/ux/326-all-day.md` (PR #330).
- The switch state and the date live in the saved state, like the picked times.
- Turning the switch on moves a date of today to yesterday, and the date picker stops at yesterday.
- Turning it off restores the D26 and D30 defaults for the picked date.
- The existing overlap and merge path runs unchanged.

### D4. Details (amended 2026-12-05, ux-designer, lead decision)
- The switch sits in the times section. It is hidden while the attack is in progress. For an attack that started
  today it is off and disabled, with the reason under it.
- On: the attack becomes its start date's whole day, and the Date row replaces Started and Ended.
- Off: the attack goes to the D30 times for its date. These are not the old times. The times stay inside the date: if
  the D30 end would pass 23:59, both times move back so the 2 h are kept. Nothing else lies on an all-day date, so
  "off" can never overlap and never reaches the merge path.
- While it is on, the Date row is tappable. A free date stores that day's whole day. Picking the same date again is a
  no-op.
- A date that overlaps another attack is refused, offering only "Change the date" (lead decision (a), 2026-12-05,
  after a code-reviewer finding). The reason: `MergeAttacksUseCase` covers the edited attack's old stored range on
  purpose ("never shrinks", tested since 1.0.0). A moved all-day attack would therefore stretch across every day in
  between, and a merge has no Undo. The plain time-edit merge is unchanged.
- Both directions, and a date change, overwrite the real times, which is a data-loss risk. So each one shows a message
  with Undo, built on the existing `UndoTimesChangeUseCase`, which restores the previous start, end and removed pain
  entries:
  - if pain entries were removed, the existing points-removed message;
  - otherwise a new short message, with copy from ux-designer. The ux spec gives none, because today's details screen
    shows an Undo only when pain entries are removed.
- The Undo window, rotation and process restore follow `in-app-messages` "Messages survive rotation and short
  interruptions". No new rule is needed there.
- The change autosaves like a time edit.

### D5. Read surfaces
- History rows and TalkBack: "All day".
- Insights time of day: the all-day migraines are filtered out, the denominator is the timed count, and a note line is
  added.
- PDF: Start shows the date and "All day", Duration shows "All day".
- CSV is left as it is: it is the raw data.

## Risks

- **A hand-entered 00:00–23:59 turns into "All day".** Accepted, as stated in D1.
- **1.5.0 or a restored older app shows 00:00–23:59.** Accepted: the data stays correct.
- **The five-language strings could slip.** The gate's completeness check enforces them.
