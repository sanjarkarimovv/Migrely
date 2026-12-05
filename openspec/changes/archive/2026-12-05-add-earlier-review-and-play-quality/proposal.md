# Proposal

## Why

**T89 and T90, growth release 1.6.0 (about two weeks).** The owner wants Google Play to recommend Migrely (2026-12-05).
Play's ranking leans on ratings, retention and technical quality.

- **Ratings.** On 2026-12-05 Play shows 1 rating (5.0, v1.4.1), written by a person who chose to rate; the app never asked.
  The in-app ask (D130) waits for 3 logged migraines. With about 22 installs, almost nobody gets there: someone with fewer
  than 4 migraines a month needs weeks.
- **Quality.** Play Console lists the same 3 recommendations on 1.4.0 and on 1.5.0 (vc18): edge-to-edge may not display
  for all users; the app uses deprecated APIs or parameters for edge-to-edge; improve memory and performance with R8
  optimization. Crash and ANR rates show "Data unavailable" (too few users), with no bad-behaviour warning.

## What Changes

- **Earlier review ask (D306):** the trigger becomes 1 ended migraine, or entries saved on 3 different local days. Three
  calm rules are added: nothing is asked in a foreground session that saved, restored or imported anything; nothing within
  24 hours of a migraine's logged end; nothing from 22:00 to 07:00 local time. History's "15 or more days" notice joins
  the safety cards of D188. Every D130 and D188 rule stays: never during an attack or in the dark room, 3 days after a
  paywall or a safety card, not after a crash, 120 days and 3 requests at most, the 2-second settle, Google's sheet only.
- **Play quality (D307):**
  - First, read the exact text and call sites of the 3 recommendations in Play Console (main session, read only).
  - Replace our own deprecated edge-to-edge calls. A library's call is recorded, or fixed by updating only that library.
  - Walk every screen for edge-to-edge in the settings that matter.
  - Add a release-build guard that keeps R8 full mode and optimisation on.
  - Put every R8 change in its own commit, with a rollback rule.
- **Measure:** the Play ratings count and average every Monday in /hafta, and the number of recommendations on the 1.6.0
  release page. The app counts nothing and sends nothing.

## Out of scope

- Any text of our own around the review: no pre-question, no stars or button, no reward, no rating gate (Play policy, D129).
- A first-doctor-report trigger. The report is Premium and almost nobody reaches it.
- Changing the Settings "Rate" row (D185) or the 120-day and 3-request limits.
- Updating the whole Compose BOM or AGP just for these recommendations.
- Any change to the targetSdk (36) or the minSdk (26).
- Baseline profiles, start-up work, app size targets.
- "All day" attacks (#326): a separate change, `add-all-day-attack`.
- Play Console uploads or a staged-rollout choice. These belong to the owner.

## Capabilities

### New Capabilities
- None.

### Modified Capabilities
- `in-app-review`: "When the app asks" (new trigger, the 24-hour, night and session rules) and "Quiet after a safety
  card" (the "15 or more days" notice).
- `app-shell`: adds "Edge-to-edge on every Android version".
- `release-build`: adds "R8 optimisation stays on".

## Impact

- **Code:**
  - `:features:review:domain`: `ShouldRequestReviewUseCase`, with new repositories for the latest migraine end, the
    days with saved entries and the session flag.
  - `:features:review:data` and datasource: the reads, and the session flag.
  - `:features:history:ui`: marks the "15 or more days" notice.
  - `:designsystem` date pickers: only if Play names `SOFT_INPUT_ADJUST_RESIZE`.
  - `MainActivity`: only if Play names it.
  - `:app` build: the R8 configuration guard.
- **Data:** no Room migration and no backup or CSV change. Days with entries come from the existing
  `created_epoch_millis` and `updated_epoch_millis`. The session flag is held in memory. The notice mark joins the review
  marks in the settings file.
- **Permissions:** none added. INTERNET stays absent (`:app:checkReleasePermissions`).
- **BRD:** D306, D307, EC-REV-15 to EC-REV-24, EC-UX-91, EC-REL-07, EC-REL-08, section 13 row 68, and §14.4.
