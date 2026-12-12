# website Specification

## Purpose
Defines migrely.health's trust pages and content: `/about/` and `/privacy-check/` with only verifiable claims, a
permission list kept equal to the release build's, the medical pages `/headache-diary/` (with its printable 8-week
template), `/medication-overuse-headache/` and `/menstrual-migraine/`, the benefits page `/va-migraine-log/`, the
fact-based `/compare/` (sources, review dates, page-specific disclaimers, shared urgent-help text), links from every
page (the home page's "Free guides" and every footer's "Guides" navigation), a build that stops on a page the home
page's links can't reach, a self-hosted promo video with no autoplay and a text alternative, direct answers (the home
page's definition and questions, `/support/`'s H2 questions), breadcrumbs, one JSON-LD graph per page with `HowTo`
where there are steps, `/llms.txt`, honest sitemap dates, UTM-tagged Google Play links, and the site's static,
script-free rules, official profiles as `sameAs` (D150). The medical guides answer each question first in 40 to 60 words, credit every single-study figure
in the text, leave how to stop a medicine to the doctor, and share the NHS "Call 999" list (BRD D119, D133–D150,
EC-WEB-01…24).

## Requirements

### Requirement: About page

The site SHALL serve `/about/`. It states, under question headings, who makes Migrely and who publishes it, why it keeps entries on the phone, how it is paid for (Premium only, no ads, no data sales), what stays free, what Migrely will never do, which classification its medication note follows (ICHD-3) and how to get in touch. It SHALL state only facts that can be checked, with no invented story, patient, review, credential or number.

#### Scenario: A visitor wants to know who is behind the app

- **WHEN** a visitor opens `https://migrely.health/about/`
- **THEN** the page answers "Who makes Migrely?", "How does Migrely make money?", "What stays free?", "What will
  Migrely never do?", "Where do the medication limits come from?" and "How can I contact you?"
- **AND** it names Sanjar Karimov and Sulton UzDev as the Google Play publisher, links to `/privacy-check/` and the ICHD-3 page on
  medication-overuse headache, and ends with a Google Play button

#### Scenario: The medication note's limits

- **WHEN** the page explains the medication note
- **THEN** it gives the limits Migrely uses: 15 or more days a month for simple painkillers, and 10 or more for
  triptans, combination and other acute medicines, counted over the last 30 days
- **AND** it says Migrely suggests talking to a doctor and does not diagnose

### Requirement: Privacy check page

The site SHALL serve `/privacy-check/`. It explains that Migrely has no internet permission, shows how to check this in the phone's settings and with `adb`, says what airplane mode does and does not prove, explains each of the app's permissions in plain words, and names what can still leave the phone without it: Android's own backup, Google Play's purchase and rating windows, and files the user shares.

#### Scenario: Checking on the phone

- **WHEN** a visitor follows the steps Settings → Apps → Migrely → Permissions → ⋮ → All permissions
- **THEN** the page tells them that “have full network access” is not in the list

#### Scenario: The phone's maker uses other names

- **WHEN** a visitor's phone names the settings differently
- **THEN** the page has already said the names can differ between phone makers
- **AND** it offers the `adb shell dumpsys package com.migrely.app` check, which is the same on every phone

#### Scenario: Airplane mode

- **WHEN** a visitor turns on airplane mode and Migrely works as usual
- **THEN** the page says this shows Migrely does not need the internet, while the permission list shows it cannot use
  it

#### Scenario: Honest edges

- **WHEN** a visitor reads what can still leave the phone
- **THEN** the page names Android's own backup, Google Play's purchase and rating windows, and files the user shares,
  as the privacy policy does, and links to `/privacy/`

### Requirement: The permission list matches the release build

The site build SHALL compare the permissions listed on `/privacy-check/` with the release build's permission report (`app/build/reports/permissions/release.txt`) and stop with an error naming both lists when they differ. When the report is missing, it SHALL print a note and build the site.

#### Scenario: The lists match

- **WHEN** the report lists the same five permissions as the page
- **THEN** the site builds

#### Scenario: A library adds a permission

- **WHEN** the release build's report lists a permission that the page does not explain
- **THEN** the site build stops with an error naming both lists, and nothing is deployed with a stale list

#### Scenario: No app build yet

- **WHEN** the report does not exist
- **THEN** the build prints a note telling the reader how to create the report, and builds the site

### Requirement: Links to the trust pages

Every page SHALL have "About" in its main menu, and `/about/` and `/privacy-check/` in its footer. The home page's privacy section SHALL link to `/privacy-check/`.

#### Scenario: From the home page

- **WHEN** a visitor reads "Private by design" on the home page
- **THEN** a "Check it yourself" link takes them to `/privacy-check/`

#### Scenario: From any page

- **WHEN** a visitor is on any page, the 404 page included
- **THEN** the menu links to `/about/`, and the footer links to `/about/` and `/privacy-check/`

### Requirement: About page maker

On `/about/`, the answer to "Who makes Migrely?" SHALL give about its maker only his name, role, city, experience, one
photo and links to his LinkedIn and GitHub profiles. It SHALL NOT give a phone, personal email, employer, messenger
handle, any other person, or any suggestion that he has migraine.

