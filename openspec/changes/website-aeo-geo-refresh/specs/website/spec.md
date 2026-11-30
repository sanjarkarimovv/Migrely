## MODIFIED Requirements

### Requirement: About page

The site SHALL serve `/about/`. It states, under question headings, who makes Migrely and who publishes it, why it keeps entries on the phone, how it is paid for (Premium only, no ads, no data sales), what stays free, what Migrely will never do, which classification its medication note follows (ICHD-3) and how to get in touch. It SHALL state only facts that can be checked, with no invented story, patient, review, credential or number. About its maker it SHALL give only name, role, city, experience, one photo and links to his LinkedIn and GitHub profiles, and SHALL NOT give a phone, personal email, employer, messenger handle, the other holder of the developer account, or any suggestion that he has migraine.

#### Scenario: A visitor wants to know who is behind the app

- **WHEN** a visitor opens `https://migrely.health/about/`
- **THEN** the page answers "Who makes Migrely?", "How does Migrely make money?", "What stays free?", "What will
  Migrely never do?", "Where do the medication limits come from?" and "How can I contact you?"
- **AND** it names Sanjar Karimov and Sulton UzDev as the Google Play publisher, links to `/privacy-check/` and the ICHD-3 page on
  medication-overuse headache, and ends with a Google Play button

#### Scenario: The maker is shown

- **WHEN** the page is read
- **THEN** it shows his photo at 120 px with width, height and alt "Sanjar Karimov", and links to LinkedIn and both
  GitHub profiles
- **AND** it says he is a software developer, not a doctor, and that each health guide lists its sources and the date
  it was last checked, which is true of every guide

#### Scenario: The medication note's limits

- **WHEN** the page explains the medication note
- **THEN** it gives the limits Migrely uses: 15 or more days a month for simple painkillers, and 10 or more for
  triptans, combination and other acute medicines, counted over the last 30 days
- **AND** it says Migrely suggests talking to a doctor and does not diagnose

### Requirement: Organization structured data

The home page SHALL publish one JSON-LD `@graph` with an `Organization` (Migrely: url, logo, email, contactPoint, founder), a `WebSite` published by it and the `MobileApplication`, whose publisher stays Sulton UzDev. `/about/` SHALL publish an `AboutPage` about the same `Organization` and a `Person` (`#founder`) with name, jobTitle, image, homeLocation and `sameAs`. The `Organization`'s `sameAs` SHALL list exactly the official profiles in `SOCIAL_PROFILES`, and every footer SHALL link them with `rel="me"`.

#### Scenario: Search engines read the home page

- **WHEN** a crawler parses the home page's JSON-LD
- **THEN** it finds an `Organization` with `@id` `https://migrely.health/#organization`, a `WebSite` whose publisher
  is that `@id`, and the `MobileApplication`

#### Scenario: The founder

- **WHEN** a crawler parses `/about/`
- **THEN** it finds a `Person` with `@id` `https://migrely.health/#founder`, whose `image` is a file the site serves,
  and the `Organization`'s `founder` is that `@id`

#### Scenario: Official profiles

- **WHEN** `SOCIAL_PROFILES` lists the YouTube channel
- **THEN** the `Organization`'s `sameAs` is `["https://www.youtube.com/@migrely"]`, every page's footer links it with
  `rel="me"`, and `/llms.txt` lists it

#### Scenario: No social profiles yet

- **WHEN** `SOCIAL_PROFILES` is empty
- **THEN** the `Organization` has no `sameAs` and no footer shows a profile link

### Requirement: A site summary for AI tools

The site SHALL serve `/llms.txt` in the llmstxt.org format. It SHALL include the site name, the 40–60-word definition, the app's facts (no internet permission, no account, what is free, what Premium adds and costs, Android 8 and later, the app's languages, not a medical device), and every sitemap page with one sentence. It SHALL be built from the same lists as the pages. It SHALL state the app's languages and not the store listing's.

#### Scenario: A new guide

- **WHEN** a guide is added to `GUIDES`
- **THEN** it is listed in `/llms.txt` with its summary at the next build

## ADDED Requirements

### Requirement: The stated app languages match the app

The build SHALL read the languages in `app/src/main/res/xml/locales_config.xml` and stop when they differ from the ones the site states, or when the site says "English only". `/llms.txt` and `/compare/` SHALL say the app is in English and German and that the PDF report stays in English.

#### Scenario: A language is added

- **WHEN** `locales_config.xml` gains a third language and the site is built
- **THEN** the build stops and says which wording to update

### Requirement: Guides show freshness and an early Play button

Each guide in `GUIDES` SHALL show "Last reviewed: <date>" right under its H1, with the same date as the review block at its end and as `lastReviewed`. Its JSON-LD SHALL carry `dateModified` equal to the page's sitemap `lastmod`. It SHALL have one Play button, built by `play_button(path)`, before its second section. The build SHALL stop if any of these is missing.

#### Scenario: A guide's HTML changes

- **WHEN** a guide's HTML changes and the site is built
- **THEN** its sitemap `lastmod` and its `dateModified` show the same new date, and `lastReviewed` is unchanged

#### Scenario: The early button is missing

- **WHEN** a guide has no Play button before its second section
- **THEN** the build stops

### Requirement: IndexNow key and submit script

The site SHALL serve one IndexNow key file at its root, named after its own 32-hex key, with that key as its only content. `website/indexnow.py` SHALL post the sitemap's URLs and the key location to `https://api.indexnow.org/indexnow` only when run with `--send`, and the build SHALL NOT run it.

#### Scenario: A dry run

- **WHEN** `python3 website/indexnow.py` runs without `--send`
- **THEN** it prints the URL count and the key and sends nothing
