# Proposal

## Why

The "Doctor report" screen in store slide 03 and on the home page showed the Period chip rows touching ("1 month · 3
months · 6 months" above "12 months · Custom"). The app fixed the gap in 2016e6af (#305, 8 dp), and the app now has a
"Mention Migrely in the report" row. The picture on the site and on Google Play should show the real screen.

## What Changes

- Slide 03 is re-captured from the 2016e6af debug build and re-composed with the same caption and PDF sheet. The store PNG
  `docs/release/store/screenshots/03-report.png` is replaced.
- The site publishes it as `03-report-v3.webp` (720 × 1280, cwebp quality 80, as before). `03-report-v2.webp` stays in
  `/assets/img/` unlinked (BRD D179, EC-WEB-25). The home page links only the new name.
- The owner replaces the Google Play screenshot (the file is in `marketing/Migrely-Play-Assets/screenshots/`; the old one
  is in `old-2026-12-01/`).

**Out of scope:** the other seven slides, any caption, any deploy (the owner's), the German set.

## Capabilities

Modified: `website`.

## Impact

`docs/release/store/screenshots/03-report.png`, `website/build.py` (name and comment), `website/public/` (built),
`website/lastmod.json`; BRD D302.