#### Scenario: The maker is shown

- **WHEN** the page is read
- **THEN** it shows his photo at 120 px with width, height and alt "Sanjar Karimov", and links to LinkedIn and both
  GitHub profiles
- **AND** it says he is a software developer, not a doctor, and that each health guide lists its sources and the date
  it was last checked, which is true of every guide

#### Scenario: Nothing private is shown

- **WHEN** the page is read
- **THEN** it shows no phone number, no personal email, no employer, no messenger handle and no other person
- **AND** nothing on it says or suggests that its maker has migraine

### Requirement: Organization structured data

The home page SHALL publish one JSON-LD `@graph` with an `Organization` (Migrely: url, logo, email, contactPoint, founder), a `WebSite` published by it and the `MobileApplication`, whose publisher stays Sulton UzDev. The `Organization`'s `sameAs` SHALL list exactly the official profiles in `SOCIAL_PROFILES`, and every footer SHALL link them with `rel="me"`.

#### Scenario: Search engines read the home page

- **WHEN** a crawler parses the home page's JSON-LD
- **THEN** it finds an `Organization` with `@id` `https://migrely.health/#organization`, a `WebSite` whose publisher
  is that `@id`, and the `MobileApplication`

#### Scenario: Official profiles

- **WHEN** `SOCIAL_PROFILES` lists the YouTube channel
- **THEN** the `Organization`'s `sameAs` is `["https://www.youtube.com/@migrely"]`, every page's footer links it with
  `rel="me"`, and `/llms.txt` lists it

#### Scenario: No social profiles yet

- **WHEN** `SOCIAL_PROFILES` is empty
- **THEN** the `Organization` has no `sameAs` and no footer shows a profile link

### Requirement: Founder structured data

`/about/` SHALL publish an `AboutPage` about the same `Organization` and a `Person` (`#founder`) with name, jobTitle,
image, homeLocation and `sameAs`.

#### Scenario: The founder

- **WHEN** a crawler parses `/about/`
- **THEN** it finds a `Person` with `@id` `https://migrely.health/#founder`, whose `image` is a file the site serves,
  and the `Organization`'s `founder` is that `@id`

### Requirement: Accurate sitemap dates

The sitemap SHALL give every page except the 404 page a `lastmod`. It is the date the page's HTML last changed, kept with the HTML's SHA-256 hash in `website/lastmod.json`. A build SHALL change a page's date only when its hash changes.

#### Scenario: Rebuilt without changes

- **WHEN** the site is built again and no page changed
- **THEN** every `lastmod` and `website/lastmod.json` stay as they were

#### Scenario: The privacy policy changed

- **WHEN** `docs/release/privacy-policy.md` changes and the site is built
- **THEN** only `/privacy/` gets that day's date

#### Scenario: A new page

- **WHEN** a page is built for the first time
- **THEN** it gets that day's date

### Requirement: Tagged Google Play links

