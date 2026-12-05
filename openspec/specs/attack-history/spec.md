# attack-history Specification

## Purpose
Defines the History screen: going through the months of the `month-sky` calendar, the attacks of each month, choosing a
day to see, edit or add its attacks, the first-use state and undoing a deletion, so that every logged attack stays
within reach and the record can be completed or corrected later; an all-day attack reads as all day (BRD HIS-F1 to
HIS-F3, EC-HIS-01 to EC-HIS-04, D29 to D31, D308).

## Requirements

### Requirement: Open History
Tapping the month name of home's calendar SHALL open History on the current month. Tapping a day of it SHALL open
History on that day's month with the day chosen. History SHALL have a back button that returns to where it was opened
from (BRD HIS-F1, 18.3 A, D29).

#### Scenario: Open from the month name
- **WHEN** the user taps "October" on home
- **THEN** History opens on October 2026 with no day chosen

#### Scenario: Open from a day
- **WHEN** the user taps 14 October on home
- **THEN** History opens on October 2026 with 14 October chosen

### Requirement: Month by month
History SHALL show one month at a time with "Previous month" and "Next month" buttons. It SHALL NOT go before the
earliest of the month in which the first attack started, in that attack's zone, the month of the first day mark, and
the month of the first attack-medication intake, in its zone, nor past the current month. Preventive intakes SHALL not
count. With nothing logged or marked, only the current month SHALL be shown (BRD EC-HIS-03, D51, D99).

#### Scenario: Previous month
- **WHEN** History shows October 2026 and the first attack was in August 2026, and the user taps "Previous month"
- **THEN** September 2026 is shown

#### Scenario: Not before the first attack
- **WHEN** History shows August 2026, the month of the first attack
- **THEN** "Previous month" is disabled

#### Scenario: Not past this month
- **WHEN** History shows the current month
- **THEN** "Next month" is disabled

#### Scenario: A mark before any attack
- **WHEN** no migraine was ever logged, 30 September is marked as a period day, and today is 2 October
- **THEN** History can go back to September 2026, where 30 September shows its period mark

#### Scenario: Medication before any attack
- **WHEN** no migraine was ever logged, ibuprofen (an attack medication) was logged on 20 September, and today is
  2 October
- **THEN** History can go back to September 2026

### Requirement: The month's attacks
Under the calendar, History SHALL list every attack that touches the shown month, newest first. Each row SHALL show its
day, its start and end, or "In progress", and its peak, or "Not recorded". Times in another zone than the device's
SHALL name that zone's city once, after the last time shown. A title SHALL count them, and tapping a row SHALL open
that attack's details. The list SHALL load one month at a time (BRD HIS-F2, EC-HIS-02, EC-TIM-02, D36).

#### Scenario: Newest first
- **WHEN** October has attacks on 3, 14 and 20 October
- **THEN** History lists 20, 14 and 3 October in that order under "3 migraines in October"

#### Scenario: Attack across two months
- **WHEN** an attack ran from 23:00 on 30 September to 02:00 on 1 October
- **THEN** it is listed both in September and in October

#### Scenario: Empty month
- **WHEN** nothing was logged in September
- **THEN** History shows "No migraines logged in September" under the calendar

#### Scenario: Logged in another zone
- **WHEN** an attack ran on 14 October from 23:15 to 23:45 Berlin time and History is viewed in Tashkent
- **THEN** its row shows "Wed, Oct 14, 11:15 PM – 11:45 PM (Berlin)", with the city once
- **AND** an attack in progress since 23:15 Berlin time shows "Wed, Oct 14, 11:15 PM (Berlin)" and "In progress"

#### Scenario: Open an attack
- **WHEN** the user taps a listed attack
- **THEN** its details screen opens, where it can be edited or deleted

### Requirement: Choose a day
Tapping today or a past day SHALL choose it: the day is outlined, and the list shows that day's attacks, oldest first,
under the day's title, with its marks (`day-markers`) and "Show all of <month>" to return to the month. Tapping the
chosen day again, or changing the month, SHALL clear the choice (BRD HIS-F3).

