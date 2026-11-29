# Pills Reminder 1.1.0: Acceptance record

| | |
|---|---|
| **Status** | In progress: L6 passes; L1–L5 and L7 to do |
| **App** | Version 1.1.0 (`versionCode` 2), release build, signed |
| **Commit** | The app's code as of `22b431d` ("P9 T9: version 1.1.0, versionCode 2") |
| **APK SHA-256** | `9319b0400095e7029bde498d9658437e79ee909a3e24c3794eff0f01f53069fd`: the build checked here, from `22b431d` |
| **Certificate** | `CN=Pills Reminder`, RSA 4096; SHA-256 digest `d28df13a9531debbba7c7d73eb2305121cea03bce885157ae533b4c4a263a5e7`, the same key as 1.0.0 |
| **Specification** | [SPECIFICATION.md](../../SPECIFICATION.md) v0.16 |
| **How** | [P9 SPEC](SPEC.md) §6.2: checks L1–L7 |

This record says how each requirement that release 1.1.0 adds or changes was checked: by the automated tests of P9, and by hand, on the phone, with the signed release build. The requirements 1.0.0 accepted are in [P8's record](../P8-integration/ACCEPTANCE.md); 1.1.0 changes no reminder timing. The repository is public, so this record holds times and conditions only: no treatment from real use, and no device serial number.

## 1. Devices

| Device | Details |
|---|---|
| **Phone** | POCO F3 (`M2012K11AG`), Android 13 (API 33), HyperOS `OS1.0.6.0.TKHEUXM`. Spanish (`es-ES`), Europe/Madrid, 24-hour clock. 3-button navigation. |
| **Emulator** | `PillsReminder_API_36`: Android 16 (API 36), Google Play image. English (US), no 24-hour setting of its own, so English times are 12-hour and Spanish ones 24-hour (P9 T5). Same screen as the phone. |

## 2. The build

Checked on the PC on 29 November (P9 T9):

- **Signature:** `apksigner verify` says it verifies with the v2 scheme, one signer, `CN=Pills Reminder`, the certificate digest above: the key of 1.0.0, so 1.1.0 installs over it.
- **Manifest:** `versionCode` 2, `versionName` 1.1.0; no `android:debuggable`; `allowBackup="false"`; the permissions of plan §3 only (`POST_NOTIFICATIONS`, `USE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, and AndroidX's own `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`), no `INTERNET`; only `MainActivity` exported; the same three receivers as 1.0.0, not exported. New in 1.1.0: `android:localeConfig`, whose generated file lists `en` (the default) and `es`, and nothing else (`D-19`).

## 3. Automated tests

At the app's code with its tests (`e1fbf28`; `22b431d` changes only the version), on 29 November:

| Suite | Where | Result |
|---|---|---|
| Unit tests, `:core` | PC and CI (`./gradlew build`) | 177 passed |
| Unit tests, `:app` (debug), `TranslationsTest` included | PC and CI (`./gradlew build`) | 270 passed |
| Instrumented tests, `SpanishTextsTest` and `EndToEndTest` included | The emulator (Android 16), in English | 61 passed |
| Instrumented tests, `SpanishTextsTest` and `EndToEndTest` included | The phone (Android 13, HyperOS), in Spanish | 61 passed |

`./gradlew build` also runs Android Lint, whose `MissingTranslation`, `ExtraTranslation` and `MissingQuantity` checks are errors (`D-20`): P9 T1 showed each stopping the build. `TranslationsTest` checks the Spanish files against the English ones, and `SpanishTextsTest` the dates and every plural in both languages, on Android's own rules.

## 4. Requirements

"Tests" names the phases whose automated tests cover the requirement. "Checked by" names the acceptance checks of §5.

| ID | Requirement, in short | Tests | Checked by | Date | Result |
|---|---|---|---|---|---|
| NF-8 | English or Spanish; text in resources; the 24-hour setting; day and month names in the UI's language | P6, P9 | L2, L6 | | L6 passes; L2 to do |
| NF-11 | Every text in Spanish, the libraries' too; the user's texts as written; the debug tools in English | P9 | L1, L2, L3 | | To do |
| NF-12 | Spanish for a Spanish phone, English for any other language; Android's setting for the app, opened from Settings | P9 | L1, L4, L6 | | L6 passes; L1, L4 to do |
| NF-13 | Spain's Spanish with "tú"; the settings' names as the phone shows them | P9 (the user's review, T7) | L2, L7 | | To do |
| NF-14 | Every screen meets NF-7 in Spanish, at large font sizes too | P9 (galleries, T5 and T6) | L5 | | To do |

## 5. Checks

### L6. The emulator: English, any other language, Spanish (2026-11-29)

The release build, installed with `adb install -r` over the emulator's 1.0.0 release app, which held the specification's example, kept through the update. The app's language set with `cmd locale set-app-locales`.

**English** (NF-12): the phone's language, no language set for the app (`[]`): Home in English, "Today 8:00 AM · 1 h 36 min ago", "Example · 0 of 21", Taken.

**Any other language** (NF-12): `fr`: Home the same, in English. The medicine editor in English, "Sun 29 Nov", "10:00 AM", "21 takes. The last one is on Sun 6 Dec at 2:00 AM."; its date picker in English too, "November 2026", "Sunday, November 1, 2026", "Change to previous month".

**Spanish** (NF-12, NF-8): `es`, with the date picker open: it was rebuilt open in Spanish, "Fecha", "dom 29 nov", "Noviembre de 2026", "Domingo, 1 de noviembre de 2026", "Cambiar al mes anterior". The medicine editor: "Primera toma", "Hora", "10:00", "21 tomas. La última: dom 6 dic, 02:00.": with no 24-hour setting on the emulator, Android takes the hour format from the language, 24-hour for Spanish. With the emulator's clock set to 12-hour for this check, Home read "Pendientes", "hoy 8:00 a. m. · hace 1 h 37 min", "Example · 0 de 21", Tomada: Android's 12-hour Spanish form, with the user's texts as written.

**Afterwards:** the emulator's clock setting removed again (none, as before), and the app's language back to `[]`: Home in English.

**Result:** pass.
