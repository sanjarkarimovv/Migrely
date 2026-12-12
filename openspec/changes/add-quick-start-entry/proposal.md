# Proposal

## Why

T104, Growth wave 1. The real moment: pain has started, and the person unlocks the phone with one hand while avoiding
light. "When I want to add a migraine, I usually have a migraine at the time." (strategy §3.6). Today the fastest way in
is the in-app button, or the icon's long-press shortcut, which few people know. Our second promise, "One tap when it
starts" (strategy §6), needs a target that is already on the screen. That same target shows well in a store screenshot
or a video.

## What Changes

- **D316, part 1: a home-screen widget "Migraine started".**
  - A tap sends the launcher shortcut's own intent (`com.migrely.app.action.START_ATTACK`), so every attack rule is
    reused. It starts an attack, or shows the one in progress, with Undo; it never shows onboarding first.
  - The widget is stateless and shows no health data: only the shortcut's storm-cloud mark and "Migraine started". It never changes
    with an attack, and it has no update timer.
  - It always has the dark-room look. It is on the home screen only, never the lock screen.
  - It is 2×1 by default and resizable from 1×1 to 4 columns wide, and taller. It reads as one TalkBack node and supports API 26 and up.
  - Its label follows the app's language.
- **D316, part 2 (it can be cut from 1.9.0): a Settings row.** It sits at the end of "Your diary" and opens the
  launcher's own "add to home screen" dialog (`requestPinAppWidget`). It is hidden where the launcher cannot pin.
- Manifest: one `<receiver>` and its `appwidget-provider` XML. There is no new `uses-permission`, no INTERNET and no
  new library.
- New strings: two in 6 languages, the Settings row's title and summary (`settings_widget` "Home screen widget",
  `settings_widget_summary` "Add “Migraine started” to your home screen"). The widget reuses `shortcut_start_attack` and
  `shortcut_start_attack_long`.

## Out of scope

- **A Quick Settings tile.**
  - It needs a `TileService`, a lock-screen path (unlock and run) and the API 34 PendingIntent change.
  - It is harder to find and add than a widget.
  - It is a candidate for a later week if users ask for it.
- Any state on the widget: attack in progress, elapsed time, last migraine, counts, "End" or pain buttons. That is a
  privacy and process-death risk (D316 (3)).
- Lock-screen or keyguard widgets, Wear OS, and a Glance or Compose widget dependency.
- Any change to how an attack starts, Undo, onboarding (D76) or the launcher shortcut.
- Keeping an unsaved form when the widget is tapped. That is existing shortcut behaviour (D316 (10)).
- A workaround or message for a stopped app: after Force stop or Clear storage Android cancels the widget's tap until
  Migrely is opened once. No code runs in a stopped app, so there is none (D316 (12), design D8).
- Prompting people to add the widget anywhere other than the Settings row: no card, banner or onboarding step.
- Store listing, site and video copy. Those come after 1.9.0 is live (D316 (11)).

## Capabilities

### New Capabilities
- `home-widget`: the "Migraine started" home-screen widget.

### Modified Capabilities
- `app-settings`: "The settings list" gains the widget row, and a new requirement "Add the widget from Settings".

## Impact

- **Code:**
  - `app`: the widget provider, its RemoteViews layout, drawables, the provider XML, the manifest receiver, and a
    refresher called when the app's language is applied.
  - `features/settings`: the row, its ViewModel state and a use case.
  - `datasource`: a small widget-pin datasource over `AppWidgetManager`.
- **Data:** none. Room, backup and CSV are unchanged.
- **Permissions:** the merged manifest's `uses-permission` list is unchanged (`:app:checkReleasePermissions`).
- **Release:** 1.9.0 (cut ~2026-12-18). Part 2 can be cut without holding part 1. Anything not merged and walked by
  the cut moves to the next week.
- **BRD:** D316, EC-WID-01 to EC-WID-23, §13 row 76, §6.2.
- **Reviewers:**
  - `ux-designer`: the widget look and sizes, and the row copy and place.
  - `medical-reviewer`: not needed. No health sentence is added; the label reuses a reviewed string. If ux changes any
    copy into a health sentence, the review is needed again.