#### Scenario: Choose a day
- **WHEN** the user taps 14 October, which had attacks at 09:10 and at 18:00
- **THEN** "Wednesday, 14 October" lists the 09:10 attack first and then the 18:00 attack

#### Scenario: Day with nothing logged
- **WHEN** the user taps 6 October, when nothing was logged
- **THEN** History shows "No migraine logged on this day.", the day's marks and "Add a past migraine"

#### Scenario: Back to the month
- **WHEN** a day is chosen and the user taps "Show all of October"
- **THEN** the list shows all of October's attacks again

### Requirement: Add a past migraine for the chosen day
While a day is chosen, History SHALL offer "Add a past migraine", which opens the add screen of `past-attacks` for that
day. After the attack is added, its details open, and back from them SHALL return to History, which then shows the new
attack (BRD D30, D26).

#### Scenario: Add for a chosen day
- **WHEN** 20 October is chosen and the user taps "Add a past migraine"
- **THEN** the add screen opens with its times on 20 October

#### Scenario: Back to History after adding
- **WHEN** the user adds the attack and goes back from its details
- **THEN** History shows 20 October with the new attack's sky and lists it

### Requirement: No attacks yet
When no attack, no day mark and no attack-medication intake has been logged, History SHALL show the current month,
a short explanation of the skies and "Log your first migraine", which opens the add screen of `past-attacks`.
Otherwise it SHALL show the month and its summary as usual, even with no migraine logged. Preventive intakes SHALL
not count (BRD EC-HIS-01, D99).

#### Scenario: First use
- **WHEN** no attack, no day mark and no attack-medication intake has ever been logged and the user opens History
- **THEN** it shows the current month with every past day dashed, the explanation and "Log your first migraine"

#### Scenario: Only medication logged
- **WHEN** no migraine was ever logged and ibuprofen was taken on 16 of the last 30 days
- **THEN** History shows the current month with its summary, "0" migraine days, its days with attack medication, and
  the "Last 30 days" indicator, without "Log your first migraine"

#### Scenario: A day with medication only
- **WHEN** no migraine was ever logged, ibuprofen was taken on 20 October, and today is 23 October
- **THEN** History's calendar shows 20 October with a solid outline and no sky, as `month-sky` describes (BRD D100)

#### Scenario: Only preventive medication
- **WHEN** no migraine and no day mark was ever logged, topiramate (a preventive medication) was taken on
  20 September, and today is 2 October
- **THEN** History shows the current month with the explanation and "Log your first migraine"
- **AND** "Previous month" is disabled

### Requirement: Undo a deletion on History
After an attack opened from History is deleted, History SHALL no longer show it and SHALL offer "Migraine deleted" with
"Undo" once, for the undo window of `in-app-messages`. Undo SHALL restore the attack. When restoring would overlap
another attack or make a second one in progress, History SHALL say "This can no longer be undone." (BRD EC-HIS-04,
EC-ATK-14, D31).

#### Scenario: Undo from History
- **WHEN** the user deletes the 14 October attack from its details and taps "Undo" on History
- **THEN** 14 October shows its sky again, the attack is listed again, and "Undone" is shown

#### Scenario: Offered once
- **WHEN** the user dismisses "Migraine deleted" and rotates the phone
- **THEN** History does not offer the undo again

### Requirement: History stays current
History SHALL load again whenever it is shown, so changes made on the details screen (times, pain entries, a merge or a
deletion) appear at once. The shown month and the chosen day SHALL survive rotation and process death (BRD EC-ATK-10).

#### Scenario: Time moved to another day
- **WHEN** the user opens the 14 October attack from History, moves its start and end to 15 October and goes back
- **THEN** 14 October has a dashed outline and 15 October shows the attack's sky

#### Scenario: Rotation and process death
- **WHEN** History shows September with 12 September chosen and the phone is rotated, or the app is killed in the
  background and opened again
- **THEN** History still shows September with 12 September chosen

### Requirement: Accessible History
At 200% font and in landscape, nothing on History SHALL be clipped, and the screen SHALL scroll. The month buttons SHALL
be read as "Previous month" and "Next month". Each listed attack SHALL be read as one item with its day, times and peak
(BRD EC-UX-03, EC-UX-04).

