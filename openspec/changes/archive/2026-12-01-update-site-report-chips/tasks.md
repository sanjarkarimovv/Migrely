# Tasks

- [x] 1. BRD: D302. Verify: `git diff docs/BRD.md`.
- [x] 2. Re-capture the Report screen (English, 25 Oct 2026 09:41, 3 months) from develop 2016e6af and re-compose slide 03.
  Verify: the Period chip rows show the gap; the other seven slides are byte-identical (`cmp`).
- [x] 3. Replace `docs/release/store/screenshots/03-report.png`; rename the site image to `03-report-v3`. Verify:
  `grep -c 03-report-v2 website/public/index.html` is 0.
- [x] 4. `./gradlew :app:checkReleasePermissions`, then `python3 website/build.py` (exit 0).
- [x] 5. `openspec validate update-site-report-chips --strict`, archive, `openspec validate --specs --strict`, PR.