Every Google Play link a visitor can follow on the site SHALL carry a `referrer` parameter holding `utm_source=migrely.health`, `utm_medium=website` and `utm_campaign` set to the page it is on (`home` for `/`, otherwise the path's name). The structured data's `downloadUrl` SHALL stay untagged.

#### Scenario: Installing from the about page

- **WHEN** a visitor taps "Get it on Google Play" on `/about/`
- **THEN** the link is `https://play.google.com/store/apps/details?id=com.migrely.app&referrer=utm_source%3Dmigrely.health%26utm_medium%3Dwebsite%26utm_campaign%3Dabout`
- **AND** the site sets no cookie and runs no script, so only that tag tells Play Console where the visit came from

#### Scenario: Few visits

- **WHEN** a campaign has too few visits for Play Console's threshold
- **THEN** Play Console may show it as "Other". The site does not try to measure it any other way

### Requirement: The trust pages keep the site's rules

The pages SHALL keep the site's rules (D119): no scripts, cookies or third-party requests, every asset served by the site, and a Content-Security-Policy that allows only the site itself; `media-src 'self'` was added for the promo video (D146). They SHALL read without horizontal scrolling at 320 px wide and at 200% text, in light and dark themes, with long permission names and commands wrapping.

#### Scenario: A small phone with large text

- **WHEN** `/privacy-check/` is shown 320 px wide with text at 200%
- **THEN** the page does not scroll sideways, and the long permission name and the `adb` command wrap inside their
  boxes

#### Scenario: Dark theme

- **WHEN** the visitor's system uses a dark theme
- **THEN** the new pages use the site's dark colours, and their text keeps AA contrast

### Requirement: Headache diary page

The site SHALL serve `/headache-diary/`. Under question headings it explains why to keep a diary, what to record and for how long (NICE CG150), which triggers to note and why they are not proof, how to keep it going, what a headache day is (ICHD-3), more than one kind of headache, why medicine days count (ICHD-3 8.2) and what a doctor looks for. Every fact SHALL cite a listed source; the page ends with a "Last reviewed" date and says no clinician reviewed it.

#### Scenario: A visitor preparing for an appointment

- **WHEN** a visitor opens `https://migrely.health/headache-diary/`
- **THEN** the page lists what NICE suggests recording (frequency, duration and severity, other symptoms, every
  prescribed and over-the-counter medicine, possible triggers, the link to periods) and says to keep it for at least
  8 weeks
- **AND** it offers the template as A4 and US Letter PDFs near the top

#### Scenario: Medicine days are not read as safe limits

- **WHEN** the page explains medication overuse
- **THEN** it describes medication-overuse headache as headache on 15 or more days a month after more than 3 months
  of: triptans, ergots, opioids or combination painkillers on 10 or more days a month; a mix of these kinds, or of
  these and simple painkillers, on 10 or more days in total; or simple painkillers alone, one or several, on 15 or
  more days
- **AND** it says these are diagnostic thresholds, not safe limits, quotes the NHS advice of no more than 2 days a week,
  and tells the reader not to stop or change medicines without their doctor

#### Scenario: Triggers are not proof

- **WHEN** the page suggests possible triggers to note
- **THEN** it says a trigger seen alongside an attack is not proof that it caused it, that early symptoms of an attack
  can look like triggers, and that several factors often act together

#### Scenario: Honest authorship and review date

- **WHEN** a visitor or a crawler reads the end of the page
- **THEN** it finds the sources with links, "Last reviewed: 4 November 2026", and a note that the page was written by
  Migrely from those sources and not reviewed by a clinician
- **AND** the JSON-LD is a `MedicalWebPage` with the same `lastReviewed` date

#### Scenario: The sources change

- **WHEN** a source changes, the page is updated, and every fact on the page is re-checked against its sources that day
- **THEN** `DIARY_REVIEWED` is updated, which changes the "Last reviewed" date and `lastReviewed`, and the PDFs are made
  again with their footer's "Updated <date>"
- **AND** the sitemap's `lastmod` moves, because the HTML changed

#### Scenario: A change without a full re-check

- **WHEN** the page or the PDFs change, but not every fact on the page is re-checked that day (BRD D173)
- **THEN** `DIARY_REVIEWED` stays, and the PDF footer's "Updated <date>" may move
- **AND** the sitemap's `lastmod` moves if the HTML changed

### Requirement: Printable headache diary template

The site SHALL offer an 8-week printable headache diary as two landscape PDFs, A4 and US Letter, of 6 pages each: how to use it with a key and the warning signs, four two-week logs with one row a day, and a summary page for the doctor. It SHALL be readable when printed in black and white, and each PDF SHALL be smaller than 300 KB.

#### Scenario: Warning signs on paper

- **WHEN** a reader looks at page 1
- **THEN** it lists the NHS migraine page's emergency signs unsoftened, and its same-day signs (an attack over 72
  hours, aura over 1 hour, pregnancy or a new baby)
- **AND** it does not list numbness or a stiff neck alone as emergencies, because the NHS lists them as ordinary
  migraine symptoms

#### Scenario: Printing in black and white

- **WHEN** the template is printed on a black-and-white printer
- **THEN** every line, label and box is visible, and no meaning depends on colour

#### Scenario: Paper size

- **WHEN** a visitor in the US downloads the US Letter PDF, or anyone else downloads the A4 one
- **THEN** the PDF has 6 landscape pages of that size, and nothing is cut off at the page edges

#### Scenario: A day without headache

- **WHEN** the reader has no headache on a day
- **THEN** the instructions tell them to fill in that row too, because pain-free days count

#### Scenario: Opening on a phone

- **WHEN** a visitor taps a PDF link on a phone
- **THEN** the browser opens a file of under 300 KB

### Requirement: Link to the headache diary

Every page SHALL link to `/headache-diary/` from its footer as "Free headache diary". The page SHALL be in the sitemap, and its Google Play button SHALL carry `utm_campaign=headache-diary`.

#### Scenario: From any page

- **WHEN** a visitor is on any page of the site
- **THEN** the footer links to `/headache-diary/`

### Requirement: Medication-overuse headache page

The site SHALL serve `/medication-overuse-headache/`. It opens with a short answer giving the ICHD-3 conditions (headache on 15 or more days a month; more than 3 months; 10 or more days for triptans, ergots, opioids, combination painkillers or a mix of kinds; 15 or more for simple painkillers alone, one or several), shows them as a table, and explains that days are counted, not doses, and that these are not safe limits.

#### Scenario: A visitor asks how many days is too many

- **WHEN** a visitor opens `https://migrely.health/medication-overuse-headache/`
- **THEN** the first paragraph answers with the ICHD-3 conditions, including headache on 15 or more days a month and
  more than 3 months
- **AND** a table lists each medicine kind with its days a month, and says that a mix of simple painkillers alone
  stays at 15

#### Scenario: Not a safe limit

- **WHEN** the page discusses the thresholds
- **THEN** it says they are diagnostic thresholds, not safe limits, and gives the NHS advice of no more than 2 days a
  week

#### Scenario: Treatment as general information

- **WHEN** the page explains treatment
- **THEN** it summarises NICE CG150: withdrawing the overused medicine, headaches possibly getting worse before they
  improve, possible preventive treatment and a review after 4 to 8 weeks
