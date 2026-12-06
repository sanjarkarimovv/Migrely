# data-backup Specification

## Purpose
Defines how the user keeps and moves their Migrely diary: a JSON backup to restore from, a CSV to read in a
spreadsheet, a safe import, and Android's own backup, all without a network or storage permission (BRD BAK-F1–F5,
EC-BAK-01–04, D71–D74).

## Requirements

### Requirement: Your data
Settings SHALL list "Your data". It SHALL open a screen with "Export a backup (JSON)", "Export for Excel (CSV)" and
"Import a backup". Files SHALL be chosen through the system's file picker, and no storage permission SHALL be asked for
(BRD BAK-F5, D70).

#### Scenario: Opening Your data
- **WHEN** the user opens Settings and taps "Your data"
- **THEN** the three actions show

### Requirement: JSON backup
"Export a backup (JSON)" SHALL write every health record to a file named `migrely-YYYY-MM-DD.json`: attacks with their
pain points, tags, functional impact and note, custom tags, medications (archived ones too), intakes, day marks and
doctor visits. The file SHALL carry `format: "migrely-backup"` and its `schemaVersion`, 7 from 1.2.0. It SHALL NOT
include reminder settings, a reminder's shown state, overuse acknowledgements, or an attack being deleted (BRD BAK-F1,
D71, D168).

#### Scenario: Exporting
- **WHEN** the user exports with 16 attacks, 2 medications and 5 day marks
- **THEN** the file holds 16 attacks, 2 medications and 5 day marks, and Migrely says "Backup saved."

#### Scenario: Exporting visits
- **WHEN** the user exports with a last visit on August 20 and a next visit on November 20
- **THEN** the file has `schemaVersion` 7 and `doctorVisits` with both dates, and no reminder state

### Requirement: CSV export
"Export for Excel (CSV)" SHALL write one row per attack, with its start and end in the attack's local time, duration
in minutes, zone, peak pain and level, medications, triggers, symptoms, functional impact and note. The file SHALL be
UTF-8 with a byte-order mark, named `migrely-attacks-YYYY-MM-DD.csv` (BRD BAK-F2, D72).

#### Scenario: Opening in Excel
- **WHEN** the CSV is opened in a spreadsheet
- **THEN** each attack is one row, and names with non-Latin letters read correctly

#### Scenario: A phone in Uzbek or Russian
- **WHEN** the phone's language writes decimals with a comma
- **THEN** the columns are separated by semicolons, as a spreadsheet there expects

#### Scenario: A note that looks like a formula
- **WHEN** a note starts with "="
- **THEN** the cell shows the note as text and runs nothing

### Requirement: Import shows what it brings
"Import a backup" SHALL first read the file and show how many attacks, medications and day marks it holds, before
anything on the phone changes. The import SHALL then be applied in one transaction, so either all of it is saved or
none (BRD BAK-F3, D73).

#### Scenario: Before importing
- **WHEN** the user picks a backup of 10 attacks, 2 medications and 5 day marks
- **THEN** Migrely shows those numbers and asks how to import, and nothing has changed yet

### Requirement: Replace or add
With records already on the phone, the import SHALL offer "Replace", which first saves an automatic backup inside the
app and keeps the last 3, and "Add", which skips records already present and links a medication whose name already
exists to that one. A migraine being deleted, and the intakes hidden with it, SHALL count as absent: "Add" SHALL put
the backup's copy in its place and count it as added, and "Replace" SHALL remove it with the rest (BRD BAK-F3,
EC-BAK-04, EC-MED-07, D73, D118).

#### Scenario: Replace
- **WHEN** the user imports a backup of 10 attacks over 16 and chooses "Replace"
- **THEN** an automatic backup of the 16 is saved first, and the phone then holds the 10

#### Scenario: Add
- **WHEN** the user adds a backup that shares 4 attacks with the phone
- **THEN** those 4 are skipped and the others are added

#### Scenario: The same attack logged on two phones
- **WHEN** the user adds a backup holding an attack that overlaps one on the phone, under another ID
- **THEN** it is skipped, so attacks never overlap

#### Scenario: A medication by the same name
- **WHEN** the user adds a backup whose "ibuprofen" has another ID than the phone's "Ibuprofen"
- **THEN** no second medication is added, and the backup's intakes count as the phone's Ibuprofen

#### Scenario: A migraine deleted after the backup
- **WHEN** the user exports a backup of 2 migraines, deletes one without undoing it, and later adds the backup
- **THEN** the deleted migraine is back as the file has it, with its pain points, tags and intakes
- **AND** Migrely says "Added 1 migraine. 1 was already here."

#### Scenario: Replace while a deletion can still be undone
- **WHEN** the user deletes a migraine and chooses "Replace" with a backup before the undo has run out
- **THEN** the phone holds only the backup's records, and the deleted migraine can no longer be restored

#### Scenario: A file with no migraines
- **WHEN** the user adds a backup that holds medications and intakes but no migraine, and some of them are new
- **THEN** Migrely says "Added the new entries." and says nothing about migraines

