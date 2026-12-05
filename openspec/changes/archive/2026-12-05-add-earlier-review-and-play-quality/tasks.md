# Tasks

BRD D306, D307, EC-REV-15 to EC-REV-24, EC-UX-91, EC-REL-07, EC-REL-08. Gate: `./gradlew assembleDebug test ktlintCheck
detekt lint` (under load `nice -n 19 ./gradlew --max-workers=2 …`). Evidence outside the repo goes to
`migrely-work/review-quality-160/`.

## 1. Facts first (no code)

- [x] 1.1 Main session, read only: on Play Console › Production › release 18 (1.5.0), expand the 3 recommendations.
  Save each one's text and its full list of classes, methods and parameters. Verify:
  `migrely-work/review-quality-160/play-recommendations.txt` exists, with the 3 headings and every listed call site.
  - Note (android-engineer, 2026-12-05): de-obfuscated with the vc18 mapping inside `Migrely-1.5.0-18.aab`. All
    three sites are in `androidx.activity:activity` 1.11.0's `enableEdgeToEdge` code; none is ours. Table and
    bytecode scan: `migrely-work/review-quality-160/call-sites.md`.

    | Play site | De-obfuscated | API | Owner |
    |---|---|---|---|
    | `c.r.b` | `androidx.activity.EdgeToEdgeApi26.setUp` | `setStatusBarColor`, `setNavigationBarColor` | androidx.activity 1.11.0 |
    | `c.u.b` | `androidx.activity.EdgeToEdgeApi29.setUp` | `setStatusBarColor`, `setNavigationBarColor` | androidx.activity 1.11.0 |
    | `c.s.s` | R8 API outline for `EdgeToEdgeApi28.adjustLayoutInDisplayCutoutMode` | `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES` | androidx.activity 1.11.0 |
- [x] 1.2 `android-engineer`: sort each listed call site as ours (with file:line) or a library's (with artifact and
  version). For each library one, check the latest stable release notes for a fix. Verify: a table in the same folder;
  tasks 3.x are closed or kept to match it.
  - Done: `call-sites.md`. Ours: none (only `SOFT_INPUT_ADJUST_RESIZE` in the two date pickers, not listed by Play).
    androidx.activity 1.13.0 (latest stable) still has the same calls (bytecode scan), so 3.1 has nothing to replace
    and 3.2 closes as library-owned. R8: AGP 9 is out of scope (D307); optimized resource shrinking goes to 3.5.

## 2. Review ask (domain → data → wiring)

- [x] 2.1 `:features:review:domain`: change `ShouldRequestReviewUseCase`:
  - trigger A (at least 1 ended migraine) or B (3 local save-days);
  - the 24-hour rule after the latest end;
  - the 07:00 to 22:00 window;
  - the session-save flag.
  Keep the order cheap first, and treat anything unreadable as no. Add one JVM test per rule and per edge:
  - EC-REV-15 to EC-REV-24;
  - 23:00 end;
  - 21:59 settle;
  - clock moved back;
  - DST day;
  - zone change;
  - deleted entries.
  Verify: `./gradlew :features:review:domain:test` green. Show each new rule red by mutating its constant or condition,
  logged.
  - Done (f18e1a3d): the calm rules live in `ReviewCalmRules`, shared with the pre-launch recheck. Domain 59 tests
    green. Mutations M1-M12 and M14 each red, log in `migrely-work/review-quality-160/mutation/`: 24 h gap,
    07:00, 22:00, 3 dates, session flag, trigger A, an unreadable end, the zone, the recheck's window and its 24 h,
    per save instead of per date, UTC dates, the deleted filter.
- [x] 2.2 Data: read the latest attack end, and count the distinct local save-days across attacks, intakes and day
  marks (stop at 3, the deleted ones left out). Verify: datasource tests on an in-memory Room with fixtures (3 marks in
  one sitting = 1 day; deleted attack not counted) green.
  - Done: `AttackDao.latestEnd`, `EntrySaveDao.latestSaveBefore` (intakes of a deleted attack left out too); the
    repository walks back at most 3 dates. emulator-5570: `AttackDaoTest` + `EntrySaveDaoTest` 25 tests, 0 failed.
    `ReviewRepositoryTest` 28 green (one sitting = 1 day, DST day, zone change, stop at 3 reads).
- [x] 2.3 Session flag: one shared observer. Every successful diary write, a backup restore and a JSON import set it;
  ProcessLifecycle ON_START clears it. Verify: tests for set, clear and rotation (stays set), and a grep listing every
  write use case that reports.
  - Done: `SessionSavesDataSource` (in memory, one per process) fed by `SessionReporting*DataSource` decorators over
    the attack, medication, day mark and backup datasources; `SessionStartObserver` on `ProcessLifecycleOwner`.
    The start-up purge, the medication list, the overuse mark and Delete all do not report.
    `SessionReportingDataSourcesTest` places every method of the four interfaces, so a new one fails until placed.
    Call sites: `migrely-work/review-quality-160/session-writes.txt`. Rotation on the device walk (5.2).