- **AND** it tells the reader to plan this with their doctor, opioids especially, and not to stop or change medicines
  on their own

#### Scenario: The app's note is not a diagnosis

- **WHEN** the page describes Migrely's medicine-day note
- **THEN** it says the app counts medicine days by kind over the last 30 days, shows a note before and at these
  counts, is free, and that the note is a heads-up, not a diagnosis

#### Scenario: A small phone

- **WHEN** the page is shown 320 px wide at 200% text
- **THEN** the table wraps inside the page and nothing scrolls sideways

### Requirement: Shared parts of the medical pages

`/headache-diary/`, `/medication-overuse-headache/` and `/menstrual-migraine/` SHALL each end with their sources, a "Last reviewed" date and a note that no clinician reviewed them. Each SHALL have the same urgent-help paragraph, which gives every item of the NHS migraine page's "Call 999" list, and a `MedicalWebPage` JSON-LD whose `lastReviewed` matches the date shown.

#### Scenario: Same urgent-help text

- **WHEN** a visitor reads "When should I get help straight away?" on any medical page or the VA page
- **THEN** the text is identical and links to the NHS migraine page

#### Scenario: Every NHS 999 sign

- **WHEN** the urgent-help paragraph is read
- **THEN** it names a sudden, extremely painful headache, one after a recent head injury, weakness on one side of the
  body or face, problems speaking or remembering, loss of vision or blurred or double vision, drowsiness or
  confusion, a seizure, and a very high temperature with signs of meningitis

### Requirement: Links to the medication-overuse headache page

`/headache-diary/` and `/about/` SHALL link to `/medication-overuse-headache/` where they mention medicine days. The page SHALL be in the sitemap, and its Play button SHALL carry `utm_campaign=medication-overuse-headache`.

#### Scenario: From the diary page

- **WHEN** a visitor reads "Why count medicine days?" on `/headache-diary/`
- **THEN** a link takes them to `/medication-overuse-headache/`

### Requirement: Menstrual migraine page

The site SHALL serve `/menstrual-migraine/`. It opens with a short answer (attacks from day −2 to day +3 of menstruation, in at least 2 of 3 cycles; pure when only then, menstrually-related when also at other times; a doctor confirms it), shows the five days, says how long to track, and gives NICE's contraception advice for migraine with aura as general information, with no drug or dose named.

#### Scenario: A visitor asks what menstrual migraine is

- **WHEN** a visitor opens `https://migrely.health/menstrual-migraine/`
- **THEN** the first paragraph gives the −2 to +3 window (day 1 is the first day of bleeding, no day 0), the 2-of-3
  cycles rule, the two kinds, and that a doctor confirms it

#### Scenario: On the pill

- **WHEN** a reader takes a combined pill or cyclical HRT
- **THEN** the page says that the withdrawal bleed between packs, or during cyclical HRT, counts as a period for this
  purpose

#### Scenario: Migraine with aura and contraception

- **WHEN** a reader with aura reads about contraception
- **THEN** the page says NICE advises doctors not to routinely offer combined hormonal contraception for contraception
  to people who have migraine with aura, and tells the reader to tell whoever prescribes their contraception soon,
  including when aura appears for the first time while using it
- **AND** it says that a stopped method no longer protects from pregnancy
- **AND** it names no drug or dose for treating menstrual migraine

#### Scenario: Period data stays private

- **WHEN** a reader asks whether Migrely shares period data
- **THEN** the page says Migrely has no internet permission and no account, so the app itself cannot send period days
  over the internet, and that they can leave the phone only in Android's own backup to the user's Google account (if
  backup is on) and in files the user exports and shares
- **AND** it says what the app shows: period marks are free, and Premium Insights counts attacks that started in the
  window without drawing a conclusion, once the months shown include at least 2 period starts and 5 migraines and the
  first migraine was at least 30 days ago

### Requirement: Link to the menstrual migraine page

`/headache-diary/` SHALL link to `/menstrual-migraine/` where it mentions period-linked headaches. The page SHALL be in the sitemap, and its Play button SHALL carry `utm_campaign=menstrual-migraine`.

#### Scenario: From the diary page

- **WHEN** a visitor reads "How long should I keep it?" on `/headache-diary/`
- **THEN** a link takes them to `/menstrual-migraine/`

### Requirement: VA migraine log page

The site SHALL serve `/va-migraine-log/`. Before anything else it SHALL state that Migrely is not affiliated with or endorsed by VA, that the page is general information and not legal or medical advice, that no log or app can promise a rating, and that accredited VSO representatives help for free. It SHALL quote DC 8100 from 38 CFR 4.124a with the date it was read, and VA's DBQ definition of "prostrating".

#### Scenario: A veteran reads the page

- **WHEN** a visitor opens `https://migrely.health/va-migraine-log/`
- **THEN** the first block after the heading says Migrely is not affiliated with or endorsed by VA, that this is not
  legal or medical advice, that no app can promise a rating, and that VSO representatives help for free
- **AND** a table gives the four DC 8100 levels (50, 30, 10 and 0 percent) in the regulation's own words, with the
  date the regulation was read

#### Scenario: The rating schedule changes

