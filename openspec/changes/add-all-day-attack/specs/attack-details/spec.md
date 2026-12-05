## ADDED Requirements

### Requirement: All day in details
An ended attack from the start of a date to one minute before the next, in its zone, SHALL show an "All day" switch on
and a Date row in place of times. On SHALL set the start date's whole day; off SHALL set that date's D30 times; a new
date SHALL set its whole day through the overlap path. Each SHALL show a message whose Undo restores the old times and
removed pain entries. No switch while in progress; disabled with the reason if it started today (BRD D308).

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

#### Scenario: Undo that cannot be saved
- **WHEN** storage is full when the user taps "Undo"
- **THEN** the existing storage-full message shows and the change stays (EC-ATK-35)

#### Scenario: Rotation or process death in the undo window
- **WHEN** the phone rotates, or the process dies and the screen is restored, within the message's time left
- **THEN** the message with "Undo" comes back with the time left, as "Messages survive rotation and short
  interruptions" defines; restored after it ran out, no message shows and the change stays (EC-ATK-36)

#### Scenario: A new date while all day
- **WHEN** the user taps the Date row of an all-day attack and picks another day before today
- **THEN** that day's whole day is stored through the overlap and merge path, an overlap shows under the Date row with
  "Merge them", and a message with "Undo" shows; days from today on cannot be picked (EC-ATK-37)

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
