# Tasks

- [x] 1. BRD: D313, row 73. Verify: `git diff docs/BRD.md`.
- [x] 2. Language facts, compare wording, llms.txt (`APP_LANGUAGES`, `LANGUAGES_FACT`, `LANGUAGES_LIMIT`, `COMPARE_*`). Verify: `python3 website/build.py`; the build failed before on `uz`.
- [x] 3. Home page: hero, badge, how it works, free and Premium with prices, language FAQ, JSON-LD. Verify: build, 320 px and 1280 px screenshots.
- [x] 4. Badge art `docs/release/store/google-play-badge-en.png`, copied by `images()`. Verify: `cmp` with `/assets/img/`.
- [x] 5. OpenSpec deltas, README. Verify: `openspec validate website-positioning-refresh --strict`.
- [ ] 6. `medical-reviewer` and `legal-finance-analyst` verdicts (asked via main 2026-12-11 17:5x; the PR waits for them).
- [ ] 7. Merge PR #380 after task 6, then "ready to deploy" to main.
