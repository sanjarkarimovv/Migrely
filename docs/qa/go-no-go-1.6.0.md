# Release Go/No-Go: Migrely 1.6.0 (versionCode 19)

## Decision

**QA, 2026-12-06 00:55: GO** for `release/1.6.0` @ **e9daea3bf2ee23a154b502b5bd4b5614fcaca419**.

- Speed mode applied (HANDBOOK 1a). The run covered what the diff since v1.5.0 reaches (T89 D306, T90 D307, #326
  D308), plus one smoke walk. Everything else carries over from the 1.5.0 GO of 2026-12-03.
- The box was 2 hours. The run took 22:50 to 00:55 on the wall clock. **The Mac hibernated from 23:10 to 00:06**, which
  stalled the first R8 walk, so the active time was about 70 minutes. The R8 walk was rerun from the start after the
  stall, and only that rerun counts.
- **No new defect was found and no issue was filed.** `gh issue list --state open` at 00:48 shows 32 open issues: 10
  S3, 21 S4, 1 with no severity label. **None is S1 or S2.** #326 (the feature request) is still open. It is not
  QA's issue, so QA did not close it.
- The verdict covers the SHA. No upload-signed AAB of 1.6.0 existed during the run. **S-6, S-7 and S-8 were closed
  on 2026-12-06 after the tag: all pass** on `Migrely-1.6.0-19.aab`, sha256
  `f603c5ce8b9b9f080948e1cf1ec00f39217e8b9c1c7e692614bdae6817223f65`.
- **Emulator collision:** another project's AVD `Pixel_6` was running on port 5580. QA did not touch it and used
  port 5582 for both QA images, one at a time.

## Scope: what the diff reaches (v1.5.0 → e9daea3b, 42 commits, 171 files)

