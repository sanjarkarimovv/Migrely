# attack-details Specification

## Purpose
Defines the attack details screen: exact start and end times that never overlap another attack, pain entries over time,
where it hurts, symptoms, triggers, functional impact, a note, saving every change on its own, deleting with undo, and
making a past attack all day or moving its whole day with undo, so that a person can complete the record of an attack
later, calmly and without losing data (BRD ATK-F4 to ATK-F7, D308).

## Requirements

### Requirement: Open an attack's details
The user SHALL be able to open a details screen for any attack listed on today's card and for the attack in progress.
The screen SHALL show the attack's date, start, end (or "In progress"), duration and every detail stored for it. When
the attack no longer exists, the screen SHALL say so and offer to go back.

#### Scenario: Open an ended attack
- **WHEN** the user taps today's attack "14:05 – 16:30" on the home screen
- **THEN** the details screen opens for that attack and shows its start, end, duration and details

#### Scenario: Open the attack in progress
- **WHEN** an attack is in progress and the user taps "Details" in attack mode
- **THEN** the details screen opens for that attack and shows "In progress" instead of an end

#### Scenario: Attack no longer exists
- **WHEN** the details screen is opened for an attack that has been deleted
- **THEN** it shows that the migraine no longer exists and a way back

### Requirement: Exact start and end times
The user SHALL be able to set the start, and an ended attack's end, with a date picker then a time picker, in the
attack's time zone and the device's 12- or 24-hour format. A start after now, an end more than 5 minutes after now,
and an end before the start SHALL be rejected with an inline error under the time, and nothing SHALL be stored (BRD
EC-ATK-03, EC-ATK-04, EC-TIM-02, EC-TIM-04, EC-TIM-05).

#### Scenario: Correct the start
- **WHEN** the user changes the start of an attack from 14:05 to 13:40
- **THEN** the start is stored as 13:40 and the duration updates

#### Scenario: End in the future
- **WHEN** the user picks an end 20 minutes after now
- **THEN** an inline error says the time cannot be in the future and the end is unchanged

#### Scenario: Clock tolerance
- **WHEN** the user picks an end 3 minutes after the phone's current time
- **THEN** the end is stored

#### Scenario: End before start
- **WHEN** the user picks an end earlier than the start
- **THEN** an inline error says the end must be after the start and nothing is stored

#### Scenario: Attack in progress
- **WHEN** the details of the attack in progress are shown
- **THEN** its start can be changed and its end shows "In progress" without a picker

