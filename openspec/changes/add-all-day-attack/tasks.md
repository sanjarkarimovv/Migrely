# Tasks

BRD D308, EC-ATK-26 to EC-ATK-34. Gate: `./gradlew assembleDebug test ktlintCheck detekt lint`. Evidence goes in
`migrely-work/all-day-326/`. ux-designer gives the copy and the switch layout before task 4.

## 1. Domain

- [ ] 1.1 `isAllDay(start, end, zone)` and `allDayRange(date, zone)` in the attack domain, with JVM tests:
  - a normal day;
  - a DST day of 23 h and one of 25 h;
  - a zone with DST at midnight;
  - an attack read from another zone;
  - a hand-picked 00:00–23:59;
  - an end of 23:58, which is not all day;
  - an attack in progress.
  Verify: the domain module's tests green, with one mutation shown red.

## 2. Presentation

- [ ] 2.1 Add-past ViewModel:
  - the switch state and the date are kept in saved state;
  - a date of today moves to yesterday when the switch turns on;
  - the defaults come back when it turns off;
  - "Add migraine" stores `allDayRange`.
  Tests cover rotation and process restore, and a double tap gives one attack. Verify: tests green.
- [ ] 2.2 Details presenter:
  - "on" sets the day's range;
  - "off" sets the D30 times;
  - for an attack that started today the switch stays off and the reason shows;
  - the pain entries rule runs.
  Verify: tests green.
- [ ] 2.3 History, Insights and report mappers:
  - History: the "All day" row and its TalkBack text;
  - Insights: the timed-only denominator and the note line;
  - report: Start and Duration show "All day".
  Verify: mapper tests, including EC-ATK-30 with only all-day migraines.

## 3. Data

- [ ] 3.1 No schema change. Verify: `git diff origin/develop -- '*/schemas/*'` is empty, and a backup round-trip test
  keeps an all-day attack all day.

## 4. UI

- [ ] 4.1 The switch on the add screen and in details, plus the "All day" labels and the strings in en, de, es, pt and
  fr (ux-designer copy). Verify: Compose tests for the switch, the date limit and the labels;
  `LocalizationCompletenessTest` green.

## 5. Docs

- [ ] 5.1 A line in the release notes draft for the version this ships in. No health word. Verify: the counts per
  language.

## 6. Verify

- [ ] 6.1 Gate and permissions. Verify: gate exit 0 with the test count; `:app:checkReleasePermissions` exit 0.
- [ ] 6.2 Device walk on emulator-5570, API 36:
  - add yesterday as all day;
  - overlap and merge it;
  - turn the switch off and back on in details;
  - History and TalkBack;
  - Insights;
  - the PDF;
  - CSV;
  - a JSON round trip;
  - 200% font and landscape;
  - a zone change.
  Verify: `walk.md` with one row per EC-ATK-26 to EC-ATK-34.
- [ ] 6.3 `code-reviewer`, then `qa-engineer` within the 2-hour box: add, details, History with TalkBack, the PDF,
  and an upgrade from 1.5.0 with data. Verify: the QA verdict.
- [ ] 6.4 Archive with `openspec archive add-all-day-attack --yes`, then update each touched spec's Purpose to name D308
  if it lists its decisions, and run `openspec validate --specs --strict`. Verify: all valid.
- [ ] 6.5 After release, tell `team-lead` so support-agent can draft the follow-up reply to the #326 reviewer.
  Verify: the tracker row.
