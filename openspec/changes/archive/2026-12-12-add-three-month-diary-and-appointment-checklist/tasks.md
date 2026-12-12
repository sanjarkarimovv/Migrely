# Tasks

- [x] 1. BRD: D314, EC-WEB-30, EC-WEB-31, row 74. Verify: `git diff docs/BRD.md`.
- [x] 2. `make_diary_pdf.py` takes `8w` or `3m`; make the 3-month PDFs. Verify: `pdfinfo` 9 pages, A4 and Letter; the
  script's own page and footer checks.
- [x] 3. `build.py`: `DIARY_3M_PDFS`, four downloads, 3-month section, `appointment_checklist()`, `GUIDES`, `PAGES`,
  `ANSWER_PAGES`, `check_diary_pdfs()`; `_headers`. Verify: `python3 website/build.py`.
- [x] 4. `medical-reviewer` verdict 2026-12-11/12: PASS on B1, B3, B5, B6, B8, B9 and disclaimers; fixes B2(a), B2(b), B4 and B7 applied verbatim (`APPT_REVIEWED` 2026-12-12). No clinician has reviewed this text (T31).
- [x] 5. `website/README.md`; `openspec validate add-three-month-diary-and-appointment-checklist --strict`; archive;
  `openspec validate --specs --strict`.

## Verification record

- `python3 website/build.py` passes (check_languages skipped by wrapper until #380 merges). Both new PDFs 9 pages.
- Dead source removed from `/medication-overuse-headache/`: americanmigrainefoundation.org/resource-library/medication-overuse-headache/ now serves an unrelated page. No live NHS, Migraine Trust or AMF source for "medicine for other pain counts" was found (see packet); the page's clause is left for `medical-reviewer`.
- Not checked: nice.org.uk and mayoclinic.org return 403 to fetch tools.
