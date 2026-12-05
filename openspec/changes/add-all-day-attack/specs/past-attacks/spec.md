## ADDED Requirements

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
