# Proposal

## Why

Search intent for a paper diary is "3-month headache diary", "printable" and "pdf", and NICE CG150 1.1.4 asks for a
diary kept for at least 8 weeks (strategy `Migrely marketing strategiyasi.md` §3.2, §3.3, §12.2 rows 1 and 4, with
section 0). The site has only an 8-week template (change 17), and no page for the visit itself: what to bring to a
headache or migraine appointment. Tracker T102, Growth wave 1.

## What Changes

- A 3-month template (14 weeks, 9 pages) in A4 and US Letter, with the same fields and the same warning signs as the
  8-week one. `website/make_diary_pdf.py [8w|3m]` makes either; the 8-week PDFs are not touched.
- `/headache-diary/`: four download buttons (8 weeks and 3 months, A4 and Letter), a question heading "Is there a
  3-month headache diary?" with a 40 to 60 word answer, and a link to the new page.
- New `/migraine-appointment-checklist/` (`MedicalWebPage`): what to bring, built from the diary items NICE CG150 1.1.4
  lists. Dated, sources listed, "not medical advice", own UTM campaign, early and closing Play buttons. Listed in
  `GUIDES` (home "Free guides" cards, every footer's "Guides"), in `ANSWER_PAGES`, in the sitemap and `/llms.txt`.
- `_headers`: the two new PDFs, like the old ones, are served without the site CSP.

**Out of scope:** homepage and `/compare/` (T101), other languages, a licence statement (the existing terms stand; no
CC BY without `legal-finance-analyst`), any claim that a body endorses Migrely, deploy.

## Capabilities

Modified: `website`.

## Impact

`website/build.py`, `website/make_diary_pdf.py`, `website/README.md`, `website/public/` (built, plus 2 PDFs),
`website/lastmod.json`, `openspec/specs/website`, BRD D314, EC-WEB-30, EC-WEB-31 and change row 74. No app code.