- **WHEN** VA changes 38 CFR 4.124a
- **THEN** the page has already said that VA can change it and links to the current text, and the review date
  (`VA_REVIEWED`) shows how old the quote is

#### Scenario: "Bed rest" is not a legal finding

- **WHEN** the page describes Migrely's "Impact on your day" labels
- **THEN** it says they are the user's own record and that VA decides what counts as prostrating

#### Scenario: Export

- **WHEN** a veteran wants to share the log
- **THEN** the page says the spreadsheet export is free, with one row per attack and its columns, and that the PDF
  report is part of Premium

### Requirement: Page-specific disclaimer in the review block

`reviewed_block()` SHALL accept the page's own disclaimer. The medical pages SHALL keep "not reviewed by a clinician. Educational only, not medical advice", and the VA page SHALL say it was not reviewed by a lawyer or by VA and is general information, not legal or medical advice.

#### Scenario: Medical pages unchanged

- **WHEN** the site is built
- **THEN** `/headache-diary/`, `/medication-overuse-headache/` and `/menstrual-migraine/` show the same review line as
  before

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

### Requirement: Links to every guide

The home page SHALL have a "Free guides" section with a card for each guide in `GUIDES`: a link with the guide's name and a one-sentence summary. Every page's footer SHALL have a navigation labelled "Guides" that links to each guide, with the current page marked `aria-current="page"`. The VA guide's summary SHALL say "Migrely is not affiliated with VA".

#### Scenario: From the home page

- **WHEN** a visitor scrolls the home page
- **THEN** a "Free guides" section links to `/headache-diary/`, `/medication-overuse-headache/`,
  `/menstrual-migraine/`, `/va-migraine-log/` and `/compare/`, each with a sentence saying what it covers

#### Scenario: From any page

- **WHEN** a visitor is on any page of the site, including the 404 page
- **THEN** the footer's "Guides" navigation links to all five guides

#### Scenario: On a guide

- **WHEN** a visitor is on `/compare/`
- **THEN** the footer's "Compare migraine apps" link is marked `aria-current="page"`

#### Scenario: A screen reader user

- **WHEN** a screen reader lists the page's landmarks
- **THEN** it announces two navigations, "Main" and "Guides"

### Requirement: No orphan pages

The build SHALL stop and name the page when a page in the sitemap can't be reached from the home page by following `<a href>` links between the site's pages. Links in HTML comments SHALL NOT count.

#### Scenario: A new page without links

- **WHEN** a page is added to `PAGES` but no other page links to it
- **THEN** the build stops with a message naming that page (EC-WEB-19)

#### Scenario: Two pages that link only to each other

- **WHEN** two new pages link to each other but no reachable page links to either
- **THEN** the build stops and names both

#### Scenario: A new guide

- **WHEN** a guide is added to `GUIDES`
- **THEN** the home page and every footer link to it, and the check passes

### Requirement: Promo video on the home page

The home page SHALL show the promo video from the site itself, with a poster, playback controls and `preload="none"`. It SHALL NOT autoplay, loop, or load anything from another site. A text alternative SHALL say what each scene shows. The home page's JSON-LD SHALL describe it as a `VideoObject`. The CSP SHALL allow media only from the site (`media-src 'self'`).

#### Scenario: A visitor opens the home page

- **WHEN** the home page loads
- **THEN** the poster shows and the video file is not downloaded
- **AND** nothing moves until the visitor presses play

#### Scenario: A visitor presses play

- **WHEN** the visitor presses play
- **THEN** the video plays from `/assets/video/` with no Content Security Policy violation and no request to another
  site

#### Scenario: A screen reader user

- **WHEN** a screen reader reaches the video
- **THEN** the video is named by the section's heading and described by the text below it, which gives every scene,
  the end card included, with its on-screen words, and says it has music and no speech

#### Scenario: The browser can't play the file

- **WHEN** the browser can't decode the MP4
- **THEN** a visible link under the video downloads it

#### Scenario: The video is updated

- **WHEN** a new cut replaces the video
- **THEN** it gets a new file name, and `PROMO_VIDEO` is changed, so year-long caches never serve the old file
  (EC-WEB-20)

#### Scenario: A file is missing

- **WHEN** the video or its poster is not in `website/public/assets/video/`
- **THEN** the build stops and names the missing file

### Requirement: Help page answers

`/support/` SHALL have a title of 40 to 60 characters, a description of 120 to 160 and the H1 "Migrely help". Each question SHALL be an H2 whose answer starts with the direct answer, and the page SHALL publish them as a `FAQPage`. Premium prices SHALL come from the same constant as `/compare/`.

#### Scenario: A searcher asks how to cancel

- **WHEN** a crawler reads `/support/`
- **THEN** "How do I cancel my subscription?" is an H2, its first sentence answers it, and the same question and
  answer are in the `FAQPage`

#### Scenario: Prices change

- **WHEN** Premium's prices change and the constant is updated
- **THEN** `/support/` and `/compare/` show the same new prices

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

### Requirement: Breadcrumbs

Every sitemap page except the home page SHALL show a breadcrumb navigation, "Home › page name", above its H1, and publish the same trail as a `BreadcrumbList`. Both SHALL come from one list of page names.

