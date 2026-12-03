# Play store listing, French (fr-FR, also fr-CA)

DRAFT for review, written 2026-12-03 by `aso-seo-specialist` (T87, OpenSpec change `add-es-pt-fr-localization`, task 8.1; graphics 8.2). **Not in Play Console, and nothing here is
entered yet:** a listing review is open, so the owner enters this in one Console send later (handbook section 5), and only after (a) the Play listing review that is open now has closed and
(b) 1.5.0 with this language is live. Task 8.0 (human trademark register search, 2026-12-03, `reports/2026-12-03-tm-search-150.md`, private) found no blocking hit for the names below. Built on develop 9dc6cac4.

**Reviews:** medical-reviewer PASS 2026-12-03; legal-finance-analyst PASS 2026-12-03. `medical-reviewer`: not yet read (date and verdict to be added here). `legal-finance-analyst`: not yet read (date and verdict to be added here). No native French
speaker and no clinician have read any line (T31, D304 (7)). Nothing in this file says "medically reviewed" or "approved". Until both reviews have a date on this line the file is a draft.

The English listing is [`listing.md`](listing.md), the German one [`listing-de.md`](listing-de.md), the other new ones [`listing-es.md`](listing-es.md), [`listing-pt-BR.md`](listing-pt-BR.md) and [`listing-fr.md`](listing-fr.md).

Sources of the wording: the app's own French strings (`values-fr`) and the glossary in `migrely-work/l10n-150/medical-glossary.md`: "vous", "rapport pour votre médecin" (never "rapport médical"), "n'est pas un dispositif médical", "antalgique simple", "triptans", "céphalée par abus médicamenteux", "Achat unique" and "Vous gardez Premium" / "Vous le gardez" (never "à vie"), never "attaque". The name, the short description and the keyword choice come from `marketing/research/2026-12-02-es-pt-fr-keyword-research.md` (private, not in this repo) and
`medical-reviewer`'s store wording of 2026-12-02 (the "Store listing and site words" table in the glossary). The structure and every fact are those of `listing.md` and `listing-de.md`; nothing is added that the
English listing does not say. Backup and permission sentences are the app's own (French `settings_privacy_*`) with the English listing's limits, so they match `docs/release/privacy-policy.md` in substance (BACKUP_RULE: on Android 9 and later the copy is only end-to-end encrypted and needs a screen lock; on Android 8 it may not be).
The PDF report, the CSV and the privacy policy stay in English (D195 (4), (5)), so this listing says so outright and never calls the PDF French.

## App details

| Field | Value |
|---|---|
| Play locale | fr-FR |
| App name (≤ 30) | Migrely: Journal de migraine (28) |
| Short description (≤ 80) | Journal privé des migraines et maux de tête. Notez déclencheurs et antalgiques. (79) |
| Full description (≤ 4000) | 3989 characters, below |
| Voice | "vous", as the app (design D1, `ux-designer` 2026-12-02) |
| Name choice | Draft name of design D10 (lead decision 2026-12-02), from the keyword research. "Suivi" is never the first word after the colon, because a similarly named competitor's titles start that way. The register search of 2026-12-03 (task 8.0) found no blocking hit for this exact name; the brand question against that similarly named app stays with a lawyer. French typography puts a no-break space before the colon ("Migrely : Journal de migraine", 29). Decision: ordinary "Migrely:" with no space, as in the other four languages, so the brand string is the same everywhere and a tokenizer cannot treat a U+00A0 differently (unverified); a native reader may overrule. |
| Contact email, website, privacy policy URL | as in `listing.md`. The policy page is English only, which the app also says |
| Locale entry | Play codes fr-FR first, then paste the same text under fr-CA. Belgium and Switzerland are served by fr-FR. Quebec wording differences are a known limit (design D1). |
| Graphics | `store/fr/` (see Graphics) |

## Full description (≤ 4000)

