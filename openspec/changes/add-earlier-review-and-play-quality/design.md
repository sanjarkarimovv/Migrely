# Design

## Context

develop 1cf7908b. `ShouldRequestReviewUseCase` (`:features:review:domain`) checks, cheap first: the request marks, the
paywall gap, the safety-card gap, the previous exit, `MIN_MIGRAINES = 3`, and no attack in progress. Home settles for
2 s (D130, D165, D178), then Google Play prepares the flow. Before launch the attack and the paywall are checked again.

Build facts for T90 (`gradle/libs.versions.toml`, `app/build.gradle.kts`):

| Setting | Value |
|---|---|
| compileSdk, targetSdk, minSdk | 36, 36, 26 |
| AGP | 8.13.0 |
| androidx.activity | 1.11.0 |
| core-ktx | 1.17.0 |
| Compose BOM | 2025.10.00 |

- Release R8: `isMinifyEnabled = true`, `isShrinkResources = true` and `proguard-android-optimize.txt`. `gradle.properties`
  has no `android.enableR8.fullMode` line, so full mode is on (the AGP 8 default). `app/proguard-rules.pro` has no rules.
- Edge-to-edge: `MainActivity.applySystemBars` calls `enableEdgeToEdge(statusBarStyle, navigationBarStyle)` with
  transparent styles on every API, from `onCreate` and on a theme change.
- Our main code calls none of `setStatusBarColor`, `setNavigationBarColor`, `setNavigationBarDividerColor` or
  `LAYOUT_IN_DISPLAY_CUTOUT_MODE_*`. No theme sets `windowOptOutEdgeToEdgeEnforcement` or a bar colour.
- `MigrelyDatePicker.kt:89` and `MigrelyDateRangePicker.kt:89` set `SOFT_INPUT_ADJUST_RESIZE` on the dialog window. It
  is deprecated since API 30. The manifest has `windowSoftInputMode="adjustResize"`.
- The expanded detail of the 3 Play recommendations (call sites) has not been read yet.

## Decisions

### D1. The trigger is A or B, read from data the app already has
- A: the count of ended, not-deleted migraines is 1 or more. Attacks in their Undo window do not count, as today.
- B: the number of distinct local dates is 3 or more. The dates come from three sources:
  - `created_epoch_millis` of not-deleted attacks;
  - `created_epoch_millis` of medication intakes;
  - `updated_epoch_millis` of day marks.
  Dates are taken in the phone's current zone. The app stops counting at 3.
- B uses the save time, not the marked date. Three past days marked in one sitting therefore count once.
- No new storage. An unreadable source counts as no.

### D2. A session is foreground to background
- The session starts when the process lifecycle goes to started (`ProcessLifecycleOwner` ON_START) and ends at ON_STOP.
- One in-memory flag says "something was saved, restored or imported in this session". These set it:
  - any successful diary write (attack start or end, add past, edit, intake, day mark);
  - a backup restore;
  - a JSON import.
- The flag clears at the next ON_START.
- Rotation does not end a session. Process death ends it, and the restored process starts with the flag clear.
- Writes report through one shared observer, so the rule lives in one place. android-engineer picks its module under
  Clean Architecture rules.

### D3. The latest end and the night window are time reads
- `latestMigraineEnd()` gives the latest end of a not-deleted attack. An end after now counts as recent.
- The night window uses `LocalTime` in the current zone, 07:00 inclusive to 22:00 exclusive.
- Both are checked in the use case and again just before launch, with the attack and paywall rechecks (D130).

### D4. The notice mark reuses D188's mark
- The "15 or more days" notice in `MonthSummary` writes the same last-safety-card moment when it first composes on screen.
- One mark and one gap: no new key.

### D5. T90 starts from Play's own list
- Nothing in T90 changes code before the recommendation details are saved (task 1.1).
- If an item turns out to be gone, or to be library-only, its task closes with that record.
- For R8, the guard is a Gradle task after `minifyReleaseWithR8`. It reads the configuration that
  `-printconfiguration build/outputs/mapping/release/configuration.txt` produces and fails on the three global flags.
  It also fails on `android.enableR8.fullMode=false`.

### D6. Rollback is per commit
- Every R8-related change is one commit.
- The release smoke (D102 flows plus the review sheet) runs on the R8 APK.
- A failure reverts that commit on `release/1.6.0`. No new D-number is needed for this.

## Risks

- **An earlier ask can reach someone who has used the app little.** Accepted: the ask is Google's sheet, under Google's
  quota, and is capped at 3 times in total.
- **Updating a library for a deprecated call can move other behaviour.** That library alone is updated, and the whole
  diff gets the full gate and a device walk.
- **The R8 recommendation may have no cause we can act on.** Then the guard keeps R8 on, and the recommendation is
  recorded as open with its text.
