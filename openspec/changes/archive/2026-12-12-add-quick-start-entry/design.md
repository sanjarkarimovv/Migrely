# Design

## Context

- `app/src/main/res/xml/shortcuts.xml` declares the static shortcut `start_attack`, with the intent action
  `com.migrely.app.action.START_ATTACK` (`ACTION_START_ATTACK` in `MainActivity.kt`) and target `MainActivity`.
- `MainActivity` is `singleTop`. The start is decided in `onCreate`:
  - `startAttack` is true while the start is undecided and the action matches;
  - onboarding is skipped when the app is opened to log (D76);
  - `PremiumStartChecks` holds back Play's payment messages.
- `onNewIntent` with the action clears the stack to `Home(startAttack = true)`.
- The rules for attack start, Undo, one-in-progress and double taps live in home and attack-logging, and are unchanged.
- The manifest has `ReminderActionReceiver` and `TimeChangeReceiver` with `android:exported="false"`. The second shows
  that system broadcasts reach a non-exported receiver in this app.
- The language comes from Settings, Language (D310): `LocaleManager` on 13 and up, and the app's own store on 8–12.

## Decisions

### D1. Widget over tile (D316 (1))
The widget is visible on the home screen with no gesture, behaves the same on API 26–36, has no lock-screen path, and
shows in store screenshots and video. The tile is left for later.

### D2. Reuse the shortcut path, flags included
- The provider builds one `PendingIntent.getActivity` for each widget:
  - `Intent(ACTION_START_ATTACK)` with an explicit `MainActivity` component;
  - the flags a launcher uses for a static shortcut;
  - `FLAG_IMMUTABLE`.
- First, android-engineer records the shortcut's real flags from `adb shell dumpsys activity activities` on API 36 and
  API 26 (expected: `NEW_TASK` and `CLEAR_TASK`), then copies them. This keeps every tested branch of `onCreate` and
  `onNewIntent` the same.
- One request code for all widgets: they are identical.

### D3. Stateless provider
- `StartAttackWidgetProvider : AppWidgetProvider` in `app/.../widget/`. `onUpdate` sets the click intent, the label
  text and the content description for each id.
- `updatePeriodMillis="0"`, and no `WorkManager` or alarm. It never reads the database.
- `appwidget-provider` XML:
  - `widgetCategory="home_screen"`;
  - `resizeMode="horizontal|vertical"`;
  - `minWidth`/`minHeight` for 1×1;
  - `targetCellWidth="2"` and `targetCellHeight="1"` (API 31+);
  - `maxResizeWidth` for 4 cells;
  - `previewImage` (API 26–30) and `previewLayout` (API 31+);
  - `description="@string/shortcut_start_attack_long"`.
- The receiver uses `android:label="@string/shortcut_start_attack"`, `exported="false"`, and an intent filter for
  `APPWIDGET_UPDATE` and `LOCALE_CHANGED`.

### D4. Language
- The label is set from code with `setTextViewText`, using the app's configured locale. It is not resolved by the
  launcher.
- A small `HomeWidgetRefresher` in `app` calls `AppWidgetManager.updateAppWidget` for all ids:
  - where the app applies its language (app start and a change in Settings, D310);
  - on `LOCALE_CHANGED`.
- With no widgets, it does nothing.
- The picker's name and description are resolved by Android, as the shortcut's are.

### D5. Look (`ux-designer` decides the values)
Values and files: `docs/ux/t104-widget.md` (W1–W9, §4).
- One RemoteViews layout, `layout/widget_start_attack.xml`:
  - a `FrameLayout` root with `android:id="@android:id/background"` (W2), on the rounded dim background drawable with
    a 1 dp lighter edge (`drawable-v31` copy uses the system radius);
  - a content `LinearLayout` with the mark (`ic_widget_start_attack`, the shortcut's storm cloud drawn for the dark,
    W3) and the label `TextView` in `sans-serif-medium`;
  - on top, a text-less `Button` filling the frame, with the ripple background and the click `PendingIntent`.
- The label size is chosen by the provider, not by `autoSizeTextType` (W4). For the widget's current size it measures
  the label in the app's language and picks the largest size that fits whole, with a 13 sp floor, set in px. When even
  13 sp does not fit, the label is `GONE` and only the mark shows. It is recomputed in `onUpdate` and
  `onAppWidgetOptionsChanged` on every API level.
- There are no `values-night` variants: one look.
- The `Button` carries `contentDescription` set to the label; the content is `importantForAccessibility="no"`. TalkBack
  reads one node, "Migraine started, Button", and keyboard and Switch Access reach it (W6). If the walk shows a
  launcher already speaks a role for the plain root, the overlay may be dropped; the role must stay.

