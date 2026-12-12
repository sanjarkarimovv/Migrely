## MODIFIED Requirements

### Requirement: The settings list
Settings SHALL list, in sections:
- "Your diary": Reminders, Track periods, Your data, the widget row;
- "Look": Theme, Language;
- "Help": Warning signs, About Migrely;
- "Privacy and about": Privacy, Open-source licences, Version;
- "Share and rate": Share Migrely, Rate Migrely on Google Play, only while no attack is in progress;
- then "Delete all data".

It SHALL offer no analytics switch, as Migrely has no internet permission or analytics (BRD SET-F1, SET-F2, D93, D181,
D185, D310, D316).

#### Scenario: Opening Settings
- **WHEN** the user taps the gear on home and no attack is in progress
- **THEN** the sections show in that order, each item one labelled node

#### Scenario: Language during an attack
- **WHEN** an attack is in progress and the user opens Settings
- **THEN** "Language" shows under Theme as usual (EC-L10N-52)

#### Scenario: A launcher that can pin widgets
- **WHEN** the phone's launcher can pin widgets and the user opens Settings
- **THEN** the widget row is the last row of "Your diary", after "Your data" (EC-WID-21)

#### Scenario: A launcher that cannot pin widgets
- **WHEN** the phone's launcher cannot pin widgets
- **THEN** "Your diary" ends with "Your data" and shows no widget row (EC-WID-21)

#### Scenario: During an attack
- **WHEN** an attack is in progress and the user opens Settings
- **THEN** "Your diary" ends with "Your data" (EC-WID-21)

## ADDED Requirements

### Requirement: Add the widget from Settings
The widget row SHALL show only where the launcher can pin widgets and no attack is in progress or unknown, as Share and
Rate. It SHALL open the launcher's own dialog to add the
"Migraine started" widget. Migrely SHALL show no message of its own and store nothing. The row SHALL stay while a widget
exists, and SHALL open one dialog per tap, as "One opening per tap" guards Share and Rate (BRD D185, D316 (7)).

#### Scenario: Attack state not yet known
- **WHEN** Settings is still loading and the attack state is not yet known
- **THEN** the widget row is absent, and it appears once no attack is known (EC-WID-21)

#### Scenario: An attack starts while Settings is open
- **WHEN** an attack starts while Settings is open
- **THEN** the widget row leaves as Share and Rate do, and returns once the attack has ended (EC-WID-21)

#### Scenario: Adding the widget
- **WHEN** the user taps the widget row and confirms the launcher's dialog
- **THEN** the widget is on the home screen, and Settings shows no message (EC-WID-21)

#### Scenario: Cancelling
- **WHEN** the user taps the widget row and cancels the launcher's dialog
- **THEN** Settings is as it was, with no message (EC-WID-21)

#### Scenario: A quick double tap
- **WHEN** the user taps the widget row twice within the double-tap timeout
- **THEN** one launcher dialog opens (EC-WID-21)

#### Scenario: A widget already added
- **WHEN** a widget is already on the home screen
- **THEN** the row still shows, and another widget can be added (EC-WID-21)

#### Scenario: Rotation behind the dialog
- **WHEN** the screen rotates while the launcher's dialog is open, and the user then returns
- **THEN** Settings shows as before with no message, and nothing was stored (EC-WID-21)

#### Scenario: Process killed behind the dialog
- **WHEN** Migrely's visible process is killed while the launcher's dialog is open, and the user cancels
- **THEN** nothing is stored and no message shows, but the user may land on the launcher home and not Settings
  (EC-WID-21)

#### Scenario: TalkBack, large font and keyboard
- **WHEN** TalkBack, a 200% font, landscape or a keyboard is in use
- **THEN** the row is one node with its name and button role, its text wraps with no ellipsis, and Tab reaches it
  (EC-WID-22)