```text
Migrely est un journal de migraine privé et un suivi des maux de tête pour Android. Notez une migraine en trois appuis, même dans une pièce sombre, voyez chaque mois dessiné comme un ciel nocturne et apportez un rapport clair à votre médecin.

Notez une migraine en quelques secondes
• « Début de la migraine » en un appui, dans l’application ou en appuyant longuement sur son icône
• Intensité de la douleur, localisation, symptômes comme l’aura, les nausées ou la sensibilité à la lumière, déclencheurs possibles et notes, le tout facultatif
• L’écran de la migraine en cours reste sombre et simple, et garde le temps jusqu’à ce que vous notiez la fin
• Ajoutez une migraine passée, modifiez toute entrée et annulez une suppression

Visualisez vos mois
• Un calendrier où chaque jour est un petit ciel, dessiné d’après ce que vous avez noté
• Jours de migraine, migraines, jours avec traitement de crise et jours sans douleur pour chaque mois
• Marquez les jours de règles et les jours sans douleur, pour que votre carnet montre tout

Gardez un œil sur les médicaments
• Notez ce que vous avez pris, puis si cela vous a aidé
• Un message discret quand les antalgiques simples ou les triptans atteignent le nombre de jours par mois associé à la céphalée par abus médicamenteux, pour en parler à votre médecin
• Rappels facultatifs : un pour noter votre journée, un pour demander si un médicament a aidé

Pour votre médecin (Premium)
• Un rapport PDF avec résumé, calendrier, chaque migraine et chaque médicament, à montrer à votre médecin
• Le rapport PDF, le tableur (CSV) et la politique de confidentialité sont en anglais. L’application existe en français, anglais, allemand, espagnol et portugais

Statistiques (Premium)
• Déclencheurs souvent notés avec vos migraines, moments où elles surviennent, votre évaluation des médicaments, jours autour de vos règles et 12 derniers mois d’un coup d’œil

Migrely Premium
• Premium ajoute le rapport pour votre médecin et les Statistiques, le tout via Google Play : annuel (essai gratuit de 7 jours pour les nouveaux abonnés, puis payant), mensuel ou achat unique. Les abonnements se renouvellent automatiquement et peuvent être résiliés à tout moment dans Google Play
• Noter, historique, médicaments, rappels, sauvegarde, export et chaque avertissement de sécurité restent gratuits.

Confidentialité vérifiable
• Migrely n’a pas d’autorisation d’accès à Internet. Sous Android 13 et versions ultérieures, vous pouvez le vérifier : dans les infos de l’application, sous « Toutes les autorisations », l’accès complet au réseau n’apparaît pas. Premium s’achète via Google Play, qui se connecte à Internet pour l’achat. Il n’y a ni compte ni publicité, ni code d’analyse ou de suivi propre à Migrely
• Vos données restent sur votre téléphone. Si la sauvegarde d’Android est activée, elle peut aussi les copier dans votre compte Google. Sous Android 9 et versions ultérieures, elle ne le fait que si elle peut chiffrer la copie de bout en bout, ce qui nécessite un verrouillage de l’écran. Sous Android 8, Migrely ne peut pas l’exiger : la copie peut donc ne pas être chiffrée de bout en bout
• Exportez une sauvegarde ou un tableur, ou supprimez tout quand vous voulez. Un fichier exporté va là où vous l’envoyez

Doux pour les yeux
• Sombre par défaut, avec un thème clair, et toujours sombre pendant une migraine
• Compatible avec le texte agrandi, TalkBack et les claviers

La sécurité d’abord
• Les signes d’alerte, avec quand appeler le numéro d’urgence et quand consulter un médecin en urgence, sont toujours à portée de main dans Paramètres

Migrely est un journal. Ce n’est pas un dispositif médical et il ne diagnostique, ne traite, ne guérit ni ne prévient aucune maladie. Parlez à un médecin ou à un autre professionnel de santé de vos maux de tête, et avant de commencer, d’arrêter ou de modifier un traitement. Si un mal de tête s’accompagne de l’un des signes d’urgence de la page « Signes d’alerte », appelez le numéro d’urgence.
```

The text is 3989 characters (counted 2026-12-03 with Python `len()` on the NFC string; the text is all in the Basic Multilingual Plane, so Play's count is the same). Paste it as it is: each paragraph is one line,
because Play keeps line breaks. It contains U+00A0 (no-break space) inside « » and before ":" as the app does; keep them when pasting.

## Character counts

| Field | Count | Limit |
|---|---|---|
| Name | 28 | 30 |
| Short description | 79 | 80 |
| Full description | 3989 | 4000 |
| Premium benefits 1 to 4 | 40, 37, 39, 36 | 40 each |
| Lifetime product name, description | 29, 60 | no limit found (as German) |
| Feature graphic text | 38 (tagline) | no rule beyond "no price, no claim" |

## Keywords

Play publishes no search volumes. The choice rests on Google's web autocomplete and the Play search page for the same words, both read on 2026-12-02 (private notes:
`marketing/research/2026-12-02-es-pt-fr-keyword-research.md`; every term is marked E (seen) or I (inferred) there). No native speaker has checked the terms. Each phrase appears once or twice.

| Phrase | Where it is | Times |
|---|---|---|
| journal de migraine | name, first sentence ("journal de migraine privé"), short description ("Journal privé des migraines") | 3 |
| suivi des maux de tête | first sentence | 1 |
| carnet de migraine | "votre carnet" in "Visualisez vos mois" | 1 |
| calendrier | "Un calendrier où chaque jour est un petit ciel" | 1 |
| déclencheurs | short description, description | few |
| antalgiques | short description; "antalgiques simples" in the description | few |
| rapport pour votre médecin | description, Premium bullets | few |
| céphalée | "céphalée par abus médicamenteux" | 1 |

Left out on purpose: "gratuit" as a keyword, "meilleur", "soulagement", "météo", "pression atmosphérique", "chronique", "migraine menstruelle" (the app records period days, it does not diagnose), "rapport médical", "à vie", "reste acquis", "Suivi" and "Application" in the name. "gratuit" appears twice in the full description as a fact (the 7-day trial, and what stays free), never in the name or the short description. "nouveaux" appears once ("nouveaux abonnés", as "new subscribers" in the English listing). No competitor is named anywhere.

