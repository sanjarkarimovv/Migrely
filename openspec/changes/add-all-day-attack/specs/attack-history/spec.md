## ADDED Requirements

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