#### Scenario: Screen reader on a listed attack
- **WHEN** TalkBack focuses the attack of 14 October from 09:10 to 10:00 that peaked at 4
- **THEN** it reads "Wednesday, 14 October, 09:10 to 10:00, peak 4 of 10. Opens its details."

#### Scenario: Landscape at 200% font
- **WHEN** the phone is in landscape with the font at 200%
- **THEN** the calendar and the list can be scrolled to their ends and no text is clipped

### Requirement: Listed attacks reachable with a keyboard
Each listed attack on History and the month card's title on home SHALL be focusable for keyboards and accessibility
services, keep their spoken description, and act when activated (BRD EC-UX-19).

#### Scenario: Accessibility services on a listed attack
- **WHEN** an accessibility service inspects a listed attack
- **THEN** it is reported as focusable and clickable, with its description

### Requirement: Doctor report from History
History's top bar SHALL offer "Doctor report", which opens the report screen. It SHALL be one labelled button that a
screen reader and a keyboard reach (BRD REP-F1, D81).

#### Scenario: Opening it
- **WHEN** the user taps "Doctor report" in History's top bar
- **THEN** the Doctor report screen opens

### Requirement: Insights from History
History's top bar SHALL offer "Insights", next to "Doctor report", which opens the Insights screen. It SHALL be one
labelled button (BRD INS-F1, D87).

#### Scenario: Opening it
- **WHEN** the user taps "Insights" in History's top bar
- **THEN** the Insights screen opens

### Requirement: Shift+Tab from the day returns to the chosen day
On History, Shift+Tab from the first control of the chosen day's section SHALL land on the chosen day in the month, with
its two-tone ring visible and the whole cell on screen. That control is the first migraine row, else Period, else
Pain-free. Tab from the day SHALL return to it, also in landscape's two panes. The existing History code meets this
and a test guards it; this change makes no History fix (BRD EC-UX-46, D181 (3)).

#### Scenario: A day with migraines
- **WHEN** a day with migraines is chosen, focus is on its first migraine row, and the user presses Shift+Tab
- **THEN** focus is on the chosen day in the month, its ring is visible, and the cell lies inside the screen
- **AND** Tab from there returns to the first migraine row

#### Scenario: A day without migraines
- **WHEN** a day without migraines is chosen, Period shows, focus is on Period, and the user presses Shift+Tab
- **THEN** focus is on the chosen day with its ring visible, never on a stop that shows nothing

#### Scenario: Period hidden
- **WHEN** period tracking is off, a day without migraines is chosen, Pain-free is enabled and focused, and the user
  presses Shift+Tab
- **THEN** focus is on the chosen day with its ring visible

#### Scenario: Largest font size and landscape
- **WHEN** the font size is 200%, in portrait or landscape, in the dark or the light theme, and the user presses
  Shift+Tab from the first control of the day's section
- **THEN** the chosen day is scrolled fully into view and shows its ring

### Requirement: All-day migraines in History
History SHALL count an all-day migraine as one migraine and one migraine day on its date, in its own zone, and SHALL
show "All day" in its row instead of times. TalkBack SHALL read the row as the date followed by "all day". A JSON
backup restored on any phone SHALL show it the same way (BRD D308, EC-ATK-31, EC-ATK-32, EC-ATK-34).

#### Scenario: The month
- **WHEN** 23 October holds one all-day migraine
- **THEN** the calendar marks 23 October, the month counts one migraine and one migraine day, and the row says "All day"

#### Scenario: TalkBack
- **WHEN** TalkBack focuses that row
- **THEN** it reads the date followed by "all day" (EC-ATK-34)

#### Scenario: Travel and DST
- **WHEN** the phone's zone is now 5 hours behind the zone the migraine was logged in, or that date had 23 or 25 hours
- **THEN** the migraine stays on its date and shows "All day" (EC-ATK-32)

#### Scenario: Backup round trip
- **WHEN** a JSON backup holding an all-day migraine is restored
- **THEN** it shows "All day" on the same date; the CSV export still lists 00:00, 23:59 and 1439 minutes (EC-ATK-31)
