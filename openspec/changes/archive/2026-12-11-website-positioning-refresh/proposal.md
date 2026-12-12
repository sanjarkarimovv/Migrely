# Proposal

## Why

The 2026-12-11 marketing strategy (`Migrely marketing strategiyasi.md`, section 0 and section 8) found two things we
verified on `origin/develop`: the live site contradicts the app, and the home page does not say the benefit.
`/compare/` says Migrely is "new and without reviews yet" and that its PDF is in English; `/llms.txt` says the PDF stays
English and gives only the Android 13 system setting for language. Since 1.7.0 the PDF can be made in five languages
(D309) and Settings, Look, Language picks the app's (D310); since 1.8.0 Uzbek is the sixth (D312, public Play page shows
1.8.0 on 2026-12-11). The build already fails on develop because `locales_config.xml` lists `uz`. The home H1 names the
category, not the result; the first screen has an icon, not an app screen; prices are only on `/support/`; the Play
button is not Google's badge; the second CTA leads to the long policy; the tap claim is mixed.

## What Changes

- Language and report facts: `/compare/`, `/llms.txt` and the home FAQ say the app and the PDF are in English, German,
  Spanish, Portuguese (Brazil), French and Uzbek, Settings, Look, Language picks one, the CSV stays English. `/compare/`
  says "young, with few ratings so far" instead of "without reviews".
- Home page: H1 "A clear migraine record for your doctor", an app screen on the first screen, the official Google Play
  badge (self-hosted, tagged link kept), a "Check it yourself in 2 minutes" link to `/privacy-check/`, "How it works" in
  three steps, a free and Premium section with the prices from `PREMIUM_PLANS`, and a language question in the FAQ.
- One tap claim: "one tap starts the log". The ad pages and the video keep "3 taps" for a full entry.
- The privacy page already carries the effective date 12 December 2026 and the PDF-language lines (from
  `docs/release/privacy-policy.md`, change 70); this change only deploys them.
- OpenSpec: the German, Spanish, Portuguese and French listing rules no longer say the PDF is English only.

**Out of scope:** `/de/`, `/es/`, `/fr/`, printables (T102), the Play listing (T105), the ad pages, an invented review
quote (the public Play page shows no rating; no fake signals), the `docs/release` patches (which variant was sent on
12-10 is not in the repo), the privacy policy's PDF-language sentence, which still lists five languages (legal owns it).

## Capabilities

Modified: `website`, `app-language`.

## Impact

`website/build.py`, `website/public/` (built), `website/lastmod.json`, `website/README.md`, `docs/release/store/`
(badge art), `openspec/specs/website`, `openspec/specs/app-language`, BRD D313 and change row 73. No app code. Health
words go to `medical-reviewer`; the price block and language line to `legal-finance-analyst`.
