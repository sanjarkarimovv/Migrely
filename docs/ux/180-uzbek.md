# 1.8.0: Uzbek copy rules, UI glossary and the onboarding Language row (ux-designer decisions)

Change `add-uzbek-localization` (T98, BRD D312, EC-L10N-63 to EC-L10N-87), task 1.1; design D5 (voice and copy) and
D8 (onboarding row). Base `feature/add-uzbek-localization` a7d3b950. Date 2026-12-07. Author `ux-designer`. No device
was used.

Read: the change's proposal, design and specs; BRD D312 and EC-L10N-63 to 87; `170-language.md`,
`170-pdf-strings.md`; the es/pt/fr copy decisions (`migrely-work/l10n-150/ux-voice.md`, `ux-copy-choices.md`); the 840
translatable English entries in `app` and the 11 feature `ui` modules; the gate
(`app/src/test/java/com/migrely/app/l10n/LocalizationCompletenessTest.kt`) and `app/src/test/resources/l10n/uz/`;
`reports/Lotin alifbosi islohoti 2026.md` (alphabet research).

**Fixed before this file (team-lead, 2026-12-07; not reopened here):** the alphabet of Law OʻRQ-1184. Letters Ö ö Ğ ğ
Ş ş Ç ç, precomposed (NFC); tutuq ’ (U+2019); "ng" stays two letters; the picker name is "Özbekça". Every Uzbek
example in this file is written in those letters.

**Who decides what:** this file is binding for voice, punctuation, UI words and layout. Health and safety words belong
to `medical-reviewer` (task 1.2) and subscription, privacy and device-status words to `legal-finance-analyst` (task
1.3). Rows marked "pending medical" or "pending legal" carry my candidate only; their glossaries win.

Two people guide every choice here:
- A woman of 52 in Samarkand, mid-attack, phone at the lowest brightness, reading Uzbek she learned in the 1995
  alphabet. She needs short words she recognises at once and nothing that sounds like an alarm.
- A man of 30 in Tashkent whose phone is in Russian. He installed Migrely from an Uzbek ad and sees English. He must
  find the language choice before he answers anything.

---

## 1. Voice: "siz"

**Decision U1: the polite "siz" everywhere. Sentences use the polite imperative "-ing/-ng" and the possessive
"-ingiz" only where it carries meaning. Buttons and menu items are action nouns ("Saqlaş", "Bekor qiliş"). Product
manager's recommendation, kept.**

Reasons:
- **Android's own Uzbek does exactly this** (SDK android-36 `values-uz/strings.xml`): "Bekor qilish", "Saqlash",
  "Yopish", "Davom etish" on buttons, "-ing" imperatives in running text. A person meets the same voice in Migrely as
  in the phone's own dialogs, so nothing needs to be learned.
- **"sen" reads as talking down or as a lifestyle brand.** In Uzbek it is the form for children, close friends and
  younger family. A diary that sits next to warning signs and a doctor report speaks to an adult. Banks, government
  services and Uzbek health pages use "siz".
- **Uzbek has no grammatical gender**, so the gender rule of the other languages costs nothing here. Never add a word
  that names the user's sex or age.

Rules for the writer of task 3.4:
1. **Buttons, menu items, row titles that act, and TalkBack click labels:** an action noun in "-ş" (old "-sh"), no
   pronoun: "Saqlaş", "Qöşiş", "Öçiriş", "Ulaşiş".
2. **Running text that asks the person to act:** the polite imperative: "Kunni tanlang", "Qayta urinib köring",
   "Google Play orqali bekor qiling". Never the bare "-" imperative ("tanla") and never "-gin".
3. **"-ingiz" (your) only where English "your" changes the meaning** ("Kuningizga ta’siri", "Şifokoringiz"). Drop it
   where the screen already says whose ("Dorilar", not "Dorilaringiz", inside "My medications"). Each dropped
   "-ingiz" shortens a word by 4 to 5 letters (section 5).
4. **Questions** end in "?" and are plain: "Bugun qanday ötdi?", "Qaçon tugadi?". No "-mi?" stacked on a long verb
   when a short question word exists.
5. **Calm and adult, as in every other language:** no exclamation mark (the character set has none, so the gate
   rejects it), no "Diqqat", no "xavfli", no "dahşat", no diminutives, no slang, no emoji, no cheering. "Thank you"
   is "Rahmat."
6. **No outcome promises:** never "albatta", "kafolat", "davolaydi", "yaxşilanadi"; never "eng yaxşi" or "№1".
7. **Safety texts keep their meaning word for word** (medical's glossary decides the words). The voice rules never
   shorten or soften a safety sentence.
8. **Brands and suffixes:** a one-word brand read as written takes the suffix directly, with no mark: "Migrelyni",
   "Migrelyda", "Androidning". "Google Play" takes a postposition instead of a suffix: "Google Play orqali", "Google
   Play ilovasida". Prefer a form with no suffix where one exists ("Migrely haqida"). Never "Play’da" or "Migrely’ni":
   ’ is a letter here, the tutuq, and giving it a second role as a suffix mark makes it harder to read (the same reason
   as U2). Never "Migrely-ni" (the gate joins hyphenated parts into one word). This replaces the "Play’da" and
   "Android’ning" forms in legal's drafts (`reports/2026-12-07-uzbek-legal-terms.md` section 3); the legal facts stay
   word for word, and legal re-reads the changed lines in step 4 of section 8.
9. **Screen names in running text keep their capital**, as English does: "Sozlamalarda", "Statistika".
10. **The paywall is Uzbek in every state** (loading, offer, pending, unavailable, unreachable, success, trial banner).
   Google Play's policy names "subscription pricing and terms that are incompletely localized" as a violation (legal
   report section 3). Only Google's own purchase sheet stays in Google's words and letters; the app adds nothing to it.
