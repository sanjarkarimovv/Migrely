# Proposal

## Why

The 2026-11-30 SEO/AEO/GEO audit (`reports/2026-11-30-aeo-geo-seo-sxo-audit.md` section 4) found gaps this change
closes in its first part: gap 3 (`/about/` names no person; T32), gap 4 (`/llms.txt` and `/compare/` say "English
only", but production has had German since 1.4.0), gap 6 (the only Play button on a guide sits 80 to 92% down the
page), gap 7 (no `dateModified`, "Last reviewed" only at the bottom) and gap 9 (no IndexNow, which feeds Bing and so
ChatGPT search). The owner answered all six T32 questions on 2026-11-30 and agreed to show the answers on the site
and in schema.

## What Changes

- `/about/` "Who makes Migrely?" names Sanjar Karimov (founder and Android developer, Tashkent) with a 120 px photo and
  visible LinkedIn and GitHub links; a `Person` node (`#founder`) and `Organization.founder` in JSON-LD. Never added:
  phone, personal email, employers, Telegram, any other person, or any suggestion that he has
  migraine. "Published by Sulton UzDev" stays.
- Language: `/llms.txt` and `/compare/` say the app is in English and German, from `locales_config.xml` (production
  1.4.0 and 1.4.1); the PDF report stays English. The store listing's language is not mentioned. The build compares the
  site's wording with `locales_config.xml`.
- Guides: "Last reviewed: <date>" under the H1, `dateModified` in JSON-LD equal to the sitemap `lastmod`, and one early
  Play button after the opening answer (same `play_button(path)`, same UTM). Builds stop if one is missing.
- IndexNow: key file at the site root and `website/indexnow.py` (dry run by default, `--send` posts the sitemap URLs).
  Not run here; it runs after the deploy, which is the owner's step.

**Out of scope:** home-page wording, new pages, FAQPage on guides, per-page OG images, `/de/`. The first Search
Console read (2026-11-30: 80 impressions, 0 external links, no impressions for app-type queries) showed home-page
wording would not move search yet, so part 2 is dropped from this change; any later site work is its own change.

## Capabilities

Modified: `website`.

## Impact

`website/build.py`, `website/indexnow.py`, `website/public/` (built), `website/lastmod.json`, `website/README.md`,
`openspec/specs/website`. BRD D198, D199, change row 63. No app code, no health claim changed (`medical-reviewer` not
needed; the guides' text is untouched).