#### Scenario: A visitor on a guide

- **WHEN** a visitor opens `/medication-overuse-headache/`
- **THEN** a navigation labelled "Breadcrumb" shows a link to Home, then "Medication-overuse headache" marked as the
  current page

#### Scenario: Search engines read the trail

- **WHEN** a crawler parses the page's JSON-LD
- **THEN** it finds a `BreadcrumbList` with Home at position 1 and the page at position 2, with absolute URLs

### Requirement: Structured data on every page

Every sitemap page SHALL publish one JSON-LD `@graph` with the `Organization` and a node for the page itself: `WebPage` or a more specific type (`AboutPage`, `FAQPage`, `MedicalWebPage`). The page node SHALL name the page and link its breadcrumbs. Pages that say "Written by Migrely" SHALL name the `Organization` as `author`. No reviewer, author or rating SHALL be stated that the page does not show.

#### Scenario: The privacy policy

- **WHEN** a crawler parses `/privacy/`
- **THEN** it finds a `WebPage` named "Migrely privacy policy" whose publisher is the `Organization`

#### Scenario: A medical guide

- **WHEN** a crawler parses `/headache-diary/`
- **THEN** it finds a `MedicalWebPage` with `lastReviewed`, with the `Organization` as author and publisher, and no
  `reviewedBy`

### Requirement: Steps as structured data

`/privacy-check/` and `/delete-data/` SHALL publish their numbered steps as a `HowTo`. Each `HowToStep` SHALL be built from the same text as the visible list, so the two can't differ. The phone check SHALL give `totalTime` as two minutes, as the page says.

#### Scenario: Checking the permission list

- **WHEN** a crawler parses `/privacy-check/`
- **THEN** it finds a `HowTo` whose four steps are the four steps of "How can I check it on my phone?", in order

#### Scenario: A step is reworded

- **WHEN** a step's text changes in `website/build.py`
- **THEN** the visible list and the `HowTo` both change

### Requirement: A site summary for AI tools

The site SHALL serve `/llms.txt` in the llmstxt.org format. It SHALL include the site name, the 40–60-word definition, the app's facts (no internet permission, no account, what is free, what Premium adds and costs, Android 8 and later, the app's languages, not a medical device), and every sitemap page with one sentence. It SHALL be built from the same lists as the pages. It SHALL state the app's languages and not the store listing's.

#### Scenario: A new guide

- **WHEN** a guide is added to `GUIDES`
- **THEN** it is listed in `/llms.txt` with its summary at the next build

### Requirement: The stated Android version matches the app

The build SHALL read `minSdk` from `gradle/libs.versions.toml` and stop when it differs from the value behind the site's "Android 8 and later".

#### Scenario: minSdk is raised

- **WHEN** `minSdk` changes from 26 to 28 and the site is built
- **THEN** the build stops, says the site still states Android 8, and writes nothing

### Requirement: Direct answers on the medical guides

On `/headache-diary/`, `/medication-overuse-headache/` and `/menstrual-migraine/`, the first paragraph after each question heading SHALL be a direct answer of 40 to 60 words. The app sections, the privacy section and the sources are exempt. The build SHALL stop and name the page and heading when an answer falls outside that range.

#### Scenario: An answer grows too long

- **WHEN** a direct answer is edited to 64 words and the site is built
- **THEN** the build stops and names the page and the heading

### Requirement: Follow-up questions on the medical guides

`/medication-overuse-headache/` SHALL also answer how common it is, its signs, how to lower the risk, how long headaches get worse after stopping, and whether it comes back. `/menstrual-migraine/` SHALL also answer why it happens, whether period attacks are worse, what to bring to an appointment, and perimenopause, menopause and HRT. Figures from one study SHALL name it in the text; where sources disagree on how to stop a medicine, the page SHALL leave that to the doctor.

#### Scenario: How long it gets worse

- **WHEN** a reader asks how long headaches get worse after stopping the overused medicine
- **THEN** the page gives the duration a 2017 review found, attributed to that review, and the American Migraine
  Foundation's wording, and names no method of stopping

#### Scenario: Relapse figures

- **WHEN** the page gives relapse figures
- **THEN** it attributes them to the review, gives the full range, and says most studies were done in specialist
  headache centres

#### Scenario: HRT with migraine

- **WHEN** a reader asks whether they can take HRT with migraine
- **THEN** the page says, citing the Migraine Trust, that migraine, aura included, does not rule HRT out, that the
  doctor goes through the benefits and risks, and names no product or dose

### Requirement: The site's warning signs follow the app
The urgent-help section of the medical pages and the VA page, and page 1 of both printable diary PDFs, SHALL carry the app's
Warning signs items word for word, the rash note included. A page that gains a new source SHALL list it. Its "Last reviewed" date SHALL move only when
every fact on the page has been re-checked against its sources on that date. The site SHALL never warn less than the app (BRD
D173, EC-SAF-15).

#### Scenario: The rash note on the site
- **WHEN** a visitor reads "When should I get help straight away?" on any medical page or the VA page
- **THEN** the rash sign reads "A rash that doesn't fade when you press a glass against it (this may be harder to see on brown or
  black skin)"
