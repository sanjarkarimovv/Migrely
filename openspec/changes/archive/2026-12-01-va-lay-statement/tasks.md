# Tasks

- [x] 1. BRD: D301, row 65. Verify: `git diff docs/BRD.md`.
- [x] 2. Read the sources on 2026-12-01: va.gov evidence page (updated 2026-11-24), va.gov Form 21-10210 page (updated
  2026-11-03), 38 CFR 3.159(a)(1)-(2) and 4.124a DC 8100 (eCFR, latest amendment 2026-02-23), VA's Headaches DBQ
  (updated 2024-07-09), VA representative FAQs (updated 2024-08-08); Federal Register RIN 2900-AQ73: only the 2024-11-12
  proposed rule. Verify: all 14 external links on the page return 200.
- [x] 3. Two question headings with 40 to 60 word answers, one sentence in the log section, three sources, `VA_REVIEWED`
  2026-12-01, `ANSWER_PAGES` covers the page. Verify: `python3 website/build.py`.
- [ ] 4. `medical-reviewer` verdict on every health sentence; apply every CHANGE.
  Verdict: PENDING (the agent could not be reached from this run; the lead must spawn it).
- [ ] 5. `legal-finance-analyst` verdict on every VA/legal sentence; apply every CHANGE.
  Verdict: PENDING (same reason).
- [x] 6. `./gradlew :app:checkReleasePermissions`, `python3 website/build.py`, links, HTML balance.
- [x] 7. `openspec validate va-lay-statement --strict`, archive, `openspec validate --specs --strict`, PR.
