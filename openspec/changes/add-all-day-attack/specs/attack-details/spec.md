## ADDED Requirements

### Requirement: All day in details
An attack whose start is the start of a date and whose end is one minute before the next date, both in its own zone,
SHALL show "All day" with the date instead of times, and an "All day" switch that is on. Off SHALL set the default
times for that day (D30) for the user to change; on SHALL set the start date's whole day. Saving SHALL work as for any
time change (BRD D308, EC-ATK-29, EC-ATK-33).

#### Scenario: Turning it off
- **WHEN** the user turns "All day" off for 20 October at 17:20 on 24 October
- **THEN** the attack becomes 20 October 15:20 to 17:20 and the time pickers show

#### Scenario: Turning it on
- **WHEN** the user turns "All day" on for an attack of 20 October 14:00 to 18:00
- **THEN** the attack becomes 20 October 00:00 to 23:59; pain entries outside it follow "Pain entries outside new
  times" (EC-ATK-29)

#### Scenario: Turning it on today
- **WHEN** the attack started today
- **THEN** the switch does not turn on and the reason is shown (EC-ATK-26)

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
