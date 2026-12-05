# past-attacks Specification

## Purpose
Defines adding a migraine that has already ended: picking its start and end in the past, or its date alone when it
lasted all day, keeping the duration when the start moves, refusing times that overlap other attacks and naming them,
and merging overlapping attacks into one without losing pain entries, tags or notes, so that an attack missed in the
moment can still be recorded (BRD ATK-F3, EC-ATK-05, EC-ATK-15 to EC-ATK-18, D26 to D28, D308).

## Requirements

### Requirement: Add an attack that has ended
The user SHALL be able to add an attack that has already ended by picking its start and end. The screen SHALL open with
the start two hours before now and the end now, both rounded down to the minute. "Add migraine" SHALL store the attack in
the device's current time zone and open its details screen. Going back from there SHALL return home (BRD ATK-F3, D26,
EC-TIM-01).

#### Scenario: Defaults
- **WHEN** the user opens "Add a past migraine" at 16:42:30
- **THEN** "Started" shows 14:42 and "Ended" shows 16:42

#### Scenario: Add and describe
- **WHEN** the user picks yesterday 21:00 to 23:30 and taps "Add migraine"
- **THEN** the attack is stored and its details screen opens with those times and the pain "Not recorded"

#### Scenario: Back from the new attack
- **WHEN** the user goes back from the details screen of the attack just added
- **THEN** the home screen is shown, not the add screen

#### Scenario: Leave without adding
- **WHEN** the user goes back from the add screen
- **THEN** nothing is stored and the home screen is shown

### Requirement: Moving the start keeps the duration
When the user picks a new start, the end SHALL move by the same amount, so the duration stays the same, but never past
the current minute. The end SHALL be pickable from one minute after the start up to the clock tolerance after now (BRD
D26, EC-ATK-03).

#### Scenario: Last night
- **WHEN** the screen shows 14:42 to 16:42 and the user picks yesterday 21:00 as the start
- **THEN** "Ended" shows yesterday 23:00 and the duration stays 2 h

#### Scenario: Never past now
- **WHEN** it is 16:42 and the user picks 16:00 today as the start of a 2-hour attack
- **THEN** "Ended" shows 16:42

### Requirement: Times in the past only
A start after now, an end more than 5 minutes after now, and an end that is not after the start SHALL NOT be stored,
in a new migraine or a merge. Each SHALL be shown as an inline error under the time concerned (BRD EC-ATK-03,
EC-ATK-04, EC-TIM-04).

#### Scenario: End in the future
- **WHEN** the phone's clock moves back while the screen is open, so the picked end is now 10 minutes in the future, and
  the user taps "Add migraine"
- **THEN** an inline error under "Ended" says the time is in the future and nothing is stored

#### Scenario: Clock tolerance
- **WHEN** the picked end is 3 minutes after the phone's current time
- **THEN** the attack is stored

#### Scenario: End not after the start
- **WHEN** the end is not after the start when the user taps "Add migraine"
- **THEN** an inline error under "Ended" says the end must be after the start and nothing is stored

#### Scenario: Start after now
- **WHEN** the phone's clock moves back while the screen is open, so the picked start is now 2 minutes in the future,
  and the user taps "Add migraine"
- **THEN** an inline error under "Started" says the time is in the future and nothing is stored

### Requirement: Overlapping attacks are named
A past attack that overlaps other attacks SHALL NOT be stored. A card SHALL name every overlapping migraine with its
times, oldest first, and offer "Merge them" and "Change the times". Attacks that only touch at one instant SHALL NOT
overlap. An overlap shorter than a minute SHALL snap to the other attack's boundary instead (BRD EC-ATK-05, EC-ATK-15,
EC-ATK-18).

#### Scenario: One overlap
- **WHEN** a migraine ran 12:00–13:30 and the user adds 13:00–15:00
- **THEN** nothing is stored and a card says it overlaps the migraine from 12:00 to 13:30, with "Merge them" and
  "Change the times" in place of "Add migraine"

#### Scenario: Two overlaps
- **WHEN** migraines ran 09:00–10:00 and 12:00–13:30 and the user adds 08:00–14:00
- **THEN** the card names both migraines, 09:00–10:00 first

#### Scenario: Change the times
- **WHEN** the card is shown and the user taps "Change the times" or picks a new start or end
- **THEN** the card disappears, "Add migraine" is back and the times stay as they were picked

#### Scenario: Touching attacks
- **WHEN** a migraine ended at 13:30 and the user adds 13:30–15:00
- **THEN** the attack is stored

