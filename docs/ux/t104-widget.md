# 1.9.0: the "Migraine started" home-screen widget and its Settings row (T104)

Change `add-quick-start-entry` (D316, EC-WID-01 to EC-WID-22), task 0.1. Base `feature/add-quick-start-entry`
eef66dff. Date 2026-12-12. Author `ux-designer`. No device was used: the colours are computed, and the label fit is
measured from Roboto Medium's metrics (SDK android-29), not seen on a launcher.

Read: the change's proposal, design and specs; BRD D316, EC-WID-01 to EC-WID-22, §18.3 to §18.5; the shipped
`ic_shortcut_start_attack.xml`, the launcher icon, `Color.kt`, `themes.xml`; `SettingsScreen.kt` (`LinkRow`, the
Share and Rate rows); `180-uzbek.md`.

**The moment of use.** The pain has started. The room is dark, the phone is at its lowest brightness, and one hand is
free. The person unlocks the phone, sees their home screen, and needs one target they can find without reading. One
tap opens Migrely in attack mode with the attack started and Undo on screen. The widget is the shortcut made visible.

## 1. Decisions

**W1. One look, always dark.**

| Part | Value | Token it reuses | Contrast |
|---|---|---|---|
| Surface | `#12151A`, opaque | `MigrelyColors.AttackModeSurface` | 18.3:1 against a white wallpaper |
| Edge | 1 dp stroke, `#555C67` | new: `widget_edge` | 3.1:1 against black, 6.8:1 against white |
| Label | `#C8CCD2` | `OnSurface`, the app's reading colour | 11.3:1 on the surface |
| Mark, disc | `#2E3460` | `PrimaryContainer` | 1.6:1 on the surface: a soft halo |
| Mark, cloud and bolt | `#A9B1E8` | `Primary` | 5.7:1 on the disc, 8.8:1 on the surface |
| Pressed | ripple `#29A9B1E8` (Primary at 16%), masked to the shape | | |

- **Opaque surface.** A translucent widget turns bright over a light wallpaper. The surface is the attack mode
  surface, so the tap lands in the colour it came from.
- **Why a new edge colour.** The app's `Outline` `#3A414B` is only 2.0:1 against a black wallpaper, which fails the
  spec's "edge shows on dark wallpapers". `#555C67` is the dimmest slate that reaches 3:1, the bar for the edge of a
  control.
  - On a mid-grey wallpaper (about `#777777`) the edge fades, but the surface takes over at 4.1:1.
  - On a very dark grey wallpaper (about `#3F3F3F`) neither reaches 3:1. The mark (8.8:1) and the label (11.3:1)
    still show what the widget is; the edge is a help, not the only cue.
- **The brightest thing is `#C8CCD2`.** That is BRD §18.5's ceiling: the label, and nothing brighter. No white, no
  `values-night` variant, and the same look in light and dark phone modes and under every app theme (D316 (4)).
- **Colour resources.** RemoteViews cannot read Compose colours, so the engineer adds the six values to
  `app/src/main/res/values/colors.xml`, prefixed `widget_`, with a comment naming the token each copies. A unit test
  keeps them equal to the `designsystem` values.

**W2. Shape and spacing.**
- Corner radius: on API 31 and up, `@android:dimen/system_app_widget_background_radius` (`drawable-v31`), so the
  widget matches the launcher's other widgets. On API 26 to 30, 16 dp.
- The root has `android:id="@android:id/background"`. On API 31 and up, the system then opens the app from the
  widget's own shape, with no jump. Android's animation setting still applies.
- Inside the edge: 10 dp padding at the start and end, 8 dp at the top and bottom.
- Content: the mark (32 dp), an 8 dp gap, then the label. The mark and label are one group, centred in the widget at
  every size. The label's lines align to the start.
- RTL: the group follows the layout direction, so the mark sits at the start. The cloud is a symbol and is not
  mirrored. Migrely ships no RTL language today, so this is for correctness only.

**W3. The mark: the shortcut's storm cloud, drawn for the dark.**
- New drawable `ic_widget_start_attack.xml`. It uses the same paths as the shipped `ic_shortcut_start_attack.xml`,
  with the colours swapped:
  - the disc becomes dim indigo `#2E3460`;
  - the cloud and bolt become lavender `#A9B1E8`.
- **Not the launcher icon.** A widget that looks like the app icon sits next to the app icon. In pain, a person taps
  the wrong one, and either the app opens without starting an attack, or an attack starts when they only wanted to
  look. Two targets with two jobs need two faces.
- **The same symbol as the long-press shortcut,** which already means "Migraine started". One action, one symbol, in
  every place it appears.
