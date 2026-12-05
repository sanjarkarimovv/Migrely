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
- One switch above the times. When it is on, the date row stays and the time rows are hidden.
- The switch state and the date live in the saved state, like the picked times.
- Turning the switch on moves a date of today to yesterday, and the date picker stops at yesterday.
- Turning it off restores the D26 and D30 defaults for the picked date.
- The existing overlap and merge path runs unchanged.

### D4. Details
- The switch sits in the times section.
- Off: the attack goes to the D30 times for its date.
- On: the attack becomes that date's whole day. For an attack that started today, the switch stays off and the reason
  shows below it.
- The change autosaves like a time edit, and the pain entries rule runs.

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