| Change | Reaches | Rows |
|---|---|---|
| D306 earlier review ask (change 68, PRs #328, #333) | Home after launch, `review_request_count`, Play's in-app review (FakeReviewManager in debug) | R-1 to R-4 |
| D307 edge-to-edge (`enableEdgeToEdge`) | every screen's insets, safety paths first | E-1 to E-4, A-3 |
| D307 R8 optimized resource shrinking (8771f6c4, `gradle.properties` only) | every string, drawable and layout in the R8 build | L-1 to L-5. **Rollback rule (D307): revert 8771f6c4 alone** |
| D308 all day (#326, change 69, PRs #329, #331, #332, #334, #335) | Add a past migraine, migraine details, History row, CSV, overlap and merge rules, Undo, Insights note, 5 new strings | T-1 to T-12 |
| Version 19 / 1.6.0, release notes (#336), docs, `openspec/` | `docs/` and `openspec/` are not in the APK | S-1 |

## Builds (made by QA from e9daea3b, clean detached worktree `migraine-app-qa160`)

`nice -n 19 ./gradlew --max-workers=2 :app:assembleDebug :app:assembleRelease :app:checkReleasePermissions`:
BUILD SUCCESSFUL, exit 0. There is no `keystore.properties` in the QA worktree, so the R8 build is signed with the
local debug key ("Release signed with the debug key: for local smoke only"). The 1.5.0 control is signed with the
same key.

| APK | sha256 |
|---|---|
| `r8-e9daea3b.apk` (R8 release, candidate) | `dc4cdfbd44684081d116fbed85f3e4f0cf194830aff1350529eb2bb4fad30802` |
| `debug-e9daea3b.apk` (FakeReviewManager and simulated store, used for the review and all-day rows) | `95c5d15cd8f2c79feabbb798c2ed5b04b58d9b6212573eb3ab899bd926c64689` |
| `r8-150.apk` (update base and control: 1.5.0 R8 from v1.5.0) | `99166a212c363ee3527930d73a8d60d956b6a4fe8b74ecca3c08264a8e39d447` |

Evidence: `migrely-work/qa-160/`. It holds `apk/`, `logs/`, `shots/` (png, dump and window dump per capture) and
`raw/`. The helpers are in `bin/`: `r8walk.sh`, `parity.py`, `e2e.sh`, `overlap.py`, `win26.py`, `d306.sh`,
`d308undo.sh`, `d308pd.sh` and `d308pdundo.sh`.

## Static rows

| Row | Result |
|---|---|
| S-1 Identity (`aapt2 dump badging`) | R8: `com.migrely.app`, versionCode 19, versionName 1.6.0, not debuggable |
| S-2 Permissions (`aapt2 dump permissions`, R8) | 6 uses-permission. **The sorted list equals 1.5.0's R8** (ACCESS_NETWORK_STATE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED, WAKE_LOCK, BILLING, DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION). **INTERNET 0.** `:app:checkReleasePermissions` ran in QA's build with exit 0 |
| S-3 New strings | `attack_all_day_row`, `attack_all_day_description`, `insights_all_day_note`, `time_all_day` and `message_time_changed` are present in values, de, es, pt and fr. **Control:** the same lookup prints `MISSING` for an absent key |
| S-4 Gate (carried, spot-checked) | The engineer's gate on e9daea3b (`--no-build-cache`) reports BUILD SUCCESSFUL, GATE_EXIT=0. The JUnit XML of that run has **659 files, 4372 tests, 0 failures, 0 errors**. The D306 suites are ShouldRequestReviewUseCaseTest (49), ReviewRepositoryTest (28), PlayReviewDataSourceImplTest (12), RequestReviewUseCaseTest (9), ReviewPromptViewModelTest (8), HomeReviewWiringTest (3) and HomeReviewGateRestoreTest (3). The D308 suites are ChangeAllDayUseCaseTest (21), AllDayTest (13), AttacksCsvMapperTest (7), UndoTimesChangeUseCaseTest (3), InsightsAllDayTest (3), AllDayOverlapMergeTest (2), HistoryAllDayRowTest (2) and AddPastAllDayRestoreTest (1). Every one of these suites has 0 failures |
| S-5 Open S1/S2 | 0 |
| S-6 After the tag (**closed, PASS**) | Tag `v1.6.0` (object c89b8b1c) points to 7d28761e. `git diff --quiet e9daea3b v1.6.0`: exit 0, **empty**. **Control:** the same command against `v1.5.0` gives exit 1 |
| S-7 AAB permissions (**closed, PASS**) | `bundletool dump manifest` on `migrely-work/release/160/aab/Migrely-1.6.0-19.aab` (QA's sha256 is the one above): exit 0, versionCode 19, versionName 1.6.0, no `debuggable="true"`. **6 uses-permission, the sorted list equals the 1.5.0 AAB** (`diff` exit 0) and QA's R8 APK (`diff` exit 0). **INTERNET 0.** **Control:** the same list with INTERNET added differs from the 1.5.0 list (exit 1). Evidence: `migrely-work/qa-160/aab/` |
| S-8 AAB tree (**closed, PASS**) | `built-sha.txt` next to the AAB reads `e9daea3bf2ee23a154b502b5bd4b5614fcaca419`, the SHA this GO covers. With S-6, the AAB tree equals the tag's tree |

## Update rows: emulator-5582 (Migrely_QA_API_36, 1080x2400, 420 dpi, pixel_6 emulation with a cutout)

| Row | Check | Result |
|---|---|---|
| U-0 | Negative control for the version check | `vcheck.sh 1.6.0 19` on the installed 1.5.0: **VCHECK FAIL, exit 1** |
| U-1 | 1.5.0 R8 with a diary: 1 migraine with a pain entry and Ibuprofen, plus the daily reminder at 20:00 | WorkManager spec `4842e964` ReminderWorker is enqueued. JobScheduler job earliest is +5h2m |
| U-2 | `install -r` of the 1.6.0 R8 over it | **VCHECK PASS** (1.6.0/19, not debuggable). `firstInstallTime` is unchanged, so this is a real update |
| U-3 | Data and reminder kept | `raw/db-150.txt` and `raw/db-160.txt` (attack, intensity_point, medication_intake, reminder_settings `1\|1\|1200\|1`) are **equal**. The same spec `4842e964` is still enqueued for 20:00, with its job |
| U-4 | **Smoke walk, en-US, R8** | "Migraine started" → Moderate → "Medication taken" → "Log Ibuprofen" ("Ibuprofen logged at 11:05 PM") → "Migraine ended". Home: "Migraine from 11:04 PM to 11:05 PM, peak 6 out of 10". History December lists the 1.5.0 migraine (Thu 3 Dec, severe) and today. The History bar shows Insights and Doctor report. Nothing crashed |

## R8 language walk: 1.6.0 R8, emulator-5582, API 36, font 100%, portrait

| Row | Check | Result |
|---|---|---|
| L-1 | Walk in en-US, de, es, pt and fr (`bin/r8walk.sh`): home, attack mode, Settings (3 to 4 pages), Warning signs (3 pages), paywall (2 pages), report screen (2 pages) | All 5 languages finished (EXIT=0, rerun 00:11 to 00:22). No `NO MATCH` |
| L-2 | Missing resource or blank string (`bin/parity.py`: labelled nodes per screen against en-US; raw `%s`, `%d`, `null` or a resource name in a label) | **0 flags.** home 39 in all five, attack 15 in all five. paywall and report are 12 in en-US against 13 elsewhere (the "PDF is in English" line). settings 21 to 25 and ws 15 to 18 are within tolerance. **Control:** on a copy, one fr label was replaced by `attack_all_day_row` and 10 rows of de settings were deleted. The script reports **TOKEN fr home** and **settings-1 12!**, with 2 flags |
| L-3 | Crashes | `logcat -b crash`: **0 lines** for the walk and for the whole API 36 session. `FATAL EXCEPTION` and `Resources$NotFoundException` in logcat: **0** |
| L-4 | English left in es, pt or fr (`bin/scan.py`) | es 9 dumps / 180 strings: **0 flagged**. pt 9 / 182: **0**. fr 9 / 178: **0**. **Control:** en-US against itself: 141 of 186 flagged |
| L-5 | Warning signs text on screen after resource shrinking (`bin/ws_check.py`) | **16/16 in en, de, es, pt and fr.** **Control:** es resources against the pt dumps: 0/16 |

## Edge-to-edge rows (D307)

`bin/overlap.py` reads the status bar, navigation bar and cutout frames from `dumpsys window` (InsetsSource). It
flags any Migrely node with text or a description that intersects them. **Control:** on a copy of the 3-button
portrait attack dump, the "Migraine ended" button was moved 150 px down. The script reports **OVERLAP 'Migraine ended'
… with navigationBars, 1**. The `--control` variant, which counts systemui nodes, is **void**: uiautomator dumps only
the app window, so it found 0. The moved-bounds control replaces it.

| Row | Device and mode | Attack mode | "How strong was it?" dialog | Warning signs (2 pages) |
|---|---|---|---|---|
| E-1 | API 36, gesture nav, portrait (status bar and cutout 0–128) | 0 overlaps | 0 | 0, 0 |
| E-2 | API 36, gesture nav, landscape (cutout on the left, 0–128) | 0 | 0 | 0, 0 |
| E-3 | API 36, **3-button nav** (`navbar.threebutton` overlay; nav bar 2274–2400), portrait | 0 | 0 | 0, 0 |
| E-4 | API 36, 3-button, landscape (nav bar on the right, 2274–2400; cutout 0–128) | 0 | 0 | 0, 0 |
| A-3 | API 26 (Android 8.0), 3-button, portrait and landscape. Bars come from the surface rects (`bin/win26.py`). **Control:** "Migraine ended" moved 200 px down is flagged, 1 | 0, 0 | 0, 0 (the first landscape try did not reach the dialog; the retry did) | 0, 0 per orientation |

The screenshots were also looked at (3-button landscape attack mode, API 26 landscape dialog, all-day details). Text
starts after the cutout, and buttons end before the navigation bar.

## Review ask rows (D306): debug build, emulator-5582, API 36

The observable is the stored `review_request_count` in `migrely_preferences.xml`. The debug build uses
FakeReviewManager. **Play's real sheet cannot be shown without a Play install. That is not proven here.** Seed: two
ended migraines, moved by sqlite to end more than 48 h before the run. Paywall seeded as already shown
(`paywall_shown_fifth_migraine=true`), no gap keys. Each row is a force-stop and a launcher open, 12 s on Home.

| Row | State | Count before → after |
|---|---|---|
| R-1 | **Night:** Asia/Tashkent, local 00:26 | 0 → **0** (no ask) |
| R-2 | **Attack mode:** America/New_York, local 14:26, open attack started 30 min ago; the app opens in attack mode | 0 → **0** (no ask) |
| R-3 | **Twin that asks (control):** America/New_York, local 14:26, same seed, no open attack | 0 → **1** |
| R-4 | Engineer's rows (`review-quality-160/walk/review-walk-*.log`), spot-checked | The final runs (2017: 5 rows; 2019: 2 rows, R6a night 0 and R6b daytime 1) match their expected counts. The earlier runs 2014 and 2016 mismatch because of harness carry-over (fifth-migraine paywall, count kept between rows). The engineer explains this in `rows.txt` R0 and fixed it by seeding |

The time zone was set back to Asia/Tashkent afterwards. `auto_time_zone` is 1.

## All day rows (D308, #326): debug build, emulator-5582, API 36

This is QA's independent check. The engineer's 28-row walk is in `migrely-work/all-day-326/walk.md`. QA read it and
sample-checked r27, r28 and r46.

| Row | Check | Result |
|---|---|---|
| T-1 | Add a past migraine, switch "All day" on, date Sat 5 Dec, "Add migraine" | The screen changes to a single Date row. DB: **2026-12-05 00:00 → 23:59, 1439 min, Asia/Tashkent**. Details open with the switch on |
| T-2 | Details: switch off and Undo, no pain entries | "Time changed." + Undo. The DB moves to 21:59–23:59. Undo restores **00:00–23:59** |
| T-3 | Switch on, then Undo | DB 00:00–23:59, then Undo gives back 21:59–23:59. Switching on again keeps 00:00–23:59 |
| T-4 | **Strict:** all day with 1 pain entry at 00:00 (10/10), switch off | "1 pain level outside the new time was removed" + Undo. DB: 21:59–23:59 and the entry gone. Undo: times back and the entry back (same time and value). Its row id changes from 4 to 5, because Undo writes it again. That is not a defect |
| T-5 | **Strict, process death:** all day with 2 pain entries (09:00 6/10, 17:00 3/10), switch off, HOME, `kill -9` of the app pid, launcher open, Undo | The message comes back after the restart ("2 pain levels outside the new time were removed" + Undo). Undo restores **00:00–23:59 and both entries** (`diff` of before and after: equal; `logs/pdu-*.txt`). Process death in the "Time changed." state was repeated 4 times (pd, pd2, pd3, pd4): each time the restored screen shows the message with its Undo |
| T-6 | **Date moved onto a day with migraines** (Thu 3 Dec has 2) | "This would overlap 2 migraines: Thu, Dec 3, 10:03 PM to 11:03 PM; Thu, Dec 3, 11:04 PM to 11:05 PM." **No "Merge them"** (0 matches in the dump). The DB is unchanged |
| T-7 | **Control for T-6:** a timed past migraine (Sat 5 Dec 22:36 → Sun 00:36) overlapping the all-day one | "This would overlap the migraine from Sat, Dec 5, 12:00 AM to 11:59 PM." **"Merge them" is offered.** Left unsaved, so the DB still has 3 attacks |
| T-8 | CSV export (Settings › Your data › Export for Excel, saved to Downloads) | `2026-12-05 00:00,2026-12-05 23:59,1439,Asia/Tashkent,6,Moderate,,,,,,` CRLF, header unchanged. **Control:** the timed rows in the same file read 60 and 0 minutes |
| T-9 | History row label | content-desc **"Saturday, December 5, all day, peak 6 of 10. Opens its details."** In fr: "Samedi 5 décembre, toute la journée, douleur maximale 6 sur 10. Ouvre les détails." Spoken output: the engineer's r46 log shows TalkBack said "Friday, November 20, all day, peak not recorded. Opens its details." with TalkBack on the whole row. QA did not repeat it with TalkBack |
| T-10 | **fr at 200%** | Details: "Toute la journée" / "Si vous ne connaissez pas les horaires." / "Modifier la date, actuellement sam. 5 décembre" / "Douleur maximale : 6/10", whole on screen. Switch off: "2 intensités en dehors du nouvel horaire ont été retirées" + "Annuler". Annuler restores 00:00–23:59 and both entries |
| T-11 | New strings in use | `attack_all_day_row`, `attack_all_day_description`, `message_time_changed` and `time_all_day` (History) were seen on screen in en and fr. `insights_all_day_note` was seen only through the static row and the engineer's r37 |
| T-12 | Crash buffer | 0 lines |

## Device rows: emulator-5582 (Migrely_QA_API_26, Android 8.0)

| Row | Check | Result |
|---|---|---|
| A-1 | Update 1.4.0 → 1.6.0 R8 (`install -r`), with one migraine logged on 1.4.0 just before | The attack row is **equal before and after** (id, start, end). On first open, Home shows "Today: cloudy. 1 migraine today." |
| A-2 | Short walk: attack mode, details, pain dialog, Settings › Warning signs, portrait and landscape | All screens open. Overlaps are in A-3 above |
| A-4 | Crash buffer | `logcat -b crash`: 0 lines. FATAL or NotFoundException: 0 |

## Seen, not filed

- **The details message covers the "All day" row while it is shown.** In fr at 200% it covers the whole switch row.
  At 100% it covers the row's title. This is the existing top-message design (D165), the same for every message on
  that screen. The message carries the Undo and leaves on its timeout. No step is blocked. If anything, it is S3/S4
  polish found in a combination, which goes to the monthly batch (HANDBOOK 1a). It goes to ux as a note, not an issue.
- Undo of a removed pain entry writes it back with a new row id. Time, value and the attack are equal. Nothing else
  points at that id.

## What these checks do not prove

- **Not the upload-signed AAB or a Play install.** The R8 APK was built locally from the same SHA and signed with the
  debug key. Play re-signs and splits. S-7 checked the AAB's manifest only. QA did not install the AAB or
  bundletool-built APKs from it on a device. S-8 rests on the engineer's `built-sha.txt` and was not rebuilt to
  compare bytes.
- **Play's in-app review sheet was not shown.** Only the request count on FakeReviewManager was seen. Whether Play
  shows a sheet, and its quota, cannot be tested without Play. R-1 to R-3 cover the night, attack mode and a twin that
  asks. The 24-hour rule, the gaps after the paywall, safety card and chronic notice, the saves-on-3-days trigger and
  the "calm 2 s" wait were not repeated on a device. They rest on the 49 + 28 + 9 JVM tests and the engineer's rows.
- **The resource-shrinking check is as strong as the screens walked.** Home, attack mode, Settings, Warning signs,
  paywall, report and the all-day screens were covered in 5 languages, plus a smoke walk in en. A string or drawable
  used only on a screen not walked (onboarding, notifications, backup and import, the doctor visit flow, the PDF,
  widgets) could still be missing in R8. **If one is found: revert 8771f6c4 alone (D307).**
- **The edge-to-edge check covers 3 screens** (attack mode, one dialog, Warning signs) on one display size
  (1080x2400, 420 dpi), at font 100%. Other screens, 200% fonts, small windows and IME insets on edge-to-edge were not
  walked by QA. The engineer's 96-cell table covers 6 screens at 100% and 200%.
- **TalkBack speech was not repeated by QA** (T-9 is the label; speech is the engineer's r46).
- The update was run from 1.5.0 (API 36) and 1.4.0 (API 26) only. 1.4.1 and older were not run on this candidate.
- One run per row. Only T-5's restored-message state was repeated (4 times). Every row passed, so there was nothing
  to disprove.

## Carried over (speed mode) or deferred

- **Carried from the 1.5.0 GO and the engineer's evidence (read, not rerun):** instrumented tests, the a11y audit,
  monkey, Maestro suites and the whole-app regression (nightly on develop). Also the engineer's all-day walk (28 rows
  plus the re-walk on 39ea417f), the review walk and the 96-cell edge-to-edge table.
- **Deferred to the monthly S3/S4 batch:** the open S3/S4 issues, unchanged.

## Residual risks

- A Play-side difference: signing, splits, and language splits after R8 resource shrinking. Judged low, because the
  universal APK passed the 5-language walk.
- Real review quota: Play may show no sheet even when the app asks. This is by design (the app cannot know), and it
  cannot hurt the diary.
- Clinician sign-off (T31) stays open. The all-day change has no health sentence (its proposal says `medical-reviewer`
  is not needed), and QA did not judge the copy.

## Device state

- **API 36 (Migrely_QA_API_36, run on 5582):** Migrely was not installed when the run started, so it was
  uninstalled at the end. The exported CSV was deleted from Downloads. Font 1.0, user_rotation 0, auto-rotate 1, the
  gestural navigation overlay is back (navigation_mode 2), time zone Asia/Tashkent, `auto_time_zone` 1, and the
  accessibility interactive timeout was deleted (it was null). This matches `logs/baseline-36.txt`. adb unrooted.
  Emulator shut down.
- **API 26 (Migrely_QA_API_26, 5582):** 1.4.0 reinstalled (`install -r -d`). Its data was restored from
  `raw/mig26-before.tar` (0 attacks, as before), and the app opens to "calm". Settings equal `logs/baseline-26.txt`
  after auto-rotate was set back to 1. adb unrooted. Emulator shut down.
- The QA worktree `migraine-app-qa160` has no product change (`git status` clean at e9daea3b).
