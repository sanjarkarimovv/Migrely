# Release Go/No-Go: Migrely 1.7.0 (versionCode 20)

## Decision

**QA, 2026-12-06 11:40: GO** for `release/1.7.0` @ **4f70fca2b6d343acc598c6c64326313bd04c59da**.

- **Thorough run (D311):** the owner asked for a thorough QA on this release, so the 2-hour box of HANDBOOK 1a did not
  apply. The run covered what the diff since v1.6.0 reaches, plus the full instrumented suite and two monkey runs on
  R8. The a11y audit and the whole-app Maestro regression are carried over from the 1.6.0 GO (see below).
- The run spanned two Claude sessions. The first closed at 11:21 during the instrumented run. That partial run
  (`instrumented-all-killed-1118.log`, stopped at `:app` 3/7) is **not counted**. The suite was rerun in full from the
  start.
- **No new defect was found and no issue was filed.** #349 (Android 8 backup rules) was retested and **closed**. #352
  (QA's backup-rules checker missed `xml-v28`) was fixed by QA (PR #363) and closed before the verdict.
- `gh issue list --state open` at 11:40: **32 open, 10 S3, 22 S4. None is S1 or S2.**
- The verdict covers the SHA. No upload-signed AAB of 1.7.0 existed during the run. **S-10 was closed on 2026-12-06
  at 11:49, after the tag: all rows pass** on `Migrely-1.7.0-20.aab`, sha256
  `c439c49854e5122fd4bd5bbeec86c7f117c86158ed173dea4193d8d57163da05`. **The AAB is GO for upload** (the upload itself
  is the owner's, section 5).
- Emulators: only `emulator-5582` was used (Migrely_QA_API_26, then Migrely_QA_API_36). `5584` was used briefly before
  the guard forbade it, then restored and shut down. Another project's AVD runs on 5580: not touched.

## Scope: what the diff reaches (v1.6.0 → 4f70fca2: 68 commits, 43 without merges, 182 files)

| Change | Reaches | Rows |
|---|---|---|
| Change 71 in-app "Language" (D310, PRs #343, #354, #355, #356) | Settings › Look › Language, per-app locale on API 33+, the app's own store on API 26–32, the formatting locale, Delete all data, backup | L-1 to L-6, P-2, P-3, B-1, B-2, U-1, U-2 |
| Change 70 Doctor report languages (D309, PR #361) | "PDF language" row and dialog (Premium only), helper line, credit summary, the PDF's text, dates, times and column widths in en, de, es, pt, fr; the `report_language` preference; both "PDF in English" lines removed | F-1, P-1, P-4, R-1 to R-12 |
| #349 backup rules on Android 8.0/8.1 (PR #350) | `res/xml-v28` and the default backup rules, Android's own backup on API 26 | S-3, B-1, B-2 |
| CSV summary line in de, es, pt, fr (PR #357) | Settings › Your data row text | A-1 |
| Play language splits off, `localeFilters` en/de/es/pt/fr (`app/build.gradle.kts`) | which languages ship in the APK and AAB | S-4, S-10 |
| Privacy policy date, docs, `openspec/`, ux notes (#358, #360, #362 are doc-only) | not in the APK | S-8 |

## Builds (made by QA from 4f70fca2, detached worktree `migraine-app-qa-170`)

`:app:assembleDebug :app:assembleRelease`: BUILD SUCCESSFUL, EXIT=0 (`logs/build.log`). There is no
`keystore.properties` in the QA worktree, so the R8 build is signed with the local debug key, as were the controls.

| APK | sha256 (prefix) |
|---|---|
| `r8-4f70fca2.apk` (R8 release, candidate) | `b0fccb6f8c4ac798…` |
| `debug-4f70fca2.apk` (simulated store, for Premium rows) | `d740b635…` |
| Controls: `qa-160/apk/r8-e9daea3b.apk` and `debug-e9daea3b.apk` (1.6.0) | as in `go-no-go-1.6.0.md` |

Evidence: `migrely-work/qa-170/` (`apk/`, `logs/`, `raw/`, `pdfs/`, `shots/`, helpers in `bin/`). The resumable
progress table is `CHECKPOINT.md` there.

## Static rows

| Row | Result |
|---|---|
| S-1 Identity (`aapt2 dump badging`) | R8 and debug: `com.migrely.app`, versionCode 20, versionName 1.7.0. R8 not debuggable |
| S-2 Permissions (`aapt2 dump permissions`) | R8: 6 uses-permission (ACCESS_NETWORK_STATE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED, WAKE_LOCK, BILLING, DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION). **The sorted list equals 1.6.0's R8. INTERNET 0.** **Control:** the same list with INTERNET added differs |
| S-3 Backup rules (`qa/backup_rules.py`, fixed in #352 to read every qualifier) | R8 and debug: 4 sections checked (full-backup-content default and **v28**, cloud-backup, device-transfer), `migrely_entitlement.xml` excluded in all, exit 0. Negative controls in `migrely-work/qa-170/352/negative-control.txt` |
| S-4 Locales in the APK | default, de, es, fr, pt only (`localeFilters`) |
| S-5 Strings | `settings_language`, `settings_language_system`, `report_language`, `report_credit_switch_summary`, `pdf_credit`, `pdf_ichd_spans`, `pdf_zone_unknown`, `pdf_began_before`, `pdf_shortened`, `pdf_days_in_all_zero` are in all 5 languages. The plural `pdf_days_in_all` is in all 5 `values*/strings.xml` (the lookup lists plurals under default only; the PDFs below show it in each language). The removed `report_pdf_language_note` and `subscription_pdf_language_note` are **MISSING**, as intended. **Control:** an absent key prints MISSING |
| S-6 Gate (QA's own run at 4f70fca2) | EXIT 0. JUnit XML: **682 files, 4517 tests, 0 failures** (`logs/gate.log`) |
| S-7 Lint | No new user-visible warning judged a defect. UnusedQuantity (es, fr, pt) and Compose style warnings only |
| S-8 Privacy policy date | `docs/release/privacy-policy.md` and `.html` both say **"12 December 2026"**. The live site still shows the 30 Nov page. `website/build.py` refuses a deploy while the date is in the future. **If the upload slips past 12-12, the date must move before the release cut** (legal condition) |
| S-9 Open S1/S2 | **0** (11:40) |
| S-10 After the tag (**closed, PASS**) | See "S-10: the tag and the AAB" below |

## S-10: the tag and the AAB (2026-12-06, 11:47 to 11:49, no device)

AAB: `migrely-work/release-170/aab/Migrely-1.7.0-20.aab`, sha256 `c439c498…d57163da05` (QA hashed it). QA ran every
command itself; android-engineer's files in the same folder were only compared afterwards. Outputs:
`migrely-work/qa-170/aab/`.

| Row | Check | Result |
|---|---|---|
| S-10a Tag | `v1.7.0`: annotated (object 442383c9) → 6c428347, the merge into `main`; also in `develop` | `git diff --quiet 4f70fca2 v1.7.0`: **exit 0, empty**. Tree e41c95b5 for both. **Control:** against `v1.6.0`, exit 1 |
| S-10b Built SHA | `built-sha.txt` | `6c42834744b5…`, the tag's commit, whose tree equals 4f70fca2's |
| S-10c Identity | `bundletool dump manifest` | exit 0, versionCode **20**, versionName **1.7.0**, no `debuggable`. Equal to the engineer's `bundle-manifest.xml` |
| S-10d Permissions | `--xpath=/manifest/uses-permission/@android:name`, sorted | 6 uses-permission. **Equal to the 1.6.0 AAB** (`diff` exit 0) and to QA's R8 APK of 4f70fca2 (exit 0). **INTERNET 0.** **Control:** the 1.6.0 list plus INTERNET differs (exit 1) |
| S-10e Upload certificate | `keytool -printcert -jarfile` | CN=Migrely Upload, SHA-256 **BB:45:CF:B7:…:44:50:54:D1**, the same as the 1.6.0 AAB. `jarsigner -verify`: "jar verified." (self-signed and no-timestamp warnings, as expected for an upload key) |
| S-10f Language splits off | `bundletool dump config` | `splitsConfig.splitDimension: [{LANGUAGE, negate: true}]`. 1.6.0: `{}` (splits on). The AAB has only the `base` module |
| S-10g Languages in base | `bundletool dump resources --values` | Locales in the resource table: **default, de, es, fr, pt**, nothing else (1.6.0 had about 80 library locales, now dropped by `localeFilters`, D310 (4)). 949 strings and plurals: 894 in all five; **35 in default only, the same 35 as 1.6.0** (none new); **no string lost a language against 1.6.0**. `settings_language`, `settings_language_system`, `report_language`, `pdf_credit`, `pdf_days_in_all`, `pdf_days_in_all_zero` and the CSV summary are in all five. `report_pdf_language_note` is gone |
| S-10h Size (D310 (4): 1 MB) | `bundletool build-apks` (default mode, local debug key) then `get-size total`, the same for the 1.6.0 AAB | Across devices, 1.7.0 MIN–MAX **2,992,689–3,024,494 bytes** against 1.6.0's 2,904,091–2,959,596. **Comparison used: the download for a phone in English**, the case that pays for languages it does not use: 1.6.0 `--dimensions=LANGUAGE` row `en` = 2,906,946–2,938,080, so **+85,743 / +86,414 bytes (about 84 KB, 8% of the 1 MB limit)**. That includes all new 1.7.0 code too, so the languages cost at most about that much. Cross-check: in 1.6.0 the de, es, fr and pt splits each added 22.9–24.2 KB over the smallest language (ja), about 95 KB for the four compressed separately. **PASS** |
| S-10i Backup rules | `qa/backup_rules.py` from `origin/develop` (2edbd23b, the #352 fix) on `universal.apk` from `bundletool build-apks --mode=universal` | **4 sections** checked (full-backup-content default and **v28**, cloud-backup, device-transfer): `migrely_entitlement.xml` **excluded** in all, exit 0. **Negative control through the same route:** the 1.6.0 AAB gives 3 sections and 6 × "Android 8 rejects the whole file (#349)", exit 1 |
| S-10j Engineer's evidence | Compared after QA's own run | `aab.sha256`, `cert.txt`, `bundle-permissions.txt`, `bundle-manifest.xml` and `bundleRelease.exit` (0) all agree with QA's results |

## Instrumented tests: Migrely_QA_API_36 on emulator-5582

`ANDROID_SERIAL=emulator-5582 timeout 2700 nice -n 19 ./gradlew --max-workers=2 connectedDebugAndroidTest --continue`
(11:23 to 11:28; `logs/instrumented-all.log`). Gradle exit 1, only from `:designsystem`.

| Module | Tests in XML | Failed |
|---|---|---|
| app | 7 | 0 |
| architecture:ui | 13 | 0 |
| datasource:implementation | 150 | 0 |
| designsystem | 70 (7 skipped) | **5** |
| features:attack:ui | 5 | 0 |
| features:medication:ui | 14 | 0 |
| **Total** | **259** | **5, 0 errors** |

- **Completeness:** these are the only 6 `src/androidTest` sets; they hold 259 `@Test` methods, and the XML has 259.
- **The 5 failures are pre-existing.** The v1.6.0 control (tag 7d28761e, same AVD, same day,
  `logs/instrumented-base160-designsystem.log`) fails the same 5 tests by name: 4 × `MigrelyIconButtonPressedTest`
  (software renderer, #285, S4) and `MonthSkyCalendarTest.leadingEmptyDaysPushTheFirstDayToItsWeekday` (#277, S4).

## Upgrade and backup rows

| Row | Check | Result |
|---|---|---|
| U-1 | API 26: 1.6.0 R8 with a diary (2 migraines, pain entry, tag, reminder) → `install -r` 1.7.0 R8 | DB dump and prefs **equal** before and after (`raw/u26-*`). `firstInstallTime` kept. `upgrade-kept` flow passes. Reminder job kept. Settings shows Theme "Dark" and Language "Match the phone" |
| U-2 | API 36, system app language es-ES, 1.6.0 R8 → 1.7.0 R8 | DB and prefs **equal**; no `app_language` copy written; the row shows "Español" |
| B-1 | **Legal condition:** Android's own backup and restore on API 26 (Android 8.0) with 1.7.0 R8, local transport | `bmgr backupnow`: Success, 178688 bytes; set holds `db/migrely.db` and `sp/migrely_preferences.xml`. `pm clear`, then `bmgr restore 1`: restoreFinished 0. **DB equal after restore**; prefs back (`app_language` de, `report_language` es, theme dark). The app opens in German with the migraine, 0 crash lines (`raw/backup26/`). The first `backupnow` said "Backup is not allowed" because a force-stopped app is in the stopped state; after a launcher open, HOME and `kill -9` it succeeded |
| B-2 | Same, debug build with Premium, app fr and PDF de picked in the UI | `migrely_entitlement.xml` **not in the set**. After restore the DB is equal (25 rows), both picks back (`raw/backup26-debug/`) |
| #349 | Retest | PASS, commented and closed |

The release note "Android's own backup now works on Android 8.0 and 8.1" was **seen to hold** on API 26 (8.0).
Android 8.1 was not run.

## Language rows (change 71)

| Row | Check | Result |
|---|---|---|
| L-1 | R8, API 26: pick Deutsch | Same pid, German at once, kept across `kill -9` |
| L-2 | API 26, ru-RU phone, pick bare "English" | Monday-first week and 24 h, identical to "Match the phone". Dates read "Sun, Dec 6", not the spec's "6 Dec": the same as "Match the phone", so the pick changes nothing (observation, below) |
| L-3 | API 26, en-US phone, Français | Sunday-first, "9:59 AM" form for the region |
| L-4 | API 36: tap the already checked language with system-set es-ES, en-GB, pt-PT | Tags kept, **0 activity creates**. **Control:** Deutsch, 1 create |
| L-5 | R8, API 36, Settings in 5 languages | 0 raw keys; only "Premium" and "Version" shared with English; 0 crashes |
| L-6 | Double tap on Deutsch | One change, 1 create |
| P-2 | Delete all data, API 26 | Prefs `<map />`, both language keys gone, onboarding in phone English, new pid |
| P-3 | Delete all data, API 36 | `get-app-locales` [] and prefs empty |

## Doctor report rows (change 70)

PDFs were pulled from the app's cache and checked with `bin/pdfcheck.py`: credit line whole on one line, footer and
"page N of M" in the report language, no English fixed text. **Control:** an English PDF checked as German gives 5
problems.

| Row | Check | Result |
|---|---|---|
| F-1 | Free user, R8 and debug: Doctor report | Paywall; no "PDF language" row, no "PDF in English" line anywhere |
| P-1 | No `report_language` key until the user picks (debug, API 26) | Absent until picked |
| P-4 | JSON export | No language key (D71) |
| R-1 | ICHD-3 8.2 row non-empty (seed `report-partial-month`, 1 month) in de, es, fr, pt | Row filled in all four (`pdfs/p26-*-1m-partial.*`) |
| R-2 | Under 28 days (Nov 15–30, 16 days) in de, es, fr, pt | Short labels, 6 days |
| R-3 | Zero and singular | "0 dias no total", "0 jour au total", singular "1 dia" (one day, medication only) |
| R-4 | Rare labels: "began before the period" and "shown in UTC" (zone set to Mars/Olympus) in es and de | Present and translated |
| R-5 | Shortened list in fr; shortened plus notes in pt (900 migraines, 50 pages) | Present (`pdfs/p36-*-12m-heavy*`) |
| R-6 | Legal condition 2: no pick, app es → Spanish PDF; app fr → French PDF | Yes; no key stored |
| R-7 | Helper line and credit summary | Helper shows only when the languages differ; the credit summary quotes the PDF-language line in curly quotes |
| R-8 | en-US dates | "Nov 7, 2026" (US order, spec D309 (2)) |
| R-9 | **en-GB dates "unchanged"** (11:31–11:33, API 36, app locale en-GB) | Same seed (`report-three-months`, 7 Sep – 6 Dec), 1.6.0 debug, then `install -r` 1.7.0 debug, 3-month PDF each. Text diff: **only "Sep" → "Sept"** (header and 4 rows; CLDR en-GB abbreviation, which the spec's locale-pattern rule gives) and one cell wraps differently (new column widths). Every other date, the 24 h times and the month names are identical. `pdfcheck`: OK (`pdfs/gb-160-3m.*`, `pdfs/gb-170-3m.*`). Not a defect: the spec asks for the locale's pattern, the release notes make no date claim |
| R-10 | 200% font, API 26 | Your data CSV line in fr and de, portrait and landscape; Language dialog in fr, portrait and landscape (scrolls, no cut; not scrolled to the selection, known #359 S4); PDF row and helper in fr (`shots/f200-*`) |
| R-11 | TalkBack, API 36 | "PDF language. Português (Brasil). Button", helper read; "Language. Match the phone. Button" (`raw/tb-*-speech.txt`) |
| R-12 | Medical spot check (medical-reviewer) | PASS on p01–p05, p09, p10. The three PDF types it had not seen are R-1, R-2 and R-4/R-5 above |

## Monkey: R8 on Migrely_QA_API_36 (emulator-5582)

| Run | Command | Result |
|---|---|---|
| M-1 | `qa/monkey.sh 20261206 5000` (throttle 50, `pm clear` first) | 5000 injected, finished in 70.8 s. **0 crashes, 0 ANRs**, 0 crashes of other apps |
| M-2 | The same script with `--throttle 150` only (`bin/monkey150.sh`) | 5000 injected, finished in 185.7 s. **0 crashes, 0 ANRs**, 0 crashes of other apps |

Both runs switched Do Not Disturb on (zen_mode 0 → 1). The script restored it, and it read back 0.

## Seen, not filed

- **en-GB PDFs say "Sept"** where 1.6.0 said "Sep". This is CLDR's en-GB form, and the spec's rule asks for it. A
  lead note expected "en-GB unchanged"; that note is the only thing it contradicts.
- **ru-RU phone with bare "English":** dates read "Sun, Dec 6", not the "6 Dec" of EC-L10N-61. "Match the phone"
  shows the same, so the pick behaves as the spec says (same as Match the phone); only the example in the BRD row is
  off. A note for product-manager, not a defect.
- PDF text extraction shows ligatures ("Aﬃchage"), as 1.6.0's English PDF does. It is the font, not the text.
- On API 26, Spanish PDF dates use full month names (the platform's pattern on that version).

## What these checks do not prove

- **Not a Play install.** The device rows used QA's R8 APK, built from the same SHA and signed with the debug key.
  S-10 checked the upload AAB statically (manifest, certificate, resources, backup rules, sizes from bundletool), but
  no APK made from the AAB was installed on a device, and Play's own re-signing and delivery were not seen. bundletool's
  sizes are estimates of Play's download; Play's real numbers show in the console after the upload.
- **Portuguese library strings:** `localeFilters` keeps plain `pt`. 20 library strings that 1.6.0 shipped only as
  pt-BR and pt-PT (Google Play services' availability texts and 4 View-Material labels such as
  `bottomsheet_drag_handle_content_description` and `error_a11y_label`) now fall back to English for Portuguese
  users. Migrely's main code uses neither (View Material only in the debug billing simulator; no Play services
  dialog), and the Compose `m3c_*` strings are complete in all five, so no visible effect was found. Seen, not filed.
- **en-GB was set per app, not phone-wide.** The API 36 emulator did not take a phone-level en-GB (`persist.sys.locale`
  with a framework restart, a zygote restart, and Custom Locale, which this image lacks). The app reads the same
  formatting locale either way, but the phone-level path was not seen.
- **Android 8.1, real phones and other OEM backup transports** were not run. B-1 used the local transport on 8.0.
  Google's cloud transport and device-to-device transfer were checked only statically (S-3).
- **Monkey** stays inside the app with 5000 seeded events from a fresh, Free, empty state. It does not reach Premium
  screens, the PDF, or long sessions; it proves no crash or ANR on that path only.
- **Instrumented tests** ran on API 36 only. The 4 `MigrelyIconButtonPressedTest` failures hide what those tests check
  on this AVD (#285).
- **TalkBack** speech was checked on two rows. Spoken language for each endonym depends on the screen reader (D310 (10),
  known limit).
- One run per row, except monkey (two throttles) and L-4 (three tags plus a control). Every row passed, so there was
  nothing to disprove.

## Carried over or deferred

- **Carried from the 1.6.0 GO (not rerun):** the a11y audit and the whole-app Maestro regression (nightly on
  `develop`; the audit script is pinned to 5580, which another project holds), edge-to-edge rows, and screens the diff
  does not reach.
- **Deferred to the monthly S3/S4 batch:** #359 (dialog not scrolled to the selection at 200% landscape) and the other
  open S3/S4 issues.
- **Known limit, accepted (R08):** the launcher shortcut label stays in the phone's language.

## Residual risks

- A Play-side difference in delivery. Judged low: S-10 shows all 5 languages in the single base module and a size
  growth of about 84 KB for an English phone.
- The privacy policy date "12 December 2026" becomes wrong if the release slips past that day.
- Clinician sign-off (T31) stays open. The translated PDF's medical sentences rest on medical-reviewer's read.

## Device state

- **Migrely_QA_API_36 (5582):** Migrely uninstalled (it was not installed at the start); seed files removed from
  Download; `QA_SERIAL=emulator-5582 qa/reset_device.sh` exit 0, equal to `logs/baseline-36.txt` (font 1.0, rotation 0,
  auto-rotate 1, zen 0, airplane 0, navigation_mode 2, locale en-US, Asia/Tashkent); `persist.sys.locale` and
  `system_locales` back to en-US; adb unrooted (uid 2000); emulator shut down (`emu kill`, 11:39).
- **Migrely_QA_API_26:** the 1.4.0-era vc16 build reinstalled (its original data was not saved). Backup Manager
  disabled again, font 1.0, rotation 0, auto-rotate 1, locale en-US, zen_mode 3 as at the start, adb unrooted, shut
  down.
- The v1.6.0 control worktree `migraine-app-qa-170-base` was removed. The QA worktree `migraine-app-qa-170` had no
  product change (`git status` clean at 4f70fca2) and was removed after S-10. S-10 used no device.
