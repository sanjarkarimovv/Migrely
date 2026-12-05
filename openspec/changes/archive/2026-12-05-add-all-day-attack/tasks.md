# Tasks

BRD D308, EC-ATK-26 to EC-ATK-37. Gate: `./gradlew assembleDebug test ktlintCheck detekt lint`. Evidence goes in
`migrely-work/all-day-326/`. ux-designer gives the copy and the switch layout before task 4.

## 1. Domain

- [x] 1.1 `isAllDay(start, end, zone)` and `allDayRange(date, zone)` in the attack domain, with JVM tests:
  - a normal day;
  - a DST day of 23 h and one of 25 h;
  - a zone with DST at midnight;
  - an attack read from another zone;
  - a hand-picked 00:00–23:59;
  - an end of 23:58, which is not all day;
  - an attack in progress.
  Verify: the domain module's tests green, with one mutation shown red.
  Done: in the shared `features/attackdays/domain` `AllDay` (`range`, `isAllDay`), since History, Insights and the
  report need it too. `AllDayTest` 13 tests. Mutation (end at midnight) 7 of 19 red, log `mutation-allday.log`.

## 2. Presentation

- [x] 2.1 Add-past ViewModel:
  - the switch state and the date are kept in saved state;
  - a date of today moves to yesterday when the switch turns on;
  - the defaults come back when it turns off;
  - "Add migraine" stores `allDayRange`.
  Tests cover rotation and process restore, and a double tap gives one attack. Verify: tests green.
  Done: `AddPastAttackViewModelTest`, `PastAttackDraftUiModelTest`, `PastAttackKeyboardOrderTest`,
  `AddPastAllDayRestoreTest` (restore keeps switch and date; double tap adds once). Mutation of both double-tap
  guards red (`mutation-doubletap.log`).
