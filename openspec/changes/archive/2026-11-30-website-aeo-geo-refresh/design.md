# Design

| # | Decision | Why |
|---|---|---|
| D1 | `dateModified` is written as a token while pages are built, hashed with the token, then replaced by the page's `lastmod` | The sitemap date comes from the page's hash (D136). Putting the date inside the hashed HTML would change the hash; hashing with the token keeps both equal and stable. |
| D2 | "Last reviewed" appears under the H1 and stays at the bottom, with the same date | One constant per page, so they cannot disagree. |
| D3 | Early Play button goes after the lead (diary: after its first section, because its lead is followed by the template downloads) | Calm: one button, no new claim. |
| D4 | `APP_LANGUAGES` is checked against `locales_config.xml` | A third language or a removed one stops the build, like `minSdk`. |
| D5 | `Organization.founder` is a reference on every page; the `Person` node is only on `/about/` | Keeps other pages small; the `@id` resolves on `/about/`. |
| D6 | `indexnow.py` defaults to a dry run | Posting is outside the site: the owner's step. |
| D7 | `site.css` gains 3 rules for the photo, so its `?v=` hash changes | Deploy note: never request the new hash from the live domain before deploying (the edge would cache the old file under it). |
