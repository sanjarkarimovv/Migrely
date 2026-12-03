# Play store listing, Spanish (es-419, also es-ES and es-US)

DRAFT for review, written 2026-12-03 by `aso-seo-specialist` (T87, OpenSpec change `add-es-pt-fr-localization`, task 8.1; graphics 8.2). **Not in Play Console, and nothing here is
entered yet:** a listing review is open, so the owner enters this in one Console send later (handbook section 5), and only after (a) the Play listing review that is open now has closed and
(b) 1.5.0 with this language is live. Task 8.0 (human trademark register search, 2026-12-03, `reports/2026-12-03-tm-search-150.md`, private) found no blocking hit for the names below. Built on develop 9dc6cac4.

**Reviews:** medical-reviewer PASS 2026-12-03; legal-finance-analyst PASS 2026-12-03 (after 2 CHANGEs, applied). `medical-reviewer`: not yet read (date and verdict to be added here). `legal-finance-analyst`: not yet read (date and verdict to be added here). No native Spanish
speaker and no clinician have read any line (T31, D304 (7)). Nothing in this file says "medically reviewed" or "approved". Until both reviews have a date on this line the file is a draft.

The English listing is [`listing.md`](listing.md), the German one [`listing-de.md`](listing-de.md), the other new ones [`listing-es.md`](listing-es.md), [`listing-pt-BR.md`](listing-pt-BR.md) and [`listing-fr.md`](listing-fr.md).

Sources of the wording: the app's own Spanish strings (`values-es`) and the glossary in `migrely-work/l10n-150/medical-glossary.md`: "tú", "informe para tu médico" (never "informe médico"), "no es un dispositivo médico (producto sanitario)" (never "producto sanitario" alone), "analgésico simple", "triptanes", "cefalea por uso excesivo de medicación", "Compra única" and "Se queda contigo" (never "de por vida"), never "ataque". The name, the short description and the keyword choice come from `marketing/research/2026-12-02-es-pt-fr-keyword-research.md` (private, not in this repo) and
`medical-reviewer`'s store wording of 2026-12-02 (the "Store listing and site words" table in the glossary). The structure and every fact are those of `listing.md` and `listing-de.md`; nothing is added that the
English listing does not say. Backup and permission sentences are the app's own (Spanish `settings_privacy_*`) with the English listing's limits, so they match `docs/release/privacy-policy.md` in substance (BACKUP_RULE: on Android 9 and later the copy is only end-to-end encrypted and needs a screen lock; on Android 8 it may not be).
The PDF report, the CSV and the privacy policy stay in English (D195 (4), (5)), so this listing says so outright and never calls the PDF Spanish.

## App details

| Field | Value |
|---|---|
| Play locale | es-419 |
| App name (≤ 30) | Migrely: Registro de migrañas (29) |
| Short description (≤ 80) | Diario privado de migraña y cefalea. Anota desencadenantes y analgésicos. (73) |
| Full description (≤ 4000) | 3968 characters, below |
| Voice | "tú", as the app (design D1, `ux-designer` 2026-12-02) |
| Name choice | Draft name of design D10 (lead decision 2026-12-02), from the keyword research. "Diario" is never the first word after the colon, because a similarly named competitor's titles start that way. The register search of 2026-12-03 (task 8.0) found no blocking hit for this exact name; it is not a clearance, and the brand question against that similarly named app stays with a lawyer. Alternative with the best search evidence and the highest name collision: "Migrely: Diario de migraña" (26); only `legal-finance-analyst` can release it. |
| Contact email, website, privacy policy URL | as in `listing.md`. The policy page is English only, which the app also says |
| Locale entry | Play lists es-419, es-ES and es-US as separate codes. Enter this text under es-419 first, then paste the same text under es-ES and es-US (the research could not find whether Play falls back from es-419; the owner checks in Console, and if it does not, pasting is minutes of work, no new translation). The screenshots and the feature graphic are the same for all three. |
| Graphics | `store/es/` (see Graphics) |

## Full description (≤ 4000)

