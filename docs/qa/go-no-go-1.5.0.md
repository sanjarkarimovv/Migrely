# Release Go/No-Go: Migrely 1.5.0 (versionCode 18)

## Decision

**QA, 2026-12-03 15:50: GO** for `release/1.5.0` @ **779f84d2435a05c6e8808c277f822184044091aa**.

- Speed mode applied (HANDBOOK 1a, BRD D304 (14)). The run was time-boxed to 2 hours and took 1 hour, 14:54 to 15:50.
  It covered what the diff since v1.4.1 reaches, plus one smoke walk. Everything else carries over from the 1.4.1 GO
  of 2026-11-30.
- **D305 acceptance 1 passes in all five languages** (en, de, es, pt, fr). The "Still going?" bullet in
  `docs/release/whats-new.md` **stays**.
- No new defect was found and no issue was filed. QA retested #318 (S2) on this SHA and closed it with the evidence.
  **No S1 or S2 is open**: `gh issue list --state open` at 15:46 shows 31 open issues, none labelled S1 or S2.
- The verdict covers the SHA. No upload-signed AAB of 1.5.0 existed during the run. **S-6, S-7 and S-8 were closed
  on 2026-12-03 after the tag: all pass** on `Migrely-1.5.0-18.aab`, sha256
  `5cce5b3163485fdfdd9c1c84fba33baf533698ca3f988cda104a798cca425e08`.

## Scope: what the diff reaches (v1.4.1 2acfe7fb → 779f84d2)

