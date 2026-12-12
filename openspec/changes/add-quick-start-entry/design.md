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
- No success callback `PendingIntent`: Migrely shows no message, so it needs none.

### D7. Rejected
- **A stateful widget showing "Migraine ended" or elapsed time.** It shows health data on the home screen, needs an
  update path on every start, end and Undo, and goes stale after process death.
- **Glance.** A new dependency and a Compose runtime in the launcher's process, for one static button.
- **A broadcast hop (widget, then receiver, then the database).** It starts an attack without opening the app: no Undo
  on screen, and a silent write. The shortcut path is tested and shows Undo.
- **Following the phone's dark mode.** Two looks to test. A bright widget in a dark room is the very thing we avoid.

## Risks

- **Launcher variety** (Samsung One UI, Xiaomi, Pixel): size and preview handling differ. The walk covers the emulator's
  Pixel launcher. A real Samsung check happens only if the owner's phone is free, which is owner-present.
- **Label refresh after a system language change on 8–12** depends on `LOCALE_CHANGED` delivery. The fallback is the
  next app start.
- **`CLEAR_TASK` drops an unsaved form**, as the shortcut already does (D316 (10)). ux may propose a follow-up.
