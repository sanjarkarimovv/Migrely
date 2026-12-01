# Proposal

## Why

Search Console, first read 2026-11-30: `/va-migraine-log/` has the most impressions on the site (20, average position
33). Seven of its 16 queries are about VA claims ("lay statement for migraines", position 58; "migraines va claim";
"va migraine log"), and long questions such as "what should i record to show the impact accurately" already rank 1 to
11. The page has no section on lay statements (tracker T93).

## What Changes

- Two question headings on `/va-migraine-log/`, each opening with a 40 to 60 word answer the build counts: "What is a
  lay statement for a VA migraine claim?" and "How can a migraine log help with a lay statement?".
- One sentence in "What should a migraine log record?": note what can be observed and described (date, hours, what you
  did or stopped doing), rather than only a score. This rests on 38 CFR 3.159(a)(2).
- Three sources added to the page's list, all read 2026-12-01: VA's evidence page, VA Form 21-10210's page, 38 CFR
  3.159(a). The three existing VA sources were re-read the same day; the Federal Register shows no final rule under RIN
  2900-AQ73 (only the 2024-11-12 proposed rule). `VA_REVIEWED` moves to 2026-12-01.
- `check_direct_answers()` now covers `/va-migraine-log/`; its three older headings (a list, the app's features, the
  representatives summary) are exempt.

**Out of scope:** outcomes, ratings, what "wins" a claim, a template statement, new pages, deploy.

## Capabilities

Modified: `website`.

## Impact

`website/build.py`, `website/public/va-migraine-log/` and `llms.txt` (built), `website/lastmod.json`,
`openspec/specs/website`, BRD D301 and change row 65. No app code.
