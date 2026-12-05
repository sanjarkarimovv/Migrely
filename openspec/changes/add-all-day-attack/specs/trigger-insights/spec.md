## MODIFIED Requirements

### Requirement: When migraines come
Insights SHALL count the period's migraines by weekday and by time of day: night 00–06, morning 06–12, afternoon 12–18
and evening 18–24. Each is counted in the zone it was logged in. All-day migraines SHALL count by weekday but not by
time of day, with one line saying so. The busiest SHALL be named, or "No single day stands out" when it ties (BRD
INS-F2, D90, D308).

#### Scenario: Mondays
- **WHEN** 3 of 10 migraines started on Mondays and no other day had 3
- **THEN** the text says "Most often on Mondays: 3 of 10"

#### Scenario: All-day migraines by time of day
- **WHEN** 2 of 10 migraines in the period are all day
- **THEN** the weekday part counts 10, the time-of-day part counts 8 ("… of 8"), and "All-day migraines are not counted
  by time of day." shows under it (EC-ATK-30)

#### Scenario: Only all-day migraines
- **WHEN** every migraine in the period is all day and the period has enough to go on
- **THEN** the weekday part shows as usual, and the time-of-day part shows only that line (EC-ATK-30)