11. **Privacy sentences say only what is true:** never a bare "your data never leaves your phone". The base sentence is
   "Yozuvlaringiz şu telefonda saqlanadi." and it is always followed by the Android backup and export exceptions, as
   the English does (legal report section 4). "Heç qaçon" (never) is used only for what is true without exception: the
   app itself cannot send anything over the internet.

---

## 2. Quotation marks, apostrophe and other punctuation

**Decision U2: Uzbek quotes with « » (U+00AB, U+00BB), no space inside: «Bugun qanday ötdi?». A quote inside a quote
uses “ ” (U+201C, U+201D) and should be rewritten away. No other quotation marks.**

Reasons:
- **It keeps the quote apart from the tutuq.** The tutuq is ’ (U+2019), the same character as the English closing
  single quote, and Uzbek has many words with it ("ma’lumot", "ta’sir"). With « » a quote mark can never be read as
  part of a word, and a tired eye never meets ’ in two roles. With “ ”, a nested quote would need ‘ ’, and ‘ (U+2018)
  is banned between letters (EC-L10N-66).
- **It is the mark Uzbek readers know from print and law:** books, newspapers and official texts write «…».
  Android's own Uzbek uses “ ” 39 times, but only around developer words such as “camera” in permission texts (SDK
  android-36, counted 2026-12-07); its user-facing sentences hold no quoted words.
- **Both brand fonts draw it:** fontTools 4.60.2 `getBestCmap()` on `designsystem/src/main/res/font/figtree.ttf` and
  `fraunces.ttf`, run 2026-12-07: U+00AB and U+00BB present in both, and also U+201C, U+201D, U+2019 and U+00A0. The
  PDF's `Typeface.DEFAULT` is checked by `ReportPdfGlyphsTest` (EC-L10N-74).

**Gate change for task 3.4:** add `«` and `»` to `app/src/test/resources/l10n/uz/characters.txt`. Do not add “ ”
until a value needs it (none should).

Other punctuation in Uzbek values:
- **Tutuq ’ (U+2019) only between two letters**, never at a word's start or end and never as a quote. Never ʼ U+02BC
  (Figtree lacks it), ʻ U+02BB, ‘ U+2018, ' U+0027 or the backtick (gate check 11).
- **No exclamation mark and no ellipsis** (neither is in the set; the English has neither either).
- **U+00A0 is the only no-break space** (between a number and its unit, section 3). No U+202F, U+2009, U+2007, U+2011,
  U+00AD or zero-width character (the fonts lack the first ones; the gate bans the last ones).
- **Hyphen U+002D**, for ordinals and dates ("1-qadam", "7-dekabr") and for words the dictionary hyphenates
  ("kun-tun"). En dash "–" for ranges, as English: "%1$s – %2$s", "00–06". Em dash "—" where English has it.
- **Middle dot "·" and slash "/"** stay where English has them ("Premium · yillik", "%1$d/10", "%1$s/yil").
- **A colon introduces a placeholder** when the sentence would otherwise glue a suffix to it (section 3, rule P1).

---

## 3. Units, numbers, dates and placeholders as they appear in copy

**Decision U3: numbers, dates and times always come from the locale through placeholders; the copy never types
them. The copy writes the units below, with U+00A0 between the number and the unit.**

| Meaning | Uzbek in copy | Example (⍽ = U+00A0) | English source keys |
|---|---|---|---|
| minutes | daq. | "15⍽daq.", "%1$d⍽daq." | `elapsed_minutes`, `duration_minutes`, `pdf_minutes`, `move_start_15`, `move_start_30` |
| hours | soat | "1⍽soat", "%1$d⍽soat %2$d⍽daq." | `elapsed_hours_minutes`, `duration_hours_minutes`, `pdf_hours_minutes`, `move_start_60`, `move_start_120` |
| days | kun | "%1$d⍽kun %2$d⍽soat", "15⍽kun" | `elapsed_days_hours`, `duration_days_hours`, every "%d days" plural |
| milligrams | mg | "400⍽mg" | `edit_dose_hint` |
| per year, per month | /yil, /oy | "%1$s/yil", "%1$s/oy" | `subscription_price_*` (pending legal) |
| percent | % with no space | "%d%%" → "25%" | `insights_percent*` |
| pain score | /10 | "%1$d/10" | as English |

- "daq." and "soat" are the short units of CLDR Uzbek; "s." for hours is rejected (also reads as "sana"). "kun" is
  never shortened.
- **Gate change for task 3.4:** `LANGUAGE_UNITS` gets `"uz" to """daq\.|soat\b|kun\b"""` so "15 kun" with a plain
  space fails. This also keeps "15⍽kun" in the overuse and frequency copy on one line at 200%, which is where a
  broken line would hurt most.
- **Decimals and grouping come from the locale:** "2,5" and "1⍽234" (JDK CLDR uz, checked 2026-12-07: `1 234,5`
  with U+00A0). Percent "25%" has no space in CLDR uz, so "%d%%", "<%d%%" and ">%d%%" equal English. The gate exempts
  values with no word, so they need no entry in `same-as-english.txt`.
- **Plurals:** "one" and "other" only (D312 (5)); the noun stays singular after a number, so both forms are usually
  the same text: "one: %d⍽kun · other: %d⍽kun". Both forms are written, and "one" keeps its `%d` (it shows only for 1,
  but never write "bir" in its place).
- **Counting "x of y":** "%2$d tadan %1$d" ("10 tadan 3"). Ordinals: digit, hyphen, noun: "%1$d-qadam", "%1$d-sahifa".
  "Step 1 of 4" is "%1$d-qadam, jami %2$d"; "Page 1 of 3" is "%1$d-sahifa, jami %2$d".
