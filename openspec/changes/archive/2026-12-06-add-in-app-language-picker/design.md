# Design

## Context

develop 060afb0d.
- `MainActivity.attachBaseContext` already builds the activity's override from `FormattingLocales`. That reads
  `PhoneLanguages`, which takes `LocaleManager.applicationLocales` first on API 33+, then the system list.
- `StaleLocaleRecreation` recreates the activity on a change and refreshes the channel names.
- `locales_config.xml` lists en, de, es, pt and fr, and the manifest has `android:localeConfig`.
- AppCompat is only in the instrumentation-test module.
- `app/build.gradle.kts` has no `bundle` block, so language splits are on, and no `localeFilters`.

## Decisions

### D1. One store, two backends
`AppLanguageDataSource` (named `AppLanguageStore` in this plan's first version and in tasks 1.1, 1.3 and the proposal; the
code name wins at archive) exposes the current tag and sets it.
- **API 33+:** it uses `LocaleManager.applicationLocales` and `setApplicationLocales`, where an empty list means
  "Match the phone". It holds no copy of its own, so the system page and Settings can never disagree. Settings reads it on
  every resume.
- **API 26 to 32:** it uses one key in the existing settings file. `PhoneLanguages` puts the stored locale ahead of the
  configuration's list, so `FormattingLocaleResolver` applies it unchanged.
- After `set`, the activity recreates through the existing path.

### D1a. Region (code review M1)
- An in-app pick is a bare language tag. The language rule adds the phone's region for formatting, so a bare English
  pick on ru-RU gives en-RU, as "Match the phone" does, and Deutsch gives de-RU (D309's PDF rule).
- A regional tag from the system page (en-GB, es-ES, pt-PT) is read and kept as it is. Tapping the checked language is
  a no-op, so it never overwrites that tag with a bare one (finding I1).

### D2. Migration
On app start on API 33+: if the settings file holds a tag and `applicationLocales` is empty, write the tag to the system
once and delete the key. If the system already has a value, the system wins and the key is deleted. This covers:
- a phone OS update from 12 to 13;
- a restore from an older phone.

### D3. Context outside the activity (API 26 to 32)
- On API 33+ the platform localizes the application context.
- Below that, the notification datasource, the reminder workers, the channel-name refresh and the report strings build
  their text from `createConfigurationContext` with the resolved locale.
- `FormattingLocales.localizedContext` in `app` provides it (planned as `LocalizedContextProvider`).

### D4. Bundle
`bundle { language { enableSplit = false } }` and `androidResources { localeFilters += listOf("en", "de", "es", "pt",
"fr") }`.
- `localeFilters` also removes the libraries' other about 80 languages, which offsets most of the cost.
- Measure `bundletool get-size total` against the v1.6.0 AAB.
- Check that pseudo-locales and en-XA are not wanted in release.

### D5. Not blocked during an attack
- The recreation path is already required to keep attack state (EC-L10N-06).
- The Android 13 system page can change the language mid-attack anyway, so blocking the in-app row would add a rule
  without adding safety.

### D6. Delete all data
- It calls `set(null)` before the existing restart.
- On API 26 to 32 the settings file is deleted anyway. On API 33+ the explicit call is required.

## Risks

- **A launcher keeps the static shortcut in the phone's language.** It is checked on a device and recorded (EC-L10N-54).
- **Bundle size.** It is measured, with a 1 MB ceiling for team-lead.
- **An OEM on API 33+ with an unusual `LocaleManager`.** The emulator is checked, plus the owner's phone if available
  (main session only).
