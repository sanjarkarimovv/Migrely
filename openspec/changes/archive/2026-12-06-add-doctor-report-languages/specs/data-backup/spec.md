## ADDED Requirements

### Requirement: Your data says the CSV is English
Once the PDF is offered in five languages, the "Your data" screen SHALL say, in the app's language, that the CSV export
stays in English. The CSV itself SHALL NOT change (BRD D309 (9), EC-REP-25).

#### Scenario: CSV from the Spanish app
- **WHEN** the app is Spanish and the user opens "Your data"
- **THEN** the CSV row says in Spanish that the file is in English, and the exported column names and values are English
