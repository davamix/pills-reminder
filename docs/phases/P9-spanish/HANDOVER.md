# P9 — Spanish translation and v1.1: Handover

| | |
|---|---|
| **Status** | In progress: all tasks before the merge done; pull request [#10](https://github.com/davamix/pills-reminder/pull/10) is waiting for the user to merge it |
| **Spec** | [SPEC.md](SPEC.md), version v0.4 |
| **Branch** | `phase/p9-spanish` |
| **Last session** | 2026-11-30 |

This document tracks the phase as it's built. Update it at the end of every session, so the next one can continue from here.

## Prompt to start or continue

Paste this prompt into a new Claude Code session to start or continue the phase. When the phase is done, replace it with "Phase done: no prompt needed."

```text
Start or continue phase P9 (Spanish translation and v1.1) of the pills reminder.

1. Use the phase-start skill for P9. Read only docs/phases/P9-spanish/HANDOVER.md and SPEC.md; they contain everything needed.
2. Carry on from "Next steps" in the handover. Work through the tasks in SPEC.md §7 in order, on branch phase/p9-spanish. Commit after each task, once the build passes.
3. Follow SPEC.md. If something in it is wrong or unclear, stop and ask me before changing course. Record every decision or deviation in the handover.
4. T1–T10 are done, and pull request #10 is open: it may have been merged, or have review comments, by now. Deal with any comments on the phase branch. After the merge, T11: the release skill for 1.1.0, only once I've said go; then the phase-close skill. The phone has the release build 1.1.0 with my treatments: ask before changing anything on it. The keystore's password never goes in the repo or in your output.
5. Before the session ends, use the handover skill (or, after the merge, phase-close).
```

## Current state

T1–T10 are done; pull request [#10](https://github.com/davamix/pills-reminder/pull/10) is open, CI passed on `118788a` (run 46474494552). The app is in Spanish on a Spanish phone, follows Android's language setting for the app, which Settings' Language line opens (HyperOS has no menu to it), and its Reminders category's name follows each change when the app opens. Every screen is drawn in Spanish at font scales 1, 1.4 and 2, with four layout fixes, and the user found the wording correct (T7). `./gradlew build` passes (`:app` 270 tests, `:core` 177); every instrumented test passes on the emulator in English and on the phone in Spanish, 61 each (T8, at `e1fbf28`). The signed release build 1.1.0 (`22b431d`) is on the phone over 1.0.0 with the user's treatments, and every row of `ACCEPTANCE.md` passes, L7 included (30 November). README, CLAUDE.md and SPEC v0.4 are done. Left: the merge, then the release (T11) and `phase-close`.

## Next steps

1. Wait for the user to merge #10; deal with any review comments on the phase branch first (the `handover` skill's CI wait after each push).
2. After the merge, with the user's go-ahead, T11: the `release` skill for 1.1.0, from `main`. It builds the APK again from the merged commit (a new SHA-256, the same key `d28df13a…a5e7`), shows the release notes first, tags `v1.1.0`, publishes the GitHub release, and installs it on the phone over the accepted build, keeping the treatments. Record the release in `ACCEPTANCE.md`'s header, as P8 did.
3. Then the `phase-close` skill: P9 `Done` in plan §5.1, SPEC §8 ticked, and the skills review, with Known issues' three items for it (op 10021's first grant, HyperOS's list of blocked installs, the Write and Edit tools and `\u00A0`).

## Tasks

The task IDs come from SPEC.md §7.

| Task | Status | Notes |
|---|---|---|
| T1 | Done | The Spanish files, `TranslationsTest` (8 tests, 10 deliberate bugs caught), Lint's checks shown to fail (5 bugs) |
| T2 | Done | Measured on both devices ("Measurements (T2)"); HyperOS has no menu to the language screen, so the SPEC changes (Decisions) |
| T3 | Done | The `APP_OPEN` reconcile prepares the shade; `RemindersTest` +2 tests, 3 deliberate bugs caught; checked on the emulator and the phone |
| T4 | Done | The Language line in Settings (SPEC v0.3, Q4); `LanguageLineTest`, 3 tests, 3 of 4 deliberate bugs caught (the fourth can't be seen); checked on the emulator and the phone |
| T5 | Done | Gallery in Spanish: Home (10 states), Settings (12), Take (14), at font scales 1, 1.4 and 2, light and dark; two fixes (Decisions); shown to the user |
| T6 | Done | Gallery in Spanish: Treatments (4 states), Treatment (12), the treatment editor (9), the medicine editor (15), at font scales 1, 1.4 and 2, light and dark; the phone once, light and dark; two fixes (Decisions); shown to the user |
| T7 | Done | The user reviewed T5's and T6's sheets and the `values-es/` files: correct as they are, no change (Decisions) |
| T8 | Done | `SpanishTextsTest`, 9 tests, 8 deliberate bugs caught; four English literals read from the resources; `EditStartedTreatmentTest`'s keyboard closed; every instrumented test passes on the emulator (English) and the phone (Spanish), 61 each |
| T9 | Done | Release build 1.1.0 (`22b431d`, SHA-256 `9319b040…69fd`), signed with 1.0.0's key, manifest with the locale config; installed on the phone over 1.0.0 with the user's treatments; L1–L5 on the phone and L6 on the emulator pass (`ACCEPTANCE.md`) |
| T10 | In review | L7 passes (the user's day of use, no wording change); `ACCEPTANCE.md` complete; README and CLAUDE.md; SPEC v0.4; pull request [#10](https://github.com/davamix/pills-reminder/pull/10) |
| T11 | To do | After the merge, with the go-ahead: the release |

## Decisions and deviations

Anything decided during implementation that isn't in SPEC.md, or that changes it. A change to a requirement goes into SPEC.md or SPECIFICATION.md first.

| Date | Decision | Reason |
|---|---|---|
| 2026-11-29 | `lint { error += listOf("MissingTranslation", "ExtraTranslation", "MissingQuantity") }` in `app/build.gradle.kts`. In SPEC v0.4 (§4.1, §4.3.7). | Lint reported the 15 Spanish plurals without `many` as **warnings**, though `MissingQuantity`'s default level is error: it lowers a form that only serves large numbers. The build passed. With the setting, it failed on all 15. |
| 2026-11-29 | Every Spanish plural has a `many` item, with its `other` text ("Cada %d minutos"). | Lint asks for it in Spanish: CLDR's `many`, for a million and its multiples. SPEC §4.3.1 foresaw it. |
| 2026-11-29 | Two counts follow a colon, not the table's "5 registradas": `home_row_progress_no_end` is "%1$s · registradas: %2$s · sin fin", `treatment_progress_no_end` "Tomadas u omitidas: %1$s · sin fin". UI text, so no SPEC change; for the user's review in T7. | They are strings, not plurals, so "5 registradas" would read "1 registradas"; a plural would need a code change, which `NF-8` rules out for a translation. After a colon the word agrees with any count (SPEC §4.3.2's rule). |
| 2026-11-29 | The debug build's `app_name` is `translatable="false"` too, and only `strings_debug.xml` has `tools:ignore="MissingTranslation"`. | The same name in both languages, like the app's; the debug tools' texts stay English (`NF-11`). Without the ignore, Lint found 35 `MissingTranslation` errors in the debug texts. |
| 2026-11-29 | Until T2: `settings_notifications_no_pop_up` names the category's pop-up generically ("haz que la categoría Recordatorios aparezca en pantalla"), `settings_battery_hyperos` names HyperOS's battery saver in lower case, and `settings_autostart` is "Autoinicio". | SPEC §4.3.6: T2 reads the phone's names for these. |
| 2026-11-29 | From T2: `settings_autostart` is "Autoinicio en segundo plano", the title of HyperOS's Autostart list, and `settings_battery_hyperos` names its "Configuraciones de segundo plano", the heading of the app's battery saver page. `settings_notifications_no_pop_up` stays generic: the sentence shows on stock Android too, where the setting has another name (SPEC §4.3.6). | Read on the phone ("Measurements (T2)"). |
| 2026-11-29 | **HyperOS has no menu to Android's language screen for an app** (T2). The user decided: Settings gets a Language line whose button opens that screen (`Settings.ACTION_APP_LOCALE_SETTINGS`); the app chooses and stores no language itself. Changes `NF-12` and its Q24, and plan `D-19`; a SPEC change and a new task, before the rest. | SPEC §4.3.4: "If it doesn't, the phase stops: the user decides again". The screen opened with the intent works on the phone; only HyperOS's menus don't reach it (the user looked). Options offered: this button, the app's own picker (`LocaleManager`), or no choice. |
| 2026-11-29 | T3: the `APP_OPEN` reconcile prepares the shade (`Reminders.reconcile`); `Reconciler.kt`'s comment on `ReconcileTrigger` says so. | T2: the process survives a change of language on both devices, so `Reminders.start()`'s one `prepare()` left the category in the old language. Since a change rebuilds the activity, whose `onStart` reconciles with `APP_OPEN`, the name now changes at once when the app is in front. |
| 2026-11-29 | T5: **the time picker's dialog at a large font** (`TimeField`, `ui/common/DateTimeFields.kt`, P6's) gives its `TimeInput` a least width, `TIME_INPUT_MIN_WIDTH` (264 dp). SPEC §4.1 allows a layout change where a Spanish text doesn't fit. | At font scale 2 the compact input left the dialog about 260 dp wide, and "Aceptar" broke mid-word beside "Cancelar"; English's "OK" fit. Filling the width, or a `fillMaxWidth` modifier on `TimePickerDialog`, took away the dialog's inner padding; a least width keeps it, and the dialog is about 312 dp on the phone's 392.7 dp. |
| 2026-11-29 | T5: two counts keep their word with a non-breaking space after the colon, "registradas: 5" and "Tomadas u omitidas: 5", and "sin fin" gets one in the latter, like the former. | Home's row broke between "registradas:" and its count at font scale 1. |
| 2026-11-29 | For the user's review in T7: the Take screen reads "Tomada", then "Tomada: 16:05" under it. English repeats the same way ("Taken", "Taken at 16:05"), but in Spanish it shows more. `taken_at` also serves the Treatment screen's "Última registrada: hoy 08:00 · Tomada: 08:05", where it reads well. | Seen in T5's sheets. |
| 2026-11-29 | Finding, no change: on the emulator, with no 24-hour setting of its own, the app writes 24-hour times in Spanish ("16:05") and 12-hour in English ("4:05 PM"): Android takes the hour format from the language when the phone has no setting. The phone has one (24-hour). | T5's sheets; `DateFormat.is24HourFormat`. |
| 2026-11-29 | T4's button follows SPEC §4.3.8; its texts: "Language", "The app follows the phone's language, in English or Spanish. You can choose one for this app only.", "Choose language"; "Idioma", "La aplicación sigue el idioma del teléfono, en español o en inglés. Puedes elegir uno solo para esta aplicación.", "Elegir idioma". | The SPEC's suggestions, unchanged. |
| 2026-11-29 | Finding, no change: Android's language screen closes itself after a choice, and the app comes back on Settings, rebuilt in the new language, with the category's name changed (T4's manual check). The screen is in the phone's own language, not the app's: "System default" on the emulator, "Predeterminado del sistema" on the phone, whatever the app's language. | Seen on both devices. Worth knowing for L4 and for driving it over adb. |
| 2026-11-29 | T6: **the medicine editor's first take stacks its date and time from font scale 1.3** (`STACKED_FONT_SCALE` in `MedicineEditorContent.kt`, P6's screen), as Home's rows do (P7), instead of from 1.5 with the pickers' input mode (`isLargeFont`, unchanged). SPEC §4.1 allows a layout change where a Spanish text doesn't fit. | At 1.4, the phone's "big" font, the date's half-width button broke "mié 25 / nov" after the day's number. Not checked in English, whose "Wed 25 Nov" is about as wide. |
| 2026-11-29 | T6: `taken_at` and `taken_on` keep "Tomada:" with its time through a non-breaking space ("Tomada:\u00A0%1$s"), like T5's counts. | The Treatment screen's "Última registrada: hoy 08:00 · Tomada:" broke before "08:05" at font scale 1. Now the line breaks before "Tomada: 08:05". |
| 2026-11-29 | For the user's review in T7: the Treatment card of a medicine with no end reads "Última toma: Sin fin", with a capital after the colon, while the line above reads "Tomadas u omitidas: 5 · sin fin". `no_end` is used only there, so "sin fin" would follow Q1's rule (lower case after a colon). Not changed: wording. | Seen in T6's sheets. |
| 2026-11-29 | Finding, no change: at font scale 2, the editors' titles take two lines ("Nuevo / tratamiento", "Editar / medicamento"), inside the app bar, nothing cut; and "durante 7 / días" can split a count from its unit, at 2 only (fine at 1.4). Readable, as P7's rule asks at 2. | T6's sheets. English's shorter titles fit on one line. |
| 2026-11-29 | T7: the user reviewed the sheets and the Spanish files and found them correct. Every point raised for the review stays as it is: "Tomada" then "Tomada: 16:05" on Take, "Última toma: Sin fin", the counts after a colon and the † terms. | The user's review. |
| 2026-11-29 | T8: `SpanishTextsTest` expects "mar 30 nov 2027" and "Tue 30 Nov 2027", not the SPEC's "lun 30 nov 2027" (§4.3.3, §6.1): 30 November 2027 is a Tuesday, as P6's `DateTimeTextTest` has it. In SPEC v0.4. | A slip in the SPEC; the date's rule (the year when it isn't this year's) is what the test checks. |
| 2026-11-29 | T8: `SpanishTextsTest` checks more than §6.1 lists: every plural of the app is classified as a count, a unit name or the editor's preview, so a new plural can't be left out; a count's text for a million reads like its text for 2 (the `many` form); the unit names differ for 1 and 2; the editor's preview with the language's number format ("1.000.000 tomas", "1,000,000 takes"); "ayer 23:50". Times in 24-hour form, so it passes on any device. | §4.3.7's checks, made concrete. The plural rule for 1 allows a text without its count ("Cada hora", "Every hour"). |
| 2026-11-29 | T8: four English literals read from the resources: `EndToEndTest`'s `PREVIOUS_MONTH` (Material's `m3c_date_picker_switch_to_previous_month`, through `androidx.compose.material3.R`), `ReminderChannelTest`'s "Reminders", `ReminderShadeTest`'s actions and its summary "2 takes due". Lint reports nothing on Material's private string in `androidTest` (SPEC §4.4's question). | The first phone run in Spanish found the summary's literal; a search for literals starting with a capital had missed it. |
| 2026-11-29 | T9, L6: the emulator's clock set to 12-hour (`settings put system time_12_24 12`) for the Spanish step, then removed again (it had none). | With no setting, Android takes the hour format from the language: the emulator writes Spanish times in 24-hour form (T5), so L6's "4:00 p. m." needs the setting. Read both ways and recorded. |
| 2026-11-29 | Finding, no change: with `set-app-locales fr`, the phone shows Spanish, the emulator English. | Android puts the app's languages before the phone's: on the phone `[fr]` falls back to the phone's Spanish, on the emulator to its English. `NF-12`'s "English for any other language" holds for the phone's own language; Android's setting for the app offers only English and Spanish. |

## Measurements (T2)

2026-11-29. **Emulator:** `PillsReminder_API_36`, Android 16, English (US) system. **Phone:** POCO F3, Android 13, HyperOS `OS1.0.6.0.TKHEUXM`, Spanish system, wireless debugging; the debug app freshly installed (it wasn't on the phone), its notifications allowed at the first launch. The app's language set with `cmd locale set-app-locales`, and put back to `[]` on both; the test treatments deleted.

| # | Emulator | Phone |
|---|---|---|
| Locale config | `generateLocaleConfig` with `unqualifiedResLocale=en`: the merged manifest has `android:localeConfig="@xml/_generated_res_locale_config"`, which lists exactly `en` and `es` (default `en`; AGP also writes an `xml-v35` copy without the default). D-19 holds as written. | — |
| A change of language, app on screen | Home redraws at once ("Next takes" to "Próximas tomas"); **the process survives** (same pid). | The same. |
| The category's name, before T3 | Stayed "Reminders" after the change, also with the app opened again; "Recordatorios" only after `end_process` and a launch. | — (T3 was built first) |
| The category's name, with T3 | "Recordatorios" at once after the change, and back to "Reminders" with the language reset. | The same: "Reminders" after `en`, "Recordatorios" after the app opened in Spanish. |
| A reminder posted after a change, same process | In the new language: "2 tomas pendientes", actions "Tomada", "Posponer", "Omitir". | The same: "1 take due" in English, then "1 toma pendiente", "Tomada", "Posponer", "Omitir". |
| Reminders already in the shade | Keep their language after a change, also after the app opens (Q26). | The same. |
| `fr` | English, the date picker's texts too ("Change to previous month"). | Spanish: Android falls back to the phone's language (Decisions). |
| The date picker in Spanish | Rebuilt open, in Spanish: "Fecha", the app's headline "dom 29 nov", Material's "Cambiar al mes anterior", "Cambiar al modo de introducción de texto", day cells "Domingo, 1 de noviembre de 2026"; weeks from Sunday (US region). | — |
| Android's language screen for the app | `ACTION_APP_LOCALE_SETTINGS` opens `com.android.settings/.localepicker.AppLocalePickerActivity`: "Suggested" Español, "System default", English, Spanish's regions. "System default" there set `[]`. Reached in Settings › System › Languages › App languages. | The same activity, "Idioma de la aplicación": "Predeterminado del sistema", "Español (España)", English, Español. English opens its regions; "United Kingdom" set `[en-GB]`, and the app opened in English. **No HyperOS menu leads to it** (the user looked). |
| The settings' Spanish names (§4.3.6) | — | HyperOS's battery page for the app (through the battery request's chooser, "Batería y rendimiento", `com.miui.powerkeeper/.ui.HiddenAppsConfigActivity`): headed "Configuraciones de segundo plano", choices "Sin restricciones", "Ahorro de batería (recomendado)", … Left unchanged. The Autostart list's title, "Autoinicio en segundo plano", is P7's. |
| Installing the debug app | — | Refused three times with `INSTALL_FAILED_USER_RESTRICTED`: HyperOS's prompt (`com.miui.securitycenter/…AdbInstallActivity`) closed itself within 50 ms. The debug app was on HyperOS's list of apps blocked from installing over USB debugging; the user removed it, and the install worked. |

## Known issues

- **`EditStartedTreatmentTest` failed once in the full suite on the emulator** (English, font scale 1, 29 Nov, T5's handover): the note "Changes apply to takes from now on…" was "not displayed" right after `performScrollTo()`; run alone it passed twice. It types into "Every", which raises the keyboard, then scrolled while the window resized (CLAUDE.md, "Compose UI tests"). T8 closes the keyboard first (`closeSoftKeyboard()`); it passed in the three full runs since, on both devices.
- **For the skills review** (`phase-close`): the `phone` skill's install pitfalls could add HyperOS's list of apps blocked from installing over USB debugging, which gives `INSTALL_FAILED_USER_RESTRICTED` with its prompt closing at once (T2).
- **For the skills review** (`phase-close`): on the phone, over wireless debugging, **the first grant of op 10021 after an install doesn't hold**: it reads back `No operations.`, and `instrument` stopped ("still not allowed … Is it installed?"), in T6's gallery and in T8's first suite run, even 3 s and 15 s after the install. A second grant held each time, and the run went on. `instrument` (and `gallery.sh`, which calls it) could grant twice before giving up. By hand: `allow_test_start` once more, then `instrument`.
- **For the skills review** (`phase-close`): the Write and Edit tools write a `\u00A0` typed in a file's text as the raw character (bytes `C2 A0`). In the Spanish XML, Android reads it the same, but the files no longer read like the English ones, and a bugs file's `old` text with the escape no longer matched. T1 wrote the escapes back with a scratchpad script, and wrote `Char(0xA0)` in Kotlin. CLAUDE.md's "Environment" could say so.

- From earlier phases: AGP's Gradle 10 deprecation notice and ktlint's `sun.misc.Unsafe` warnings on JDK 25 are harmless (P1).
- The emulator's debug app keeps two notification categories from P5's probes ("Probe reminders" and `reminders-mutant`). They aren't the app's Reminders category, so L3's and T2's readings of the category's name ignore them.

## Pending wiring

None: no earlier phase left anything for P9, and P9 leaves nothing for later.

## How to verify

- `./gradlew build`: compiles, runs the unit tests (`TranslationsTest` included, from T1) and Lint, whose translation checks fail on a missing Spanish text.
- Every instrumented test: `source .claude/skills/phone/helpers.sh emulator && gradle installDebug installDebugAndroidTest && instrument`, with the debug app's language at `[]` on the emulator (English); the same with `phone` (Spanish), the phone unlocked. On the phone the first grant of op 10021 after the install may not hold: `allow_test_start`, then `instrument` again (Known issues).
- The release build: `./gradlew assembleRelease`, then `apksigner verify --print-certs` (the digest `d28df13a…a5e7`) and the manifest (`release` skill, steps 2 and 3), whose `android:localeConfig` lists `en` and `es` (`aapt2 dump xmltree`).
- The Spanish screens: a throwaway gallery (`screen-gallery` skill) with the debug app at `[es]` on the emulator; T5's and T6's gallery files were in their sessions' scratchpads.
- The Language line by hand: Settings › "Choose language" (or "Elegir idioma") opens `com.android.settings/.localepicker.AppLocalePickerActivity` (`top_activity`); a choice there brings the app back on Settings in that language.
- The app's language on a device: `$adb shell cmd locale get-app-locales <package>`; the category's name: `dumpsys notification --noredact`, in the app's own `AppSettings` section only.

## Session log

Newest first.

### 2026-11-30 (T10, handover)

- Done: L7. The user used 1.1.0 in Spanish from 29 November at 12:20 to 30 November and found the app's and the reminders' texts correct, the rest working as before; no wording change. The phone's events for the app (times only) recorded the day's reminder alerting at 21:00:02.2 and repeating at +10, +20 and +30 minutes, and four removals after the user's answers. `ACCEPTANCE.md` complete: every row passes.
- Checks: `ktlintFormat`, then `./gradlew build`: passes, `:app` 270 unit tests and `:core` 177, no failures, no Lint finding. Instrumented tests not run again: the last full runs, 61 of 61 on both devices, were on `e1fbf28`; since then only the version and documents changed. Manifests and dependencies as on 29 November (same as `main`).
- Pull request [#10](https://github.com/davamix/pills-reminder/pull/10) opened; CI passed on `118788a` (run 46474494552).
- Device state left behind: none changed today; the phone was only read (`app_events`).

### 2026-11-29 (handover)

- Checks: `ktlintFormat`, then `./gradlew build`: passes, `:app` 270 unit tests and `:core` 177, no failures, no Lint finding. `compare-manifests.sh`: debug and release manifests the same as `main` (14 and 11 entries), release dependencies the same (120 libraries); `android:localeConfig` doesn't show there, and T9 read it in the release APK. Instrumented tests not run again: the last full runs, 61 of 61 on the emulator (English) and on the phone (Spanish), were on `e1fbf28`; since then only the version (`22b431d`) and documents changed.
- No pull request yet: L7, the user's day of use, runs until 30 November (done criteria).
- Device state left behind: as in T9's entry; the emulator stopped.

### 2026-11-29 (T10, part)

- Done: README (what 1.1 adds, installing and updating to 1.1.0, 1.1's documents) and CLAUDE.md (the status; the Text convention for English and Spanish; no English literal in instrumented tests). SPEC v0.4 on `main` (Q5, agreed by the user), merged into the branch: the lint setting, "mar 30 nov 2027", L6's 12-hour setting, the test files T8 changed, the debug build's `app_name` and Spanish's `many` items. The Write and Edit tools' `\u00A0` stays a skills-review item (Known issues), not in CLAUDE.md, for the user to decide in `phase-close`.
- L7 runs: the user uses 1.1.0 in Spanish until 30 November.

### 2026-11-29 (T9)

- Done: T9. `versionCode` 2, `versionName` 1.1.0 (`22b431d`); `assembleRelease` signed with 1.0.0's key (`d28df13a…a5e7`); the manifest as 1.0.0's, plus `android:localeConfig` (`en`, `es`). `ACCEPTANCE.md`: L6 on the emulator (about 09:36, the 1.1.0 build over the emulator's 1.0.0 release app), then L1–L5 on the phone with the user, 11:51 to 12:19, all pass. The test treatment "Ejemplo" deleted afterwards.
- Notes: in L3 a tap on the pop-up's buttons reached nothing, as in P8; from the shade it worked. In L4 the group's summary posted in English kept its text after the return to Spanish, as Q26 says of reminders in the shade. Home's warning wasn't seen on the release build (every setting in place); T5's gallery drew it on the phone. The adb server stopped once and the old session's emulator ended with it, leaving its 12-hour setting and the release app's `[es]` from L6: both put back after a restart.
- Device state left behind: **phone**, the release app 1.1.0 (this build) with the user's treatments, its language `[]`, font scale 1.0, light theme; the group summary in the shade reads "7 takes due" until its next post; the debug app as after T8. **Emulator**, the release app 1.1.0 over 1.0.0, both apps at `[]`, no 24-hour setting, font scale 1.0.

### 2026-11-29 (T7, T8)

- Done: T7, the user's review: correct as it is, no change. T8: `SpanishTextsTest` (9 tests); `EndToEndTest`, `ReminderChannelTest` and `ReminderShadeTest` without English literals; `EditStartedTreatmentTest` closes the keyboard before scrolling. `./gradlew build` passes: `:app` 270 tests, `:core` 177, no Lint finding. Every instrumented test: emulator (English, the debug app at `[]`, font scale 1) 61 of 61; phone (Spanish, font scale 1, 24-hour) 61 of 61, after a first run that found the summary's literal (60 of 61).
- Deliberate bugs, `SpanishTextsTest` on the emulator (8 of 8 caught): `es-date-pattern-no-day` (Spanish `date_pattern` `d MMM`) and `es-date-locale-en` (Spanish `date_locale` `en`) by the Spanish dates test and the Spanish preview test; `es-other-count-dropped` (`reminders_summary`'s `other` without `%d`) and `es-many-differs` (its `many` "%d tomas") by the Spanish counts test; `es-unit-one-plural` (`unit_hours`' `one` "horas") by the Spanish unit names test; `es-preview-many-differs` by the Spanish preview test; `es-today-capitalised` ("Hoy") by the Spanish dates test; `en-date-pattern-month-first` (English `EEE MMM d`) by the English dates test and the English preview test. `es-many-differs` shows that Android 16 picks Spanish's `many` form for a million.
- Device state left behind: **phone**, the debug app updated to this build, op 10021 allowed, its language `[]`, no test treatment; no setting changed. **Emulator**, the debug app at `[]`, font scale 1.0.

### 2026-11-29 (T6)

- Done: T6. A throwaway `SpanishGallery2` (Treatments 4 states, Treatment 12, the treatment editor 9, the medicine editor 15: every status, ended, no takes, no end, the end, delete, discard and remove dialogs, validation errors, minutes refused, the notes, both unit menus, the date and time pickers, the snackbar), with the example in Spanish names, on the emulator with the debug app at `[es]`, at font scales 1, 1.4 and 2, light and dark: 55 sheets. Then the phone once, at its own settings (Spanish, font scale 1.0, 24-hour), light and dark: 22 sheets, the same texts, the date picker's weeks from Monday. Two fixes (Decisions), checked with a smaller gallery at 1, 1.4 and 2. `./gradlew build` passes: `:app` 270 tests, `:core` 177.
- Notes: no word breaks mid-word at any scale; dark theme readable. User text still wraps as typed ("Amoxicilina · 1 / cápsula" at 2, as in English).
- Device state left behind: **emulator**, the debug app's language back to `[]`, font scale 1.0, night mode off. **Phone**, the debug app updated to this build (its data kept), op 10021 allowed, its language `[]`; no setting changed.

### 2026-11-29 (handover)

- Checks: `ktlintFormat`, then `./gradlew build`: passes, `:app` 270 unit tests and `:core` 177, no failures, no Lint finding (on the T5 code; only this file changed since). Every instrumented test on the emulator (English, font scale 1, the debug app at `[]`), `instrument`: 52 tests, 51 passed; `EditStartedTreatmentTest` failed once and passed twice alone (Known issues). Not run on the phone: its run in Spanish is T8's, and `EndToEndTest`'s English literal would fail there until then. `compare-manifests.sh`: debug and release manifests the same as `main` (14 and 11 entries), release dependencies the same (120 libraries); the `android:localeConfig` attribute doesn't show there (D-19).
- No new SPEC version: the session's decisions settle points the SPEC leaves open, or are UI text. The `lint { error += … }` setting is to fold into SPEC §2.1 and §4.3.7 at the end (Decisions).
- Device state left behind: **emulator**, the debug app's language `[]`, font scale 1.0, no test treatment; the emulator stopped. **Phone**, the debug app freshly installed (it wasn't there before), its notifications allowed at its first launch, its language `[]`, no test treatment, nothing in the shade; the release app untouched. The debug app is off HyperOS's list of apps blocked from installing over USB debugging, which the user changed.
- Slip, no record kept: during T2 one command printed the phone's launcher texts, because an intent opened nothing; reported to the user, and not written anywhere. Since then, screens are read only after `top_activity` shows the app or a settings screen.

### 2026-11-29 (T5)

- Done: T5. A throwaway `SpanishGallery` (Home 10 states, Settings 12, Take 14, with the example in Spanish names) on the emulator with the debug app at `[es]`, at font scales 1, 1.4 and 2, light and dark: 50 sheets, every text in Spanish, Material's pickers too ("Fecha", "Noviembre de 2026", L M X J V S D, "Cancelar", "Aceptar", "Hora", "Minutos"). Two fixes, checked with a second, smaller gallery: the time picker's dialog at a large font, and two counts kept with their word. `./gradlew build` passes: `:app` 270 tests, `:core` 177.
- Notes: no word breaks mid-word elsewhere at font scale 2; at 1.4 and 2 the rows' buttons go under their texts (P7's rule); dark theme readable. A long dose typed by the user ("1 comprimido de 875 mg") wraps between "1" and "comprimido" at font scale 2, as in English: user text, not changed.

### 2026-11-29 (T4)

- Done: the SPEC change for the Language line (specification v0.16, plan v0.13, SPEC v0.3, merged from `main`), then T4: `openAppLanguage` (`ui/settings/AppLanguage.kt`), the line in `SettingsContent` after HyperOS's steps, `onOpenLanguage` from `SettingsScreen` through `dropUnlessResumed`, three texts in both languages. `LanguageLineTest`, 3 instrumented tests, pass on the emulator. `./gradlew build` passes: `:app` 270 tests, `:core` 177, no Lint finding.
- Deliberate bugs, `LanguageLineTest` on the emulator (3 of 4 caught): `button-calls-nothing` by the asks-once test; `line-left-out` by all three; `line-before-check` by the follows-the-check test. **`small-button` (the button as a 20 dp text with `toggleable`) not caught, and can't be:** Compose extends every clickable's touch area to the 48 dp minimum, and `touchBoundsInRoot` reports that area, so touches still work over 48 dp (`NF-7` holds). P7's touch-height checks rest on the same.
- Manual check, both devices, debug build: the button opens `com.android.settings/.localepicker.AppLocalePickerActivity`. Emulator: Español (España), then System default; phone: English (United Kingdom), then Predeterminado del sistema. Each time the app came back on Settings in the chosen language, the category's name with it; both left at `[]`.

### 2026-11-29 (T2, T3)

- Done: T2's measurements on both devices ("Measurements (T2)"); `generateLocaleConfig` and `res/resources.properties`; two settings' Spanish names. T3: the `APP_OPEN` reconcile prepares the shade, with two `RemindersTest` tests. `./gradlew build` passes: `:app` 270 tests, `:core` 177.
- Deliberate bugs, T3 (3 of 3 caught): `open-not-preparing` by the opening-the-app test; `every-reconcile-preparing` and `wrong-trigger-preparing` (`APP_START`) by the no-other-reconcile test, the opening-the-app test, the starting-twice test and the observer test.
- Notes: HyperOS has no menu to Android's language screen for an app; the user chose a Language line in Settings (Decisions). The SPEC change comes next.

### 2026-11-29 (T1)

- Done: T1. Nine `values-es/` files, from SPEC §4.3.3 with the decisions above; `localeFilters += listOf("en", "es")`; `app_name` untranslatable (main and debug); the debug texts out of the translation check; Lint's three checks set as errors. `TranslationsTest`, 8 tests. `./gradlew build` passes: `:app` 268 tests, `:core` 177, no Lint finding.
- Deliberate bugs, `TranslationsTest` (10 of 10 caught): `placeholder-dropped` ("Prevista: %1$s" without it), `placeholder-type` (`%1$s` to `%1$d`) and `many-placeholder-dropped` (a `many` item without `%d`) by the placeholders test; `left-in-english` ("Undo") by the left-in-English test; `nbsp-lost` (`en %1$s`) by the non-breaking spaces test; `date-locale-english` (Spanish `date_locale` `en`) by the Spanish day names test and the left-in-English test; `english-date-locale-spanish` by the English day names test and the left-in-English test; `string-missing` and `string-extra` by the mirrored files test; `listed-same-translated` (`home_minutes` translated) by the same-in-both test.
- Lint's checks, each stopping `lintDebug` (one bug at a time, each file restored): a Spanish string removed, `MissingTranslation`; an extra one, `ExtraTranslation`; a `many` item removed, `MissingQuantity`; `%1$s` to `%1$d`, `StringFormatMatches`; `tools:ignore` removed from the debug texts, 35 `MissingTranslation`.

### 2026-11-29

- Done: SPEC.md v0.1 and this handover written (`phase-docs`), from plan v0.12 and specification v0.15; the review gave v0.2, Ready (Q1–Q3 as assumed, §4.3.3's texts agreed).
- Notes: before the SPEC, the release was planned: specification v0.14–v0.15 (`NF-8`, `NF-11`–`NF-14`, Q24–Q27) and plan v0.11–v0.12 (`D-18`–`D-20`, P9).
