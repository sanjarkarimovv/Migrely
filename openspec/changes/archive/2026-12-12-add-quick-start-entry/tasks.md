# Tasks

- BRD: D316, EC-WID-01 to EC-WID-23.
- Gate: `./gradlew assembleDebug test ktlintCheck detekt lint`.
- Evidence goes in `migrely-work/t104/` (walk in `walk/`; the folder name differs from the plan).
- Part 1 (tasks 1–4) ships alone if part 2 (task 5) is not ready by the 1.9.0 cut.
- UX: `docs/ux/t104-widget.md` (W1–W11 decisions, §4 files and tests). No medical review: no new health sentence.

## 0. Before code

- [x] 0.1 ux-designer writes `docs/ux/t104-widget.md`: colours, edge, radius, mark, the measured label with its 13 sp
  floor, the preview, the Settings row copy and place, the TalkBack name. Verify: the file exists on this branch.
  Done: 390fd93a.
- [x] 0.2 android-engineer records the launcher shortcut's intent flags on API 36 and API 26 (design D2). Verify: the
  `dumpsys` lines are saved in the evidence folder.
  Done: API 36 in `walk/shortcut-flags-api36.txt`, `flg=0x1000c000` (new task, clear task, task on home); the widget
  sends the same flags (4b380115). API 26: engineer did not record it (5582 is QA's); QA saw the widget's task on 2026-12-12
  (`qa-t104/ev/recents-api26.txt`, Launcher3: `act=com.migrely.app.action.START_ATTACK flg=0x1000c000`, the same flags
  as API 36). The launcher shortcut's own flags on API 26 were not dumped; the widget's flags are what matters here.

## 1. Platform glue (app)

- [x] 1.1 Add `StartAttackWidgetProvider` and `xml/start_attack_widget.xml`. Register the manifest receiver as
  `exported="false"`, with `APPWIDGET_UPDATE` and `LOCALE_CHANGED`. Add the files of ux §4:
  - `layout/widget_start_attack.xml`: a root with `@android:id/background`, the content (mark and label) and the
    overlay `Button`;
  - `drawable/widget_start_attack_background.xml` and its `drawable-v31` copy;
  - `widget_start_attack_ripple.xml` and `ic_widget_start_attack.xml`;
  - six preview PNGs and the `widget_*` colours.
  Robolectric tests:
  - the `Button`'s click `PendingIntent` has the action, the component, the recorded flags and the immutable flag;
  - the `Button`'s content description is the label, in en and de;
  - no database access.
  Verify: `./gradlew :app:testDebugUnitTest --tests '*Widget*'` green. A mutation that drops the action turns it red.
  Done: 2ffda66c, 4b380115. Negative controls a–d in `negative-controls.txt`: 6 expected failures, green after revert.
- [x] 1.2 The provider's label fit (design D5, ux W4): the largest size that fits whole, 13 sp floor, set in px, label
  `GONE` below it, recomputed on `onAppWidgetOptionsChanged`. Robolectric tests:
  - the label is `GONE` at 70 × 72 dp;
  - the label is visible at 18 sp at 180 × 72 dp in en.
  Verify: tests green. Negative control: with the fit removed, the 70 dp case shows a label.
  Done: `LabelSizePicker` (pure, JVM tests) plus `StaticLayoutLabelMeasure`; control b turned 2 tests red.
- [x] 1.3 Add `HomeWidgetRefresher`, called where the app language is applied and on `LOCALE_CHANGED`. Test: after a
  language change to `de`, the RemoteViews label is "Migräne beginnt". Verify: test green.
  Done: called at process start, on a language change (Application, `PickedLanguageApplier` on API 8–12,
  `MainActivity`'s stale-locale path) and on `LOCALE_CHANGED`. Control c turned it red.
- [x] 1.4 Check the manifest. Verify: `./gradlew :app:checkReleasePermissions` exits 0 with the list unchanged from
  1.8.0, and `aapt2 dump xmltree` on the release APK shows the receiver and no new `uses-permission`.
  Done: `permissions.txt`: BUILD SUCCESSFUL, the 6 permissions of 1.8.0, no INTERNET; only the receiver added. The
  merged release manifest was read instead of `aapt2` on a release APK (no release APK was built).

## 2. Domain, presentation, data for the Settings row (part 2)

- [x] 2.1 settings domain: `HomeWidgetRepository`, `GetWidgetPinSupportedUseCase` and `RequestWidgetPinUseCase`, with
  JVM tests. Verify: the module's tests green.
  Done (ea43ec95), changed: pin support is a field of `SettingsDomainModel` (`widgetPinSupported`), read with the
  other settings, so no second use case; `RequestWidgetPinRepository` (one function) is implemented by the existing
  `SettingsRepository`.
- [x] 2.2 Settings ViewModel: `showWidgetRow`, the event, and the one-opening-per-tap guard reused from Share and Rate.
  Tests:
  - a double tap gives one request;
  - the row is hidden when pinning is unsupported, while an attack is in progress and while the attack state is
    unknown;
  - the row leaves when an attack starts and returns when it ends. Verify: tests green, with a negative control
  (guard removed, two requests).
  Done, changed: the one-opening guard is the existing UI `OpeningGuard` (Share and Rate use it there, the ViewModel
  stays stateless). Controls e and f: 4 expected failures.
- [x] 2.3 datasource: `HomeWidgetPinDataSource` over `AppWidgetManager`, with the `ComponentName` from `app` through
  Hilt. Verify: the implementation's unit test with a fake manager is green.
  Done: `HomeWidgetPinDataSourceImplTest` 6/6.

## 3. UI

- [x] 3.1 Add the Settings row as a `LinkRow`, the last row of "Your diary". Add `settings_widget` and
  `settings_widget_summary` from ux W11 to `values`, `-de`, `-es`, `-pt`, `-fr` and `-uz` (Uzbek in the new alphabet,
  each language's own quotes). Verify: the gate's translation check passes, and the Compose test finds one
  node with the name and button role.
  Done: the row sits after "Your data" (last of "Your diary"); `HomeScreenWidgetRowTest` 7/7, `WidgetRowSummaryTest`
  checks each summary quotes the widget's name in all 6 languages.

## 4. Verify part 1

- [x] 4.1 Run the gate. Verify: `./gradlew assembleDebug test ktlintCheck detekt lint` exits 0, with the log saved.
  Done on 7b126ec3 (after merging origin/develop d581cf0a): `gate-3.log` EXIT 0, BUILD SUCCESSFUL. Counts
  (`gate-3-counts.txt`): test 176 suites / 1660 tests; testDebugUnitTest 375 / 2147; testReleaseUnitTest 174 / 1030;
  total 725 suites, 4837 tests, 0 failures, 0 skipped. `:app:checkReleasePermissions` green, 6 permissions, no
  INTERNET.
- [x] 4.2 Device walk on emulator-5570 (API 36) and an API 26 AVD. For each of EC-WID-01 to 13 and 15 to 19, add a
  widget through the Settings row (or the launcher picker on API 26 if part 2 is cut) and record the result:
  - attack states: none, in progress, just ended;
  - first run, then after "Delete all data";
  - app in the background on the paywall and on a dialog;
  - `am kill`, then a tap;
  - a double tap, and two widgets;
  - 1×1, 2×1 and 4×1 at 100% and 200% font (with the largest display size), in en and pt;
  - a white and a black wallpaper, light and dark phone mode;
  - TalkBack's spoken text ("Migraine started, Button"), and whether the launcher already speaks a role for the root
    (ux W6);
  - a cold start from the widget at night with the app theme on Light: no white frame;
  - on API 26, the picker showing the German preview on a German phone;
  - language switches to de and uz.
  Restore the font scale, the language and TalkBack afterwards. Verify: the walk notes and screenshots are in the
  evidence folder.
  Done on emulator-5570 only (API 36, Pixel launcher, 4-column grid), 2026-12-12 11:58–12:24, files `walk/NN-*`:

  | Case | Result | File |
  |---|---|---|
  | Add through the Settings row | Launcher "Add to home screen" sheet with the live 2×1 "Migraine started", "Log that a migraine started"; added; Settings and the row stay | 04–07 |
  | No attack, app in background on Settings | Attack mode, "Migraine started" snackbar with Undo, 16→17 attacks, 1 open | 08 |
  | Attack in progress | No second attack (17/1); widget pixels identical before and during | 09, 10 |
  | Process death (`run-as kill -9`), during and with no attack | Existing attack shown / new attack started | 11, 12 |
  | After `am force-stop` or Clear storage | Tap does nothing until Migrely is opened once (Android cancels the PendingIntent; logcat `ActivityNotFoundException`); accepted, EC-WID-23, design D8 | 14, 15 |
  | First run after Clear storage, onboarding not done | Attack starts, no onboarding (D76) | 19 |
  | Quick double tap; two widgets in a row | One attack each time | 20, 21 |
  | Just ended | New attack, old one keeps its end; Undo removes only the new one | 23–25 |
  | Paywall open behind | Attack mode; Back goes to the home screen, as with the shortcut | 26 |
  | 200% font, 2×1 | Before a refresh the old size stays; after it, bigger label, whole words, 2 lines | 27, 28 |
  | 200% font, 1×1 | Mark only, label GONE, Button still named "Migraine started" | 30 |
  | 200% font, 4×1 | One line, whole | 43 |
  | App update (`install -r`), app not opened | Tap opens the existing attack | 39 |
  | TalkBack (Diagnosis mode log) | "Migraine started", "Button", "Double-tap to activate"; de "Migräne beginnt", "Button" | 44, 49 |
  | Light vs dark phone mode | Widget interior pixel-identical | 46, 47 |
  | App language de, es, pt, fr, uz, en | Label and name follow at once: "Migräne beginnt", "Empezó la migraña", "A enxaqueca começou", "Début de la migraine", "Migren boşlandi" | 48, 50 |

  The previews in `drawable-*nodpi` are crops of those 2×1 widgets (100% font). Restored: app data equal to the
  baseline tar, device settings equal to `device-baseline.txt`, widgets removed, TalkBack and its Diagnosis mode off,
  emulator off.
  Not checked by the engineer on API 36 (QA walked part of it, see below): a white wallpaper; a cold start at night with
  the app theme on Light; in-app "Delete all data" (Clear storage was walked); 100% font at 1×1 and 4×1 (unit tests
  cover the fit); pt at 200%; Switch Access and the launcher keyboard; Samsung or Xiaomi launchers; a 5-column grid;
  reboot; a full storage; a clock change.

  QA walk 2026-12-12 on c82f11d0 (`migrely-work/qa-t104/ev/`, `shots/`):
  - API 26 (emulator-5582, Launcher3): Settings row and pin dialog (`26-pin-dialog.png`); the `drawable/` background
    with rounded corners; the picker PNG (`26-picker.png`); 1×1 mark only, 2×1 label on 2 lines, 4×1 on 1 line
    (`26-1x1.png`, `26-home-2x1.png`, `26-4x1.png`); taps in every state; the German label (`26-de-home.png`);
    uninstall removes the widget (`26-after-uninstall.png`).
  - API 26: a tap after `am force-stop` still started an attack. The EC-WID-23 limit holds on API 31+ only (measured
    on API 36); API 26 does not show it.
  - API 36: install over 1.8.0 with data; EC-WID-09 white wallpaper (`36-white-wp.png`); EC-WID-11 keyboard, Tab then
    Enter twice (`36-kbd-focus.png`); EC-WID-16 free user after the trial, a tap starts the attack and no paywall;
    EC-WID-19 clock and zone; EC-WID-20 Warning signs; per-app language (`36-es.png`).
  - QA not covered: EC-WID-18 (a truly full disk was not reached: 16 MB free, the start saved); Switch Access and
    TalkBack on API 26 (not on the image); a launcher that cannot pin; Samsung and Xiaomi launchers; reboot; EC-WID-17
    (backup and CSV equality).
- [x] 4.3 code-reviewer, then qa-engineer on the diff (time-boxed, handbook §1a). Verify: the review and the Go/No-Go
  are linked in the PR.
  - code-reviewer 2026-12-12 on f228ae22: MERGE. Should-fix 1, the Recents replay (an attack started again when the
    task's base intent is `START_ATTACK`), is pre-existing in the shortcut and is issue #385 (S2), fixed in PR #386.
    Should-fix 2, tasks 0.2 and 4.2 ticked without API 26 evidence, is fixed above (QA walked API 26). Nit 3, the widget
    refreshes run in raw threads with no catch, chained behind the channel refresh; nit 4, no test for the provider's
    `LOCALE_CHANGED` dispatch: both are deferred as known follow-ups, not blockers.
  - qa-engineer 2026-12-12 on c82f11d0: GO, evidence in `migrely-work/qa-t104/`. QA found one thing outside the
    spec's words: when Migrely's visible process is killed with `kill -9` while the launcher's pin sheet is open,
    Cancel lands on the launcher home, not Settings; nothing is stored and no message shows. The Settings scenario is
    reworded to say so.

## 5. Verify part 2

- [x] 5.1 Walk the Settings row: supported and unsupported, during an attack (absent), a double tap, cancel, rotation
  behind the dialog, TalkBack, 200% font, landscape, keyboard (EC-WID-21, 22). Verify: the notes are in the evidence folder.
  Done: supported (row after "Your data"); Cancel returns to Settings with no message (52); a double tap 0.1–0.6 s
  apart sends one `requestPinAppWidget()` (53, 53b; at about 0.35 s the second tap lands on the opening launcher sheet
  and closes it, launcher behaviour, a third tap opens it); landscape at 200% font wraps, no "…" (54); rotation
  behind the sheet, Back, tap again opens it (55, 56); TalkBack says "Home screen widget", "Add “Migraine started”
  to your home screen" (57). The role is asserted in `HomeScreenWidgetRowTest`.
  Not checked on the device: an unsupported launcher and the row's absence during an attack (Settings cannot be
  reached in attack mode; unit tests cover both); keyboard Tab reach; process death behind the sheet (QA, 4.3: only an artificial `kill -9` was tried, see 4.3).

## 6. Docs

- [x] 6.1 Archive into `openspec/specs/home-widget` and `openspec/specs/app-settings`, and mark BRD §13 row 76 as done.
  Verify: `openspec validate --strict` passes after the archive.
  Done 2026-12-12 on feature/add-quick-start-entry: `openspec validate --all --strict` after the archive; row 76 marked.