#### Scenario: Start in the next few minutes
- **WHEN** at 13:54 the user sets an ended attack's start to 13:56 and its end to 13:59
- **THEN** an inline error under the start says the time cannot be in the future, and nothing is stored (QA #89)

### Requirement: Times never overlap another attack
A start or end that would make the attack overlap other attacks SHALL be rejected with an inline error that names every
overlapping attack's start and end, oldest first, and offers "Merge them". Merging SHALL follow `past-attacks`, keep this
attack, and show "Migraines merged.". Attacks that only touch at one instant SHALL NOT count as overlapping, and an
overlap shorter than a minute SHALL snap to the other attack's boundary (BRD EC-ATK-05, EC-ATK-15, EC-ATK-18, D27).

#### Scenario: Overlapping start
- **WHEN** another attack ran 12:00–13:30 and the user moves this attack's start from 14:05 to 13:00
- **THEN** an inline error says it would overlap the migraine from 12:00 to 13:30, offers "Merge them", and the start
  stays 14:05

#### Scenario: Two overlapping attacks
- **WHEN** attacks ran 09:00–10:00 and 12:00–13:30 and the user moves this attack's start from 14:05 to 08:30
- **THEN** the inline error names both attacks, 09:00–10:00 first

#### Scenario: Merge from the details screen
- **WHEN** the inline error names the migraine from 12:00 to 13:30 and the user taps "Merge them"
- **THEN** this attack runs from 12:00 to its end with the other attack's pain entries and details, the other attack
  is gone, and "Migraines merged." is shown

#### Scenario: Note typed before merging
- **WHEN** the user types "Took ibuprofen" in this attack's note, the other attack's note is "Bright office", and the
  user taps "Merge them" and then leaves the screen
- **THEN** the stored note is "Bright office", a blank line and "Took ibuprofen"

#### Scenario: Touching attacks
- **WHEN** another attack ended at 13:30 and the user sets this attack's start to 13:30
- **THEN** the start is stored

#### Scenario: Seconds do not overlap
- **WHEN** another attack ended at 13:30:40 and the user sets this attack's start to 13:30
- **THEN** the start is stored as 13:30:40

### Requirement: Pain entries over time
The user SHALL be able to add a pain level from 1 to 10 at a time inside the attack (from its start to its end, or to
now while it is in progress) and to remove any pain entry. A removed entry SHALL be restorable with "Undo". The
attack's peak SHALL be the highest of its entries, and "Not recorded" when there are none (BRD ATK-F4, EC-ATK-08).

#### Scenario: Add a later, stronger entry
- **WHEN** an attack has an entry of 6 at 14:10 and the user adds 8 at 15:00
- **THEN** both entries are listed in time order and the peak is 8

#### Scenario: Entry outside the attack
- **WHEN** the user tries to add an entry at a time after the attack's end
- **THEN** the entry is rejected with an inline error and nothing is stored

#### Scenario: Remove and undo
- **WHEN** the user removes the entry of 8 and taps "Undo"
- **THEN** the entry of 8 at 15:00 is back

### Requirement: Pain entries outside new times
When a new start or end leaves pain entries outside the attack, the new times SHALL be stored, those entries SHALL be
removed in the same step, and a message SHALL say how many were removed with an "Undo" that restores the previous times
and entries (BRD EC-ATK-09).

#### Scenario: Shorten the attack
- **WHEN** an attack has entries at 14:10 and 17:00 and the user changes its end from 18:00 to 16:00
- **THEN** the end is 16:00, the 17:00 entry is removed and the message says one pain entry was removed

#### Scenario: Undo the shortening
- **WHEN** the user taps "Undo" on that message
- **THEN** the end is 18:00 again and the 17:00 entry is back

### Requirement: First maximum pain safety card
When the user enters a pain level of 10 and no saved attack has a 10, the details screen SHALL show a card that does not block the
screen. Its sentence SHALL lead with the call to action and name the sign in the Warning signs page's own words. It SHALL show
whether the entry is saved or not, and when the saved 10s cannot be read. The card SHALL be dismissible and SHALL NOT appear once a
10 is saved (BRD SAF-F2, EC-ATK-22, D163, D165, D173, EC-SAF-11, EC-SAF-12).

#### Scenario: Card text
- **WHEN** the card shows
- **THEN** its title reads "Sudden, extremely bad pain?"
- **AND** its sentence reads "Call your local emergency number now if this is extremely bad pain that came on suddenly."
- **AND** its button reads "Got it"

#### Scenario: The card and the page name the sign the same way
- **WHEN** the card's sentence is compared with the first emergency sign on the Warning signs page
- **THEN** the sentence contains that sign's words, "extremely bad pain that came on suddenly"
- **AND** neither the title nor the sentence contains "worst" or "emergency services"

#### Scenario: First 10
- **WHEN** no attack has ever had a pain entry of 10 and the user adds one
- **THEN** the safety card appears above the details and the rest of the screen stays usable

#### Scenario: Later 10
- **WHEN** an earlier attack already has a pain entry of 10 and the user adds another 10
- **THEN** no safety card appears

#### Scenario: A first 10 that fails to save
- **WHEN** no saved attack has a 10, the user adds a 10, and the phone's storage is full
- **THEN** the safety card appears, and "Couldn't save. Your phone's storage is full." shows under the top bar
- **AND** at any font and orientation, no part of the card is under the message and no line is clipped; when the card is taller
  than the area below the message, the rest is reached by scrolling (D167 (1))

#### Scenario: A first 10 that fails for another reason
- **WHEN** no saved attack has a 10, the user adds a 10, and the save fails for another reason or the entry is refused for its time
- **THEN** the safety card appears, and that outcome's own message shows as it does today

#### Scenario: The saved 10s cannot be read
- **WHEN** the user adds a 10 and reading whether any attack has a 10 fails
- **THEN** the safety card appears

#### Scenario: The same 10 saved later
- **WHEN** a first 10 failed to save, the person frees space, and adds the 10 again, and it saves
- **THEN** the safety card appears again, because the stored history now has its first 10
- **AND** "Saved." replaces "Couldn't save"

#### Scenario: A failed 10 does not count as saved
- **WHEN** a first 10 failed to save and the user adds another 10 that also fails
- **THEN** the safety card appears again

#### Scenario: The attack is gone
- **WHEN** the user adds a 10 and the attack no longer exists
- **THEN** the screen says so, and no card appears

#### Scenario: TalkBack hears both
- **WHEN** TalkBack is on and a first 10 fails to save
- **THEN** it speaks the card's title and warning sentence first, and then the message, each in full
- **AND** the card stays until "Got it", and the message stays until it is closed, a later save succeeds, or the user leaves the
  screen

#### Scenario: TalkBack reads the new words
- **WHEN** TalkBack is on, the user has scrolled down to Pain, and adds a first 10 that saves
- **THEN** once the card is in view, TalkBack speaks "Sudden, extremely bad pain?" as a heading and then "Call your local emergency
  number now if this is extremely bad pain that came on suddenly." in full
- **AND** accessibility focus stays where it was

#### Scenario: The card stays whole at 200% font
- **WHEN** the font is 200%, the screen is 320 dp wide or in landscape, the user has scrolled down to Pain, and a first 10 fails to
  save
- **THEN** the card scrolls into view as before: its top, with the title, is at the top of the content area, just below the
  message, and no part of the card is under the message
- **AND** the title, the whole sentence and "Got it" are all shown with no line clipped or shortened; when the card is taller
  than the area, the rest is reached by scrolling, as D167 (1) allows

#### Scenario: Rotation
- **WHEN** the phone rotates with the card and the message showing
- **THEN** both are still there, and the message does not cover the card

#### Scenario: During an attack, offline, on Free
- **WHEN** a first 10 is added during an attack in the dark room, with no network, by a Free user
- **THEN** the card shows the same title and sentence on the dark theme, with nothing locked behind Premium

#### Scenario: Upgraded with a 10 already saved
- **WHEN** the app is updated from an earlier version and a saved attack already has a 10
- **THEN** no card appears when the user adds another 10, and the Warning signs page names the same sign in the same words

### Requirement: Where it hurts, symptoms and triggers
The user SHALL be able to select any number of locations, symptoms and triggers for an attack. The built-in choices
are listed in the scenarios. Symptoms and triggers also offer the user's own tags (BRD ATK-F5).

#### Scenario: Built-in choices
- **WHEN** the details screen is shown
- **THEN** locations offer left side, right side, both sides, forehead, back of the head, around the eyes and whole head
- **AND** symptoms offer aura, nausea, vomiting, sensitivity to light, sensitivity to sound, sensitivity to smell,
  dizziness and neck pain
- **AND** triggers offer stress, too little sleep, too much sleep, skipped meal, dehydration, alcohol, caffeine,
  period, weather, bright light or screens, smell, physical effort and travel

#### Scenario: Select symptoms
- **WHEN** the user selects "Aura" and "Nausea"
- **THEN** both are stored for the attack and shown as selected the next time the screen opens

#### Scenario: Quick double tap
- **WHEN** the user taps "Forehead" twice quickly
- **THEN** "Forehead" ends up not selected and nothing else changes

### Requirement: Functional impact
The user SHALL be able to choose at most one functional impact: 0 no impact, 1 less active, 2 had to stop, 3 bed rest.
Tapping the selected impact again SHALL clear it (BRD ATK-F5, P3).

#### Scenario: Change the impact
- **WHEN** the user selects "Had to stop" and then "Bed rest"
- **THEN** only "Bed rest" is stored

#### Scenario: Clear the impact
- **WHEN** the user taps the selected impact again
- **THEN** the attack has no impact stored

### Requirement: Note with a limit
The user SHALL be able to write a note of up to 1,000 characters. Input SHALL stop at 1,000 characters and a counter
SHALL show the characters used. An edit that does not fit SHALL insert only the whole characters that fit. It SHALL
never remove text elsewhere in the note or split a character such as an emoji. When nothing fits, the note and the
cursor SHALL stay as they were. The note SHALL open with its cursor at the end, and the cursor SHALL survive recreation
(BRD ATK-F5, EC-ATK-13, D152).

#### Scenario: Reaching the limit
- **WHEN** the note has 1,000 characters and the user types another
- **THEN** the note stays at 1,000 characters and the counter shows "1000/1000"

#### Scenario: Typing in the middle of a full note
- **WHEN** the note has 1,000 characters and the user types a letter in the middle
- **THEN** the note is unchanged, its last character included, and the cursor stays where it was

#### Scenario: An emoji that does not fit
- **WHEN** the note has 999 characters and the user types "👍", which takes two
- **THEN** the note is unchanged, and no half of the emoji is stored

#### Scenario: Pasting across the limit
- **WHEN** the note has 996 characters and the user pastes "abc👍👍", where each "👍" takes two
- **THEN** "abc" is inserted, the note has 999 characters, and the cursor is after "abc"

#### Scenario: Opening a note
- **WHEN** an attack with a note is opened
- **THEN** the cursor is at the end of the note

#### Scenario: The screen is recreated
- **WHEN** the cursor is in the middle of the note and the screen is recreated with the same text
- **THEN** the cursor is where it was

#### Scenario: The text changes from outside
- **WHEN** a merge or a reload changes the note's text
- **THEN** the new text shows with the cursor at the end

### Requirement: Every change saves itself
Every change on the details screen SHALL be stored without a "Save" button: selections, times and pain entries at once,
and the note while typing and when the screen is left or the app goes to the background. When storage is full, the
screen SHALL show "storage full" and keep what the user entered so it can be tried again (BRD ATK-F6, EC-ATK-10,
EC-STO-02).

#### Scenario: Leave right after typing
- **WHEN** the user types a note and immediately presses back
- **THEN** the note is stored and shown the next time the attack is opened

#### Scenario: App killed while editing
- **WHEN** the user selects "Nausea" and the app is killed a second later
- **THEN** "Nausea" is still selected when the attack is opened again

### Requirement: Delete with undo
The user SHALL be able to delete an attack from its details screen without a confirmation dialog. The app SHALL return
to the home screen and show "Migraine deleted" with "Undo" for the undo window of `in-app-messages`. Undo SHALL restore
the attack with all its details. After the window the attack SHALL be unrecoverable and SHALL never be shown, counted or
exported. A deletion stamped after now SHALL never be offered (BRD ATK-F7, EC-ATK-14, EC-ATK-21, D23).

#### Scenario: Delete and undo
- **WHEN** the user deletes an attack and taps "Undo" on the home screen within the window
- **THEN** the attack is back with its times, pain entries and details

#### Scenario: Window passes
- **WHEN** the user deletes an attack and does not tap "Undo"
- **THEN** the message disappears and the attack is never shown again

#### Scenario: Delete the attack in progress
- **WHEN** the user deletes the attack in progress
- **THEN** the home screen leaves attack mode and offers "Undo"

#### Scenario: Clock set back after a deletion
- **WHEN** the user deleted an attack with the phone's clock three days ahead, the clock was then set back, and the
  app is opened again
- **THEN** neither home nor History offers "Undo" for it, and the attack is gone for good

#### Scenario: A real deletion after one stamped ahead
- **WHEN** a deletion stamped three days ahead is still stored and the user deletes another attack
- **THEN** home offers "Undo" for that one, and "Undo" restores it

### Requirement: Accessible details screen
Every control SHALL have a spoken label. Selected choices SHALL be announced as selected. The pain level control SHALL
be adjustable with accessibility actions. Every part of the screen SHALL stay visible and usable at a 200% font size and
in landscape (BRD EC-UX-03, EC-UX-04).

#### Scenario: Screen reader on a symptom
- **WHEN** TalkBack focuses the selected "Aura" choice
- **THEN** it reads "Aura, selected"

#### Scenario: Largest font size
- **WHEN** the system font size is 200%
- **THEN** every section of the details screen can be read and used by scrolling

### Requirement: Medications taken
The details screen SHALL list the attack's intakes, oldest first, each with its medication, dose and time; an archived
medication SHALL still be named. Removing an intake SHALL be undoable. "Add medication" SHALL open the "Medication taken"
screen for this attack (BRD ATK-F5, MED-F3, EC-MED-01, D34).

#### Scenario: Intakes listed
- **WHEN** the attack has Ibuprofen 400 mg at 14:20 and Sumatriptan 50 mg at 16:00
- **THEN** the "Medications" section lists "Ibuprofen 400 mg · 14:20" and then "Sumatriptan 50 mg · 16:00"

#### Scenario: Remove with undo
- **WHEN** the user removes Ibuprofen and taps "Undo"
- **THEN** Ibuprofen is listed again

#### Scenario: Add from details
- **WHEN** the attack ended and the user taps "Add medication"
- **THEN** the "Medication taken" screen opens with the time set to the attack's start

### Requirement: The safety card comes into view when it appears
When the first-10 safety card appears and is not fully inside the visible content area, the content SHALL scroll back to
its top, where the card is the first item, so the card sits at its unscrolled place. The scroll SHALL ease over 300 ms, or jump
with "Remove animations", and a touch SHALL NOT stop it. Accessibility focus SHALL NOT move. A card restored by a rotation or a
process SHALL NOT scroll (BRD EC-ATK-23, D167, #174).

#### Scenario: Scrolled down to Pain, a first 10 that saves
- **WHEN** the user has scrolled until Pain's Add is on screen and the card's place is above the view, at 100% or 200% font,
  and adds a first 10 that saves
- **THEN** within 1 second the content is back at its top, and the card's title, sentence and "Got it" show

#### Scenario: Scrolled down, a first 10 that fails to save
- **WHEN** the same, and the save fails because storage is full
- **THEN** within 1 second the content is back at its top, and the card's title, sentence and "Got it" show
- **AND** the message lies over no part of the card, because the content starts below it (D165, #166, #174)

#### Scenario: Landscape and a card taller than the area
- **WHEN** the phone is in landscape, at 100% or 200% font, and the card appears out of view, taller than the area or not
- **THEN** the content is back at its top, the card's top shows, and the rest can be scrolled

#### Scenario: The card is already in view
- **WHEN** the card appears fully inside the visible content area
- **THEN** nothing scrolls

#### Scenario: Remove animations
- **WHEN** "Remove animations" is on and the card appears out of view
- **THEN** the content jumps to it, with no frames in between

#### Scenario: A touch during the scroll
- **WHEN** the user touches or drags the content during the 300 ms scroll
- **THEN** the scroll still ends with the card in view, and the next drag scrolls as usual

#### Scenario: A restored card
- **WHEN** the phone rotates or the process is restored while the card shows
- **THEN** the content keeps the place the user scrolled to

#### Scenario: Card text
- **WHEN** the card shows
- **THEN** this change leaves its title, sentence and "Got it" as they are (their words are set by "First maximum pain safety
  card", BRD D173)

### Requirement: TalkBack speaks the card once it is in view
When the card scrolls into view, TalkBack SHALL speak its title and its sentence, each in full, once the card is in view,
without moving accessibility focus. When a message also shows, as on a failed save, the card's sentence SHALL still be spoken
in full (BRD EC-ATK-23, D167, D163, D165).

#### Scenario: A first 10 that saves, scrolled down
- **WHEN** TalkBack is on, the user has scrolled down to Pain, and adds a first 10 that saves
- **THEN** TalkBack speaks the card's title and sentence in full

#### Scenario: A first 10 that fails, scrolled down, at 200%
- **WHEN** TalkBack is on at 200% font, scrolled down, and a first 10 fails to save
- **THEN** TalkBack speaks the card's title and sentence in full, and the message

#### Scenario: Focus
- **WHEN** TalkBack's focus is on Pain's Add and the card scrolls into view
- **THEN** focus stays where it was

#### Scenario: Without this change
- **WHEN** the same rows run on a build without the scroll, as 1.1.0
- **THEN** the card stays out of view and TalkBack does not speak its title, which shows the check can fail

### Requirement: The note's cursor line stays above the keyboard
While the note has focus and the keyboard is open, the line with the cursor SHALL stay fully visible, at least 8 dp above the
keyboard, and 8 dp below the top bar when the cursor moves up: while typing, after a tap, Tab, a paste or a cursor move. The
page SHALL scroll only as far as needed, and a tap's place SHALL win over opening at the end (BRD EC-UX-39, D180, D152).

#### Scenario: Typing past the keyboard at 200%
- **WHEN** at 200% font the user types a note of 90 characters or more with the on-screen keyboard, past the keyboard's top
- **THEN** after each key the line with the cursor is fully visible, with at least 8 dp between it and the keyboard

#### Scenario: Typing past the keyboard at 100%
- **WHEN** at 100% font the user types a note of 200 characters or more, past the keyboard's top
- **THEN** after each key the line with the cursor is fully visible, with at least 8 dp between it and the keyboard

#### Scenario: The counter while typing
- **WHEN** the line with the cursor is the note's last line and the keyboard is open
- **THEN** the counter "N/1000" under the field may stay under the keyboard, and it shows again when the keyboard closes

#### Scenario: Tab into a long note
- **WHEN** a note of 996 characters is focused with Tab, so the cursor is at its end, at 100% or 200% font
- **THEN** the note's last line, with the cursor, is visible at least 8 dp above the keyboard

#### Scenario: A tap in the first lines of a long note
- **WHEN** the user taps a word in the first lines of a 996-character note, at 200% font
- **THEN** the cursor is where the user tapped, its line is visible above the keyboard, and neither the cursor nor the page goes
  to the note's end

#### Scenario: A tap in a line already above the keyboard
- **WHEN** the user taps a line that is already at least 8 dp above the keyboard
- **THEN** the page does not move

#### Scenario: A paste
- **WHEN** the user pastes text that moves the cursor below the keyboard's top
- **THEN** the line with the cursor is visible at least 8 dp above the keyboard

#### Scenario: The cursor moves down
- **WHEN** the user drags the cursor handle, or moves the cursor with arrow keys, to a line under the keyboard's top
- **THEN** the page scrolls just enough to show that line 8 dp above the keyboard

#### Scenario: The cursor moves up
- **WHEN** the user moves the cursor to a line above the visible part of the note
- **THEN** the page scrolls just enough to show that line 8 dp below the top bar

#### Scenario: Landscape
- **WHEN** the phone is in landscape at 100% or 200% font, on a window 411 dp or 360 dp tall, and the user types past the
  keyboard's top
- **THEN** the line with the cursor is visible between the top bar and the keyboard

#### Scenario: TalkBack moves on from the note
- **WHEN** TalkBack is on, the keyboard is open on the note, and the user swipes forward to "Delete migraine"
- **THEN** that button is scrolled into the space above the keyboard, never left under it

#### Scenario: The note still saves
- **WHEN** the user types with the keyboard open and leaves the screen, or the app goes to the background
- **THEN** the note is saved as before this change, with nothing lost

#### Scenario: The safety card with the keyboard closed
- **WHEN** the keyboard is closed and a first 10 makes the safety card appear out of view
- **THEN** the card comes into view exactly as D167 says, and the D167 tests still pass

#### Scenario: The safety card with the keyboard open
- **WHEN** the note has focus with the keyboard open, the user scrolls up to Pain and adds a first 10, and dismisses the dialog,
  with or without "Remove animations"
- **THEN** the safety card comes into view as D167 says and stays in view, and the page does not scroll back to the note

#### Scenario: Without the change
- **WHEN** the typing rows run on a build of the same commit without the keyboard padding on the details' scroll
- **THEN** the cursor line ends under the keyboard as in #141, which shows the check can fail

### Requirement: A message may lie over the cursor line
While a message lies over the content (D158, outside card mode), it MAY cover the note's cursor line. The message SHALL NOT move
for this, and it SHALL stay dismissible by a sideways swipe on its visible part and by TalkBack's Dismiss or Undo action. The
untimed storage-full error SHALL win over the line (BRD EC-UX-39, EC-UX-41, D158, D180).

#### Scenario: A message over the line being typed
- **WHEN** a message lies over the content at 200% font in landscape and the line with the cursor is under it
- **THEN** the message stays where it is, and a sideways swipe on it or TalkBack's Dismiss or Undo action removes it

#### Scenario: Storage full while typing
- **WHEN** "Couldn't save. Your phone's storage is full." shows while the user types the note
- **THEN** the error stays over the line until it is dismissed, and the note's text is not lost

### Requirement: An autosave does not move the cursor or the page
While the user types in the note, its autosave SHALL NOT move the cursor or the page. The cursor SHALL go to the note's end only
when the stored text really differs from the field's, as from a merge or a reload (BRD EC-UX-44, D180, D152).

#### Scenario: W-AUTOSAVE
- **WHEN** at 200% font the user taps the middle of a 996-character note, types, waits 1 second so the autosave runs, and types
  again
- **THEN** neither the cursor nor the page moves, and the second text goes in where the first ended

#### Scenario: A real change from outside
- **WHEN** a merge or a reload changes the note's text while the field is not being typed in
- **THEN** the new text shows with the cursor at the end, as "Note with a limit" says

### Requirement: All day in details
An ended attack from the start of a date to one minute before the next, in its zone, SHALL show an "All day" switch on
and a Date row in place of times. On SHALL set the start date's whole day; off, that date's D30 times kept inside it;
a free new date, its whole day. Each change SHALL show a message whose Undo restores the old times and removed pain
entries. No switch while in progress; disabled with the reason if it started today (BRD D308).

#### Scenario: Turning it on
- **WHEN** the user turns "All day" on for an attack of 20 October 14:00 to 18:00
- **THEN** the attack becomes 20 October 00:00 to 23:59, the Date row replaces Started and Ended, and a message with
  "Undo" shows; pain entries outside it follow "Pain entries outside new times" (EC-ATK-29)

#### Scenario: Undo after turning it on
- **WHEN** that attack had a pain entry at 17:30 that the change kept, or one the change removed, and the user taps
  "Undo" on the message
- **THEN** the attack is 14:00 to 18:00 again with every pain entry it had; a second tap does nothing (EC-ATK-35)

#### Scenario: Turning it off
- **WHEN** at 17:20 on 24 October the user turns "All day" off for 20 October
- **THEN** the attack becomes 20 October 15:20 to 17:20, Started and Ended show, and a message with "Undo" shows;
  "Undo" makes it all day again (EC-ATK-29, EC-ATK-35)

#### Scenario: Turning it off late at night
- **WHEN** at 01:10 on 24 October the user turns "All day" off for 23 October
- **THEN** the attack becomes 23 October 21:59 to 23:59, inside the date, so it overlaps nothing and no merge is
  offered (EC-ATK-29)

#### Scenario: Undo that cannot be saved
- **WHEN** storage is full when the user taps "Undo"
- **THEN** the existing storage-full message shows and the change stays (EC-ATK-35)

#### Scenario: Rotation or process death in the undo window
- **WHEN** the phone rotates, or the process dies and the screen is restored, within the message's time left
- **THEN** the message with "Undo" comes back with the time left, as "Messages survive rotation and short
  interruptions" defines; restored after it ran out, no message shows and the change stays (EC-ATK-36)

#### Scenario: A new date while all day
- **WHEN** the user taps the Date row of an all-day attack and picks another free day before today
- **THEN** that day's whole day is stored and a message with "Undo" shows; days from today on cannot be picked
  (EC-ATK-37)

#### Scenario: The same date picked again
- **WHEN** the user picks the date the attack already has
- **THEN** nothing changes and no message shows (EC-ATK-37)

#### Scenario: Started today or in progress
- **WHEN** the attack started today, or is still in progress
- **THEN** for today the switch is off and disabled with "Today isn't over yet. You can choose “All day” from
  tomorrow." under it; in progress no switch shows (EC-ATK-26)

#### Scenario: Picked by hand
- **WHEN** the user sets a start of 00:00 and an end of 23:59 on one date
- **THEN** the attack shows "All day" from then on

#### Scenario: Pain and safety
- **WHEN** the user records 10/10 pain on an all-day attack
- **THEN** the pain time is picked within the date, the first-10 safety card shows as for any attack, and "Still
  going?" never shows because the attack has ended (EC-ATK-33)

#### Scenario: Another time zone
- **WHEN** an all-day attack logged in Tashkent is opened on a phone set to Berlin, or its date had a DST change
- **THEN** it still shows "All day" on its own date (EC-ATK-32)

#### Scenario: TalkBack on the switch
- **WHEN** TalkBack focuses the disabled switch, or the Date row
- **THEN** it reads "All day", the reason, "switch, off, disabled"; and "Date, <date>. Change the date, now <date>"
  (EC-ATK-34)

### Requirement: An all-day date move never merges
While "All day" is on, a picked date that overlaps another attack SHALL store nothing, SHALL name the overlap under the
Date row and SHALL offer only "Change the date", never "Merge them": a merge also covers the attack's old date and would
make every day between them a migraine day, with no Undo (BRD D308 (9), EC-ATK-37).

#### Scenario: A new date that overlaps
- **WHEN** the all-day attack is on 20 November and the user picks 23 November, which already has migraines
- **THEN** nothing is stored, the overlap is named under the Date row with only "Change the date", and no "Merge them"
  is offered, because a merge would also cover 20 November and make 21 and 22 November migraine days (EC-ATK-37)