- **Inverted, because the shortcut's lavender disc would be the brightest patch on a dark home screen at night.** The
  disc has 46% relative luminance; the widget's brightest pixel is the label at 60%, but that is thin text, not a
  filled 32 dp circle. The shape stays, so it is still recognised; only the light goes.
- It is a weather image, as on the home sky (BRD §18.3). It is not a mascot and not a face (G5).

**W4. The label: whole, or not shown.**
- Text: `shortcut_start_attack` in the app's language (D4 of the design).
- Font: system `sans-serif-medium`, the launcher's own type.
  - This is a deliberate exception to D20, which uses Figtree for every app text.
  - Figtree is a variable font. Its weight cannot be set from a RemoteViews layout on API 26 and 27, and whether a
    launcher loads an app font differs by launcher.
  - The system font is the same on every launcher, and it can be measured exactly.
- Colour `#C8CCD2`. At most 2 lines. Hyphenation `none`, set explicitly, because API 26 to 28 hyphenate by default.
  Break strategy `simple`.
- **Size.** The provider picks the largest of 18, 16, 14 and 13 sp that fits. **The floor is 13 sp.**
- **Fit test**, run in the provider for each size it builds:
  1. The widest word is no wider than the label's room. The room is the widget width, minus 20 dp of padding, minus
     32 dp for the mark, minus the 8 dp gap.
  2. The label is at most 2 lines.
  3. The lines are no taller than the widget height minus 16 dp.

  Measure with a `StaticLayout` in the same typeface, at the size converted with
  `TypedValue.applyDimension(COMPLEX_UNIT_SP, …)`. That conversion applies the phone's font scale, including Android
  14's non-linear scaling.
- **If no size passes, the label is `GONE`** and the mark shows alone, centred.
- **This replaces design D5's `autoSizeTextType`.** Autosize cannot centre the group, because the text needs a fixed
  width. It also cannot promise "never clipped": below its floor it cuts the text, and the spec forbids that.
- **Set the size in px** (`setTextViewTextSize(COMPLEX_UNIT_PX, …)`), not in sp.
  - No broadcast tells a widget that the font scale changed. A label set in sp would grow at the next redraw and
    could then be clipped.
  - In px it keeps the size that was measured, until the next refresh: app start, a language change, or a resize.
    Then it is measured again.
  - So after a font change the label can be one step too small for a while, but never cut.
- **Sizes.** On API 31 and up, build one RemoteViews per size in `OPTION_APPWIDGET_SIZES`. On API 26 to 30, use
  `onAppWidgetOptionsChanged` and measure at the smaller box: the min width and the min height, which covers portrait
  and landscape.

Measured result (`migrely-work/quick-start-t104/ux/label_fit.py`, output in `label_fit.txt`; widths in dp, height
72 dp):

