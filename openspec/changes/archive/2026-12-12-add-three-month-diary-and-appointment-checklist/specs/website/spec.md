## ADDED Requirements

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