| Change | Reaches | Rows |
|---|---|---|
| es, pt-BR and fr in `:app` and 11 feature ui modules (#311, #312, #313, #315, #317) | every screen's text, date and number formats, `locales_config`, the PDF note on the paywall and report | S-3, D-5 to D-12, A-1 to A-3 |
| German warning sign item [8] (#317, D304 (18)) | Settings › Warning signs (de) | D-9 |
| English paywall string `subscription_pdf_language_note` | shown only when the app is not in English | D-11 |
| #318 fix (PR #319, D305): the "Still going?" card above the rain card when due | attack mode, all layouts | D-6, D-7, D-8, A-2 |
| Version 18 / 1.5.0, docs, `ios/`, `website/`, `openspec/` | `ios/`, `website/` and `openspec/` are not in the APK | S-1 |

## Builds (made by QA from 779f84d2, clean detached worktree `migraine-app-qa150`)

Built with `nice -n 19 ./gradlew --max-workers=2 :app:assembleDebug :app:assembleRelease :app:checkReleasePermissions`:
BUILD SUCCESSFUL, exit 0. There is no `keystore.properties` in the QA worktree, so the R8 build is signed with the
local debug key, the same key as the 1.4.1 control.

| APK | sha256 |
|---|---|
| `r8-779f84d2.apk` (R8 release, candidate) | `99166a212c363ee3527930d73a8d60d956b6a4fe8b74ecca3c08264a8e39d447` |
| `debug-779f84d2.apk` (simulated store, used for money rows only) | `a1d040af1d431015348efc1b17832a92847fadc2374928d93901b19343f94e6f` |
| `old-141.apk` (control and update base: the 1.4.1 universal from the 1.4.1 AAB) | `5aad58a3bb8bb5a752f21db1dd7ba8e7e4f930a3da1fd2820a5a16cdee14f5f9` |

Evidence: `migrely-work/qa-150/` (`apk/`, `logs/`, `shots/` (png and dump per capture), `raw/`, helpers in `bin/`).

## Static rows

| Row | Result |
|---|---|
| S-1 Identity (`aapt2 dump badging`) | R8: `com.migrely.app`, versionCode 18, versionName 1.5.0, not debuggable |
| S-2 Permissions (`aapt2 dump permissions`, R8) | 6 uses-permission, **sorted list equal to 1.4.1** (diff exit 0), **INTERNET 0**. `:app:checkReleasePermissions` ran in QA's build: exit 0. The engineer's merged release manifest for 779f84d2 contains INTERNET 0 times |
| S-3 Untranslated strings (`bin/static_scan.py`) | 800 English keys in 12 modules. Missing: **0** in es, pt, fr and de. Values equal to English: es 6, pt 4, fr 17, de 11, all legitimate (Aura, Alcohol, Stress, Premium, Migrely Premium, fr "Migraine", "Notes", "Version", "Triptan", "%d migraines"). **Control:** English against itself flags 767 of 800 |
| S-4 Gate (carried, checked) | The engineer's gate on 779f84d2 (`--no-build-cache`; log header `HEAD 779f84d2…`, `gate exit=0`; release worktree clean). QA summed the JUnit XML that run wrote after 14:49: **644 files, 4199 tests, 0 failures, 0 errors, 0 skipped**. 86 unit-test tasks executed. The only 2 that were up to date (`:architecture:instrumentation-test:test`, `:features:review:ui:test`) have no unit tests |
| S-5 Open S1/S2 | 0, after #318 was retested and closed (see D-6) |
| S-6 After the tag (**closed, PASS**) | Tag `v1.5.0` (object 55b114fa) points to merge commit 39b570b5 (PR #321). `git diff --quiet 779f84d2 v1.5.0`: exit 0, **empty** |
| S-7 AAB permissions (**closed, PASS**) | `bundletool dump manifest` on `migrely-work/release/150/aab/Migrely-1.5.0-18.aab` (QA's sha256 matches the one above): exit 0, versionCode 18, versionName 1.5.0. **6 uses-permission, sorted list equal to the 1.4.1 AAB** (`diff` exit 0) and equal to QA's R8 APK. **INTERNET 0**. Evidence: `migrely-work/qa-150/aab/` |
| S-8 AAB tree (**closed, PASS**) | `built-sha.txt` next to the AAB reads `779f84d2435a05c6e8808c277f822184044091aa`, the SHA this GO covers. With S-6, the AAB tree equals the tag's tree |

## Device rows: emulator-5580 (Migrely_QA_API_36, 1080x2400, 420 dpi), host load 3 to 25

| Row | Check | Result |
|---|---|---|
| D-0 | Negative control for the version check | `vcheck.sh 1.5.0 18` on the installed 1.4.1: **VCHECK FAIL, exit 1** |
| D-1 | 1.4.1 R8 with the 1.4.0/1.4.1 diary. Daily reminder switched on | WorkManager spec `4842e964` ReminderWorker ENQUEUED, due 20:00. JobScheduler job earliest +5h2m |
| D-2 | `install -r` of the 1.5.0 R8 over it | Device base.apk sha256 = host `99166a21…`, `firstInstallTime` unchanged (a real update), **VCHECK PASS** |
| D-3 | Reminder kept after the update (first open in es) | Same spec `4842e964`, ENQUEUED, due 20:00, job +5h1m |
| D-4 | **Smoke walk, es, 100%** | Home in Spanish. "Empezó la migraña" → Intenso → "Medicamento tomado" → added Ibuprofeno (Analgésico simple), "Se anotó Ibuprofeno: 14:58" → "Terminó la migraña". Home shows "Migraña de 14:58 a 14:59, dolor máximo 9 de 10". History December lists today. **November shows the 4 migraine days written by older versions** (27 to 30 Nov). The report screen opens. On R8 without Play it shows "Premium todavía no está disponible en tu región" and the line "El informe en PDF para tu médico está en inglés." |
| D-5 | English-text scan (`bin/scan.py`: English source fragments plus English-only function words) | **es 36 dumps / 491 strings: 4 flagged. pt 39 / 542: 1. fr 44 / 582: 1.** Every flag is expected: the URL `migrely.health/privacy` (es, pt, fr) and the quoted PDF credit line "Made with Migrely, a personal migraine diary app…" on the es report screen (the PDF is English by design, D304 (11), and the screen says so). **Control: en-US, 16 dumps / 322 strings: 226 flagged** |
| D-6 | **D305 acceptance 1**: attack mode, check due (attack set to 73 h by sqlite), portrait, 200%, R8, first view (`bin/d305.py`: title present, 72-hour line present and ending above the first answer, card is the first node) | **PASS in en, de, es, pt, fr.** Line [95,329][985,622] in all five, first answer from y 643. **Control 1:** 1.4.1 R8, same data, de, due: **FAIL**, the rain card is first and the card is not on screen. **Control 2:** 1.5.0, es, not due: **FAIL**, no card. The rain card is first at y 443, which is the unchanged layout (acceptance 3) |
| D-7 | D305 acceptance 4 sample, pt, debug | "Sim, continua": the card leaves, the rain card is at the top (y 443), `long_check_confirmed_epoch_millis` is set |
| D-8 | First-10 safety card ("first 10" pain), es, pt, fr, 200% portrait | Card shown in each language: title, emergency-number sentence, dismiss ("Entendido", "Entendi", "Compris"), whole on first view |
| D-9 | Warning signs page, 200% (`bin/ws_check.py`: every sentence and list item of that language's resources on screen) | **16/16 in de portrait, de landscape, es, pt and fr.** **Control:** es resources against the pt dumps: 0/16. **German item [8]** "Ein Schlag auf den Kopf oder eine Kopfverletzung in den letzten 3 Monaten" wraps whole, 3 lines in portrait and 3 lines in landscape, no cut word (seen on the screenshots) |
| D-10 | Overuse card and indicator, Ibuprofeno on 15 of the last 30 days, es, pt, fr, 200% | Home card: the title is on first view in all three. The body and the "Got it" button follow after a scroll of the upper area (fr checked: "Compris" reached). History indicator "Últimos 30 días / Últimos 30 dias / 30 derniers jours" with the 15-day row and the doctor line |
| D-11 | **Money, debug simulated store, 200%** | **es:** paywall with the PDF-in-English line, 3 plans, renewal text → trial → "Tu prueba gratis ya está en marcha / Termina el 10 de diciembre de 2026…" → Settings "Prueba gratis / La prueba termina el 10 de diciembre de 2026 / Gestionar suscripción". The report screen with Premium opens: ranges, notes, credit switch, "Crear informe", "El PDF está en inglés." **pt:** after the store reset, Restore gives "Grátis" and "Nenhuma compra foi encontrada…". Monthly "Assinar" → pay later → "Pagamento pendente / O Premium é liberado quando o Google Play confirmar…" on the paywall and in Settings → `complete-pending` → "Premium · mensal / Mudar de plano / Gerenciar assinatura". **fr:** "Gratuit", "Aucun achat n’a été trouvé…" → "Acheter en paiement unique" → "Vous avez Premium / Merci. Vous gardez Premium." → Settings "Premium · achat unique / Vous le gardez" |
| D-12 | Crash buffer for the whole session (boot at 14:55) | `logcat -b crash`: **0 lines** |

## Device rows: emulator-5582 (Migrely_QA_API_26, Android 8.0)

| Row | Check | Result |
|---|---|---|
| A-1 | Update 1.4.0 → 1.5.0 R8 (`install -r`), phone language fr-FR (system locale; Android 8 has no per-app language) | Home in French ("Jeudi 3 décembre", "Début de la migraine"). The app follows the phone language |
| A-2 | Attack mode → Sévère → check due by sqlite → 200% | **D305 acceptance 1 PASS (fr)**: line [95,264][985,557], first answer from y 578. "Fin de la migraine" ends it. Home: "Migraine de lun. 14:43 à 15:44, douleur maximale 9 sur 10" |
| A-3 | Warning signs at 200%, English scan | 16/16. Scan: 9 dumps, 121 strings, 0 flagged |
| A-4 | Crash buffer | The only FATAL is `com.android.phone` (DeadSystemException), caused by QA's framework restart for the locale change. **0 lines for Migrely** |

## Not app defects (seen, not filed)

- **Debug-only:** prices show the generic currency sign "¤" when the per-app language has no region (`es`, `pt`,
  `fr` on an en-US phone), because the debug simulator formats with `NumberFormat.getCurrencyInstance(locale())`. The
  release build shows Play's own formatted price. The engineer's S2 to S4 rows show real currencies with regional
  locales. The simulated purchase sheet is English and is debug-only.
- Already known and not re-filed: #314 (U+202F in 12-hour times) and #316 (F1, F2, F4 combination layouts). The
  overuse card body needs a scroll of the upper area at 200%. That is the existing Home layout, and the missing scroll
  cue is the S3 that ux already noted in `f5-ux.md`.

## What these checks do not prove

- **Not the upload-signed AAB or a Play install.** The R8 APK was built locally from the same SHA and signed with the
  debug key. Play re-signs and splits. S-7 checked the AAB's manifest only. QA did not install the AAB or
  bundletool-built APKs from it on a device. S-8 rests on the engineer's `built-sha.txt` and was not rebuilt to
  compare bytes.
- **Text checks are as strong as their detectors.** Detector A finds English that the app's own English strings
  contain; detector B finds 57 English-only words. English that matches neither would pass, for example a
  single English noun hard-coded in code that is not an English resource. The screens covered are home, attack mode,
  attack details, the first-10 card, History, Insights, Settings and its pages (Reminders, Your data, About, Privacy,
  Track periods), Warning signs, the overuse card and indicator, Log medication, My medications, Add a past migraine,
  the paywall and its states, and the report screen. **Not covered:** onboarding, notifications (reminder, medication
  prompt), the backup and import flows, CSV, dialogs and pickers (the date/time picker text comes from Material),
  error messages, the Doctor visit flow, the PDF itself.
- **Notification text in es, pt and fr was not seen.** The reminder kept its schedule across the update, but it did
  not fire during the run.
- **"Whole" wrap** of item [8] and of the 72-hour line was judged on screenshots and bounds, on one screen size (1080x2400,
  420 dpi). 360 dp-wide phones and fonts between 100% and 200% were not walked.
- One device run per row, no reruns: every row passed on its first run, so there was nothing to disprove. Rows needed
  `adb root` and sqlite to make the 72-hour check due and to seed intakes. Real 73-hour attacks and real intake
  history were not used.
- Android 13+ with the **phone** language set to es, pt or fr (without a per-app language) was not run here. The
  engineer's S1 to S8 rows cover it on 5570.
- The update was run from 1.4.1 (API 36) and 1.4.0 (API 26) only. Updates from 1.3.x or older were not run.

## Carried over (speed mode) or deferred

- **Carried from the 1.4.1 GO and the engineer's evidence (sample-checked, not rerun):** TalkBack (the engineer's
  R15 plus the Robolectric `HomeTalkBackWalkTest` and `AttackModeLongCheckOrderTest` in the 4199-test gate),
  instrumented tests, the a11y audit, monkey, Maestro suites and the whole-app regression. The engineer's
  localization walk W1 to W58 and S1 to S10 (`l10n-150/walk.md`) and the #318 walk R1 to R18 (`bugfix-318/walk.md`)
  were read, not repeated.
- **Deferred to the monthly S3/S4 batch:** #316 F1, F2 and F4, and #314.

## Residual risks

- A Play-side difference (signing, splits, language splits). App bundles split strings by language. A Play install
  on a phone set to es, pt or fr gets its strings from a language split, which a universal APK cannot show. Judged
  low, because Play installs the splits for the device's languages. But the **per-app language picked in Android 13+
  Settings after install** depends on Play downloading the new language split. If the split is missing, the app shows
  English until Play fetches it. This was not tested and cannot be tested without Play.
- Copy quality (medical meaning, tone) in es, pt and fr was not judged by QA. It rests on `medical-reviewer` and the
  engineer's walk. The clinician sign-off (T31) is open.
- Play Billing's `datatransport` events database still exists, as on 1.4.x. It is known and cannot send anything
  without INTERNET.

## Device state

5580: 1.4.1 R8 reinstalled (`install -r -d`). App data restored from `raw/mig-before.tar`: `diff -r` before against
after is equal. App locale reset to none. Settings (font, rotation, animation scales, accessibility, airplane, locales,
night mode, size, density) equal to `logs/baseline-5580.txt`. adb unrooted (uid 2000). Emulator shut down.
5582: 1.4.0 reinstalled, data restored (`diff -r` equal), system locale en-US and `persist.sys.locale` en-US
restored with a framework restart, font 1.0. Settings equal to `logs/baseline-5582.txt`. adb unrooted. Emulator shut
down. The QA worktree `migraine-app-qa150` has no product change.
