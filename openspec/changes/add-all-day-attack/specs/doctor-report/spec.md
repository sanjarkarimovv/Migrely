## ADDED Requirements

### Requirement: All-day migraines in the report
The doctor report SHALL count an all-day migraine as one migraine and one day, and its attack row SHALL show the date
with "All day" for the start and "All day" for the duration, instead of times and hours (BRD D308, EC-ATK-31).

#### Scenario: A report with an all-day migraine
- **WHEN** the period holds a timed migraine of 3 h and an all-day migraine
- **THEN** the summary counts 2 migraines, and the all-day row shows its date, "All day" and "All day"
