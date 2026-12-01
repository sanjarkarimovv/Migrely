# Tasks

- [x] 1. BRD: D300, row 64. Verify: `git diff docs/BRD.md`.
- [x] 2. Re-read the seven existing cards' sources (2026-11-30), update Nagi's account row, add the downloads row and
  Migrely's cloud-sync limit. Verify: sources list in the PR.
- [x] 3. Add the six cards (Canadian Migraine Tracker, Ember, Megrim, Migraine Diary, Quiet Log, Relief). Verify: all
  53 external links on the page return 200.
- [x] 4. Title, H1, lead, four question headings with 40 to 60 word answers; `check_direct_answers()` covers `/compare/`.
  Verify: `python3 website/build.py`.
- [x] 5. `./gradlew :app:checkReleasePermissions`, then `python3 website/build.py`; internal links and HTML balance.
- [x] 6. `openspec validate compare-alternatives --strict`, archive, `openspec validate --specs --strict`, PR.
