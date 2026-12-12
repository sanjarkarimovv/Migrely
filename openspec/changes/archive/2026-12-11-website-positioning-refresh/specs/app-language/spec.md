## MODIFIED Requirements

### Requirement: German outside the app follows the app
The German store listing SHALL be a de-DE translation of the main listing and SHALL promise only what the German app
does. The site's German page SHALL open only after the German app is live (D148). Swiss German SHALL use the German text.
No permission SHALL be added (BRD EC-L10N-20, EC-L10N-21, EC-L10N-24, D148, D195).

#### Scenario: The doctor report in the listing
- **WHEN** the German listing mentions the doctor report
- **THEN** it says the PDF can be made in the languages the app offers (D309) and never that it is English only

#### Scenario: The site before the German app is live
- **WHEN** the German build is not yet live on Google Play
- **THEN** migrely.health has no German page

#### Scenario: A phone in Swiss German
- **WHEN** the phone's language is German (Switzerland)
- **THEN** the app shows the German text, with ß, and dates in the Swiss locale

#### Scenario: Permissions of the German build
- **WHEN** `./gradlew :app:checkReleasePermissions` runs on this change
- **THEN** it passes with the same permissions as 1.3.3, and the merged manifest has no INTERNET

### Requirement: Spanish, Portuguese and French outside the app follow the app
Each listing SHALL translate the main listing, promise only what the app does, say the PDF can be made in the languages the app offers (D309), name no
competitor, show screenshots in its own language only, and go live only after a human search of the trademark registers.
The site SHALL change its statement of the app's languages only once 1.5.0 is live, with no Spanish or Portuguese page
here. No permission SHALL be added (BRD EC-L10N-44 to EC-L10N-46, D148, D304).

#### Scenario: The Spanish listing in three codes
- **WHEN** the Spanish listing is entered in Play Console
- **THEN** the same text stands under es-419, es-ES and es-US, and no name has "Diario", "Diário" or "Suivi" as the
  first word after the colon, though the descriptions may use them

#### Scenario: A name before the register search
- **WHEN** a Spanish, Portuguese or French listing is ready but nobody has searched EUIPO/TMview, OEPM, INPI BR and
  INPI FR for its name
- **THEN** it is not published

#### Scenario: Screenshots in the listing's language
- **WHEN** the Portuguese listing is published
- **THEN** it has at least 4 screenshots of the Portuguese app and no English screenshot

#### Scenario: The doctor report in the listing
- **WHEN** a Spanish, Portuguese or French listing mentions the doctor report
- **THEN** it says the PDF can be made in the languages the app offers and never that it is English only

#### Scenario: The site before 1.5.0 is live
- **WHEN** 1.5.0 is not yet live on Google Play
- **THEN** migrely.health still says the app is in English and German, and has no Spanish, Portuguese or French page

#### Scenario: The CSV on a Mexican phone
- **WHEN** the system language is Spanish (Mexico) and the CSV is exported
- **THEN** its columns are English and separated by commas, and on a Spanish (Spain) system by semicolons

#### Scenario: Permissions of the 1.5.0 build
- **WHEN** `./gradlew :app:checkReleasePermissions` runs on this change
- **THEN** it passes with the same permissions as 1.4.1, and the merged manifest has no INTERNET
