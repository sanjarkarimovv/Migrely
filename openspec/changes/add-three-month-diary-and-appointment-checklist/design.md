# Design

| # | Decision | Reason |
|---|---|---|
| D1 | 3 months = 14 weeks, 7 log pages | A page holds 14 rows. 13 weeks would leave a half-empty page. The summary rows are every 4 weeks, the last one weeks 13 to 14. |
| D2 | Same fields, same page 1 | The warning-signs box is the app's Warning signs wording and already reviewed. Only the title, the page count and the footer date change. |
| D3 | `make_diary_pdf.py` takes `8w` or `3m` | Every run changes each PDF's creation date; the 8-week files stay as they are unless that template changes. |
| D4 | Slug `/migraine-appointment-checklist/` | Matches "migraine appointment checklist" and the site's names. "Neurologist" is narrower than the NICE list, which is for any doctor. |
| D5 | `APPT_REVIEWED` 2026-11-04 | Facts come from the 2026-11-04 fact pack. NICE 1.1.4's 8 weeks, frequency, duration, severity and symptoms were re-confirmed by web search on 2026-12-11; nice.org.uk returns 403 to the fetch tools, so the date is not moved. |
| D6 | No licence text | None exists on the page or the PDFs. CC BY was only a strategy proposal. |
| D7 | Question prompts are the page's own | They are things to ask, not advice, and go to `medical-reviewer`. |

Risk: the build's `check_languages()` fails on `develop` while `locales_config.xml` lists `uz` and the site names five
languages. It is not part of this change.
