# Proposal

## Why

Search for "Migraine Buddy alternative" and "Migraine Buddy alternative without account" (2026-11-30) is won by
competitors' own posts (getmigra.com, claruapp.com, elevenapril.com, migraid.app), and Google's AI Overview and AI Mode
build their answers from them. `/compare/` ("Migraine diary apps for Android, compared on facts") does not appear: 8
impressions at average position 5.5 in 5 weeks, 0 external links (tracker T91). The page already has what those posts
lack, a source and a read date for every fact, but its title, H1 and first section do not answer the question people
ask, and it misses apps the AI now names.

## What Changes

- Re-angle `/compare/`: title and H1 "Migraine Buddy alternatives for Android, compared on facts"; an answer-first lead
  of 40 to 60 words; four question headings (no account, no internet permission, free, what Migrely leaves out), each
  opening with a 40 to 60 word answer, counted by the build; the early Play button stays.
- Re-read every source of the seven existing cards on 2026-11-30 and move `COMPARE_REVIEWED` to that date. Nagi's policy
  (v1.9, 27 November) now describes an optional free account and a Premium sync, so its account row says so.
- Add six Android apps that AI answers name for these queries: Canadian Migraine Tracker, Ember, Megrim (F-Droid only),
  Migraine Diary, Quiet Log, Relief. Every card gets a "Google Play downloads" row from its listing. Migrely's limits
  now include "no cloud sync".
- No new page (BRD D300): a second page about the same apps would compete with `/compare/` and repeat it.

**Out of scope:** apps the AI names that were not added (MiG, N1-Headache, Migraine Companion, Dim Migraine Tracker),
iOS-only apps, new health sentences, the footer label "Compare migraine apps", deploy.

## Capabilities

Modified: `website`.

## Impact

`website/build.py`, `website/public/compare/` and `llms.txt` (built), `website/lastmod.json`, `website/README.md`,
`openspec/specs/website`, BRD D300 and change row 64. No app code. No new health claim: the new text names other apps'
features and prices only.
