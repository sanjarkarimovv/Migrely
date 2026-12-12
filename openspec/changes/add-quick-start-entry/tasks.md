# Tasks

- BRD: D316, EC-WID-01 to EC-WID-22.
- Gate: `./gradlew assembleDebug test ktlintCheck detekt lint`.
- Evidence goes in `migrely-work/quick-start-t104/`.
- Part 1 (tasks 1–4) ships alone if part 2 (task 5) is not ready by the 1.9.0 cut.
- UX: `docs/ux/t104-widget.md` (W1–W11 decisions, §4 files and tests). No medical review: no new health sentence.

## 0. Before code

- [x] 0.1 ux-designer writes `docs/ux/t104-widget.md`: colours, edge, radius, mark, the measured label with its 13 sp
  floor, the preview, the Settings row copy and place, the TalkBack name. Verify: the file exists on this branch.
  Done: 390fd93a.
- [ ] 0.2 android-engineer records the launcher shortcut's intent flags on API 36 and API 26 (design D2). Verify: the
  `dumpsys` lines are saved in the evidence folder.

## 1. Platform glue (app)

- [ ] 1.1 Add `StartAttackWidgetProvider` and `xml/start_attack_widget.xml`. Register the manifest receiver as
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
- [ ] 1.2 The provider's label fit (design D5, ux W4): the largest size that fits whole, 13 sp floor, set in px, label
  `GONE` below it, recomputed on `onAppWidgetOptionsChanged`. Robolectric tests:
  - the label is `GONE` at 70 × 72 dp;
  - the label is visible at 18 sp at 180 × 72 dp in en.
  Verify: tests green. Negative control: with the fit removed, the 70 dp case shows a label.
- [ ] 1.3 Add `HomeWidgetRefresher`, called where the app language is applied and on `LOCALE_CHANGED`. Test: after a
  language change to `de`, the RemoteViews label is "Migräne beginnt". Verify: test green.
- [ ] 1.4 Check the manifest. Verify: `./gradlew :app:checkReleasePermissions` exits 0 with the list unchanged from
  1.8.0, and `aapt2 dump xmltree` on the release APK shows the receiver and no new `uses-permission`.

## 2. Domain, presentation, data for the Settings row (part 2)

- [ ] 2.1 settings domain: `HomeWidgetRepository`, `GetWidgetPinSupportedUseCase` and `RequestWidgetPinUseCase`, with
  JVM tests. Verify: the module's tests green.
- [ ] 2.2 Settings ViewModel: `showWidgetRow`, the event, and the one-opening-per-tap guard reused from Share and Rate.
  Tests:
  - a double tap gives one request;
  - the row is hidden when pinning is unsupported, while an attack is in progress and while the attack state is
    unknown;
  - the row leaves when an attack starts and returns when it ends. Verify: tests green, with a negative control
  (guard removed, two requests).
- [ ] 2.3 datasource: `HomeWidgetPinDataSource` over `AppWidgetManager`, with the `ComponentName` from `app` through
  Hilt. Verify: the implementation's unit test with a fake manager is green.

## 3. UI

- [ ] 3.1 Add the Settings row as a `LinkRow`, the last row of "Your diary". Add `settings_widget` and
  `settings_widget_summary` from ux W11 to `values`, `-de`, `-es`, `-pt`, `-fr` and `-uz` (Uzbek in the new alphabet,
  each language's own quotes). Verify: the gate's translation check passes, and the Compose test finds one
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
  - 1×1, 2×1 and 4×1 at 100% and 200% font (with the largest display size), in en and pt;
  - a white and a black wallpaper, light and dark phone mode;
  - TalkBack's spoken text ("Migraine started, Button"), and whether the launcher already speaks a role for the root
    (ux W6);
  - a cold start from the widget at night with the app theme on Light: no white frame;
  - on API 26, the picker showing the German preview on a German phone;
  - language switches to de and uz.
  Restore the font scale, the language and TalkBack afterwards. Verify: the walk notes and screenshots are in the
  evidence folder.
- [ ] 4.3 code-reviewer, then qa-engineer on the diff (time-boxed, handbook §1a). Verify: the review and the Go/No-Go
  are linked in the PR.

## 5. Verify part 2

- [ ] 5.1 Walk the Settings row: supported and unsupported, during an attack (absent), a double tap, cancel, rotation
  behind the dialog, TalkBack, 200% font, landscape, keyboard (EC-WID-21, 22). Verify: the notes are in the evidence folder.

## 6. Docs

- [ ] 6.1 Archive into `openspec/specs/home-widget` and `openspec/specs/app-settings`, and mark BRD §13 row 76 as done.
  Verify: `openspec validate --strict` passes after the archive.
