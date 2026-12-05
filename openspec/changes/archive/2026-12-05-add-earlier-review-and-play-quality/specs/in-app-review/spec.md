## MODIFIED Requirements

### Requirement: When the app asks
On a home load in today's mode, the app SHALL ask only when all hold (D130, D306):
- 1 ended migraine, or entries saved on 3 local days;
- no attack running, none ended in the last 24 hours;
- local time 07:00 to before 22:00;
- nothing saved, restored or imported this foreground session;
- no paywall in the last 3 days;
- previous exit not a crash or ANR, where Android tells it;
- under 3 requests, the last 120 or more days ago.

#### Scenario: The 3rd migraine ended
- **WHEN** a user with no requests yet ends a migraine, their 1st or their 3rd, and home returns to today's mode in the
  same session
- **THEN** nothing is asked in that session or in the next 24 hours; a later session at 10:00, with no paywall in the
  last 3 days and nothing saved before home settles, launches the review flow

#### Scenario: Within 24 hours of a migraine's end
- **WHEN** the latest ended migraine's logged end is less than 24 hours ago, whether it was ended live or added as a
  past migraine
- **THEN** nothing is asked until 24 hours after that end (EC-REV-15, EC-REV-16)

#### Scenario: Three days with entries and no migraine
- **WHEN** a user with no migraine saved a pain-free mark on each of 3 different days, and opens the app on a later
  day at 09:00 without saving anything before home settles
- **THEN** the review flow may be launched (EC-REV-17)

#### Scenario: Three past days marked in one sitting
- **WHEN** a user marks 3 past days in History in one sitting and has no other entries or migraines
- **THEN** that counts as one day with entries, and nothing is asked (EC-REV-18)

#### Scenario: A save in this session
- **WHEN** the trigger holds but the user saved an entry, restored a backup or imported a file after the app came to
  the foreground
- **THEN** nothing is asked until the app has gone to the background and come back (EC-REV-15, EC-REV-19, EC-REV-22)

#### Scenario: At night
- **WHEN** every other rule holds and the local time is 22:00 or later, or before 07:00, including when it turns 22:00
  while Google Play prepares the flow
- **THEN** nothing is asked, and the flow is not launched (EC-REV-20)

#### Scenario: Never during an attack
- **WHEN** a migraine is in progress, in attack mode or the dark room
- **THEN** nothing is asked until the attack has ended, 24 hours have passed and home shows today's mode (EC-REV-01)

#### Scenario: Soon after a paywall
- **WHEN** the onboarding paywall or the paywall after the 5th migraine showed itself less than 3 days ago
- **THEN** nothing is asked, and the next home load at least 3 days after that paywall may ask (EC-REV-02, EC-REV-03)

#### Scenario: After a crash
- **WHEN** Android 11 or later reports that the app's previous process ended with a crash, a native crash or an ANR
- **THEN** nothing is asked while the app runs this time, and the next start after a normal exit may ask; on
  Android 8–10, which give no reason, this rule holds (EC-REV-04)

#### Scenario: Spacing and limit
- **WHEN** the app asked 119 days ago, or has asked 3 times already
- **THEN** nothing is asked, whatever the entries, until 120 days have passed and fewer than 3 requests were made
  (EC-REV-06)

#### Scenario: No paywall on day one
- **WHEN** a new user, to whom no paywall showed itself because billing is unavailable, adds a past migraine that
  ended 2 days ago
- **THEN** nothing is asked in that session; the next session in the day may ask (EC-REV-02, EC-REV-15)

#### Scenario: Deleted migraines
- **WHEN** the only migraine is deleted or in its Undo window, or entries on one of the 3 days were deleted
- **THEN** they do not count, and nothing is asked unless the trigger still holds (EC-REV-11, EC-REV-23)

#### Scenario: Clock moved back
- **WHEN** the clock is moved back so that the latest migraine's end is in the future
- **THEN** nothing is asked until the clock passes that end and 24 more hours have gone by (EC-REV-20)

#### Scenario: Update from 1.5.0
- **WHEN** a user who already has an ended migraine updates to 1.6.0 and opens the app in the day without saving
- **THEN** the review flow may be launched on that first session, and the earlier request marks still count (EC-REV-24)

#### Scenario: Premium or free
- **WHEN** the user has Premium
- **THEN** the same rules apply as for a free user (EC-REV-12)

#### Scenario: Unknown storage
- **WHEN** the migraines, the entries, the attack in progress or the latest end cannot be read
- **THEN** nothing is asked on that load (EC-REV-23)

### Requirement: Quiet after a safety card
The app SHALL not ask for a rating within 3 days after the first-10 safety card, the "Still going?" card, the medication
overuse card or the "15 or more days" notice appeared. Each moment SHALL be kept with the review marks: moved by Android's
backup, removed by "Delete all data", left out of the JSON export. A moment after now SHALL count as recent until the clock
passes it (BRD D188, D306, EC-REV-14, EC-REV-21).

#### Scenario: After the first 10
- **WHEN** the first-10 safety card appeared on an attack, the attack ended, and home returns to today's mode within
  3 days with every other condition met
- **THEN** nothing is asked (EC-REV-14)

#### Scenario: After "Still going?"
- **WHEN** "Still going?" appeared on a long attack, and the attack is ended within the next 3 days
- **THEN** nothing is asked until 3 days after that card appeared (EC-REV-14)

#### Scenario: The overuse card on home
- **WHEN** the medication overuse card appears on home
- **THEN** no review flow starts on that visit or in the next 3 days (EC-REV-14)

#### Scenario: The "15 or more days" notice
- **WHEN** History shows the "15 or more days" notice for a month
- **THEN** no review flow starts in the next 3 days (EC-REV-21)

#### Scenario: Three days later
- **WHEN** the last safety card or notice appeared at least 3 days ago and every other condition holds
- **THEN** the next home load in today's mode may ask, as before

#### Scenario: Clock moved back
- **WHEN** the clock is moved back so that the last safety card's moment is in the future
- **THEN** nothing is asked until the clock passes that moment and 3 more days have gone by

#### Scenario: Storage full when a safety card appears
- **WHEN** the phone's storage is full when a safety card or the notice appears, so its mark cannot be saved
- **THEN** the mark counts until the process ends, and no rating is requested within 3 days of it in that process
  (BRD D197)

#### Scenario: Delete all data and restore
- **WHEN** the user deletes all data, or restores Android's backup on a new phone
- **THEN** the mark is gone after deleting, as a successful delete starts the app again in a new process; one this
  process could not save is also cleared just before (unit-tested, not visible on a device); it travels with the other
  review marks after a restore, and the JSON export has no such field