```text
Migrely es un diario de migraña privado y un registro de dolores de cabeza para Android. Anota una migraña en tres toques, incluso en una habitación oscura, mira cada mes dibujado como un cielo nocturno y lleva un informe claro a tu médico.

Anota una migraña en segundos
• “Empezó la migraña” con un toque, en la app o manteniendo pulsado su icono
• Nivel de dolor, dónde duele, síntomas como aura, náuseas o sensibilidad a la luz, posibles desencadenantes y notas, todo opcional
• La pantalla de la migraña en curso se mantiene oscura y sencilla, y lleva la cuenta del tiempo hasta que anotas el final
• Añade una migraña pasada, edita cualquier registro y deshaz un borrado

Mira tus meses
• Un calendario de migrañas en el que cada día es un pequeño cielo, dibujado solo con lo que anotaste
• Días con migraña, migrañas, días con medicación para las crisis y días sin dolor de cada mes
• Marca los días de menstruación y los días sin dolor, para que tu registro muestre el panorama completo

Atiende tu medicación
• Anota lo que tomaste y, más tarde, si te ayudó
• Un aviso suave cuando los analgésicos simples o los triptanes llegan al número de días al mes que se asocia con la cefalea por uso excesivo de medicación, para hablarlo con tu médico
• Recordatorios opcionales: uno para anotar tu día y otro para preguntar si un medicamento te ayudó

Para tu médico (Premium)
• Un informe en PDF con un resumen, un calendario y cada migraña y cada medicamento, para enseñárselo a tu médico
• El informe en PDF, la hoja de cálculo (CSV) y la política de privacidad están en inglés. La app está disponible en español, inglés, alemán, portugués y francés

Estadísticas (Premium)
• Desencadenantes anotados a menudo con tus migrañas, cuándo llegan, cómo valoraste tus medicamentos, los días cercanos a tu menstruación y los últimos 12 meses de un vistazo

Migrely Premium
• Premium añade el informe para tu médico y Estadísticas, todo a través de Google Play: anual (7 días de prueba gratis para suscriptores nuevos; después se cobra), mensual o compra única. Las suscripciones se renuevan automáticamente y puedes cancelarlas en Google Play cuando quieras
• Anotar, historial, medicamentos, recordatorios, copia de seguridad, exportación y cada aviso de seguridad siguen siendo gratis.

Privado y comprobable
• Migrely no tiene permiso de acceso a internet. En Android 13 y versiones posteriores puedes comprobarlo tú: en la información de la app, en “Todos los permisos”, no aparece el acceso completo a la red. Premium se compra a través de Google Play, que se conecta a internet para la compra. No hay cuenta ni anuncios, y Migrely no incluye código propio de analítica ni de seguimiento
• Tus registros se quedan en tu teléfono. Si la copia de seguridad propia de Android está activada, también puede copiarlos en tu cuenta de Google. En Android 9 y versiones posteriores, solo lo hace cuando puede cifrar la copia de extremo a extremo, para lo que se necesita un bloqueo de pantalla. En Android 8, Migrely no puede exigirlo, así que puede que la copia no esté cifrada de extremo a extremo
• Exporta una copia de seguridad o una hoja de cálculo, o borra todo cuando quieras. Un archivo que exportas va adonde lo envíes

Cómodo para la vista
• Oscuro por defecto, con un tema claro, y siempre oscuro durante una migraña
• Admite texto grande, TalkBack y teclados

La seguridad primero
• Las señales de alarma, con cuándo llamar al número local de emergencias y cuándo buscar atención médica urgente, están siempre a mano en Configuración, en “Señales de alarma”

Migrely es un diario. No es un dispositivo médico (producto sanitario) y no diagnostica, trata, cura ni previene ninguna enfermedad. Habla con un médico u otro profesional de la salud sobre tus dolores de cabeza, y antes de empezar, dejar o cambiar un medicamento. Si un dolor de cabeza viene con alguno de los signos de emergencia de la página “Señales de alarma”, llama al número local de emergencias.
```

The text is 3968 characters (counted 2026-12-03 with Python `len()` on the NFC string; the text is all in the Basic Multilingual Plane, so Play's count is the same). Paste it as it is: each paragraph is one line,
because Play keeps line breaks.

## Character counts

| Field | Count | Limit |
|---|---|---|
| Name | 29 | 30 |
| Short description | 73 | 80 |
| Full description | 3968 | 4000 |
| Premium benefits 1 to 4 | 35, 37, 40, 34 | 40 each |
| Lifetime product name, description | 29, 56 | no limit found (as German) |
| Feature graphic text | 38 (tagline) | no rule beyond "no price, no claim" |

## Keywords

Play publishes no search volumes. The choice rests on Google's web autocomplete and the Play search page for the same words, both read on 2026-12-02 (private notes:
`marketing/research/2026-12-02-es-pt-fr-keyword-research.md`; every term is marked E (seen) or I (inferred) there). No native speaker has checked the terms. Each phrase appears once or twice.

| Phrase | Where it is | Times |
|---|---|---|
| registro de migrañas | name | 1 |
| diario de migraña | short description ("Diario privado de migraña"), first sentence ("diario de migraña privado") | 2 |
| registro de dolores de cabeza | first sentence ("registro de dolores de cabeza") | 1 |
| calendario de migrañas | "Un calendario de migrañas" in "Mira tus meses" | 1 |
| desencadenantes | short description, description | few |
| analgésicos | short description; "analgésicos simples" in the description | few |
| informe para tu médico | description, Premium bullets | few |
| cefalea | short description; "cefalea por uso excesivo de medicación" | 2 |

Left out on purpose: "gratis" as a keyword, "mejor", "relief", "alivio", "jaqueca", "clima", "presión barométrica", "crónica", "migraña menstrual" (the app records period days, it does not diagnose), "informe médico". "gratis" appears twice in the full description as a fact (the 7-day trial, and what stays free), never in the name or the short description, as in the English and German listings. "nuevos" appears once ("suscriptores nuevos", as "new subscribers" in the English listing). No competitor is named anywhere.

