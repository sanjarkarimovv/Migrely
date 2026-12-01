## ADDED Requirements

### Requirement: VA lay statement sections

`/va-migraine-log/` SHALL answer "What is a lay statement for a VA migraine claim?" and "How can a migraine log help with a lay statement?", each opening with a 40 to 60 word answer. Every fact about lay evidence SHALL come from VA's own pages or 38 CFR 3.159(a), listed with the date read, and the page SHALL NOT state or imply an outcome or a rating.

#### Scenario: A veteran searches "lay statement for migraines"

- **WHEN** a visitor opens `/va-migraine-log/`
- **THEN** "What is a lay statement for a VA migraine claim?" opens with VA's definition of lay evidence, says anyone can
  provide it, and names VA Form 21-10210 (the Lay/Witness Statement, also called a "buddy statement")
- **AND** the section quotes 38 CFR 3.159(a)(1) and (a)(2) and says a statement does not replace medical evidence and
  that a rating is for VA to decide

#### Scenario: A visitor asks what to record to show the impact

- **WHEN** a visitor reads "How can a migraine log help with a lay statement?" or "What should a migraine log record?"
- **THEN** the page says to note what can be observed and described (date, hours, what was done or stopped) and calls
  the log the user's own record
- **AND** it makes no promise about how VA will weigh it

#### Scenario: Answer length

- **WHEN** the site is built
- **THEN** `check_direct_answers()` covers `/va-migraine-log/` and stops the build if either new heading's first
  paragraph is outside 40 to 60 words
