# Tasks

- [x] 1. BRD: D301, row 65. Verify: `git diff docs/BRD.md`.
- [x] 2. Read the sources on 2026-12-01: va.gov evidence page (updated 2026-11-24), va.gov Form 21-10210 page (updated
  2026-11-03), 38 CFR 3.159(a)(1)-(2) and 4.124a DC 8100 (eCFR, latest amendment 2026-02-23), VA's Headaches DBQ
  (updated 2024-07-09), VA representative FAQs (updated 2024-08-08); Federal Register RIN 2900-AQ73: only the 2024-11-12
  proposed rule. Verify: all 14 external links on the page return 200.
- [x] 3. Two question headings with 40 to 60 word answers, one sentence in the log section, three sources, `VA_REVIEWED`
  2026-12-01, `ANSWER_PAGES` covers the page. Verify: `python3 website/build.py`.
- [x] 4. `medical-reviewer` verdict (migrely-work/va-lay/medical-verdict-2026-12-01.md, outside the repo): four edits
  required, all applied. No clinician has reviewed this text (T31).
- [x] 5. `legal-finance-analyst` verdict (marketing/trust/va-lay-legal-verdict-2026-12-01.md, outside the repo; a draft,
  not legal advice): DO NOT MERGE as written, accepts the four medical edits, adds R1-R3. All applied:
  1. "A statement does not replace medical evidence" -> "A statement is lay evidence, not medical evidence".
  2. Log paragraph: "or someone who saw your attacks" removed.
  3. "it does not replace medical evidence" -> "It is your own record, not medical evidence".
  4. "They can compare their dates with yours." -> "They should describe only what they saw themselves."
  5. "Your representative can tell you what your claim needs." -> "An accredited representative can help you gather
     evidence for a claim."
  Non-blocking, also applied: Form 21-10210 link now https://www.va.gov/forms/21-10210/; "read 1 December 2026" on
  the eCFR 3.159 source.
- [x] 6. `./gradlew :app:checkReleasePermissions`, `python3 website/build.py`, links, HTML balance.
- [x] 7. `openspec validate va-lay-statement --strict`, archive, `openspec validate --specs --strict`, PR.