## Premium products, Spanish (Play Console, Monetize with Play)

Same limits as `play-products.md` ("German names"): a subscription name up to 55 characters, up to four benefits of up to 40 characters. Benefit 1 names the English PDF, as the German one does. IDs, base plans and prices do not change.

| Field | Spanish |
|---|---|
| Subscription `migrely_premium`, name (≤ 55) | Migrely Premium (15) |
| Benefit 1 (≤ 40) | Informe PDF para tu médico (inglés) (35) |
| Benefit 2 (≤ 40) | Desencadenantes anotados con migrañas (37) |
| Benefit 3 (≤ 40) | Horarios y tu valoración de medicamentos (40) |
| Benefit 4 (≤ 40) | Los últimos 12 meses de un vistazo (34) |
| One-time `migrely_lifetime`, name | Migrely Premium, compra única (29) |
| One-time `migrely_lifetime`, description | Premium se queda contigo. Un solo pago. Nada se renueva. (56) |

The one-time words are the app's own (`subscription_plan_lifetime`, `subscription_status_lifetime_summary`, `subscription_terms_once`, `subscription_success_lifetime_text` in `values-es`), which `legal-finance-analyst` chose over the "lifetime" words
(binding: never "de por vida").

## Graphics (task 8.2)

Seven phone screenshots 1080×1920 (file numbers 01, 02, 04 to 08: the number 03, the doctor-report screen, is left out on purpose, see below) and one feature graphic 1024×500, in `store/es/`, made with the de-DE method: raw captures of a debug build of develop 9dc6cac4 on the marketing emulator
(`Migrely_GTM_API_36`, phone language es-419 through Android's per-app language, demo data only, device date 2026-10-25 as the English and German sets), composed by `store-art/compose.py` (unchanged, imported) with the captions below.
Upload in file-name order; the first three show in search (01 logging, 02 the month as a sky, 04 what is logged together). Tablet slots take the same seven files, as in the English set. No price, no trial, no rating and no "free" in any image.
The demo data is a made-up diary (medication names from the glossary, one sample note in Spanish, no real person). The doctor-report screen (03) is not in the set (lead decision 2026-12-03): it quotes the report's English credit line ("Made with Migrely ..."), the app's own string, and the rule is no English text in any screenshot. The report is named in the description and the product benefits. Slide 04 shows the trigger row the app calls weather ("Clima"); it is a count of what was logged, as in the approved German set, and the listing text never says weather.

| File | Headline (chars) | Subline (chars) |
|---|---|---|
| 01-log | Anota una migraña en segundos (29) | Incluso en una habitación oscura. Migrely lleva la cuenta del tiempo hasta que anotas el final. (95) |
| 02-sky | Cada mes, como un cielo nocturno (32) | Cada día muestra lo que anotaste. (33) |
| 04-insights | Mira lo que se anota con tus migrañas (37) | Desencadenantes, horarios y tu valoración de los medicamentos, a partir de tus propios registros. (97) |
| 05-helped | Valora tus medicamentos (23) | Más tarde, indica en un momento si te ayudaron. (47) |
| 06-private | Privado por diseño (18) | Sin permiso de acceso a internet, sin cuenta, sin anuncios. Exporta o borra tus datos cuando quieras. (101) |
| 07-history | Todo tu historial de un vistazo (31) | Cada día de migraña, mes a mes, con un resumen. (47) |
| 08-eyes | Cómodo para la vista (20) | Oscuro por defecto, claro si quieres, y siempre oscuro durante una migraña. (75) |

Feature graphic `feature-graphic-1024x500.png`: the icon glyph, "Migrely" and the tagline "Diario privado de migraña para Android" (38 characters; no price, no claim, no "free"), the English layout with a two-line tagline.
`medical-reviewer` and `legal-finance-analyst` read every caption and the in-frame text before anything is uploaded. Frame text is the app's own Spanish strings; an OCR pass (tesseract `eng` on all seven) found no English function word, and the same pass on the English set finds them (negative control).

## Release notes

Not part of this file. The 1.5.0 block for this language belongs in `whats-new.md` when the release notes are written.

## Checks before it goes in

- Every sentence of the description, the products and the captions has a verdict from `medical-reviewer` (health words) and `legal-finance-analyst` (permission, backup, subscription, one-time and name lines). Status: **PENDING**.
- No emoji, no ALL CAPS beyond PDF, CSV and the brand "Premium"/"TalkBack", none of "free", "best", "#1", "top", "new" (the Spanish equivalents are scanned in `migrely-work/l10n-150/listings/build_md.py`; the only hits are the trial and "what stays free" facts and "new subscribers", listed above), no competitor, no testimonial.
- The disclaimer is in the last paragraph of the description: not a medical device, does not diagnose, treat, cure or prevent; see a healthcare professional; the emergency line.
- A native Spanish speaker and a clinician have not read it (the same open limits as the app: T31 and no native linguist).