## Premium products, French (Play Console, Monetize with Play)

Same limits as `play-products.md` ("German names"): a subscription name up to 55 characters, up to four benefits of up to 40 characters. Benefit 1 names the English PDF, as the German one does. IDs, base plans and prices do not change.

| Field | French |
|---|---|
| Subscription `migrely_premium`, name (≤ 55) | Migrely Premium (15) |
| Benefit 1 (≤ 40) | Rapport PDF pour votre médecin (anglais) (40) |
| Benefit 2 (≤ 40) | Déclencheurs notés avec les migraines (37) |
| Benefit 3 (≤ 40) | Horaires, évaluation de vos médicaments (39) |
| Benefit 4 (≤ 40) | Les 12 derniers mois d’un coup d’œil (36) |
| One-time `migrely_lifetime`, name | Migrely Premium, achat unique (29) |
| One-time `migrely_lifetime`, description | Vous gardez Premium. Un seul paiement. Aucun renouvellement. (60) |

The one-time words are the app's own (`subscription_plan_lifetime`, `subscription_status_lifetime_summary`, `subscription_terms_once`, `subscription_success_lifetime_text` in `values-fr`), which `legal-finance-analyst` chose over the "lifetime" words
(binding: never "à vie" or "reste acquis").

## Graphics (task 8.2)

Seven phone screenshots 1080×1920 (file numbers 01, 02, 04 to 08: the number 03, the doctor-report screen, is left out on purpose, see below) and one feature graphic 1024×500, in `store/fr/`, made with the de-DE method: raw captures of a debug build of develop 9dc6cac4 on the marketing emulator
(`Migrely_GTM_API_36`, phone language fr-FR through Android's per-app language, demo data only, device date 2026-10-25 as the English and German sets), composed by `store-art/compose.py` (unchanged, imported) with the captions below.
Upload in file-name order; the first three show in search (01 logging, 02 the month as a sky, 04 what is logged together). Tablet slots take the same seven files, as in the English set. No price, no trial, no rating and no "free" in any image.
The demo data is a made-up diary (medication names from the glossary, one sample note in French, no real person). The doctor-report screen (03) is not in the set (lead decision 2026-12-03): it quotes the report's English credit line ("Made with Migrely ..."), the app's own string, and the rule is no English text in any screenshot. The report is named in the description and the product benefits. Slide 04 shows the trigger row the app calls weather ("Météo"); it is a count of what was logged, as in the approved German set, and the listing text never says weather.

| File | Headline (chars) | Subline (chars) |
|---|---|---|
| 01-log | Notez une migraine en quelques secondes (39) | Même dans une pièce sombre. Migrely garde le temps jusqu’à ce que vous notiez la fin. (85) |
| 02-sky | Chaque mois, comme un ciel nocturne (35) | Chaque jour montre ce que vous avez noté. (41) |
| 04-insights | Voyez ce qui est noté avec vos migraines (40) | Déclencheurs, horaires et votre évaluation des médicaments, d’après vos propres notes. (86) |
| 05-helped | Évaluez vos médicaments (23) | Indiquez ensuite en un instant s’ils ont aidé. (46) |
| 06-private | Privé dès la conception (23) | Aucune autorisation d’accès à Internet, aucun compte, aucune publicité. Exportez ou supprimez vos données à tout moment. (120) |
| 07-history | Tout votre historique d’un coup d’œil (37) | Chaque jour de migraine, mois par mois, avec un résumé. (55) |
| 08-eyes | Doux pour les yeux (18) | Sombre par défaut, clair si vous voulez, et toujours sombre pendant une migraine. (81) |

Feature graphic `feature-graphic-1024x500.png`: the icon glyph, "Migrely" and the tagline "Journal de migraine privé pour Android" (38 characters; no price, no claim, no "free"), the English layout with a two-line tagline.
`medical-reviewer` and `legal-finance-analyst` read every caption and the in-frame text before anything is uploaded. Frame text is the app's own French strings; an OCR pass (tesseract `eng` on all seven) found no English function word, and the same pass on the English set finds them (negative control).

## Release notes

Not part of this file. The 1.5.0 block for this language belongs in `whats-new.md` when the release notes are written.

## Checks before it goes in

- Every sentence of the description, the products and the captions has a verdict from `medical-reviewer` (health words) and `legal-finance-analyst` (permission, backup, subscription, one-time and name lines). Status: **PENDING**.
- No emoji, no ALL CAPS beyond PDF, CSV and the brand "Premium"/"TalkBack", none of "free", "best", "#1", "top", "new" (the French equivalents are scanned in `migrely-work/l10n-150/listings/build_md.py`; the only hits are the trial and "what stays free" facts and "new subscribers", listed above), no competitor, no testimonial.
- The disclaimer is in the last paragraph of the description: not a medical device, does not diagnose, treat, cure or prevent; see a healthcare professional; the emergency line.
- A native French speaker and a clinician have not read it (the same open limits as the app: T31 and no native linguist).
