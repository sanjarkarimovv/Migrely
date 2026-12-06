# Whole-app regression, Migrely 1.7.0: closed early

**Build:** tag `v1.7.0` = 6c428347 (tree 4f70fca2), debug APK and R8 APK built from it. 2026-12-06, emulator-5582
(`Migrely_QA_API_36`, then `Migrely_QA_API_26`). This run does not replace `go-no-go-1.7.0.md` (GO, unchanged).

**Scope cut by the owner, 2026-12-06 about 15:00 (usage limits):** the full regression stopped. Only the double_tap
diagnosis and the Android 8 Maestro suite were finished. **Result: no defect found, no S1 or S2, nothing filed.**

## What ran

| Row | Result |
|---|---|
| API 36 Maestro suite, debug, 59 flows | 58 pass on the first run; `attack-history/undo-delete` failed at host load 157, passed on rerun at load 5 |
| API 36 Maestro suite, R8, 59 flows | 56 pass, 3 simulated-store flows not in R8 by design |
| Upgrade, API 36: 1.6.0, 1.5.0, 1.4.1, 1.4.0, 1.3.3, 1.3.0 (R8) to 1.7.0 (R8), 5-year seed (726 attacks) | 6/6: database dump equal; only new preference is `safety_card_last_shown` |
| Device scenarios, API 36 debug (63 in the list) | 20 pass, `double_tap` diagnosed (below), `overuse_copy` void (interrupted), 41 not run |
| First-10 safety card and warning signs, R8 | card 6 rows pass, including full disk; warning signs en/de/es/fr/pt at 100% and 200%, 16/16 lines, no forbidden words |
| Static | permissions (6, no INTERNET), no analytics or ads library in the R8 dex, 838 strings with 0 missing in de/es/fr/pt and 0 format mismatches, Premium checked only in History's Report and Insights |
| Website build, iOS gate | exit 0; `GATE PASSED` |
| **API 26 Maestro suite, debug, 59 flows** | 57 ran (2 `geometry` flows skip below API 29): **55 pass, 2 fail twice at load 4 to 5**, both test-tool gaps below |

## double_tap: stale scenario, not a defect

The scenario failed 3 of 3 ("Migraine ended" not found after the start double tap). Since 1.4.0 (#255, #274) attack
mode's controls give their name only as `content-desc` (text is empty); the scenario's `point_in` read the `text`
attribute only. By hand on 5582: double tap on start shows "Rest now. We'll keep time." and the end button
(`[42,2085][1038,2274]`); double tap on end gives "1 migraine today", database: 1 attack, 0 open, 0 deleted. A copy of
the scenario that also reads `content-desc` passed all three gaps (0.15, 0.4, 0.7 s). `qa/device_scenarios.sh` now
falls back to `content-desc` (checked against the saved dump; the other 62 scenarios were not rerun with it).
Evidence: `migrely-work/qa-full-170/shots/double_tap-*`, `logs/double_tap-diag.log`.

## API 26: two failures, both test-tool gaps

- `in-app-messages/longer-timeout`: Android 8 has no "Time to take action" setting, so the flow's premise cannot hold
  (`qa/maestro.sh` itself prints that the flow runs with the 5 s window). The flow should skip below API 29.
- `data-backup/open-and-export`: Maestro's tap on the system picker's SAVE does nothing on API 26 (also with a 1.5 s
  settle). By hand the same tap saves `migrely-2026-12-06.json` (valid JSON, 1 attack) and the CSV (header and 1 row).
  The product export works; the flow does not drive that picker on Android 8.

## Dropped by the owner's decision

Not run: API 26 scenarios (B4), a11y audit (B5), instrumented tests on 26 (B6), monkey (B7), upgrade on 26, walks W2 to
W11 except the parts above, EC rows, 41 API 36 scenarios and `overuse_copy`. These carry over from the 1.6.0 and 1.7.0
GO runs and are **not proven again** on this build.

## Defects

None. Open risks: the dropped rows above; `data-backup` import and the picker on Android 8 are proven only by hand; the
API 26 image reports `zen_mode` 3 after `reset_device.sh` (no flow depended on it). Test-tool backlog (S4, not product):
skip `a11y-timeout` flows below API 29; a SAVE tap that works in the Android 8 picker.

This branch also carries the 5582 serial and the more-than-1-MB import fixes for the qa scripts.
