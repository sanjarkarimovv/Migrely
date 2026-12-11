# Design

| # | Decision | Reason |
|---|---|---|
| 1 | The H1 is "A clear migraine record for your doctor"; the lead says the PDF is Premium in the same breath | The strategy's "ready for your doctor" H1 would suggest the PDF is free. Counts and history are free; the PDF is Premium, and every mention says so. |
| 2 | Tap claim: "one tap starts the log" | BRD ATK-F1: the Home button creates the attack and starts the clock; severity and end are further taps (video and ad pages: "3 taps" for the full entry). "One tap" for the start is the only version true for every entry path. |
| 3 | Hero screen is the existing reviewed store screenshot 02-sky (already `02-sky-v3.webp`) | No new capture, no new health content. The Premium report screenshot appears only under "How it works" step 3, marked Premium. |
| 4 | Google's PNG badge, unmodified, self-hosted as `google-play-badge-en.png` | The CSP allows only `'self'` images. The art carries its own clear space. The trademark notice sits under the final badge. |
| 5 | CSS classes `.play-badge`, `.how-steps`, `.layers`, `.price-cards`, `.amount`, `.hero-shot` | `.plans` and `.plan` already exist in `landing.css`; the ad pages must not change. |
| 6 | No Play review quote and no star rating | The public Play page shows no rating for Migrely. No fake signal. Revisit when Play shows one. |
| 7 | "Private by design" block text unchanged | Its sentences already match the privacy policy; the new proof wording lives in the hero. |
| 8 | Uzbek named | Public Play page shows 1.8.0 with Uzbek in "What's new" (curl 2026-12-11); `locales_config.xml` lists `uz`; the build checks both. |

Risks: the site.css hash changes on every page (cache-busting is per file name, deploy as a whole). Mobile above-the-fold
was checked in a 320 px iframe (screen 104 px wide, badge visible at 844 px height).
