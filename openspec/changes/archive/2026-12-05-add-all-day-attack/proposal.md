# Proposal

## Why

GitHub #326. On 2026-12-04 a Play reviewer gave 5 stars and asked to "log the duration of an attack as 'all day'".
The owner replied that it is coming "in an upcoming update", with no date given, and we keep that promise. Today "Add a
past migraine" always asks for a start and an end time. Someone who spent the whole day in a dark room often does not
know the times, and has to make them up.

## What Changes

- **D308:** an "All day" switch on "Add a past migraine" and in an attack's details. It applies to one date before
  today. It stores an ordinary attack from the start of that date to one minute before the next date starts, in the
  phone's zone. "All day" is recognised from that shape, so there is no new field.
- History, details and the doctor report show "All day" in place of times. TalkBack reads the row as "<date>, all day".
- An all-day migraine counts everywhere as one migraine and one migraine day. Insights counts it by weekday but not by
  time of day, and a line says so.
- CSV and the JSON backup are unchanged: the CSV still lists 00:00, 23:59 and 1439 minutes.
- In details, turning the switch on or off, or changing the date while it is on, overwrites the times. So each shows
  a message with Undo that restores the old times and the removed pain entries.
- Every overlap, merge, pain, safety-card and 72-hour rule works as it does today.

## Out of scope

- A multi-day or "since yesterday" range: a migraine across midnight is logged with times.
- "All day" for today or for an attack in progress: the switch appears on the add screen and in details, never in
  attack mode or on "Migraine started".
- A new database column, a Room migration, or any CSV or backup format change.
- Any health sentence. medical-reviewer is not needed unless the copy changes that.
- A reply to the reviewer when this ships: that is support-agent and the owner's call.

## Capabilities

### New Capabilities
- None.

### Modified Capabilities
- `past-attacks`: adds "An all-day migraine".
- `attack-details`: adds "All day in details".
- `attack-history`: adds "All-day migraines in History".
- `doctor-report`: adds "All-day migraines in the report".
- `trigger-insights`: "When migraines come" leaves all-day migraines out of time of day.

## Impact

- **Code:**
  - The attack domain gets one shared rule, "is all day", in the attack's own zone.
  - Features touched: past-attacks UI and presentation, attack-details, history rows, the insights time-of-day count,
    and the report mapper.
  - The strings come in five languages.
- **Data:** none. The Room schema stays at 7, the backup and CSV formats are unchanged, and no permission is added.
- **Release:** aimed at 1.6.0, after T89 and T90. It does not hold the 1.6.0 cut: if it is not merged and walked by the
  cut, it ships in the next growth release (D308 (12)).
- **BRD:** D308, EC-ATK-26 to EC-ATK-37, section 13 row 69. UX: `docs/ux/326-all-day.md`.