- [x] 2.2 Details presenter (amended 2026-12-05):
  - "on" sets the day's range;
  - a free date sets that day's range; an overlapping date offers only Change the date (no merge); off keeps the D30
    times inside the date; the same date is a no-op (amended after review, PR #334);
  - each of the three emits a message with Undo, via `UndoTimesChangeUseCase`, restoring the old start, end and
    removed pain entries; if entries were removed, the existing points-removed message is used;
  - the switch is hidden while in progress, and disabled with the reason for an attack that started today.
  Tests cover:
  - Undo after on, after off and after a date change, with and without removed entries (EC-ATK-35);
  - a double-tap on Undo;
  - Undo with storage full;
  - a restore inside the window and after it (EC-ATK-36);
  - an overlap and the same date (EC-ATK-37).
  Verify: tests green, with one Undo case shown red by mutation.
  Done: `ChangeAllDayUseCaseTest` 18 tests, `AttackDetailsViewModelTest`. Mutation (Changed drops removed entries)
  2 of 143 red, log `mutation-undo.log`. Restore inside and after the window and process death: walk 6.2.
- [x] 2.3 History, Insights and report mappers:
  - History: the "All day" row and its TalkBack text;
  - Insights: the timed-only denominator and the note line;
  - report: Start and Duration show "All day".
  Verify: mapper tests, including EC-ATK-30 with only all-day migraines.
  Done: History (`HistoryAllDayRowTest`, mapper tests), Insights (`InsightsCalculatorTest`, `InsightsAllDayTest`
  incl. only all-day), report (`ReportDocumentMapperTest`, `ReportCalculatorTest`).

## 3. Data

- [x] 3.1 No schema change. Verify: `git diff origin/develop -- '*/schemas/*'` is empty, and a backup round-trip test
  keeps an all-day attack all day.
  Done: schemas diff 0 lines; `BackupRoundTripTest.givenAnAllDayMigraine_…` (instrumented, 6.1);
  `AttacksCsvMapperTest` all-day row `2026-10-23 00:00,2026-10-23 23:59,1439,…`.

## 4. UI

- [x] 4.1 The switch, the Date row and "Change the date" on the add screen and in details, plus the "All day" labels
  and the strings in en, de, es, pt and fr, all per `docs/ux/326-all-day.md`. The flip message's copy comes from
  ux-designer (it is not in the ux spec yet). Verify: Compose tests for the switch, the date limit and the labels;
  `LocalizationCompletenessTest` green.
  Done: strings in 5 languages from the ux table; Compose tests above. LocalizationCompletenessTest: gate 6.1.

## 5. Docs

- [x] 5.1 A line in the release notes draft for the version this ships in. No health word. Verify: the counts per
  language.
  Done: `docs/release/whats-new.md` 1.6.0 draft: en-US 145, de-DE 114, es-419 96, pt-BR 102, fr-FR 126 of 500.

## 6. Verify

- [x] 6.1 Gate and permissions. Verify: gate exit 0 with the test count; `:app:checkReleasePermissions` exit 0.
  Done: gate exit 0, 4362 JVM tests, 0 failed; checkReleasePermissions exit 0, no INTERNET. Connected:
  `:datasource:implementation` 144/0 (the all-day round trip included); `:designsystem` 70/1, the one
  `MonthSkyCalendarTest.leadingEmptyDaysPushTheFirstDayToItsWeekday`, untouched by this branch (no designsystem diff),
  also red at the default display: already #277 (S4), reproduction added there; not caused here.
- [x] 6.2 Device walk on emulator-5570, API 36:
  - add yesterday as all day;
  - overlap and merge it;
  - turn the switch off and back on in details, with Undo each time, and once after killing the process;
  - change the date while all day, onto a day with an attack;
  - History and TalkBack;
  - Insights;
  - the PDF;
  - CSV;
  - a JSON round trip;
  - 200% font and landscape;
  - a zone change.
  Verify: `walk.md` with one row per EC-ATK-26 to EC-ATK-37.
  Done: `migrely-work/all-day-326/walk.md`, 26 rows, all pass; one product finding on row 14 (merge after a date
  move keeps the old date). Data and settings restored EQUAL.
- Review fixes (code-reviewer, FIX THEN MERGE, 4 findings; lead decisions 2026-12-05):
  - Date move merge (finding 1, option (a)): `ChangeAllDayResultDomainModel.Overlaps.mergeable` is false for MoveTo,
    carried to `TimeErrorReasonUiModel.Overlaps.mergeable`; `TimeErrorLines` shows no "Merge them" then. "Off" keeps
    the D30 times on the date, moving both back when the end would pass 23:59. Red first: `ChangeAllDayUseCaseTest` 2,
    `AllDayOverlapMergeTest` 1 (its "on" twin is the negative control), log `red-review-fixes*.log`.
  - Snap under a minute (finding 2): the simpler rule, a whole day never snaps (`AttackTimesPlacer.place(snaps)`);
    an overlap of seconds is named like any overlap (the card on add, the line on the switch) and a merge merges.
    Red first: `CreatePastAttackUseCaseTest`, `ChangeAllDayUseCaseTest`, `MergeAttacksUseCaseTest` 1 each, `red-snap.log`.
  - `PastAttackDraftUiModel.withAllDayOn` (finding 3): accepted in the UI model. The draft is the screen's saved
    state and the rule is one `minOf` on the date the domain already gave (`latestAllDayDate`); moving it would add a
    use-case round trip on every switch tap for no new rule.
  - Gate on 39ea417f: exit 0, 4372 JVM tests, 0 failed, checkReleasePermissions in the gate (no INTERNET). Device
    re-walk rows 27-28 in walk.md: a date move onto Nov 23 shows the overlap with no "Merge them" and stores nothing;
    the control (switch on over the same day) still shows "Merge them". Restored EQUAL.
  - EC-ATK-33 (finding 4): `AddIntensityPointUseCaseTest` 10/10 inside an all-day migraine is the first maximum;
    walk.md reworded to say the card itself was not re-shown on the device.
- [x] 6.3 `code-reviewer`, then `qa-engineer` within the 2-hour box: add, details, History with TalkBack, the PDF,
  and an upgrade from 1.5.0 with data. Verify: the QA verdict.
  Done: code-reviewer FIX THEN MERGE (4 findings), fixed above; re-check of f60bde51..0ab594ae: MERGE, no new
  findings. The `qa-engineer` check runs in the 1.6.0 Go/No-Go: team-lead puts walk.md and the new strings in that
  brief (coordinator, 2026-12-05), so the QA verdict is recorded there, not here.
- [x] 6.4 Archive with `openspec archive add-all-day-attack --yes`, then update each touched spec's Purpose to name D308
  if it lists its decisions, and run `openspec validate --specs --strict`. Verify: all valid.
- [ ] 6.5 After release, tell `team-lead` so support-agent can draft the follow-up reply to the #326 reviewer.
  Verify: the tracker row.
