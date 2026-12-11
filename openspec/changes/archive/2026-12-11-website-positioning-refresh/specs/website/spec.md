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
- **THEN** it says Migrely is Android only and young with few ratings so far, that the app and its PDF report are in English,
  German, Spanish, Portuguese (Brazil), French and Uzbek, that the PDF report is Premium, and that with no cloud sync a new phone needs Android's own transfer or a backup file

#### Scenario: Something could not be verified

- **WHEN** a fact (for example a tracker count) could not be read from a primary source
- **THEN** it is not on the page

#### Scenario: Prices change

- **WHEN** a competitor changes its price
- **THEN** the page has already said prices change and shows the date each was read, and `COMPARE_REVIEWED` is
  updated after a full re-check

### Requirement: The stated app languages match the app

The build SHALL read the languages in `app/src/main/res/xml/locales_config.xml` and stop when they differ from the ones the site states, or when the site says "English only". `/llms.txt`, `/compare/` and the home page's language answer SHALL name every language in the file, say the PDF report can be made in the same languages, that Settings, Look, Language chooses one, and that the spreadsheet export stays English. Uzbek SHALL be named only after the public Google Play page shows 1.8.0.

#### Scenario: A language is added

- **WHEN** `locales_config.xml` gains a third language and the site is built
- **THEN** the build stops and says which wording to update

### Requirement: Home page definition and questions

The home page SHALL say what Migrely is in one paragraph of 40 to 60 words under the H2 "What is Migrely?". It SHALL answer six questions asked before installing, each under its own heading, link to `/support/` for more, and publish them as a `FAQPage` in its `@graph`. No question SHALL appear on both the home page and `/support/`.

#### Scenario: An answer engine asks what Migrely is

- **WHEN** a crawler reads the home page
- **THEN** the paragraph under "What is Migrely?" names it a migraine and headache diary for Android, says it has no
  account and no internet permission, and says what is free and what Premium adds, in 40 to 60 words

#### Scenario: A visitor wonders whether it needs the internet

- **WHEN** a visitor reads "Questions before you install"
- **THEN** they find whether it is free, whether it needs the internet, whether it is only for Android, whether the
  diary is backed up, what Premium adds and which languages it is in, and a link to the help page

#### Scenario: The same question on both pages

- **WHEN** a question in the home page's list is also in `/support/`'s list
- **THEN** the build stops and names the question

## ADDED Requirements

### Requirement: Home page positioning and two layers

The home page's first screen SHALL state a clear record for the doctor as the benefit, with no internet permission as the proof, and SHALL show an app screen, the official Google Play badge and a link to `/privacy-check/` worded as a check the reader can do. It SHALL say beside every mention of the doctor report that it is Premium, and list what is free and what is Premium in two layers with the prices from `PREMIUM_PLANS`. The one tap claim SHALL be "one tap starts the log" (BRD ATK-F1, D313).

#### Scenario: The first screen

- **WHEN** a visitor opens `/` on a phone 320 px wide
- **THEN** the H1, the app screen, the Google Play badge and the privacy-check link are on the first screen
- **AND** the page makes no claim that the doctor report is free

#### Scenario: The prices

- **WHEN** a visitor reads "Free to keep your diary, Premium for the doctor report"
- **THEN** they see $29.99 a year with a 7-day free trial for new subscribers, $4.99 a month and $59.99 once, as "US prices", and that Google Play shows the local price
- **AND** the whole history is listed as free

#### Scenario: One tap claim

- **WHEN** the home page, `/compare/` or `/llms.txt` states how fast a log starts
- **THEN** it says one tap starts the log, and it never says "3 taps" as the start (the ad pages and the video keep "3 taps" for a full entry: started, how bad, ended)

#### Scenario: No script, cookie or third-party request

- **WHEN** the home page is built with the badge and the screens
- **THEN** every image is served from the site itself, the CSP stays `script-src 'none'` and no page has an executable script (JSON-LD data blocks only)

### Requirement: The official Google Play badge

The home page SHALL show Google's "Get it on Google Play" badge from `docs/release/store/google-play-badge-en.png`, copied unchanged to `/assets/img/`, with its alt text "Get it on Google Play", its own clear space and the notice "Google Play and the Google Play logo are trademarks of Google LLC.". Each badge link SHALL keep the page's tagged Play URL (BRD D137).

#### Scenario: A badge link

- **WHEN** the home page is built
- **THEN** every badge links to the Play URL with `referrer` carrying `utm_campaign=home`, and the image file is byte-equal to the source art