- [x] 2.4 Pre-launch recheck: before `launchReviewFlow`, check the night window again, together with the attack and the
  paywall (D130). Verify: a test where it turns 22:00 while Google Play prepares the flow; the flow is not launched and
  nothing counts.
  - Done: `RequestReviewUseCase` runs `ReviewCalmRules.stillCalm()`, which adds the 24 h rule too. Tests for 22:00
    and for a past migraine added while Play prepared; M9 and M10 red.
- [x] 2.5 `:features:history:ui`: the "15 or more days" notice writes the D188 safety mark when it shows. Verify: a UI
  test showing the notice writes the mark; the use-case test then gives no ask for 3 days.
  - Done (30a8c976): `ChronicNoticeMarkTest` 4 green, M15 (no effect) 3 red. The mark is the one
    `ShouldRequestReviewUseCaseTest` reads (EC-REV-21 test).

## 3. Play quality

- [x] 3.1 Deprecated edge-to-edge calls that are ours (from 1.2): replace each one. If `SOFT_INPUT_ADJUST_RESIZE` is
  listed, the date pickers use IME insets instead. The keyboard rows EC-UX-61 and D192 must still pass. Verify: the
  pickers' keyboard tests and `DatePickerScreenTest` green; `git grep -n 'SOFT_INPUT_ADJUST_RESIZE\|setStatusBarColor\|
  setNavigationBarColor' -- '*/src/main/*'` gives 0 lines.
  - Closed: Play lists no call of ours (1.2). `SOFT_INPUT_ADJUST_RESIZE` stays: Play does not name it.
- [x] 3.2 Calls that are a library's: update only that library, and only if a stable release removes the call. Otherwise
  record it as library-owned. Verify: `./gradlew :app:dependencies` diff shows only that library, or the record names it.
  - Closed, library-owned: `androidx.activity` 1.13.0 still makes the same calls (`call-sites.md`). No update.
- [x] 3.3 Edge-to-edge walk (`android-engineer`, emulator-5570, API 36), on every top-level screen, dialog, attack mode,
  the safety card and Warning signs:
  - gesture and 3-button navigation;
  - portrait and landscape;
  - display cutout on (Developer options › Simulate a display with a cutout);
  - 100% and 200% font;
  - one pass on an API 26 image (QA's, through qa-engineer).
  Fix each overlap on its screen. Verify: `walk.md` with one row per state; an English control for any failure.
  - Done on emulator-5570 (API 36, physical 1080x2400 @420), debug build of 24f9d7ff, 2026-12-05. 16 states (gesture
    or 3-button × cutout off or `cutout.emulation.tall` × portrait or landscape × font 1.0 or 2.0) × 6 screens: attack
    mode with "Still going?", Home, History, Settings, Warning signs, the reminder-time dialog. For each: a dump, the
    window insets and a screenshot; `walk/overlap.py` lists every text or touch target of the app that meets the status
    bar, the navigation bar or the cutout. Result: 96 of 96 captures on the intended screen, **0 overlaps**. Negative
    control: the navigation bar frame moved over "Migraine ended" is flagged (2 overlaps). The first run's 10 dialog
    captures stayed on Settings (the script's path, not the app) and were rerun from Home, all 0. Table:
    `migrely-work/review-quality-160/walk/e2e-table.md`; captures in `walk/e2e/`. No edge-to-edge code changed in this
    change, so this is the 1.6.0 baseline. Not done here: the API 26 pass, which is QA's (5.4).
- [x] 3.4 `:app` R8 guard (D5): a task that fails the release build in these cases:
  - `-dontoptimize`, `-dontshrink` or `-dontobfuscate` in the R8 configuration;
  - `android.enableR8.fullMode=false`;
  - a missing configuration file.
  Verify: 4 negative controls, each red with its named message and then reverted: a planted rule in
  `proguard-rules.pro`, the `gradle.properties` line, a deleted file, and a consumer rule from a test library. The clean
  tree is green, logged.
  - Done (75d7f96c): `:app:checkReleaseR8Configuration` reads AGP's own `outputs/mapping/release/configuration.txt`
    (80 sections, every consumer rule), runs after `minifyReleaseWithR8` and before `assembleRelease`/`bundleRelease`.
    Controls, each exit 1 with its message, then reverted: NC1 `-dontoptimize` in `proguard-rules.pro`, NC2
    `android.enableR8.fullMode=false`, NC3 configuration deleted (`-x minifyReleaseWithR8`), NC4 `-dontobfuscate` as a
    consumer rule of `:designsystem`. Clean tree exit 0, 0 files changed. Log: `r8-controls-*.log`.
- [x] 3.5 An R8 fix that Play's detail asks for (if any): one commit. Verify: release APK smoke (task 5.2) green, or that
  commit reverted under D307 (5).
  - Done (8771f6c4, one commit): `android.r8.optimizedResourceShrinking=true` (AGP 8.13 marks it experimental).
    Release APK 4,919,337 -> 4,415,324 bytes; package and permissions EQUAL (aapt2 badging). Of our strings only
    `sky_rain` and `subscription_plans_title` went, both unused in code. Release smoke green (5.2), so it stays.
    "Upgrade AGP to 9" needs AGP 9: proposed as its own later change (D307).

## 4. Docs

- [x] 4.1 `docs/release/whats-new.md` 1.6.0 draft: one line on fixes, if 3.x changed anything visible. Do not mention
  the review ask (D129: nothing points at it). `medical-reviewer` is not needed unless a health word appears. Verify: the
  counts per language.
  - Closed, no line: nothing in 3.x is visible (no edge-to-edge code changed; R8 changes are invisible), and D129 keeps
    the review ask out of the notes.

## 5. Verify

- [x] 5.1 Gate and permissions. Verify: gate exit 0 with the test count; `:app:checkReleasePermissions` exit 0 with
  INTERNET 0.
  - Done on 24f9d7ff: gate exit 0, 4269 unit tests, 0 failed (1.5.0: 4199). Release permissions: the same 6 as 1.5.0,
    INTERNET 0. Instrumented: datasource `AttackDaoTest` + `EntrySaveDaoTest` 25/25 on emulator-5570.
  - Final gate on a5935800 (after the review fix, develop merged in, archive): exit 0, 4269 unit tests, 0 failed;
    INTERNET 0. DAO instrumented after the fix: 41/41.
- [x] 5.2 Release APK smoke on emulator-5570 (R8 build), covering the D102 flows:
  - start;
  - attack start and end;
  - History;
  - medications;
  - reminders;
  - JSON backup and import;
  - CSV;
  - PDF;
  - Insights;
  - the test purchase sheet;
  - Delete all data.
  Then the review flow: with the debug clock, a qualifying state launches `FakeReviewManager` or the Play sheet.
  Verify: `smoke.md` and no crash in logcat.
  - Done: release APK of 24f9d7ff (sha256 1aff2ab0…, R8 + optimized resource shrinking) over S0 on emulator-5570.
    Passed: start, attack start, pain level, the medication sheet, details, end, History, Insights and Doctor
    report (paywall), Settings, Reminders, Warning signs, About, licences, JSON backup (SAF, 2573 B), CSV (516 B),
    JSON import (Add, "Nothing new"), Delete all data (back to onboarding). Crash buffer 0; no FATAL or
    NotFoundException in logcat. Not reachable on 5570 (no Play Store): the purchase sheet, the PDF (Premium) and
    Play's review sheet. Log: `walk/smoke.log`.
  - Review rules, debug build (FakeReviewManager stores a request), emulator-5570, log `walk/review-walk-*.log`:
    | Row | State | Expected | Stored requests |
    |---|---|---|---|
    | R0 | 5 migraines, fifth-migraine paywall shows itself at launch | no ask (D130) | 0 |
    | R1 | 1 ended 8 days ago, 20:15, new session | ask | 1 |
    | R2a | same, zone moved to 23:17 | no ask (night) | 0 |
    | R2b | Period toggled on Home, zone back to 20:17, Home settles again | no ask (session save) | 0 |
    | R2c | rotation in the same session | no ask (flag kept) | 0 |
    | R2d | to the background and back (ON_START) | ask | 1 |
    | R3 | save at night, process killed (`kill -9`), relaunch at 20:18 | ask (flag clear) | 1 |
    | R4 | attack in progress | no ask | 0 |
    | R5 | latest migraine ended 2 h ago | no ask (24 h) | 0 |
    | R6 | control for R2b: night launch, no save, daytime, Home settles again | ask | 1 |
- [x] 5.3 `code-reviewer` on the PR; fix the real findings.
  - Done: FIX FIRST at 24f9d7ff, one S3: `@Transaction` dropped from `AttackDao.byId` by the `latestEnd` insert. Fixed
    in 44e7e48f (generated `byId` transactional again; DAO tests 41/41 on emulator-5570). Re-check at 3ce6c502: MERGE.
- [ ] 5.4 `qa-engineer` Go/No-Go within the 2-hour box:
  - review rules: a JVM test run plus one device check that nothing shows in attack mode or after 22:00;
  - edge-to-edge: API 36 with 3-button navigation in landscape with a cutout, plus API 26, on attack mode, a dialog and
    Warning signs;
  - R8: the release smoke list on the release SHA;
  - `:app:checkReleasePermissions`.
  Verify: the QA verdict file.
- [ ] 5.5 After 1.6.0 is live: the Play ratings count and average every Monday in /hafta; the recommendation count on
  the 1.6.0 release page; a review 4 weeks after live. Verify: tracker T89 and T90 rows.
- [ ] 5.6 Archive: `openspec archive add-earlier-review-and-play-quality --yes`, then `openspec validate --specs
  --strict`. The archive keeps each spec's Purpose: update `in-app-review`'s to name D306 and
  EC-REV-01…24 by hand. Verify: all specs valid, and `grep -n D306 openspec/specs/in-app-review/spec.md` hits the Purpose.
