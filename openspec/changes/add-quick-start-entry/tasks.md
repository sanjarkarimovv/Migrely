# Tasks

- BRD: D316, EC-WID-01 to EC-WID-22.
- Gate: `./gradlew assembleDebug test ktlintCheck detekt lint`.
- Evidence goes in `migrely-work/quick-start-t104/`.
- Part 1 (tasks 1–4) ships alone if part 2 (task 5) is not ready by the 1.9.0 cut.

## 0. Before code

- [ ] 0.1 ux-designer writes `docs/ux/t104-widget.md`. It covers:
  - the colours, edge, corner radius, mark and label sizes, the autosize floor and the size class where the label
    hides;
  - the preview image for API 26–30;
  - the Settings row copy and its place;
  - the TalkBack name.
  Verify: the file exists on this branch.
- [ ] 0.2 android-engineer records the launcher shortcut's intent flags on API 36 and API 26 (design D2). Verify: the
  `dumpsys` lines are saved in the evidence folder.

## 1. Platform glue (app)

- [ ] 1.1 Add `StartAttackWidgetProvider`, its layout and drawables, and `xml/start_attack_widget.xml`. Register the
  manifest receiver as `exported="false"`, with `APPWIDGET_UPDATE` and `LOCALE_CHANGED`. Robolectric tests:
  - the click `PendingIntent` has the action, the component, the recorded flags and the immutable flag;
  - the content description is set;
  - no database access.
  Verify: `./gradlew :app:testDebugUnitTest --tests '*Widget*'` green. A mutation that drops the action turns it red.
- [ ] 1.2 Add `HomeWidgetRefresher`, called where the app language is applied and on `LOCALE_CHANGED`. Test: after a
  language change to `de`, the RemoteViews label is "Migräne beginnt". Verify: test green.
- [ ] 1.3 Check the manifest. Verify: `./gradlew :app:checkReleasePermissions` exits 0 with the list unchanged from
  1.8.0, and `aapt2 dump xmltree` on the release APK shows the receiver and no new `uses-permission`.

## 2. Domain, presentation, data for the Settings row (part 2)

- [ ] 2.1 settings domain: `HomeWidgetRepository`, `GetWidgetPinSupportedUseCase` and `RequestWidgetPinUseCase`, with
  JVM tests. Verify: the module's tests green.
- [ ] 2.2 Settings ViewModel: `showWidgetRow`, the event, and the one-opening-per-tap guard reused from Share and Rate.
  Tests: a double tap gives one request; the row is hidden when unsupported. Verify: tests green, with a negative control
  (guard removed, two requests).
- [ ] 2.3 datasource: `HomeWidgetPinDataSource` over `AppWidgetManager`, with the `ComponentName` from `app` through
  Hilt. Verify: the implementation's unit test with a fake manager is green.

## 3. UI

- [ ] 3.1 Add the Settings row as the last row of "Your diary", plus the string in `values`, `-de`, `-es`, `-pt`, `-fr`
  and `-uz` (Uzbek in the new alphabet). Verify: the gate's translation check passes, and the Compose test finds one
  node with the name and button role.

## 4. Verify part 1

- [ ] 4.1 Run the gate. Verify: `./gradlew assembleDebug test ktlintCheck detekt lint` exits 0, with the log saved.
- [ ] 4.2 Device walk on emulator-5570 (API 36) and an API 26 AVD. For each of EC-WID-01 to 13 and 15 to 19, add a
  widget through the Settings row (or the launcher picker on API 26 if part 2 is cut) and record the result:
  - attack states: none, in progress, just ended;
  - first run, then after "Delete all data";
  - app in the background on the paywall and on a dialog;
  - `am kill`, then a tap;
  - a double tap, and two widgets;
  - light and dark wallpaper and phone mode;
  - 200% font with the largest display size at 1×1 and 4×1;
  - TalkBack;
  - language switches to de and uz.
  Restore the font scale, the language and TalkBack afterwards. Verify: the walk notes and screenshots are in the
  evidence folder.
- [ ] 4.3 code-reviewer, then qa-engineer on the diff (time-boxed, handbook §1a). Verify: the review and the Go/No-Go
  are linked in the PR.

## 5. Verify part 2

- [ ] 5.1 Walk the Settings row: supported and unsupported, a double tap, cancel, rotation behind the dialog, TalkBack,
  200% font, landscape, keyboard (EC-WID-21, 22). Verify: the notes are in the evidence folder.

## 6. Docs

- [ ] 6.1 Archive into `openspec/specs/home-widget` and `openspec/specs/app-settings`, and mark BRD §13 row 76 as done.
  Verify: `openspec validate --strict` passes after the archive.