- **AND** the page lists the NHS meningitis page among its sources

#### Scenario: The rash note on paper
- **WHEN** a reader prints page 1 of the A4 or US Letter diary
- **THEN** the rash sign carries the same bracket, the PDF stays under 300 KB, and nothing is cut off at the page edge

#### Scenario: The site is deployed before the app ships
- **WHEN** the site is live with the note and the installed app is an earlier version without it
- **THEN** the only difference is the added note, and no sign on the site is weaker than in the app

#### Scenario: A new source without a full re-check
- **WHEN** the NHS meningitis page is added to a page's sources for the rash note, and the page's other facts are not re-checked
  that day
- **THEN** the page's "Last reviewed" date and `lastReviewed` stay as they were
- **AND** the PDF footer's "Updated <date>" may move, because the PDF changed

### Requirement: Truthful wording on every page

Every page, `/llms.txt` and image alt text SHALL say what Migrely does, not how the reader will feel: no "calm" or "quiet" for Migrely or its sky, and trigger wording SHALL keep "often logged with". The privacy claim SHALL say Migrely has no internet permission, so the app cannot send entries over the internet, never "no internet access" or "nothing leaves". What is free SHALL be listed with no time promise (BRD D179).

#### Scenario: The privacy claim

- **WHEN** any page or `/llms.txt` says why entries stay private
- **THEN** it says Migrely has no internet permission, so the app itself cannot send them over the internet
- **AND** it never says "no internet access", "nothing leaves your phone" or that nothing can leave through the app
- **AND** where it lists what can leave the phone, it names Android's own backup to the Google account, if backup is
  on, and files the user exports

#### Scenario: No promise of calm

- **WHEN** a page, its JSON-LD description or an alt text describes Migrely or the month sky
- **THEN** it says "a private migraine diary" and "each month drawn as a night sky", with no "calm" or "quiet" and no
  "while you rest"
- **AND** the only exceptions are the promo video's text alternative, which follows the video actually shown, and an
  alt text that quotes the app's own words on a screenshot, such as "Calm so far today"

#### Scenario: Triggers keep their hedge

- **WHEN** a heading or alt text names what Insights shows
- **THEN** it says what is "often logged together" or "often logged with migraines", never what the migraines
  "share", what causes them or a trigger the reader will "spot"

#### Scenario: What stays free

- **WHEN** a page says what is free
- **THEN** it lists logging, the history, medications, reminders, backup and spreadsheet export and every safety
  warning, and says Premium adds only the doctor report and Insights
- **AND** it makes no time promise such as "for good", and it never calls every export free, because the PDF doctor
  report is Premium

#### Scenario: The promo video is older than the page text

- **WHEN** the page text has new wording but the promo video still shows the old words on screen
- **THEN** the home page's text alternative keeps describing the video that is actually shown until the new video
  replaces it under a new file name
- **AND** the old video is never placed on `/android/` or in a paid placement

#### Scenario: Second person on organic pages

- **WHEN** an organic page or store art says "your migraines" with the hedge kept
- **THEN** the wording is allowed
- **AND** `/android/` still stops the build on any `BANNED_AD` phrase, including "your migraine", "your month" and
  "while you rest"

### Requirement: Changed images get new names

When a screenshot, the link-preview image or the video changes, the site SHALL publish it under a new versioned name and SHALL never overwrite a file under `/assets/`, because `/assets/` is cached for a year as immutable. The store PNG keeps its Google Play name, and the site derives its source by dropping the `-vN` suffix. Old files stay so cached pages and shared previews still load (BRD D179, EC-WEB-25).

#### Scenario: A store caption changes

- **WHEN** slide 02's caption is re-rendered into `docs/release/store/screenshots/02-sky.png`
- **THEN** the build writes `02-sky-v3.webp` from `02-sky.png` and the home page links only the new name
- **AND** `02-sky-v2.webp` stays in `/assets/img/` unlinked

#### Scenario: A store screenshot is re-captured from a newer app

- **WHEN** slide 03 is captured again from the build that fixed the Period chip gap (BRD D302)
- **THEN** the build writes `03-report-v3.webp` from `03-report.png` and the home page links only the new name
- **AND** `03-report-v2.webp` stays in `/assets/img/` unlinked

#### Scenario: The link preview changes

- **WHEN** the feature graphic changes
- **THEN** the build writes the link preview as `og-v2.png` and every page's `og:image` points to it
- **AND** a preview that a social app cached from `og.png` still loads

#### Scenario: A visitor with a cached home page

- **WHEN** a browser holds last week's home page and its images in cache
- **THEN** it shows the old page with the old images, all of which still load, and the new page loads the new names
  with no mixed caption

### Requirement: A short ad landing page for test 2

The site SHALL serve `/android-t2/`, a `noindex` page outside the sitemap, `llms.txt` and every navigation, with no script and one lazy image, the QR code, and the Free and Premium block of `/android/` unchanged. Every text segment in its `<main>` SHALL already appear on `/android/` or `/instagram/`, and at most 20 words SHALL come before its first Play button, which SHALL follow the line "Not available for iPhone."