#### Scenario: Seconds do not overlap
- **WHEN** a migraine ended at 13:30:40 and the user adds 13:30–15:00
- **THEN** the attack is stored starting at 13:30:40

### Requirement: Merge overlapping attacks
"Merge them" SHALL combine the attacks into one: the edited attack, or for a new attack the earliest overlapping one.
Its times SHALL cover every merged attack and pain entry and never shrink. Pain entries and tags SHALL be combined, the
highest impact kept, and non-empty notes joined oldest first with a blank line. It SHALL be in progress if any was. The
rest SHALL be removed in the same step, with no undo (BRD EC-ATK-05, D27, D28).

#### Scenario: Merge a new attack
- **WHEN** a migraine ran 12:00–13:30 with a pain entry of 6 and "Nausea", the user adds 13:00–15:00 and taps "Merge
  them"
- **THEN** one migraine from 12:00 to 15:00 with the entry of 6 and "Nausea" remains, its details screen opens, and
  "Migraines merged." is shown

#### Scenario: Merge three into one
- **WHEN** the user adds 08:00–14:00 over migraines at 09:00–10:00 (impact "Had to stop", note "Bright office") and
  12:00–13:30 (impact "Bed rest", note "Skipped lunch") and taps "Merge them"
- **THEN** one migraine from 08:00 to 14:00 remains with impact "Bed rest" and the note "Bright office", a blank line
  and "Skipped lunch"

#### Scenario: Merge with the attack in progress
- **WHEN** a migraine ran 10:00–11:00, another has been in progress since 11:30, and on the details screen of the one in
  progress the user moves its start to 10:30 and taps "Merge them"
- **THEN** one migraine in progress since 10:00 remains and the home screen shows attack mode for it

#### Scenario: Nothing overlaps any more
- **WHEN** the overlapping migraine was deleted before the user taps "Merge them"
- **THEN** the new attack is stored as picked and its details screen opens without "Migraines merged."

### Requirement: Merged notes stay within the limit
A note that results from a merge SHALL hold at most 1,000 characters. A single note SHALL be kept as it is. Joined
notes that are longer SHALL be cut from the end of the joined text, so the newest notes lose their end first; no
character SHALL be split in half and no blank line SHALL be left at the end (BRD EC-ATK-13, EC-ATK-16).

#### Scenario: Long notes
- **WHEN** two migraines with notes of 700 characters each are merged
- **THEN** the merged note is the first note, a blank line and the first 298 characters of the second

#### Scenario: Three notes
- **WHEN** migraines with notes of 600, 600 and 10 characters are merged
- **THEN** the merged note is the first note, a blank line and the first 398 characters of the second

### Requirement: One attack per tap
Tapping "Add migraine" or "Merge them" again before the result arrives SHALL NOT store a second attack or merge twice.
Storing a past attack SHALL check for overlaps again in the same step that writes it (BRD EC-ATK-17).

#### Scenario: Double tap
- **WHEN** the user double-taps "Add migraine"
- **THEN** exactly one attack is stored and one details screen opens

### Requirement: Picked times survive interruptions
Times picked on the add screen SHALL survive rotation and the app being closed by the system while in the background.
Nothing SHALL be stored until the user taps "Add migraine" or "Merge them" (BRD EC-ATK-10).

#### Scenario: Rotation
- **WHEN** the user picks yesterday 21:00 as the start and rotates the phone
- **THEN** "Started" still shows yesterday 21:00

#### Scenario: Process death
- **WHEN** the user picks times, leaves the app and the system ends it, then returns
- **THEN** the add screen shows the picked times and nothing has been stored

### Requirement: Accessible add screen
Each time row SHALL read as one control with its label and value, the overlap card SHALL be announced when it appears,
and every button SHALL be at least 48 dp high. The screen SHALL stay usable at a 200% font size and in landscape (BRD
EC-UX-03, EC-UX-04).

#### Scenario: Screen reader on a time
- **WHEN** TalkBack focuses the start row
- **THEN** it reads "Change when it started, now" followed by the start

#### Scenario: Card announced
- **WHEN** the overlap card appears
- **THEN** TalkBack announces that it overlaps the named migraine

#### Scenario: Largest font size in landscape
- **WHEN** the font size is 200% and the phone is in landscape
- **THEN** the times, the card and "Add migraine" can all be reached by scrolling

