## MODIFIED Requirements

### Requirement: The settings list
Settings SHALL list, in sections:
- "Your diary": Reminders, Track periods, Your data;
- "Look": Theme, Language;
- "Help": Warning signs, About Migrely;
- "Privacy and about": Privacy, Open-source licences, Version;
- "Share and rate": Share Migrely, Rate Migrely on Google Play, only while no attack is in progress;
- then "Delete all data".

It SHALL offer no analytics switch, since Migrely has no internet permission and no analytics (BRD SET-F1, SET-F2, D93,
D181, D185, D310).

#### Scenario: Opening Settings
- **WHEN** the user taps the gear on home and no attack is in progress
- **THEN** the sections show in that order, each item one labelled node

#### Scenario: Language during an attack
- **WHEN** an attack is in progress and the user opens Settings
- **THEN** "Language" shows under Theme as usual (EC-L10N-52)
