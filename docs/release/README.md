# Release documents

Everything Google Play asks for that does not live in the code (BRD D104). `TODO(user)` marks the user's own details,
which 13b `publish-to-play` fills in.

| File | For |
|---|---|
| `listing.md` | the store listing: name, descriptions, category, contact |
| `listing-de.md`, `listing-es.md`, `listing-pt-BR.md`, `listing-fr.md` | the German, Spanish, Brazilian Portuguese and French listings (es and fr also for their other region codes); es, pt-BR and fr have both reviews dated 2026-12-03 and wait for the Console send |
| `play-links.md` | every Play link used outside the listing, with its UTM tags; custom store listings for later |
| `play-products.md` | Monetize with Play → Products: Migrely Premium's subscription, base plans, trial offer and lifetime |
| `privacy-policy.md` | the privacy policy; `make_policy_html.py` turns it into `privacy-policy.html` for hosting |
| `data-safety.md` | App content → Data safety |
| `content-rating.md` | App content → Content rating and target audience |
| `health-declaration.md` | App content → Health apps |
| `icon/` | the icon's SVG source and generator, and the 512×512 Play icon |
| `store/` | the feature graphic (1024×500) and the eight phone screenshots (1080×1920), in upload order; `store/es/`, `store/pt-BR/` and `store/fr/` hold the same set per language (seven screenshots: 03 is left out) |

The website (`website/`, BRD D119) hosts the privacy policy at https://migrely.health/privacy/ and the deletion page at
https://migrely.health/delete-data/.