### D6. Settings row (part 2)
- datasource: `HomeWidgetPinDataSource` (source interface, implementation over `AppWidgetManager`), with
  `isPinSupported()` and `requestPin()`.
- The provider's `ComponentName` comes from the `app` module through Hilt, so datasource never names an `app` class.
- settings domain: `HomeWidgetRepository`, `GetWidgetPinSupportedUseCase` and `RequestWidgetPinUseCase`.
- presentation: `showWidgetRow` in the view state (pin supported and no attack known in progress, the same attack
  state Share and Rate use), and one event. The row is a `LinkRow` with title and summary (W10, W11). The row reuses Share and Rate's one-opening-per-tap
  guard (D185).
- As built (accepted by product, 2026-12-12): pin support is a field of `SettingsDomainModel`, read with the other
  settings, and the repository has one request function, so there is no `GetWidgetPinSupportedUseCase`. The behaviour
  in the spec is unchanged.
- Walk notes, no spec change: a second tap about 0.35 s after the first lands on the launcher's opening sheet and closes
  it, while Migrely sends one request (the launcher owns its sheet; the spec promises one request per tap, EC-WID-21).
  The preview PNGs were cut at density 420 into `drawable-*nodpi`; they matter only on API 26–30, and their size in
  the picker belongs to the not-yet-run API 26 check, a batch item (handbook 1a).
- No success callback `PendingIntent`: Migrely shows no message, so it needs none.

### D7. Rejected
- **A stateful widget showing "Migraine ended" or elapsed time.** It shows health data on the home screen, needs an
  update path on every start, end and Undo, and goes stale after process death.
- **Glance.** A new dependency and a Compose runtime in the launcher's process, for one static button.
- **A broadcast hop (widget, then receiver, then the database).** It starts an attack without opening the app: no Undo
  on screen, and a silent write. The shortcut path is tested and shows Undo.
- **Following the phone's dark mode.** Two looks to test. A bright widget in a dark room is the very thing we avoid.

### D8. A stopped app: accepted limit, no workaround (D316 (12), EC-WID-23)
- Measured 2026-12-12, API 36, Pixel launcher (`migrely-work/t104/walk/14`, `15`): after `am force-stop` or Clear
  storage Android cancels every PendingIntent the app owns. A tap on the placed widget logs `ActivityNotFoundException`
  and does nothing, until the app is opened once. Opening it refreshes the widget (D4) and taps work again (walk 13).
- No fallback exists. A force-stopped app runs no code and gets no broadcast, so `onUpdate`, `onReceive` and
  `LOCALE_CHANGED` cannot repair the widget. The tap action is a launcher-held PendingIntent, so a second path (an
  activity alias, a broadcast hop, a different intent) would need the same cancelled PendingIntent. A broadcast hop is
  already rejected (D7).
- The recovery is the refresh at every process start (D4), which the spec requires: it reaches `updateAppWidget`
  through `MigrelyApplication.onCreate`. After a Force stop no broadcast or alarm reaches the package, so in practice
  only a start by the user brings the widget back: it works again once the user opens Migrely. Nothing else is added.
- API 31+ only. QA walked API 26 (2026-12-12): there a tap after `am force-stop` still started an attack. The limit is
  measured on API 36 and holds from API 31; do not promise it on 26–30 either way.
- User risk: in pain, one tap does nothing. It only follows a deliberate Force stop or Clear storage (or a cleaner
  tool); a normal process kill is not this case (walk 11, 12: `kill -9`, the tap works). Nothing is lost: no attack
  was written, and the app's own one-tap start is a launch away. A message cannot be shown, as no code runs; a line
  on the widget or in Settings would add words for every user to cover a rare case. So: no copy, no UI, nothing that
  delays 1.9.0.
- Marketing copy must not say the widget "always works" (D316 (11)); `support-agent` answers with "open Migrely once".
- Not checked, so not promised: a reboot, an OEM "clear all" in Recents, and Android 11+ hibernation of unused apps
  (all may leave the app stopped). If any is seen on a real phone, it comes back as a 1.9.x question.

## Risks

- **Launcher variety** (Samsung One UI, Xiaomi, Pixel): size and preview handling differ. The walk covers the emulator's
  Pixel launcher. A real Samsung check happens only if the owner's phone is free, which is owner-present.
- **Label refresh after a system language change on 8–12** depends on `LOCALE_CHANGED` delivery. The fallback is the
  next app start.
- **`CLEAR_TASK` drops an unsaved form**, as the shortcut already does (D316 (10)). ux may propose a follow-up.