### Requirement: Files that cannot be imported
A broken file, or a file of another format, SHALL change nothing and say "This file isn't a Migrely backup." A file
from a newer version of Migrely SHALL be refused with "Update Migrely to open this file." A file from an older version
SHALL be imported, with missing fields taking their defaults (BRD EC-BAK-01, EC-BAK-02, EC-BAK-03, D73).

#### Scenario: A broken file
- **WHEN** the user picks a file that is not a Migrely backup
- **THEN** nothing on the phone changes, and the message says so

#### Scenario: A newer file
- **WHEN** the file's schemaVersion is higher than the app's
- **THEN** it is refused with "Update Migrely to open this file."

### Requirement: Android backup
Android's Auto Backup and device-to-device transfer SHALL include the database, shared preferences and the automatic
backups, and SHALL exclude the cache (BRD BAK-F4, D74).

#### Scenario: A new phone
- **WHEN** the user restores their Google backup on a new phone
- **THEN** their diary is back, and the daily reminder is planned again when the app first starts

### Requirement: Restore the automatic copy
When an automatic copy exists, Your data SHALL offer "Restore the copy from <date>". It SHALL check the newest copy and
show what it holds. On confirming, it SHALL first save what the phone holds as a new automatic copy, keeping the newest
three, and then replace the records in one transaction (BRD D75, D98).

#### Scenario: Undoing a Replace
- **WHEN** the user replaced 16 migraines with a backup of 3, then restores the copy from today
- **THEN** the phone holds the 16 again, and a copy of the 3 is kept

### Requirement: Doctor visits on import
A backup without `doctorVisits`, from schema 6 or older, SHALL import as before with no visit. "Replace" SHALL keep
the file's visits only. "Add" SHALL skip a visit with the same id or date, and SHALL add the file's upcoming visit
only when the phone has none after today. After an import the reminder SHALL be planned again, an imported visit
already too close counting as reminded (BRD EC-BAK-03, EC-BAK-06, EC-REM-08, D168).

#### Scenario: An older file
- **WHEN** the user imports a schema 6 backup of 10 attacks
- **THEN** the 10 attacks are imported, no error shows, and the phone's visits are as before with "Add"

#### Scenario: Add keeps one next visit
- **WHEN** the phone's next visit is November 20 and the user adds a backup whose next visit is December 3
- **THEN** the next visit stays November 20, and the backup's past visits are added

#### Scenario: Replace
- **WHEN** the phone's next visit is November 20 and the user replaces with a backup whose next visit is December 3
- **THEN** the next visit is December 3, and its reminder is planned for about 10:00 on December 1

### Requirement: Your data names every way entries leave
Your data's note SHALL read "Migrely has no internet permission. Your entries stay on this phone, in Android's own
backup if it's on, in a transfer to a new phone, and in any file you export." It SHALL be the same for Free and Premium,
on every Android version and offline, and SHALL wrap whole at 200% font (BRD EC-STO-11, D181).

#### Scenario: The note
- **WHEN** the user opens Settings, then "Your data"
- **THEN** the note reads "Migrely has no internet permission. Your entries stay on this phone, in Android's own backup
  if it's on, in a transfer to a new phone, and in any file you export."

#### Scenario: Largest font size
- **WHEN** the font size is 200% on a 360 dp phone in portrait or landscape
- **THEN** the note wraps whole and the three actions stay reachable by scrolling

### Requirement: Exports stay language-neutral
The CSV's column names and fixed values SHALL stay English in every app language, and its separator SHALL follow the
system's language, not Migrely's own app language. The JSON backup's keys and format SHALL NOT change: a file made in
one app language SHALL restore in the other, built-in names SHALL show in the current language and typed names as typed
(BRD EC-L10N-10, EC-L10N-11, D72, D195).

#### Scenario: CSV from the German app on a German phone
- **WHEN** the app and the phone are in German and the CSV is exported
- **THEN** the column names and fixed values are English and the columns are separated by semicolons

#### Scenario: CSV with German chosen for Migrely only
- **WHEN** on Android 13 or newer the phone is in English (United States), Migrely's app language is German, and the CSV
  is exported
- **THEN** the columns are separated by commas, as on that phone before

#### Scenario: CSV with English chosen for Migrely only
- **WHEN** the phone is in German and Migrely's app language is English
- **THEN** the columns are separated by semicolons

#### Scenario: A backup moves between languages
- **WHEN** a backup made in the English app is imported in the German app, and one made in German is imported in English
- **THEN** every entry is restored, built-in triggers and symptoms show in the current app language, and triggers,
  medications and notes the person typed show exactly as typed

#### Scenario: A typed name next to a built-in one
- **WHEN** a person had typed their own trigger "Stress" and the German built-in trigger is also "Stress"
- **THEN** both stay as they were, as in English, and nothing is merged or renamed

### Requirement: Your data says the CSV is English
Once the PDF is offered in five languages, the "Your data" screen SHALL say, in the app's language, that the CSV export
stays in English. The CSV itself SHALL NOT change (BRD D309 (9), EC-REP-25).

#### Scenario: CSV from the Spanish app
- **WHEN** the app is Spanish and the user opens "Your data"
- **THEN** the CSV row says in Spanish that the file is in English, and the exported column names and values are English