#### Scenario: The page is built

- **WHEN** `python3 website/build.py` runs
- **THEN** `/android-t2/` exists, is `noindex`, has one `h1`, and the build stops if a text segment is not on `/android/` or `/instagram/`
- **AND** the build stops if more than 20 words come before the first button or the Android-only line comes after it

#### Scenario: No other page leads to it

- **WHEN** any other page, `404.html` or `llms.txt` links to `/android-t2/` or `/go/`
- **THEN** the build stops

### Requirement: The Play button can count taps without storing anything

With `T2_COUNT` on, both Play buttons on `/android-t2/` SHALL link to `/go/android-t2`, served by the project's only Pages Function, which answers every request, whatever its method, with the same 302 to the exact test-2 Play link with `utm_*` and `referrer` unchanged, and reads, stores and calls nothing. With it off, both buttons SHALL carry the Play link and `website/functions/` SHALL be empty.

#### Scenario: A visitor taps the button

- **WHEN** `/go/android-t2` is requested with any method, with or without a cookie, a `Referer` or a query string
- **THEN** the response is `302` and `Location` equals the test-2 Play link byte for byte
- **AND** it sets no cookie and its headers include `Cache-Control: no-store` and `Referrer-Policy: no-referrer`

#### Scenario: The Function drifts

- **WHEN** the Function's text differs in any non-comment line from the expected code (another link or status, a header or IP read, a branch, an import, a log), or a second Function file exists
- **THEN** the build stops

#### Scenario: The counter is not used

- **WHEN** `T2_COUNT` is false
- **THEN** both buttons carry the test-2 Play link directly, `play.google.com` appears twice and `/go/` not at all in the page, and the build stops if any file remains under `website/functions/`

#### Scenario: A deploy leaves the Function out

- **WHEN** the site is deployed without the `functions/` folder (for example a dashboard zip upload)
- **THEN** `/go/android-t2` does not answer 302, and the deploy check `curl -I https://migrely.health/go/android-t2` fails, so the deploy is not accepted

### Requirement: The counter is disclosed before it runs

With `T2_COUNT` on, the build SHALL stop unless `docs/release/privacy-policy.md` says the host counts uses of the short link and holds a number only, and no longer says the site runs no "analytics". The Function SHALL branch on nothing in the request and the project SHALL keep no per-visit record.

#### Scenario: The policy lacks the sentence

- **WHEN** `T2_COUNT` is true and the policy has no counter sentence, or still says "scripts, analytics"
- **THEN** the build stops

### Requirement: The test-2 desktop QR code matches the Play link

The QR code on `/android-t2/` SHALL encode the test-2 Play link directly, and `docs/release/play-links.md` SHALL list that link for `ig-ads-test2`.

#### Scenario: The QR code is scanned

- **WHEN** `assets/img/qr-ig-ads-test2-v1.svg` is rendered and decoded
- **THEN** the decoded text equals the test-2 Play link byte for byte
- **AND** the `ig-ads-test1` QR code does not decode to it

### Requirement: The stated app languages match the app

The build SHALL read the languages in `app/src/main/res/xml/locales_config.xml` and stop when they differ from the ones the site states, or when the site says "English only". `/llms.txt`, `/compare/` and the home page's language answer SHALL name every language in the file, say the PDF report can be made in the same languages, that Settings, Look, Language chooses one, and that the spreadsheet export stays English. Uzbek SHALL be named only after the public Google Play page shows 1.8.0.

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

### Requirement: Three-month printable headache diary

`/headache-diary/` SHALL offer a free 3-month template of 14 weeks and 9 pages, as A4 and US Letter PDFs, with the same fields and warning signs as the 8-week template, beside it. It SHALL state no licence unless `legal-finance-analyst` has cleared one.

#### Scenario: Visitor wants a 3-month diary

- **WHEN** a visitor opens `/headache-diary/`
- **THEN** four downloads are offered (8 weeks and 3 months, A4 and US Letter)
- **AND** "Is there a 3-month headache diary?" opens with a 40 to 60 word answer

#### Scenario: Template is printed (EC-WEB-30)

- **WHEN** `make_diary_pdf.py 3m` runs
- **THEN** each PDF has 9 pages, a 4-row summary and its page-1 footer on page 1, or the script stops

### Requirement: Appointment checklist page

`/migraine-appointment-checklist/` SHALL list what to bring to a headache or migraine appointment from NICE CG150 1.1.4's diary items, dated, with sources, as a `MedicalWebPage`. It SHALL NOT diagnose, advise treatment, promise an outcome or imply any body endorses Migrely.

#### Scenario: Reader has under 8 weeks of diary (EC-WEB-31)

- **WHEN** the reader reaches "What if I have kept a diary for less than 8 weeks?"
- **THEN** it says to bring what exists and that the doctor decides whether more is needed

#### Scenario: Build checks

- **WHEN** the site is built
- **THEN** the page is in the sitemap, `/llms.txt` and the "Guides" navigation, every question heading opens with a 40
  to 60 word answer, its Play link carries `utm_campaign=migraine-appointment-checklist`, and the page has no script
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