- **Dates as the locale gives them:** "7-dekabr"; month and weekday names lower case inside a line ("payşanba,
  7-dekabr" after the converter), capitalised only at the start of a line by `capitalizeStart` ("Payşanba,
  7-dekabr"). The date never breaks after its hyphen (design D4). A medium date reads like "7-dek, 2026" (JDK CLDR;
  Android's ICU is checked in the walk).
- **Time:** 12 or 24 hours from the phone (D117); Uzbekistan mostly uses 24 hours. The copy never writes "AM/PM" or
  "soat 14:00"; the time comes whole from the placeholder. The time-of-day bands stay "00–06" and so on.
- **Weekday names that are our own strings** (`insights_monday` and so on) use the new letters, capitalised because
  each stands alone as a label: Duşanba, Seşanba, Çorşanba, Payşanba, Juma, Şanba, Yakşanba. Inside a sentence they are
  lower case: "Köpinça duşanba kunlari: %1$d / %2$d" is wrong; write "Köpinça duşanba kunlari: %2$d tadan %1$d".

**Placeholders and suffixes (P1, binding):** Uzbek joins case endings to the word before them. A placeholder can be a
typed medication name, a date that ends in a digit ("7-dek, 2026") or a duration ("15 daq."), so **no suffix is ever
glued to a placeholder**. Use one of these instead:
- the placeholder as the subject (nominative): "%1$s qançalik yordam berdi?", "%1$s allaqaçon bor.";
- the placeholder after a colon: "Olib taşlaş: %1$s", "Keyingi qabul: %1$s", "Sönggi qabuldan beri: %1$s";
- a postposition that takes the bare form: "uçun", "bilan", "haqida", "kabi", "orqali".
Never "%1$sni", "%1$sdan", "%1$s-ga" or "%1$s’da". The 3.4 self-check scans for a letter right after a placeholder.

---

## 4. UI glossary

**Decision U4: one Uzbek form per recurring term, used in every screen, notification, content description and the
PDF.** Columns: the English term, the Uzbek form, where it appears, and the status. "final" = ux decides; "pending
medical" or "pending legal" = my candidate, the owner's glossary decides, and the decided form then replaces mine in
every key. A changed word is changed everywhere, never in one key only.

### 4.1 Places and screens

| English | Uzbek | Where | Status |
|---|---|---|---|
| Settings | Sozlamalar | top bar, home icon label, running text | final (Android's word) |
| History | Tarix | top bar, links | final |
| Insights | Statistika | top bar, paywall, running text | final; as es/pt/fr "Statistics", because "tahlil" also means a lab test |
| Doctor report | Şifokor uçun hisobot | top bar, history link, paywall | medical row 23 |
| Your data | Ma’lumotlar | Settings row, top bar | final; "Ma’lumotlaringiz" is 16 letters, over the top-bar budget (section 5) |
| Your diary (section) | Kundalik | Settings section | final |
| Reminders | Eslatmalar | top bar, Settings row | final |
| My medications | Dorilarim | top bar | final |
| Look (section) | Köriniş | Settings section | final |
| Help (section) | Yordam | Settings section | final |
| Privacy and about | Maxfiylik va ilova haqida | Settings section | final |
| Share and rate | Ulaşiş va baholaş | Settings section | final |
| About Migrely | Migrely haqida | Settings row, top bar | final |
| Privacy | Maxfiylik | Settings row, top bar | final |
| Privacy policy | Maxfiylik siyosati | link, click label | final; legal reads the sentence around it |
| Open-source licences | Oçiq kodli litsenziyalar | Settings row, top bar | final (Android's term in new letters) |
| Version | Versiya | Settings row | final |
| Warning signs | Ogohlantiriş belgilari | Settings row, top bar, About | final ux form within 13 letters; medical confirms (4.7) |

### 4.2 Actions (buttons, menu items, click labels)

| English | Uzbek | Status |
|---|---|---|
| Save | Saqlaş | final |
| Cancel (a dialog) | Bekor qiliş | final |
| Undo | Qaytariş | final; never "Bekor qiliş", so Undo and Cancel never look alike |
| Done | Tayyor | final |
| OK (pickers) | OK | final; Android's own Uzbek button; on `same-as-english.txt` |
| Next | Keyingi | final |
| Back | Orqaga | final |
| Close / Dismiss | Yopiş | final; the content description names what closes ("Eslatmani yopiş") |
| Add | Qöşiş | final |
| Delete (data, a migraine) | Öçiriş | final; destructive only |
| Remove (from a list, a pain level, a visit) | Olib taşlaş | final; never "Öçiriş", as es Quitar against Borrar |
| Edit | Tahrirlaş | final |
| Share | Ulaşiş | final |
| Export | Eksport qiliş | final |
| Import | Import qiliş | final |
| Restore (a copy) | Tiklaş | final |
| Replace | Almaştiriş | final |
| Merge | Birlaştiriş | final |
| Try again | Qayta uriniş (button); "Qayta urinib köring." (sentence) | final |
| Skip | Ötkazib yuboriş | final; ux flag: the onboarding header at 200% (section 5.4) |
| Continue | Davom etiş | final |
| Manage | Boşqariş | final |
| Change | Özgartiriş | final |
| Turn on | Yoqiş | final |
| Not now | Hozir emas | final |
| Got it | Tuşunarli | final |
| Open settings | Sozlamalarni oçiş | final |
| Pick a day | Kunni tanlang | final (prompt, not a button) |
| Log (a migraine, a medication) | yozib qöyiş; done: "yozildi"; not done: "yozilmagan" | final; one verb family for the diary ("yozuv" = entry) |

### 4.3 Status and messages

| English | Uzbek | Status |
|---|---|---|
| Saved. | Saqlandi. | final |
| Undone. | Qaytarildi. | final |
| This can no longer be undone. | Endi buni qaytarib bölmaydi. | final |
| Something went wrong. Please try again. | Xatolik yuz berdi. Qayta urinib köring. | final; Android's phrase, so it reads as familiar, not as blame |
| Couldn't save. Your phone's storage is full. | Saqlanmadi. Telefon xotirasi tölgan. | final |
| Not recorded / Not logged | Yozilmagan | final |
| Not set | Belgilanmagan | final |
| In progress | Davom etmoqda | final |
| … works offline | … internetsiz ham işlaydi | final; "internetsiz" is plainer than "oflayn" |
| You're offline. | Internet yöq. | final |

### 4.4 Diary objects and time

| English | Uzbek | Status |
|---|---|---|
| diary | kundalik | final |
| entry / entries | yozuv / yozuvlar | final |
| note / notes | izoh / izohlar | final |
| marked day | belgilangan kun | final |
| reminder / daily reminder | eslatma / kunlik eslatma | final |
| notifications | bildirişnomalar | final; 15 letters, see section 5 |
| backup (file) | zaxira nusxa; the file: zaxira fayli | final |
| copy (automatic) | nusxa | final |
| file / spreadsheet | fayl / jadval | final |
| phone / storage | telefon / xotira | final |
| Android's own backup | Android zaxirasi | final; legal reads the privacy sentences |
| Google account | Google hisobi | final (Android's term) |
| today / yesterday / now | bugun / keça / hozir | final |
| day / week / month / year | kun / hafta / oy / yil | final |
| date / time | sana / vaqt | final |
| start / end (nouns) | boşlaniş / tugaş | final |
| started / ended | boşlandi / tugadi | final |
| duration | davomiyligi | final |
| all day | kun böyi | final |
| last 30 days / last 12 months | sönggi 30⍽kun / sönggi 12 oy | final |
| so far | hozirça | final |
| night / morning / afternoon / evening | tun / ertalab / kunduzi / keçqurun | final |
| visit (doctor) | qabul; next visit: keyingi qabul | final in the app; never on the lock screen (medical row 44: "Taşrifingiz") |
| the home sky: calm, clear, hazy, cloudy, storm, rain | tinç, oçiq, tumanli, bulutli, böron, yomğir | final; a weather image, not a health word |

### 4.5 Look and language

| English | Uzbek | Status |
|---|---|---|
| Theme | Mavzu | final (Android) |
| Dark / Light | Qoronği / Yoruğ | final |
| Match the phone (theme and language) | Telefondagidek | final; one word, 14 letters, wraps whole in the dialog |
| Language | Til | final; Settings row, dialog title and the new onboarding row |
| Özbekça | Özbekça | fixed by the lead; `LocaleSpan` uz |
| PDF language | PDF tili | final |

### 4.6 Premium and purchase (legal's forms, `reports/2026-12-07-uzbek-legal-terms.md` section 3; legal re-reads 3.4)

| English | Uzbek |
|---|---|
| Premium | Premium (same as English) |
| Free (the tier) | Bepul |
| Free trial / trial | Bepul sinov muddati / sinov muddati |
| Start free trial | Bepul sinovni boşlaş |
| Subscription / Subscribe | Obuna / Obuna böliş |
| Plan / Choose a plan | Tarif / Tarifni tanlang |
| Yearly / Monthly | Yillik / Oylik |
| Lifetime (plan label) | Bir martalik xarid; never "umrbod", "abadiy", "mangu" or any duration (legal) |
| Yours to keep / Premium is yours to keep | Sizda qoladi / Premium sizda qoladi (legal) |
| One payment / Buy once | Bir martalik tölov / Bir marta sotib oliş |
| Renews automatically | Avtomatik uzaytiriladi (legal: "yangilanadi" reads as an app update) |
| Cancel (a subscription) | Bekor qiliş; the sentence names the place with "Google Play orqali" (rule U1.8), e.g. "Istalgan vaqt Google Play orqali bekor qilişingiz mumkin." |
| You won't be charged | Pul yeçilmaydi |
| Restore purchases | Xaridlarni tiklaş |
| Payment pending | Tölov kutilmoqda |
| Not available in your region | Mintaqangizda hali mavjud emas |
| Premium · lifetime (status) | Premium · bir martalik xarid |

The whole paywall is Uzbek in every state (rule U1.10).

### 4.6a Privacy (legal's base sentence, rule U1.11)

| English | Uzbek |
|---|---|
| Your entries stay on this phone. | Yozuvlaringiz şu telefonda saqlanadi. Always followed by the backup and export exceptions |
| Data never leaves your phone | Never shipped alone (legal) |
| Migrely has no internet permission | Migrely ilovasida internet ruxsati yöq ("ruxsat" here is the Android permission; it is banned only in overuse copy) |

### 4.7 Health words (medical's glossary, binding)

Source: `migrely-work/l10n-180/medical-glossary.md` (medical-reviewer, 2026-12-07, PASS as a basis; 46 rows and
decisions (a) to (c)). It decides terms and meanings; every health key still needs its own PASS in 3.4. Spelling in the
new letters is ux's: four of medical's working forms still hold the 1995 "sh"/"ch" and are corrected here (last
table). Not medically reviewed by a clinician (T31).

| English | Uzbek | Rule (medical row) |
|---|---|---|
| migraine | migren | (1) |
| migraine attack | migren xuruji; "xuruj" alone only off the safety screens | always "migren xuruji" in full on the warning-signs page, the safety card and the urgent list; never "tutqanoq", never "hujum" (2) |
| seizure or fit (warning sign) | Tutqanoq tutişi yoki talvasa | never bare "xuruj", never "epilepsiya" (3) |
| headache | boş oğriği | (4) |
| aura / aura symptoms | aura / aura simptomlari | "bir martada 1⍽soatdan uzoq" keeps "at a time" (5) |
| trigger / Possible triggers | qözğatuvçi omil, omillar / Ehtimoliy qözğatuvçi omillar | never bare "qözğatuvçi" (it means pathogen); Insights rows say "…bilan birga yozilgan", never "sabab", "boğliq" (6) |
| pain level; Mild / Moderate / Severe | oğriq darajasi; Yengil / Örtaça / Kuçli | never "Oğir" (7) |
| sudden, extremely bad pain | Tösatdan boşlangan juda kuçli oğriq | the card holds the list item word for word (8) |
| medication | dori | (9) |
| attack medication / kind "For an attack" | xuruj dorisi / Xuruj uçun | never "migrenga qarşi", never "yengillaştiruvçi" (10) |
| preventive (kind) | UI "Oldini oliş uçun"; PDF "Profilaktik" | never "oldini oluvçi" (11) |
| simple painkiller | oddiy oğriq qoldiruvçi | one term everywhere, the overuse title too (12) |
| examples | Ibuprofen, paratsetamol, aspirin | (12a) |
| triptan | triptan, triptanlar; examples as English | on `same-as-english.txt` (13) |
| combination or other | **Aralaş yoki boşqa** (ux); examples "Aralaş tabletkalar, boşqa retseptli dorilar" | ux shortens medical's "Kombinatsiyalangan yoki boşqa": "Kombinatsiyalangan" is 18 letters, over the gate's 16, in a list row and the indicator; medical confirms in the key PASS (14) |
| 15 or more migraine days / N or more | 15 va undan köp migrenli kun / N va undan köp | never "surunkali", "ortiq", "ziyod" (16, c1) |
| Warning signs (page title, row) | **Ogohlantiriş belgilari** (ux) | medical's row 17 form "Ogohlantiruvçi" is 14 letters, over the 13-letter top-bar budget (section 5.2); "ogohlantiriş belgilari" is medical's own source wording (Uzbek Wikipedia, row 17); medical confirms in the key PASS |
| symptom / Symptoms | simptom / Simptomlar | "belgilar" stays for the warning page only (18) |
| emergency number | tez yordam raqami; "… tez yordam raqamiga qönğiroq qiling" | no digits, no "mahalliy", never "favqulodda"; card and page identical (19, decision a) |
| get urgent medical advice | Keçiktirmay şifokor maslahatini oling | never "tez yordam", "shoshilinch", "darhol", "zudlik bilan" (20) |
| Don't drive yourself to hospital | Kasalxonaga özingiz maşina haydab bormang. | then the call sentence (21) |
| doctor / doctor report | şifokor / Şifokor uçun hisobot | never "tibbiy hisobot", "xulosa", "ma’lumotnoma" (22, 23) |
| nausea / vomiting / dizziness / neck pain | Köngil aynişi / Qusiş / Boş aylanişi / Böyin oğriği | (24, 26, 27) |
| sensitivity to light / sound / smell | Yoruğlikka / Tovuşga / Hidga sezgirlik | one word for all three (25) |
| stiff neck (warning sign only) | böyin qotişi | (28) |
| drowsy or confused | Uyquçanlik yoki es-huş çalkaşligi | (31) |
| head injury in the last 3 months | Oxirgi 3 oy içida boş jarohati | (35) |
| pregnant or just had a baby | homilador bölsangiz yoki yaqinda tuqqan bölsangiz | (36) |
| period (menstruation) / period (dates) | hayz / Sanalar, şu sanalar | never "oy köriş", never bare "davr" (37, 37a) |
| too little / too much sleep; dehydration | Uyqu yetişmasligi / Ortiqça uyqu; Suvsizlaniş | (38, 39) |
| not a diagnosis; patient-entered data | Taşxis emas; Bemor kiritgan ma’lumotlar | (40) |
| not a medical device | tibbiy jihoz emas | legal's statutory term, final (lead note, row 41) |
| Did it help? and answers | Yordam berdimi? Yordam bermadi / Biroz / Ancha / Butunlay; "… yordam berdi" | same words in Insights and the PDF; never "yengillatdi", "foyda", "samarali" (42) |
| Insights | Statistika | confirmed by ux (43) |
| lock-screen visit title | Taşrifingiz: %1$s | the public title holds none of medical's test stems, "qabul" included; "qabul" stays inside the app only (44) |
| talk to a doctor before a medicine change | "…dorini boşlaş, töxtatiş yoki özgartirişdan oldin şifokor bilan gaplaşing." | "oldin" is mandatory (45) |
| PDF ICHD line | ICHD-3 8.2 dori kunlari mezoniga yetgan 30 kunlik oraliqlar | "mezon", never "çegara" (46) |
| Doctors watch for N or more days | Şifokorlar oyiga N va undan köp kunga e’tibor berişadi | (c7) |
| overuse bodies | "…köpaytirişi mumkin" | always the hedge "-işi mumkin" (decision b) |

**Not in medical's file, still pending a key PASS (ux candidates):** take (medication) "qabul qiliş" and the attack-mode
button "Dori qabul qilindi"; peak "eng kuçli oğriq"; pain-free "oğriqsiz"; bed rest "yotib qoliş"; impact on your day
"kuningizga ta’siri".

**Patterns: "öxşaşlik", plural "öxşaşliklar" (11), everywhere** (medical row 47; ux agrees and picks it as the one
word). It says what the paywall already says, "what your migraines have in common" ("umumiy jihatlar" in a headline),
and is shorter than "takrorlanişlar" (14), which is not used. Never "qonuniyat", "sabab", "boğliqlik",
"korrelyatsiya", "xulosa", "kuzatuv".

**The app never monitors (medical row 41: Resolution 738 lists monitoring as a medical-device purpose):** no app claim
says it monitors, observes or tracks the person or the condition: never "monitoring", "nazorat qiladi", "kuzatuv",
"kuzatadi", "kuzatib boradi". The person writes, the app counts: "yozib boriş". English "Track periods" and "Track your
period too?" become "Hayzni ham yozib boriş" and "Hayzni ham yozib borasizmi?"; "Keep track of my medication days"
uses "yozib boriş" too, never "kuzatiş". "Kuzatuvlar" is never a tab name.

**Fixed texts from medical's addendum (rows 41, 48):**

| Key | Uzbek |
|---|---|
| `onboarding_disclaimer` | Migrely — boş oğriği kundaligi. U taşxis qöymaydi va davolamaydi. (bare "kundalik" only if 200% forces it) |
| `pdf_footer` | Bemor kiritgan ma’lumotlar. Taşxis emas. (exactly) |
| `pdf_credit`, the device clause | Tibbiy jihoz emas. |
| `settings_about_not_medical` | legal's draft, with "öxşaşliklar" in the last sentence, which stays complete |

**Spelling corrections to medical's working forms (gate check 12):**

| Medical's form | New letters |
|---|---|
| kechiktirmay | keçiktirmay |
| es-hush | es-huş |
| shu sanalar | şu sanalar |
| shoshilinch (named only as banned) | şoşilinç |

**Banned stems (medical decision b) are matched as prefixes**, case-insensitive, after NFC, with ’ ' ʻ treated as one
sign, **within medical's scope** (overuse, indicator, chronic notice, the 15-or-more answer, the ICHD line; progress,
helped and Insights for their own lists). The scan is scoped by key: a global prefix match would hit everyday words such
as "Olib taşlaş" (stem "taşla") or "internet ruxsati" (stem "ruxsat").

**Words the copy never uses (ux, on top of medical's list):** "Diqqat", "xavfli", "dahşat(li)", "falokat",
"kafolat", "albatta", "davolaydi", "eng yaxşi", "limit", "çegara", "me’yor", "ruxsat etilgan", "surunkali",
"tutqanoq", "tibbiy hisobot", "şifokor xulosasi", "tibbiy buyum", "umrbod", "abadiy", "qonuniyatlar", "kuzatuv", "nazorat qiladi", "Tahlil", "Xulosalar",
"Topilmalar", and a
bare "never leaves your phone" sentence. The 3.4 scan (section 8) checks them with a planted control.

---

## 5. Long words

Uzbek builds words by suffixes: plural, possessive and case stack on one stem ("xurujlaringizning", 17 letters;
"ma’lumotlarimizning", 19 with the tutuq, which the gate counts as a letter, EC-L10N-68). The gate fails any word over
16 letters that is not on `long-words.txt` with the date it was seen whole at 200% (D195, D304).

**Decision U5: shorter natural Uzbek first; `long-words.txt` last; never smaller type.**

### 5.1 How to shorten, in this order
1. **Drop the plural after a number or a quantifier**, as Uzbek grammar wants anyway: "3⍽kun", "har bir xuruj", not
   "kunlar", "xurujlar".
2. **Drop "-ingiz" where the screen says whose** (rule U1.3): "ma’lumotlarni" (13), not "ma’lumotlaringizni" (18).
3. **Move the case to a short word with a postposition** instead of a fourth suffix: "xurujlar haqida", not
   "xurujlaringizning".
4. **Use a verb, not a nominalised chain:** "tasdiqlansa" (11), not "tasdiqlanganidan keyin".
5. **Rewrite the sentence** if one word still runs over.
6. **Only then** a `long-words.txt` entry: the word, a tab, the screen, a tab, "seen YYYY-MM-DD" from the walk. An
   Uzbek-only break at 200% blocks the merge (EC-L10N-68, D181).

Never: a smaller font, `maxLines`, an ellipsis, a soft hyphen or a hyphen added only to break a word, or English left
in place to save space.

### 5.2 Budgets per element (from the German 1.4.0 walk, R01: a 64 dp top bar fits 13 to 14 letters a line at 200%)
- **Top-bar titles, buttons, chips, attack-mode buttons, the legend and the onboarding header:** no word over 13
  letters.
- **Dialog titles in Fraunces:** no word over 13 letters.
- **Body text, summaries and messages:** the gate's 16.

### 5.3 Words of 13 to 16 letters to watch (counted with the tutuq)
bildirişnomalar (15), telefondagidek (14), litsenziyalar (13), qözğatuvçilar (13),
ma’lumotlarni (13), Belgilanmagan (13), muvaffaqiyatsiz (15). Over 16, to avoid: bildirişnomalarni (17),
qözğatuvçilaringiz (18), ogohlantiruvçilar (17), xurujlaringizning (17).

### 5.4 Screens I expect to be tightest in Uzbek (walk them at 200%, portrait and landscape)
1. **Attack mode** (safety, 64 dp buttons): "Migren boşlandi", "Migren tugadi", the medication button
   ("Dori qabul qilindi", pending a medical key PASS).
2. **Top-bar titles:** "Barça ma’lumotlarni öçiriş", "Oçiq kodli litsenziyalar", "Ogohlantiriş belgilari",
   "Şifokor uçun hisobot".
3. **Onboarding header:** "1-qadam, jami 4" next to "Ötkazib yuboriş" in one row, plus the new Language row (section
   6).
4. **Paywall:** "Bepul sinovni boşlaş", "Xaridlarni tiklaş", the price lines with "/yil".
5. **Reminders, notifications off:** the line with "bildirişnomalar".
6. **"Did it help?" answers at 130%, two a row:** keep them short ("Yordam bermadi", "Biroz", "Ancha", "Butunlay";
   medical row 42).

---

## 6. The onboarding "Language" row (design D8, EC-L10N-65, EC-L10N-79)

**Decision U6: a full-width Language row at the top of step 1, between the step header and the question. Globe icon,
the label "Language" in the app's language, the current language by its own name. It opens the same
`MigrelyChoiceDialog` as Settings › Language. Step 1 only.**

Why at the top, not above the disclaimer (design D8's default):
- **The lost user must see it before he answers.** Tapping any goal moves to step 2, and step 2 has no row. Placed
  after the three goals, the row is reached only by someone who reads past three English choices, and the man with
  the Russian phone does not.
- **Language first is what phones do:** Android's setup starts with the language. The globe is the shape a person who
  cannot read the screen looks for (D310, `170-language.md` section 1).
- **It costs one row:** on a 360 dp phone at 100% the three goals still show without scrolling (to confirm in the
  walk); at 200% and in landscape the step scrolls anyway, and the disclaimer and restore link stay reachable.

### 6.1 Layout

```
Step 1 of 4                                   [ Skip ]
(globe)  Language                                       <- one row, whole row is the target, min 56 dp
         English                                        <- the language in use, by its own name
What brings you to Migrely?                             <- title, heading, read as the step appears
[ Keep a record for my doctor              ]
[ Find what triggers my migraines          ]
[ Keep track of my medication days         ]
Migrely is a headache diary. It doesn't diagnose or treat.
Restore from a backup file
```

In Uzbek: "1-qadam, jami 4" · "Ötkazib yuboriş" · "Til" / "Özbekça".

- **Look:** the same row as Settings' Language row: globe icon `MigrelyIcons.Language` in `onSurfaceVariant`, the
  label in `bodyLarge` `onSurface`, the value under it in `bodyMedium` `onSurfaceVariant`. No card, no outline, no
  chevron: quieter than the goal buttons, so the question stays the main thing on the screen.
- **Component:** Settings' `LinkRow` is private to `:features:settings:ui`. Promote the language row (icon, label,
  value, merged semantics) to `designsystem/language/` and use it in both places. The reason for a new shared
  component: two modules need the identical row, and one source keeps TalkBack, 200% and focus behaviour the same.
- **Copy:** label key `onboarding_language`, because the onboarding module cannot read `settings_language`. Values are
  the same as `settings_language`: en "Language", de "Sprache", es "Idioma", pt "Idioma", fr "Langue", uz "Til". The
  value is `OwnLanguageName.annotated()`, not translated. No new helper text.

### 6.2 The value the row shows

**The language the app is showing now, by its own name**, not "Match the phone".
- On a Russian phone the app is English, so the row says "English". "Match the phone" would be false to him: his
  phone is Russian.
- This needs no new string: the names are in `designsystem`.
- **Trap for the engineer:** the value is the language the resolver chose (en for ru-RU), not the configuration's
  locale (ru), which has no name in the list. Never blank, never "Русский".
- Settings › Language is unchanged and keeps "Match the phone" as its summary.
- In the dialog the stored choice is selected, as in Settings. Before any pick that is "Match the phone" while the row
  says "English". Both are true, and the mismatch ends at the first pick.

### 6.3 States

| State | What the person sees and hears |
|---|---|
| First use, step 1 | The row as in 6.1 with the language in use. TalkBack: "Language, English, button" (Uzbek: "Til, Özbekça", then the role in TalkBack's own language) |
| Steps 2 to 4 | No row. Language stays in Settings |
| Row tapped | `MigrelyChoiceDialog`: title "Language", "Match the phone" first, then the six names in their own names and order (Özbekça between Français and Português (Brasil)), the stored choice selected, Cancel |
| A language picked | Applies at once, as in Settings. The activity recreates, step 1 shows in the new language, the row shows the new name, and focus (TalkBack and keyboard) returns to the row, so he hears "Til, Özbekça". Nothing else is announced |
| The current choice picked again | The dialog closes; nothing changes |
| Cancel, Back, tap outside | Nothing changes; focus returns to the row |
| The pick cannot be saved (Android 8 to 12 store, storage full) | The screen stays in its language; the existing onboarding message `onboarding_not_saved` shows at the top ("Couldn't save that answer. Migrely works without it."), true for a language too; focus stays on the row |
| Process death after the pick | Migrely reopens on step 1 in the picked language; the row shows it |
| Value not known yet | The row shows the label only, never a spinner or a blank line; TalkBack reads "Language, button" |
| Restore from a backup | Unchanged; the language is a setting, not a diary entry (D310) |
| Free and Premium | Same row; onboarding comes before any purchase |
| During an attack | Not reachable (onboarding only) |
| Dark and light | No new colours; existing tokens in both themes. The recreate keeps the theme, so no white frame |
| 200% font | The label and the value wrap at spaces under the icon; the row grows; nothing is cut. "Özbekça", "Português (Brasil)" and "Telefondagidek" each fit one line at 360 dp |
| Landscape | Same order in one scrolling column; the row never sits beside the header |
| Keyboard | One Tab stop on the row; Enter or Space opens the dialog; arrows move inside it |
| RTL | The icon and text mirror (no RTL language ships today) |
| Reduced motion | The dialog uses the platform's own animation; nothing else moves |

**TalkBack order on step 1:** "Step 1 of 4" → "Skip this step" → the Language row → the title (heading) → the three
goals → the disclaimer → "Restore from a backup file". The title's polite live region still reads the question when
step 1 first appears.

**A11y semantics:** one merged node per row: label, then value, role Button. The value keeps its `LocaleSpan` so a
voice that has the language says the name right. Target at least 56 dp tall, the full width.

---

## 7. Initial `allowed-words.txt` and words to watch

`banned-in-words.txt` rejects "sh" and "ch" inside any word. The gate splits words at non-letters and drops
placeholders, so "migrely.health", "Google Play", "Excel", "CSV", "JSON", "PDF", "UTC", "mg" and "Android" need no
entry.

**Decision U7: one initial entry.** Legal's note (6), "brand words with ’ suffixes go into `allowed-words.txt`", needs
no entry: the list only exempts words from the "sh"/"ch" check, and "Play’da" holds neither pair, so the gate passes it
already. Those forms are not used anyway (rule U1.8). Brands are never listed for their own sake.

```
ICHD	ICHD-3, the International Classification of Headache Disorders, a code name in pdf_ichd_spans; written as its owner writes it
```

- "ICHD" is a letter run inside "ICHD-3" (the gate's word stops at the digit) and holds "CH". Medical decides whether
  the Uzbek PDF keeps "ICHD-3 8.2"; if it does, this entry is needed.
- Anything else goes on the list only if a value truly needs it, each with its reason, reviewed by ux in 3.4.

**Words to watch while writing:**
- **s + h or c + h as two sounds.** The 1995 alphabet wrote these with the tutuq ("Is’hoq", "as’hob", "mus’haf"). In
  the new letters they keep the tutuq: "s’h" holds no "sh" pair, so the gate passes it without an entry. None is
  expected in Migrely's copy. If the new spelling rules (expected January 2027) change these words, ux compares
  (D312 (4) (c)).
- **"sh" + "h" that becomes "ş" + "h":** "mashhur" is "maşhur". Write it so; never drop the h.
- **Russian and English loanwords:** write the Uzbek form: "paratsetamol" (ts, never c), "kofein", "şprits",
  "kompyuter". English brand spellings stay as their owners write them.
- **No "ı" (dotless i):** Turkish keyboards insert it in "işlatiş"-type words; the gate rejects it. Also no "İ".
- **Capitals of i:** "iyun" and "iyul" must capitalise to "Iyun", "Iyul", not "İyun". Java and ICU apply Turkish casing
  only for tr and az, so uz is safe; the engineer adds both months to the `capitalizeStart` tests.

---

## 8. Plan for task 3.4: writing and reviewing the 840 strings

**Decision U8: ux-designer writes every Uzbek value in one table, in one voice. The reviews and the gate work on that
table before any XML exists. The engineer turns it into `values-uz` with a script.**

| Step | Who | What | Output, checked by |
|---|---|---|---|
| 0 | ux | Wait for medical (1.2) and legal (1.3) glossaries; replace every "pending" row in section 4 with their forms | this file updated, one commit |
| 1 | ux | A script writes the skeleton from the English files: module, key, kind (string, plural form, array item), English, empty Uzbek, reviewer flag (M medical, L legal), notes. Every translatable entry and plural form, so none is missed | `migrely-work/l10n-180/uz/strings.tsv`; row count = 840 entries, plural forms expanded |
| 2 | ux | Write the Uzbek, safety and attack mode first (M, the longest review), then Premium, privacy and delete (L), then the rest. Glossary forms only | the same TSV |
| 3 | ux | Self-check script before any review: NFC; every character in the set plus « »; "sh"/"ch" against `allowed-words.txt`; words over 16, and over 13 for top-bar titles, buttons and chips; the placeholder multiset per key; no letter right after a placeholder (P1); "one" and "other" both present; number and unit with U+00A0; the banned and alarm words of section 4.7 and medical's list; no English word left in any paywall key (rule U1.10). A planted bad row must fail each check | `migrely-work/l10n-180/uz/self-check.log` with the control's failure shown |
| 4 | medical, legal (parallel) | M rows to medical, L rows to legal, as filtered TSVs. PASS or FIX per key | `migrely-work/l10n-180/uz/review-medical.tsv`, `review-legal.tsv` |
| 5 | ux | Apply fixes; a changed M or L row goes back for a new PASS | the TSV, re-pass logs |
| 6 | engineer | Script TSV → 12 `values-uz/strings.xml` (escapes `\n`, keeps `"; "`; no ASCII apostrophe can appear). Adds « » to `characters.txt`, the uz units, `same-as-english.txt` (Migrely, Premium, Migrely Premium, OK, and Aura, Triptan, Stress and the triptan examples if medical keeps them), `allowed-words.txt`, `long-words.txt` ("not yet seen" until the walk). Gate | gate green; `migrely-work/l10n-180/uz/count-table.md` |
| 7 | ux | Read the Uzbek walk screenshots of section 5.4 and safety paths; fix any word; add "seen" dates | TSV and lists updated; changed M keys re-pass |
| 8 | main session | The owner's 20-minute read with a reader over 50 (D312 (9), (4) (a)); notes to ux; after the cut they go to the next release | notes file, follow-up commits |

- **A 1995 column is generated, never written:** the reverse script ö→oʻ, ğ→gʻ, ş→sh, ç→ch is exact (D312 (4)). It
  gives medical and the owner a version in the letters they type, and it is the documented way back (EC-L10N-87). It
  is not shipped.
- **One writer:** no key is written by two hands, so the voice stays one. Copy changes after step 6 go through ux
  (EC-L10N-80).
- **Proposed dates (team-lead sets them):** glossaries in 12-08; draft and self-check 12-09; reviews 12-10; XML and
  gate 12-11; walk 12-14 to 12-16; owner's read 12-16 or 12-17; cut 12-19. Late PASSes take Uzbek out as one commit
  (EC-L10N-76).

---

## 9. What I could not judge without a device

- **Ö Ğ Ş Ç in Fraunces at headline sizes:** the cmaps have them, but I have not seen the breve and cedilla at 24 sp
  in the dark theme at low brightness. They must stay legible and must not touch the line above.
- **The date joiner U+2060** (design D4) is in neither brand font's cmap (fontTools, 2026-12-07). Android normally
  draws a default-ignorable character as nothing, but the walk must show no box or gap after "7-" at 100% and 200%.
- **The tutuq at a line end:** the gate assumes Android never breaks at ’ inside "ma’lumotlar"; seen only on a device
  (EC-L10N-68).
- **TalkBack's voice for Uzbek:** no Uzbek TTS exists (EC-L10N-72). How a Russian or English voice reads "Özbekça",
  "ş" and "’" is unknown. The labels stay correct Uzbek regardless.
- **The onboarding row's cost:** whether the three goals still show without scrolling on a 360 dp phone at 100%, and
  the header row "1-qadam, jami 4" + "Ötkazib yuboriş" at 200% in landscape.
- **Android's medium date and month titles for uz on API 26 and 36:** "7-dek, 2026" is the JDK's CLDR; the phone's ICU
  may differ, and the copy does not depend on it.
- **Whether the older reader recognises the new letters at a glance on safety screens:** the owner's read with a
  reader over 50 is the only check (D312 (4) (a)).
