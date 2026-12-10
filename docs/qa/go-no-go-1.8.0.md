# Release Go/No-Go: Migrely 1.8.0 (versionCode 21), Uzbek localization (T98)

## Decision

**QA, 2026-12-10 17:00: GO** for `release/1.8.0` @ **8640f97d6b8f2521247b5efbacb77ebe1c969b17** (tree
`e38fee264545aa020056ca4d596ae0607278cedd`, checked in QA's own worktree), with the risks below open.

- **Time-boxed run (HANDBOOK 1a, owner 2026-12-06):** what the diff since v1.7.0 reaches, plus one smoke walk. About
  75 minutes of device time. This is not a whole-app regression and does not claim to be one.
- **Run on the release AAB, not on a QA build.** `Migrely-1.8.0-21.aab`, sha256
  `905322fd0bb44c6aeccf6a60d8381198b373f87719727f6a60fcf6da066a208b` (QA hashed it). Its R8 universal APK and its
  Play-style split APKs were made with `bundletool` and the local debug key (QA has no upload key). The 1.7.0 control is
  `release-170/aab/Migrely-1.7.0-20.aab`, sha256 `c439c498...da05` (QA hashed it).
- **New issue: #376 (S4)**, API 26 only. **Known and not refiled:** #370 S4, #372 S3, #374 S4.
- `gh issue list --state open`: **35 open, none S1 or S2.**
- **No defect in the diff's own paths was found.** Every row below passed or is a recorded limit.
- Emulators: only `emulator-5580` (API 36) and `emulator-5582` (API 26), one at a time. `5570` and the other
  projects' devices were not touched. Both QA emulators were shut down; every setting changed was read back at baseline
  (system language en-US, font 1.0, zen 0 on 5580, TalkBack off and its log level back to ERROR, no per-app locale).
  5582 started with `zen_mode=3` (left over from an earlier run, not set by this run) and was left as found.
- After the tag, still to do: S-6 (`git diff 8640f97d v1.8.0` empty). The AAB rows S-7 and S-8 were run now on the
  release AAB (below).

## Scope: what the diff reaches (v1.7.0 → 8640f97d: 217 files)

| Change | Reaches | Rows |
|---|---|---|
| `values-uz` in 12 modules, Latin Uzbek, new alphabet; `localeFilters` + `uz` | screens, notifications, channel names, shortcut | U-1, U-2, N-1, SM-1 to SM-4, SPL-1 |
| Language picker "Özbekça", onboarding Language row, `LanguageScript` | Settings, step 1 | SM-1, SM-5, D-1, D-2 |
| `UzbekLetters` converter on ICU weekday and month names, `KeepDayWithMonth` (U+2060) | every date on screen | SM-2, TB-1, TB-2 |
| Formatting locale for `uz` (week start, 12/24 h) | dates, times, pickers | W-1, #376 |
| Doctor report in Uzbek, report locale, PDF language row | PDF text, glyphs, helper line | P-1, U-2 |
| Name keys for tags and medications (duplicate check, `all()`/`byKind()` queries) | no schema change | U-1, U-2 (DB dump identical) |
| CSV and JSON | file bytes | C-1, C-2 |

## Static rows (host, no device)

| Row | Result |
|---|---|
| S-1 Tree | `git rev-parse HEAD^{tree}` in a detached QA worktree at 8640f97d = `e38fee26...`, as named |
| S-2 Gate (engineer's) | `release/180/gate.log`: BUILD SUCCESSFUL, exit 0, 0 "FAILED". The count 4755 is the engineer's; **QA did not rerun the gate** |
| S-7 AAB permissions | `bundletool dump manifest --xpath=/manifest/uses-permission/@android:name`, sorted: **6**, equal to the 1.7.0 AAB (`diff` exit 0), **INTERNET 0** |
| S-7b AAB identity | versionCode **21**, versionName **1.8.0**, no `debuggable`, `allowBackup` true as before |
| S-7c Upload certificate | `keytool -printcert -jarfile`: `CN=Migrely Upload`, SHA-256 `BB:45:CF:B7:...:44:50:54:D1`, the same as the 1.7.0 AAB. `jarsigner -verify`: "jar verified." |
| S-7d Languages | `aapt2 dump badging` locales: default, de, es, fr, pt, **uz**. `bundletool dump resources --values`: de/es/fr 920 values each, uz 920, pt 900 (1.7.0: 917, 917, 917, 897: +3 each, the onboarding keys) |
| S-7e Language splits | `bundletool dump config`: `splitDimension LANGUAGE negate: true` (splits off), as 1.7.0 |
| S-8 Built SHA | `Migrely-1.8.0-21.commit.txt` names 8640f97d, tree e38fee26 |

## Device rows

API 36 = Migrely_QA_API_36 on 5580 (R8 universal APK of the AAB). API 26 = Migrely_QA_API_26 on 5582. Evidence is in
`migrely-work/qa-180/` (`logs/`, `dumps/`, `shots/`, `pdfs/`, helpers in `bin/`).

| Row | What was done | Result |
|---|---|---|
| **U-1** upgrade, "uz" picked (EC-L10N-77, 96) | API 36, English phone. 1.7.0 R8 installed, onboarding done, 1 migraine with a pain level and Ibuprofen, daily reminder set to 16:05, per-app locale `uz` set (1.7.0 stays English). `install -r` 1.8.0 | **PASS.** All 10 tables' row counts equal before and after; `firstInstallTime` unchanged 15:45:46; locale still `[uz]`; first launch Uzbek, the data on screen. The job survived the update and the worker started at 16:05:00.017 on schedule, planned the next run for +24 h, and showed nothing **by rule**: today already had a migraine (D36), so "answered". That is the rule working, not a lost reminder (see N-1 for the control) |
| **U-2** phone in Uzbek, PDF English, reminder planned (EC-L10N-77) | API 36, system language uz-UZ. 1.7.0 shows English with 24 h times. Premium by root entitlement, PDF language picked Deutsch then English (`report_language=en` written), 2 migraines, one medication, reminder 16:40. `install -r` 1.8.0 with the process dead | **PASS.** `sqlite3 .dump` before and after is **byte-identical** (so Room's identity hash and every row are unchanged: no migration), both pref files identical, job kept. First launch Uzbek; "PDF tili" still **English** and its helper line is Uzbek. The worker started by itself at 16:41:32 and showed the Uzbek notification (N-1) |
| **N-1** Uzbek notifications (EC-L10N-93, 63) | `dumpsys notification --noredact` after the run in U-2, and after a forced run in U-1 with today unanswered (control for U-1's skip) | **PASS.** Title "Bugun qanday ötdi?", text "Oğriqsiz kunni belgilang yoki migrenni yozib qöying.", actions "Oğriqsiz kun" and "Migrenni yozib qöyiş", public title "Eslatma". Channel names "Kunlik eslatma" and "Şifokor qabuli". New alphabet, no old letters. Not seen: the "Did it help?" and visit notifications (same builder, other keys) |
| **C-1** CSV in Uzbek (EC-L10N-96) | API 36, Settings › Ma’lumotlar › CSV, saved through the system picker; the app text says "Fayl inglizça": the file is English by design (`values-uz/bools.xml`, `YourDataCsvLanguageTest`) | **PASS.** BOM `EF BB BF`, UTF-8, NFC. English phone: separator `,`; uz-UZ phone: separator `;` (`,` count 0). 12 columns on every row with the right separator (the wrong one gives 1). The typed note "Shokolad va choy; Özbek çoyi, Oʻzbek, o’z, Ğ Ş Ç Ö" and a medication "Özbek dori Ğ" are byte-exact (U+00D6, U+00E7, U+02BB, U+2019, U+011E, U+015E, U+00C7). **Not a spreadsheet:** no Excel, Numbers or LibreOffice on this Mac, so "opened in a spreadsheet" is **not proven**; Python `csv` parsed it |
| **P-1** doctor PDF in Uzbek (EC-L10N-74) | API 36, Premium by root entitlement, 3 months, notes on. 3 migraines, 2 medications, notes with Ö Ğ Ş Ç ’ U+02BB | **PASS.** 2 pages. `pdffonts`: Roboto and Roboto_700wght embedded. Rendered at 80 and 250 dpi and looked at: **no empty boxes**; "Ö Ğ Ş Ç ’" and U+02BB drawn; every fixed word Uzbek ("Migren kundaligi hisoboti", "Qisqaça ma’lumot", "1-sahifa, jami 2"); the typed note "Shokolad va choy" and "Özbek çoyi" are **unconverted** (EC-L10N-92); columns inside the page; credit line whole |
| **D-1** "uz" restored on 1.7.0, API 36 | 1.8.0 in Uzbek, `install -r -d` 1.7.0 | **PASS.** English, 0 FATAL, the 10 row counts equal |
| **D-2** same on API 26 (the real backup case: `app_language=uz` in the app's own store) | 1.8.0 pick Özbekça, then `install -r -d` 1.7.0, then 1.8.0 again | **PASS.** 1.7.0: English, Language row "Match the phone", 0 FATAL, counts equal; back on 1.8.0 it is Uzbek and `app_language=uz` is still there |
| **SM-1** first launch and onboarding | API 36 fresh install: step 1 has the Language row ("Language: English"), pick Özbekça, step 1 shows again in Uzbek at once and the answers carry on; steps 2 to 4; step 4 "Yoqiş" opens the system notification dialog | **PASS.** The dialog is Android's own, English (EC-L10N-90 limit). Same walk on API 26 (picked from the row), and on API 36 with the system language uz-UZ (not a real phone): step 1 opens in Uzbek with the row "Til: Özbekça" |
| **SM-2** log an attack, History, Settings, Insights, Warning signs, About, paywall, back to English | API 36 in Uzbek, then Settings › Til › English | **PASS.** Attack: "Migren boşlandi" › pain "Örtaça" › "Migren tugadi", Today "Bugun 1 ta migren" with the row "16:17 – 16:17 6/10", the details screen, the History month and its stats card. Back to English: the whole Settings and Today are English, locale `[en]`. Old-letter scan (`bin/oldscan.py`, sh/ch digraphs, o'/g' with any apostrophe, Cyrillic) over 7 Uzbek screens on API 36 and 8 on API 26 (the language dialog included): **0 hits in app text**; **control:** a planted "Shifokor choy o'zbek" gives 3 hits. (The scan flags the language names "Deutsch" and "English" in the picker: they are the languages' own names) |
| **SM-3** Today at normal size (the engineer's overlap question) | 1080x2400, 420 dpi, **no `wm size` override**, English and Uzbek, with and without a logged migraine | **Not reproduced as a defect.** The month grid is never under the buttons: the buttons are a bar below a scrolling area. At scroll 0 the last calendar row (English, one migraine card) or the second legend row (Uzbek, where "Ötgan migrenni qöşiş" wraps to two lines and the bar is taller) is cut by the bar's top edge and a swipe brings it fully into view (shot `shots/today-uz-scrolled.png`). Same in English. Not new in 1.8.0 |
| **SM-4** 5580 TalkBack (API 36) Today and the attack screen in Uzbek (EC-L10N-97) | TalkBack on before the screen opened, TAB through, log level VERBOSE (read back before, restored to ERROR after) | **PASS.** Every stop is spoken with locale `uz_US` in new-alphabet text: date, Sozlamalar, the migraine row, "Dekabr" as heading, today's cell, the three buttons; attack mode: "Bu migren tafsilotlari", the four "oldinroq qiliş" buttons, "Tanlanmagan; Yengil; 1 of 3", "Dori qabul qilindi", "Migren tugadi". U+2060 is not read out. "Button", "Double-tap to activate" and "1 of 3" are TalkBack's own English (EC-L10N-90). **Voice:** Google TTS has no Uzbek voice: the log shows `set ttsLocale: uz_US with status -2`, `Failed to set locale to uz_US`, and speech continues with the cached `en_US` voice (EC-L10N-72 limit). The sound itself was not heard (no audio) |
| **SM-5** API 26 accessibility pass | **The API 26 image has no TalkBack package** (`pm list packages`), so a TalkBack pass is not possible there. Done instead: uiautomator XML of Today and attack mode in Uzbek, `bin/a11yscan.py` | **PASS, structural only.** 26 interactive nodes, **0 without a label** (label read from the node or its children, since Compose puts it on children), **0 under 48 dp**; **control:** the same XML with every label stripped flags 16 of 16. 27 labels carry U+2060. API 26 Today and attack mode render the new letters, no empty boxes (shot `shots/a26-02-today-uz.png`) |
| **W-1** phone in Uzbek: week and time form | API 36, system language uz-UZ | **PASS.** The week starts on **Monday** (1 December, a Tuesday, in the second column), times 24 h. With an English phone and the pick "Özbekça" the week starts on Sunday and times are 12 h ("4:05 TK"): the rule "region from the next listed locale" (D312), as designed |
| **SPL-1** Play-style delivery | `bundletool build-apks --device-spec qa/fixtures/device-specs/uz-36.json` from the AAB, `install-apks` on 5580 | **PASS.** 3 splits (`base`, `arm64_v8a`, `xxhdpi`; no language split, so Uzbek is in `base`), `pm path` lists all 3, app Uzbek with `set-app-locales uz`. `qa/split_apks.sh uz-36` was **not run**: its check 3 expects English month names for `uz` (the 1.7.0 behavior) and would fail on 1.8.0. It needs updating (QA's own, follow-up) |
| **I-1** #376 | API 26 and 36, `time_12_24` 12 and 24, Uzbek and English | **Defect, S4: #376.** On API 26 the Uzbek app shows "20:00" with the phone set to 12 hours; the English control shows "8:00 PM"; API 36 Uzbek shows "4:05 TK". Likely Android 8.0's ICU data, not proven |

## Observations that are not defects

- **Reminder lateness.** One ready job (minimum latency passed, `Ready: true`) did not start for over 3 minutes while the
  app's process was cached (`do_freezer_trap`); `cmd jobscheduler run -f -n androidx.work.systemjobscheduler` ran it.
  The three other runs came 0 s (U-1, warm process), 92 s (U-2) and 101 s after the set time. The reminder is a
  WorkManager job with no exact alarm, by design. Reminder code is not in the diff: `git diff --stat v1.7.0 8640f97d --
  app/.../reminder features/reminders` shows only `features/reminders/ui/.../values-uz/strings.xml`. The use case also
  already treats a late run (quiet after 60 minutes). Recorded, not filed.
- **U+202F** sits before "TK" in the 12-hour time on API 36 ("4:05 TK"); it draws as a space (shot
  `shots/picker-uz.png`). Spec EC-L10N-93 allows it (#314).
- **System text stays as Android writes it** (EC-L10N-90): the share sheet, the notification-permission dialog and the
  document picker. On a uz-UZ phone the document picker is in the system's own Uzbek spelling ("Ko‘rsatish", "SAQLASH"),
  the old alphabet.
- 1.7.0 on an Uzbek phone is English (as expected) and shows 24-hour times.

## What these checks do not prove (D204)

- **No spreadsheet** opened the CSV (none installed). **No real phone, no real Play delivery:** the APKs are
  debug-signed, so the upload-key signature and Play's own re-signing are untested; the upgrade is `install -r` between two
  QA-signed builds of the real AABs.
- **Only 1.7.0 → 1.8.0 was upgraded.** The line "upgrade from each shipped version" was not run (speed mode); no Room
  schema change is in the diff, which U-2's identical `.dump` supports for 1.7.0 only.
- **The words were not read.** QA does not read Uzbek: translation quality, the health and safety wording, and the
  owner's 20-minute read (5.3) are others' checks. QA proved letters, script, layout and no old alphabet in app text.
- **TalkBack on API 26 does not exist** on this image; the sound of any Uzbek speech was never heard.
- **Number and time bytes on API 26** (U+00A0, U+202F) were not measured; only what is drawn was seen. The instrumented
  probe was not run.
- **Not run (speed mode, carried from the last GO):** the whole-app regression, the a11y audit, device scenarios,
  monkey, the full instrumented suite, `permission_audit` on the APK (the AAB manifest was compared instead), 200% font and
  landscape in Uzbek (#370, #372 are known there), phone lists beyond ru-RU and uz, the JSON import of
  decomposed names, the duplicate-name rule typed on a device (unit tests only: `MedicationDaoTest`, `TagDaoTest`).
- **The gate's 4755 tests** are the engineer's number.

## Residual risks, open

1. Known and open: #370 S4 (step 1 at 200% breaks a word), #372 S3 (TalkBack focus), #374 S4 (names starting with Ö Ğ Ş
   Ç sort after "z"), #376 S4. None is S1 or S2.
2. Uzbek screens depend on the owner's read before 12-16 for meaning; QA's GO is about the build.
3. A phone that freezes the app's process may deliver the daily reminder late (seen once on the emulator); no data is lost.
4. Android's own strings on an Uzbek phone stay in the system's spelling; TalkBack reads Uzbek words with an English voice.
5. `qa/split_apks.sh` has a stale expectation for `uz` (QA follow-up).

## After the tag

`git diff 8640f97d v1.8.0` must be empty (S-6). Not run: no tag exists at this time.