### Requirement: Add for a chosen day
When the add screen is opened for a day before today, "Started" SHALL be on that day at the clock time of the usual
default start, and "Ended" two hours later but never after the current minute. Opened for today, the add screen SHALL use
the usual defaults. Every other rule of this capability SHALL apply unchanged (BRD D30, D26).

#### Scenario: A past day
- **WHEN** it is 17:20 on 24 October and the add screen opens for 20 October
- **THEN** "Started" shows 20 October, 15:20 and "Ended" shows 20 October, 17:20

#### Scenario: Yesterday, late at night
- **WHEN** it is 01:10 on 24 October and the add screen opens for 23 October
- **THEN** "Started" shows 23 October, 23:10 and "Ended" shows 24 October, 01:10

#### Scenario: Today
- **WHEN** it is 17:20 on 24 October and the add screen opens for 24 October
- **THEN** "Started" shows 15:20 and "Ended" shows 17:20, both on 24 October

### Requirement: Add past migraine with a keyboard
The draft SHALL go Back, [message], Started, Ended, Add migraine; with an overlap, Back, [message], Started, Ended, Merge
them, Change the times. Shift+Tab SHALL reverse it, and disabled controls are not stops. After "Change the times", focus
SHALL move to Started. A picker SHALL return focus to the row that opened it (BRD EC-UX-51, D181).

#### Scenario: The draft
- **WHEN** the user opens "Add a past migraine" and presses Tab from Back
- **THEN** focus goes Started, Ended, Add migraine
- **AND** Shift+Tab visits the same stops in reverse

#### Scenario: An overlap
- **WHEN** the chosen times overlap a saved migraine and the user presses Tab from Back
- **THEN** focus goes Started, Ended, Merge them, Change the times

#### Scenario: Change the times
- **WHEN** the user presses Enter on "Change the times"
- **THEN** the card leaves, keyboard focus is on Started, and nothing is saved or merged

#### Scenario: A picker
- **WHEN** the user opens Ended with Enter and then confirms or cancels the picker
- **THEN** focus is back on Ended

#### Scenario: A message shows
- **WHEN** a message shows on the screen and the user presses Tab from Back
- **THEN** the message's control comes next, then Started

#### Scenario: Largest font size and landscape
- **WHEN** the font size is 200%, in portrait or landscape, in the dark or the light theme
- **THEN** the same order holds and each stop scrolls fully into view with its focus indicator

### Requirement: An all-day migraine
"Add a past migraine" SHALL offer an "All day" switch. On, one Date row SHALL replace Started and Ended; the date
defaults to the chosen past day, else yesterday, and goes no later than yesterday. "Add migraine" SHALL store one attack from the
start of that date to one minute before the next date starts, in the current zone. Every other rule of this capability
SHALL apply (BRD D308, EC-ATK-26, EC-ATK-27).

#### Scenario: Yesterday, all day
- **WHEN** on 24 October the user turns "All day" on, keeps 23 October and taps "Add migraine"
- **THEN** one attack is stored from 23 October 00:00 to 23:59 in the phone's zone, and its details show "All day"

#### Scenario: Not today
- **WHEN** the add screen opened from home or for today, and the user turns "All day" on
- **THEN** the date becomes yesterday, and the date picker offers no day after yesterday (EC-ATK-26)

#### Scenario: Turning it off again
- **WHEN** the user turns "All day" off before adding
- **THEN** the time pickers show the screen's usual defaults for the picked date (D26, D30)

#### Scenario: Over midnight or several days
- **WHEN** a migraine ran from one evening to the next morning, or for two days
- **THEN** the user logs it with times; two all-day entries on consecutive dates are two migraines and do not overlap
  (EC-ATK-27)

#### Scenario: Overlap with an attack that day
- **WHEN** the date already holds an attack, timed or all day
- **THEN** the overlap is named and merging is offered as for any overlap, the card's "Change the times" reads "Change
  the date" and moves focus to the Date row; a merged attack that stays inside the date remains all day (EC-ATK-28)

#### Scenario: Switch kept through interruptions
- **WHEN** the screen rotates or the process is restored with "All day" on and a date picked
- **THEN** the switch and the date are kept (EC-ATK-34)

#### Scenario: Double tap
- **WHEN** the user taps "Add migraine" twice quickly with "All day" on
- **THEN** one attack is stored (EC-ATK-34)

#### Scenario: Accessible switch
- **WHEN** TalkBack, a keyboard, 200% font or landscape is used on the add screen
- **THEN** the switch is read with its name and state, reached with Tab, and shown whole next to the date (EC-ATK-34)