| Widget width | 100% font | 130% font | 200% font |
|---|---|---|---|
| 1×1 (about 70) | mark only, every language | mark only | mark only |
| narrowest 2×1 (110, API 26's minimum) | de, uz 13 sp; en, es, pt, fr mark only | mark only | mark only |
| typical 2×1 (150) | 18 sp in 2 lines; pt 14 sp | 13 to 18 sp; pt mark only | mark only |
| 3×1 (180 to 250) | 18 sp | 14 to 18 sp | de, uz 13 sp in 1 line; others mark only |
| 4×1 on a Pixel (about 330) | 18 sp in 1 line | 18 sp | 13 to 16 sp in 1 line (computed, not in the script) |

- **The size where the label hides:** always at 1×1, and below about 130 dp wide at 100% font.
- **The default 2×1 shows the label in every language at 100% and 130% font on a typical phone,** except Portuguese
  at 130%.
- **At 200% font the label needs 3×1 or 4×1.** Mark only is the honest result in a small cell. TalkBack still says the
  full name, and the person can widen the widget. Any taller size lets 2 lines fit, so a 2×2 widget shows the label at
  200%.
- **Discretion.** At 1×1 the widget shows no words at all. A person who does not want "Migraine started" on their
  home screen can keep only the cloud. This is a side effect, not a promise we make in copy.

**W5. Sizes in the provider XML.**
- `minWidth="110dp"` and `minHeight="40dp"`: the API 26 to 30 formula for 2×1. `minResizeWidth="40dp"` and
  `minResizeHeight="40dp"` allow 1×1.
- On API 31 and up: `targetCellWidth="2"` and `targetCellHeight="1"`.
- `maxResizeWidth` so that a Pixel 5-column grid stops at 4 columns. The engineer sets the dp on the walk.
- `resizeMode="horizontal|vertical"`, as design D3 has it.
  - A taller widget is a bigger target for a shaky hand, and the content stays centred.
  - The spec's "1×1 to 4×1" should read "from 1×1 to 4 columns wide, 2×1 by default" (spec note, below).
- The whole widget is the target. At 1×1 it is the launcher's cell, at least 56 dp on any current launcher. At the
  default 2×1 it is wider than the 64 dp asked for dark-room flows.

**W6. One TalkBack node: "Migraine started, Button".**
- **Layout.** A `FrameLayout` root, the background, holds:
  - the content group, with `importantForAccessibility="noHideDescendants"`;
  - on top, a `Button` that fills the frame and has no text.
- **The Button.** Its background is the ripple, masked to the shape. Its `contentDescription` is the label in the
  app's language, set even when the label is hidden. It carries the click `PendingIntent`.
- **Why a Button.** A clickable `FrameLayout` is read as "Migraine started, Double-tap to activate", with no role. A
  real `Button` gives the role the spec asks for (EC-WID-11) in every launcher, and it takes keyboard and Switch
  Access focus by itself.
- **What TalkBack says:**
  - en: "Migraine started, Button";
  - de: "Migräne beginnt, Schaltfläche";
  - es: "Empezó la migraña, Botón";
  - and so on in each language. No Uzbek voice exists (EC-L10N-72); the text is still correct.
- If the walk shows that a launcher already speaks "Button" for the plain root, the overlay may be dropped. The role
  must still be heard.

**W7. Nothing on the widget is health data, and nothing on it moves.**
- It shows the cloud and one fixed phrase. It never shows whether an attack is in progress, a time, a count or a date,
  and it never changes with an attack, an Undo, a deletion, Premium or the trial (D316 (3), (8)).
- There is no warning sign on it (EC-WID-20) and no "Migrely" wordmark.
- The only change ever drawn is the press ripple, the platform's own feedback. It is not content motion. With
  animations off, it is an instant tint.

**W8. Preview in the picker.**
- **API 31 and up:** `previewLayout` is the widget's own layout. In the XML the label is visible at 16 sp with
  `@string/shortcut_start_attack`, so the launcher shows it in the phone's language. The description under it is
  `shortcut_start_attack_long`, "Log that a migraine started".
- **API 26 to 30:** `previewImage` is a PNG of the 2×1 widget, one per language:
  - folders `drawable-nodpi`, `-de-nodpi`, `-es-nodpi`, `-pt-nodpi`, `-fr-nodpi` and `-uz-nodpi`;
  - the launcher picks it in the phone's language, as it does for the widget's name above it (EC-WID-15);
  - 480 × 192 px (160 × 64 dp at xxhdpi), transparent outside the 16 dp corners;
  - cropped from a screenshot of the real widget on the API 36 emulator at 100% font, so the colours match the live
    widget exactly;
  - each 15 KB or less after `optipng`;
  - no wallpaper, hand, phone frame or extra text, and never a store image.

**W9. Every state.**

| State | What shows |
|---|---|
| In the picker | "Migraine started" under Migrely, the preview, and on 31+ "Log that a migraine started" |
| Placed, any time | The same widget: no loading, empty or error state of its own |
| During an attack, after it, after "Delete all data", Free or Premium, offline | The same widget (EC-WID-14, 16) |
| Phone light or dark, app theme Light, Dark or Match the phone | The same widget (EC-WID-09) |
| Pressed | Soft lavender ripple inside the shape |
| Keyboard or Switch Access focus | The launcher's focus highlight on the Button |
| Language changed in Migrely or on the phone | The label and the spoken name change at the next refresh (EC-WID-15) |
| Font scale changed | The label keeps its measured size until the next refresh; never cut (W4) |
| Tap, then storage full | Migrely shows its own start failure; the widget does not change (EC-WID-18) |
| Tap on a cold start | Migrely's dark launch screen, then attack mode. No white frame (`Theme.Migrely.Starting`) |

## 2. The Settings row

**W10. Place: the last row of "Your diary", after "Your data".**
- Hidden where the launcher cannot pin (spec).
- **Also hidden while an attack is in progress, as Share and Rate are.** The row opens the launcher's own dialog,
  which Migrely cannot darken. On a phone in light mode that dialog is white, and the app promises to stay dark
  during a migraine. Nobody needs to add a widget in the middle of an attack; the row is back when it ends.
  Settings already re-reads on `attackInProgress` (EC-SHR-13). **This is a spec change** (below).

**W11. Copy: a title and a summary, like every other row.**

| Key | en | de | es | pt-BR | fr | uz |
|---|---|---|---|---|---|---|
| `settings_widget` | Home screen widget | Widget für den Startbildschirm | Widget de la pantalla de inicio | Widget da tela inicial | Widget pour l’écran d’accueil | Boş ekran vidjeti |
| `settings_widget_summary` | Add “Migraine started” to your home screen | „Migräne beginnt“ zum Startbildschirm hinzufügen | Añadir “Empezó la migraña” a la pantalla de inicio | Adicionar “A enxaqueca começou” à tela inicial | Ajouter «⍽Début de la migraine⍽» à l’écran d’accueil | «Migren boşlandi» tugmasini boş ekranga qöşiş |

"⍽" is U+00A0, as in all French copy.

- **The owner's draft stays, word for word, as the summary.**
- **The title is what the row is,** in the word people already know and search for. Every row in "Your diary" scans
  by a short title, and `LinkRow` takes a title and a summary. Using it as it is means no new component.
- **"home screen" is the phone's, "home" is Migrely's.** German keeps them apart with two words: "Startbildschirm"
  is Android's, "Startseite" is the app's home in our glossary. The other languages use Android's own term for the
  phone's home screen.
- The summary quotes the widget's label exactly, in the language's own quotes, so the person recognises it later on
  the home screen.
- **Uzbek** uses "tugmasini" (button) rather than repeating "vidjet", and the "-ş" action noun of a row that acts
  (U1 rule 1). "Boş ekran" is Android's Uzbek for home screen, in the new letters.
- **No health sentence is added.** The summary only quotes the reviewed label, so medical review is not needed. main
  confirms.

**W12. Row behaviour.**
- `LinkRow(title, summary, opensScreen = false, onClickLabel = null)`: no chevron, because it opens a system dialog,
  not a screen, as Rate does.
- TalkBack reads one node: "Home screen widget, Add “Migraine started” to your home screen, Button, Double-tap to
  activate". The default action phrase is clear enough; no click label is added.
- One opening per tap, with the Share and Rate guard (D185).
- No message after the dialog, whether the person adds the widget or cancels.
- At 200% font and in landscape, the summary wraps with no ellipsis, as every summary does. Tab reaches the row in
  list order.
- Test: in the `app` module, which sees both strings, check that `settings_widget_summary` contains
  `shortcut_start_attack` in all six languages, as `report_credit_switch_summary` is kept equal to `pdf_credit`.

## 3. Spec changes (for product-manager; ux does not edit `openspec/`)

1. **design D5:** the provider picks the label size and measures it (W4). This replaces `autoSizeTextType`. The floor
   is 13 sp, and the size is set in px.
2. **home-widget, "The widget shows no health data":** "the brand mark" means the shortcut's storm cloud, drawn for
   the dark (W3), not the launcher icon.
3. **home-widget, "The widget for every reader":** "resizable from 1×1 to 4×1" becomes "resizable from 1×1 to 4
   columns wide, and taller", to match D3's `horizontal|vertical`.
4. **app-settings, "The settings list":** the widget row shows "only while no attack is in progress", as Share and
   Rate do. Add a scenario: "WHEN an attack is in progress and the user opens Settings THEN 'Your diary' ends with
   'Your data'".
5. **proposal, New strings:** two strings in six languages (`settings_widget`, `settings_widget_summary`), not one.
6. **The receiver's XML** gains `android:id="@android:id/background"` on the root (W2), which needs no spec text.

## 4. For the engineer

- **Files:**
  - `layout/widget_start_attack.xml`: FrameLayout root → content LinearLayout (ImageView, TextView) + overlay Button;
  - `drawable/widget_start_attack_background.xml` and its `drawable-v31` copy with the system radius;
  - `drawable/widget_start_attack_ripple.xml`;
  - `drawable/ic_widget_start_attack.xml`;
  - six preview PNGs;
  - `widget_*` colours.
- **Robolectric tests:**
  - the Button has the content description in en and de;
  - the label is `GONE` at 70 × 72 dp;
  - the label is visible at 18 sp at 180 × 72 dp in en.
  - Negative control: drop the fit test, and the 70 dp case shows a label.
- **Walk additions** (to task 4.2), each with a screenshot:
  - 1×1, 2×1 and 4×1 at 100% and 200% font, in en and pt;
  - a white and a black wallpaper;
  - TalkBack's spoken text;
  - a cold start from the widget at night with the app theme on Light (no white frame);
  - the API 26 picker showing the German preview on a German phone.

## 5. What I could not judge without seeing it

- **The cloud at 32 dp on a real launcher, at the lowest brightness.** Is the bolt still visible, and is the dim disc
  visible at all? If the disc vanishes, the cloud alone is fine.
- **The edge on a photo wallpaper,** and on Samsung One UI and Xiaomi, which pad and round widgets their own way (a
  design risk; owner-present phone only).
- **Whether a launcher already speaks a role for the plain root** (W6).
- **The real cell sizes on API 26 and 36,** against my assumed 70, 110, 150 and 330 dp. The fit test makes any size
  safe, but the table in W4 is an estimate.
- **The system's launch animation from the widget** with animations on: whether the dark-to-dark expansion reads as
  calm.
- **The label's look in `sans-serif-medium` beside Figtree in the app,** the moment the app opens.
