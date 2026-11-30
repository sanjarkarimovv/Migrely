## MODIFIED Requirements

### Requirement: Fact-based comparison page

The site SHALL serve `/compare/` as the answer to "What is a good Migraine Buddy alternative on Android?". Its H1 SHALL name Migraine Buddy alternatives, and the lead and each question heading SHALL open with a 40 to 60 word answer, which the build checks. Each app's card SHALL give only facts from its own sources, linked and dated; an unverified fact SHALL be left out. Migrely's card SHALL list its limits, and the page SHALL NOT call Migrely best or the only one.

#### Scenario: A visitor wants a Migraine Buddy alternative without an account

- **WHEN** a visitor opens `/compare/`
- **THEN** the H1 names Migraine Buddy alternatives for Android and the lead, before any card, names the apps that say
  no account is needed and says Migraine Buddy's help center describes a private account
- **AND** "Which Migraine Buddy alternatives need no account?" answers in 40 to 60 words

#### Scenario: A visitor wants an app without internet access

- **WHEN** a visitor reads "Which Migraine Buddy alternatives have no internet permission?"
- **THEN** the page names Migrely and the open-source Migraine Log as requesting no internet permission, and says the
  others request "full network access" according to their Google Play permission lists, Megrim's F-Droid list
- **AND** it does not call Migrely the only one

#### Scenario: Fair to competitors

- **WHEN** a visitor reads any competitor's card
- **THEN** it shows that app's fields, with its strengths from its own listing, and links to the sources read on the
  stated date
- **AND** it adds no criticism beyond those fields

#### Scenario: Migrely's trade-offs

- **WHEN** a visitor reads "What does Migrely leave out?" or Migrely's card
- **THEN** it says Migrely is Android only, new and without reviews, in English and German, that the PDF report is
  Premium, and that with no cloud sync a new phone needs Android's own transfer or a backup file

#### Scenario: Something could not be verified

- **WHEN** a fact (for example a tracker count) could not be read from a primary source
- **THEN** it is not on the page

#### Scenario: Prices change

- **WHEN** a competitor changes its price
- **THEN** the page has already said prices change and shows the date each was read, and `COMPARE_REVIEWED` is
  updated after a full re-check
