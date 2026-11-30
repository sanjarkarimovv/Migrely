# Release Go/No-Go: Migrely 1.4.1 (versionCode 17)

## Decision

**QA, 2026-11-30: GO** for `release/1.4.1` @ **da55e1d932630bbe1613fd399e6a30681bca4fca**,
AAB `Migrely-1.4.1-17.aab` sha256 `5fb790c854db11c15ef8edd27a1618876a836dc0dd20276761d35b1ec834e224`.

- Run under the owner's speed mode (HANDBOOK 1a, 2026-11-30): time-boxed to 2 hours, scoped to what the diff reaches
  plus one smoke walk. The rule of 2026-11-09 applies: the rest carries over from the last GO.
- **No product file changed since the merged tree QA accepted.** The only app-reachable change since b8d5f88e is the
  version bump.
- Every row below passed. No issue was filed. **No S1 or S2 is open** (`gh issue list --state open`: 29 open issues,
  none labelled S1 or S2, 2026-11-30 11:40).

## Scope: what the diff reaches

| Range | App-reachable paths (`git diff --name-only`) | Status |
|---|---|---|
| v1.4.0 → b8d5f88e (#288, #280, #279) | settings `ExternalAppLauncher.kt`, `SettingsPages.kt`, settings `strings.xml` (en, de), tests and test helpers | QA GO on the merged tree b8d5f88e, 2026-11-27 |
| b8d5f88e → 1f06e038 (develop) | none: `qa/fixtures/crash-browser/` (#295), `website/`, `openspec/` (#297), `docs/BRD.md`, `docs/release/{play-links,privacy-policy.*}` | not in the APK |
| 1f06e038 → da55e1d9 (release) | `app/build.gradle.kts`: `versionCode 16 → 17`, `versionName "1.4.0" → "1.4.1"`; `docs/release/whats-new.md` | checked here |

`git merge-base --is-ancestor b8d5f88e da55e1d9` holds. The 1.4.0 control AAB was built from 53ca8d4b, and
`git diff 53ca8d4b v1.4.0` is empty.

## Builds

Universal APKs made by QA from the release AABs with `bundletool build-apks --mode=universal` (R8 code from the AAB,
signed with the local debug key, so the update is a real `install -r`):

| APK | From | sha256 |
|---|---|---|
| `new.apk` (candidate) | `Migrely-1.4.1-17.aab` (`5fb790c8…`) | `5aad58a3bb8bb5a752f21db1dd7ba8e7e4f930a3da1fd2820a5a16cdee14f5f9` |
| `old.apk` (control, update base) | `Migrely-1.4.0-16.aab` (`eada74ce…`, tree = v1.4.0) | `3d75a2f5d4a0693362a43a1faeaeed3d73858e93ae9becfc3ff611b311324c41` |

Evidence: `migrely-work/qa-rel141/` (`apk/`, `logs/`, `raw/`, `shots/`, helpers in `bin/`).

## Static rows

| Row | Result |
|---|---|
| S-1 Identity (`aapt2 dump badging`) | candidate `com.migrely.app`, versionCode 17, versionName 1.4.1, not debuggable. Control reads 16 / 1.4.0 |
| S-2 Permissions (APK, `aapt2 dump permissions`) | sorted lists equal to 1.4.0 (diff exit 0). 6 uses-permission: ACCESS_NETWORK_STATE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED, WAKE_LOCK, BILLING, DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION. **INTERNET: 0 lines** |
| S-3 Permissions (AAB, `bundletool dump manifest`) | 6 names, equal to the 1.4.0 AAB (diff exit 0), INTERNET 0 |
| S-4 Merged manifest, AAB against AAB | the only differing line is the `<manifest>` tag: versionCode 16 → 17, versionName 1.4.0 → 1.4.1 |
| S-5 Gate (carried, verified) | engineer's gate on da55e1d9 with a clean tree (`HEAD=da55e1d9… status=[]`): `assembleDebug test ktlintCheck detekt lint :app:checkReleasePermissions`, BUILD SUCCESSFUL, GATE_EXIT=0. QA summed the JUnit XML written by that run: **4022 tests, 0 failures, 0 errors** |
| S-6 After the tag | `git diff da55e1d9 v1.4.1` must be empty; QA checks it when the tag exists |

## Device rows: emulator-5580 (Migrely_QA_API_36, API 36), host load 2 to 8

| Row | Result |
|---|---|
| D-0 Negative control for the version check | `bin/vcheck.sh 1.4.1 17` on the installed 1.4.0 R8: "installed versionName=1.4.0 versionCode=16; VCHECK FAIL", **exit 1** |
| D-1 Base | 1.4.0 R8 installed over the device's existing diary (one active migraine, started Fri 22:13). It opened on the active screen; the migraine was ended on 1.4.0 (Moderate) |
| D-2 Update | `install -r new.apk`, app not opened first. Device base.apk sha256 = host `5aad58a3…`. `firstInstallTime` unchanged (real update). `vcheck.sh 1.4.1 17`: **VCHECK PASS, exit 0**, not debuggable |
| D-3 Data kept | first open of 1.4.1: Home lists "Migraine from Fri 10:13 PM to 11:35 AM, peak 6 out of 10", the attack written by 1.4.0 |
| D-4 Log one attack | Migraine started → Severe → Migraine ended. Home: "Migraine from 11:36 AM to 11:37 AM, peak 9 out of 10", summary "2 migraines today. Peak: severe." After a force stop, the database (root read) holds both attacks with end times |
| D-5 #288 summary | Settings → Warning signs reads exactly "When to call your local emergency number and when to get urgent medical advice". Control: 1.4.0 R8 read "When a headache needs urgent care" on the same device. Version row: 1.4.1 |
| D-6 #280 Share | chooser opens in Migrely's task #16214; Messages opens in its own task #16215; one Back returns to Migrely Settings, same activity record (no restart) |
| D-7 #280 Rate | no Play Store handler on this image (`pm resolve-activity market://…`: none), so the web fallback opened `play.google.com/store/apps/details?id=com.migrely.app` in Chrome's own task #16217. Back returned to Settings, same activity record: run 1 took two Backs, runs 2 and 3 one Back each. The extra Back in run 1 was consumed inside Chrome; Migrely's task was intact throughout |
| D-8 #280 privacy policy (extra) | "Read the full privacy policy" opened migrely.health/privacy in Chrome's task #16217; one Back returned to Migrely's Privacy page |
| D-9 Crash buffer | `logcat -b crash` since the update: 0 lines for Migrely or FATAL |

The release notes (`whats-new.md`, 138 characters) match what D-5 to D-8 show. QA did not re-review the #288 wording
for medical accuracy; the notes add no health claim of their own.

## What these checks do not prove

- **Not the Play-signed build.** The APKs are universal builds made from the AAB and signed with the local debug key.
  Play re-signs and splits the AAB. The code and resources are the AAB's, but install from Play is not tested.
- **Rate through the Play Store app is not tested.** The QA image has no handler for `market://`; only the web
  fallback ran. The engineer's walk on 5570 did not reach it either. The Play-app path rests on the #280 acceptance
  and its unit tests, not on a device run of this build.
- **The update ran from the 1.4.0 R8 over data first written by a debug build** of the same schema, not from a
  Play-installed 1.4.0 with months of data. The schema did not change between v1.4.0 and da55e1d9.
- One device, one API level, English, default font and display size, portrait, one run of each row (D-7 three runs).

## Carried over or not checked (speed mode)

- **Carried over from the last GOs (1.4.0 on 2026-11-25, #288/#280/#279 on b8d5f88e on 2026-11-27):** API 26,
  TalkBack, 200% font, landscape, German, instrumented tests, a11y audit, monkey, the full regression and Maestro
  suites. None of them can change behaviour from a version bump; they were not rerun.
- **Not checked:** permissions on a Play-installed release, the upgrade from 1.3.x or older directly to 1.4.1.

## Residual risks

- A Play-side difference (signing, splits) that a local universal APK cannot show. Judged low: the diff is a version
  bump, and the same R8 code passed the 1.4.0 and b8d5f88e checks.
- Rate on a phone with Google Play is proven only by the earlier acceptance of #280, not on this build.
- Known and pre-existing, not from this diff: Play Billing's `datatransport` library still creates its local events
  database (seen on 1.4.0 and 1.4.1); without INTERNET it cannot send anything (BRD D166 point 6, 1.1.1 H9).

## Device state

`adb root` was used for data reads and undone (`id -u` = 2000 after). Font, animation scales, size, density, locale,
rotation, accessibility services and airplane mode read the same before and after. 5580 now holds the 1.4.1 universal
APK with the test diary; the diary as found is kept at `migrely-work/qa-rel141/raw/mig-before.tar`. The emulator was
shut down (`emu kill`, PID 69668 gone).
