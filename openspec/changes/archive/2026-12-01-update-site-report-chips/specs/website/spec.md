## MODIFIED Requirements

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
