# P9 — Spanish translation and v1.1: Specification

| | |
|---|---|
| **Status** | Ready, v0.4 |
| **Phase** | P9, see [Implementation plan §5](../../IMPLEMENTATION_PLAN.md#5-phases) |
| **Release** | 1.1.0, this release's only phase, so also its last (plan §6.5) |
| **Depends on** | P8 (1.0.0, released) |
| **Branch** | `phase/p9-spanish` |
| **Handover** | [HANDOVER.md](HANDOVER.md) |

This document holds everything needed to implement the phase. Working on it shouldn't require reading the full specification or plan.

## 1. Goal

The app in Spanish: every text it shows, the libraries' own texts included, in Spain's Spanish. It follows the phone's language, and Android's language setting for the app, which the app's Settings opens, can pick English or Spanish without changing the phone's language. The build fails on a text left without its translation. Every screen still fits in Spanish. The phase ends like P8: accepted on the phone with the signed release build, then released as 1.1.0 and installed over 1.0.0, keeping the treatments.

## 2. Requirements covered

The text of each requirement is quoted from [SPECIFICATION.md](../../SPECIFICATION.md) (version v0.16), so this document stands on its own.

| ID | Requirement (quoted) | What this phase does for it |
|---|---|---|
| NF-8 | **Language and formats:** the UI is in English or Spanish (`NF-11`, `NF-12`). All user-facing text lives in resource files, so a translation needs no code changes. Times follow the phone's 24-hour clock setting. Day and month names are in the UI's language, such as "Mon 23 Nov" in English and "lun 23 nov" in Spanish, so a translation brings its own. (Changed for 1.1; in 1.0 the UI was in English only.) | `date_locale` is `es` in the Spanish files, so `DateTimeText` and the date picker write Spanish day and month names (§4.3.2). `SpanishTextsTest` checks "lun 23 nov". |
| NF-11 | **Spanish translation:** every text the app shows has a Spanish translation: its screens and dialogs, its reminders and their actions, its Reminders notification category in Android's settings, and the texts of the libraries it uses, such as the date picker's. Texts you enter (names, doses, instructions, notes) are shown as you wrote them. The app's name stays "Pills Reminder" in both languages (Q25). The debug tools (plan `D-15`) stay in English. | The `values-es/` files (§4.3.1); `es` in `localeFilters` for the libraries; Lint and `TranslationsTest` fail on a missing text (§4.3.7). |
| NF-12 | **Which language:** the app shows Spanish when the phone's language is Spanish, of any region, and English for any other language. Android's language setting for the app (Android 13 and later) can set it to English or Spanish without changing the phone's language. The app's Settings has a Language line whose button opens that setting, since HyperOS's menus don't lead to it; the app itself chooses and stores no language (Q24, Q28). A change of language shows on the app's screens at once. Reminders already in the shade keep their texts until they are posted again, at their next repeat or for the next take, and the Reminders category's name in Android's settings changes the next time the app opens (Q26). | The generated locale config (§4.3.4), measured on both devices first (T2). The channel's name set again when the app opens (§4.3.5, T3). The Language line in Settings (§4.3.8, T4). |
| NF-13 | **Spanish wording:** Spanish as written in Spain, addressing you as "tú", as Android's own Spanish texts do, with the terms in [§4.1](#41-glossary). Where the reminder check (`RM-9`) names a setting of Android or HyperOS, it uses the name the phone shows in Spanish. | The wording rules and the terms (§4.3.2), the settings' names read on the phone (§4.3.6), and the user's review of every text (T7). |
| NF-14 | **Layout in Spanish:** Spanish texts are often longer than English ones; every screen, dialog and reminder still meets `NF-7` in Spanish, with the system's larger font sizes too. | Every screen drawn in Spanish with `screen-gallery`, at font scales 1 and 2 (T5, T6), and on the phone (L5). |
| NF-7 | **Phone layout:** portrait only, for a screen about 393 dp wide. Touch targets are at least 48 dp. Text stays usable with the system's larger font sizes. | Not changed: `NF-14` asks for it in Spanish. |

The specification's terms in Spanish (its §4.1, agreed in Q27), which this phase uses:

| English | Spanish | Note |
|---|---|---|
| Treatment | tratamiento | |
| Medicine | medicamento | |
| Dose | dosis | |
| Interval | intervalo | "cada 8 horas", "cada 2 días", "cada semana" |
| Duration | duración | "durante 7 días", "durante 12 semanas", or "sin fin" |
| First take | primera toma | |
| Take | toma | Feminine, so its states are too: "Tomada", "Omitida". |
| Reminder | recordatorio | The notification category is "Recordatorios". |
| Snooze, Skip | posponer, omitir | The reminder's actions (`RM-3`): "Tomada", "Posponer", "Omitir". |
| Take states: Pending, Due, Taken, Skipped, Missed | Programada, Pendiente, Tomada, Omitida, Olvidada | "Pendiente" is **Due**, not Pending: in Spanish a take is *pendiente* once its time has come. |
| Treatment statuses: Active, Upcoming, Finished | Activo, Por empezar, Terminado | |
| Reminder check | comprobación de recordatorios | |
| Settings | Ajustes | As Android's own Spanish names its settings. |

### 2.1 Plan decisions this phase applies

| ID | Decision (plan v0.13) |
|---|---|
| D-14 | Each UI feature keeps its text in its own resource file (`strings_<feature>.xml`). |
| D-18 | **Translations mirror the English files:** `values-es/` holds one file for each `strings_<feature>.xml` in `values/`, with the same names. `date_locale` is `es` there, for day and month names (`NF-8`). `localeFilters` lists every language the app has, `en` and `es`. The debug tools' texts (`app/src/debug/`) aren't translated (`NF-11`). |
| D-19 | **Android's per-app language:** `generateLocaleConfig` in `androidResources`, with `unqualifiedResLocale=en` in `res/resources.properties`, gives the manifest an `android:localeConfig` that lists English and Spanish, so Android's language setting for the app offers them (`NF-12`). It is the platform's own support, from API 33: no AppCompat. HyperOS has no menu to that setting (P9 T2), so the app's Settings has a Language line whose button opens it, `Settings.ACTION_APP_LOCALE_SETTINGS` for the app; the app chooses and stores no language itself (Q24, Q28). A device run or a test sets the app's language with `adb shell cmd locale set-app-locales <package> --locales es`. |
| D-20 | **A missing translation fails the build.** Lint's `MissingTranslation`, `ExtraTranslation` and `MissingQuantity` (every plural form Spanish uses) stay errors, and `abortOnError` stops the build on them. |
| §4 | **Both languages:** instrumented tests find each text through its resource, never as an English literal, so they pass in English and in Spanish. They run in English on the emulator and in Spanish on the phone, whose language is Spanish. A library's text, such as the date picker's, comes from that library in the app's language, so a test reads it in the same language. |
| §6.5 | A release's last phase accepts it on the phone, with an acceptance record (`ACCEPTANCE.md`) of how each requirement the release adds or changes was checked, and ends with the `release` skill. A release with new features raises the minor version (1.1.0); each release raises `versionCode` by one and is signed with the same key as 1.0.0. |

## 3. Scope

### In scope

- **The Spanish files:** `app/src/main/res/values-es/`, one file for each English file, every string and plural translated (§4.3.1–§4.3.3).
- **The build:** `es` in `localeFilters`; the generated locale config; `app_name` untranslatable; the debug tools' files left out of Lint's translation checks; Lint's checks shown to fail on a missing or extra text (§4.3.7).
- **Measurements on both devices (T2):** what Android and HyperOS do when the app's language changes, and the Spanish names of the settings the reminder check names (§4.3.4–§4.3.6).
- **The channel's name** follows a change of language at the next app open, if T2 shows it doesn't already (§4.3.5).
- **The Language line in Settings** (§4.3.8, Q28): a line after the reminder check whose button opens Android's language setting for the app.
- **Tests:** `TranslationsTest` (JVM, the resource files), `SpanishTextsTest` (instrumented, the Spanish texts and dates), and the instrumented suite without English literals, passing in English on the emulator and in Spanish on the phone (§6.1).
- **Layout:** every screen, dialog and picker drawn in Spanish with the `screen-gallery` skill (T5, T6); a layout change only where a Spanish text doesn't fit.
- **The wording:** the session writes the Spanish texts; the user reviews them, on the gallery's sheets and on the phone, before the acceptance (T7).
- **Release 1.1.0:** `versionName` 1.1.0, `versionCode` 2; the acceptance record `ACCEPTANCE.md` (§6.2), including a day of use in Spanish; README and CLAUDE.md; after the merge and with the user's go-ahead, the release with the `release` skill, installed over 1.0.0 (T11).

### Out of scope

- **Other languages** than English and Spanish (specification §2, "Out of scope"). The files and tests are written so that another language would add its own files, but none is planned.
- **A language picker of the app's own** (Q28): the Language line opens Android's screen, which keeps the choice; the app chooses and stores no language, and shows no list of languages.
- **Translating the debug tools** (`NF-11`): the "Pills debug" screen and the debug build's name, "Pills Reminder (debug)", stay in English.
- **Translating what the user enters:** names, doses, instructions and notes are shown as written (`NF-11`). The tests' data stays the specification's example, in English.
- **Re-posting reminders already in the shade** when the language changes: they keep their texts until their next post (`NF-12`, Q26). The reconciler's fingerprint covers the content and the time, not the language (P5-D5), so nothing re-posts them sooner.
- **Changes to reminders' timing** (`NF-1`, `NF-2`): the reminder code changes at most where the channel is created (§4.3.5). No alert timing is measured again.

## 4. Design

### 4.1 Packages and files owned

**New, owned by P9:**

| File | What it holds |
|---|---|
| `app/src/main/res/values-es/strings.xml` | `navigate_back`. `app_name` isn't there: it is untranslatable (§4.3.1). |
| `app/src/main/res/values-es/strings_common.xml`, `strings_editor.xml`, `strings_home.xml`, `strings_reminders.xml`, `strings_settings.xml`, `strings_take.xml`, `strings_treatment.xml`, `strings_treatments.xml` | The Spanish of the English file of the same name, every string and plural (§4.3.3). |
| `app/src/main/res/resources.properties` | `unqualifiedResLocale=en`, for the generated locale config (D-19). |
| `app/src/test/kotlin/io/github/davamix/pillsreminder/TranslationsTest.kt` | JVM tests that read the resource files (§6.1). |
| `app/src/androidTest/kotlin/io/github/davamix/pillsreminder/SpanishTextsTest.kt` | Instrumented tests of the Spanish texts, in a Spanish configuration context, on any device (§6.1). |
| `app/src/main/kotlin/io/github/davamix/pillsreminder/ui/settings/AppLanguage.kt` | `openAppLanguage(activity)`: opens Android's language setting for the app (§4.3.8). |
| `app/src/androidTest/kotlin/io/github/davamix/pillsreminder/ui/LanguageLineTest.kt` | Compose tests of the Language line (§6.1). |
| `docs/phases/P9-spanish/ACCEPTANCE.md` | 1.1.0's acceptance record (§6.2). |

**Shared files changed** (P9's own entries only):

| File | Change |
|---|---|
| `app/build.gradle.kts` | `localeFilters += listOf("en", "es")`, with its comment; `generateLocaleConfig = true` (D-19); `lint { error += listOf("MissingTranslation", "ExtraTranslation", "MissingQuantity") }` (§4.3.7); `versionName = "1.1.0"`, `versionCode = 2` (T9). |
| `app/src/main/res/values/strings.xml` | `app_name` gets `translatable="false"` (§4.3.1). |
| `app/src/main/res/values/strings_common.xml` | Its `date_locale` comment, if it needs one more word; no English text changes, unless the user's review changes one. |
| `app/src/debug/res/values/strings.xml`, `strings_debug.xml` | The debug build's `app_name` gets `translatable="false"`; `strings_debug.xml` gets `tools:ignore="MissingTranslation"` on `<resources>` (§4.3.1). |
| `app/src/main/kotlin/io/github/davamix/pillsreminder/reminders/Reminders.kt` and its test, `RemindersTest` | Only if T2 shows it's needed: the shade prepared again on an `APP_OPEN` reconcile (§4.3.5). P5's package; this change only, and `Reconciler.kt`'s comment on `ReconcileTrigger`. Made in T3. |
| `app/src/main/kotlin/io/github/davamix/pillsreminder/ui/settings/SettingsContent.kt` and `SettingsScreen.kt` | The Language line, and `SettingsContent`'s `onOpenLanguage`, which `SettingsScreen` passes (§4.3.8). P7's screen; this line only. |
| `app/src/main/res/values/strings_settings.xml` and `values-es/strings_settings.xml` | The Language line's three texts (§4.3.8). |
| `app/src/androidTest/kotlin/io/github/davamix/pillsreminder/EndToEndTest.kt` | `PREVIOUS_MONTH`, the date picker's English text, found in the app's language instead (§6.1). |
| Any other instrumented test with an English literal T8 finds | The same: `reminders/ReminderChannelTest.kt` (the category's name) and `reminders/ReminderShadeTest.kt` (the actions and the summary). |
| `app/src/androidTest/kotlin/io/github/davamix/pillsreminder/ui/EditStartedTreatmentTest.kt` | Closes the keyboard before it scrolls: it failed once in a full run, the window resizing while the keyboard came up (T8). |
| `README.md` | What 1.1 adds, and installing 1.1.0 (T10). |
| `CLAUDE.md` | The status, and the "Text" convention, which says "English only for now" (T10). |
| `docs/IMPLEMENTATION_PLAN.md` | P9's status in §5.1 only. |

A layout change that T5 or T6 finds necessary goes into the screen's own file, in `ui/<feature>/`, and is listed in the handover.

### 4.2 Interfaces and data

No new types and no change to the stored data. The interfaces this phase uses:

- **The resources:** every user-facing text is a string or plural in `res/values/strings_<feature>.xml`, read with `stringResource` in Compose and `context.getString` in the reminders. Placeholders are positional (`%1$s`, `%2$d`) or `%d` in plurals, so a translation can reorder them.
- **`DateTimeText`** (`ui/common/DateTimeText.kt`, P6-D4): builds dates from `date_locale`, `date_pattern` (`EEE d MMM`), `date_pattern_with_year` (`EEE d MMM yyyy`), `day_today`, `day_tomorrow`, `day_yesterday` and `day_and_time` (`%1$s %2$s`), all read from the resources; the hour format follows the phone's setting. Counts go through `NumberFormat.getIntegerInstance(locale)`.
- **The date picker** (`ui/common/DateTimeFields.kt`, P6): its locale is `date_locale` with the phone's region (`pickerLocale()`), its title the field's label and its headline from `DateTimeText`. The picker's other texts (the month navigation's descriptions, the input mode's labels and errors) come from Material 3's own resources, in the app's language, which is why `localeFilters` must hold `es` (P6 Q8).
- **The reminders** (`reminders/`, P5): `ReminderChannel.create(context)` creates the channel, or updates its name and description; `Reminders.start()` calls it once per process, through `shade.prepare()`. `AndroidReminderShade` writes each reminder's title, text, actions and the group's summary with the application context's `getString` and `getQuantityString` when it posts. `ReminderContent.fingerprint` covers the medicine, dose, treatment, instructions and the take's time, not the language.
- **The tests' helpers** (`androidTest/…/ui/UiTesting.kt`): `text(id)`, `quantity(id, count)`, `dateTimeText()`, `tap(id)`, `type(label, value)` and `pickDay(day)` all read the resources, so they follow the app's language.
- **Settings** (`ui/settings/`, P7): `SettingsScreen(deps, firstLaunch, onBack)` draws `SettingsContent(state, onBack, onOpen, onConfirm, onProblemShown)`, whose `onOpen(item)` opens a check line's screen through `deps.checkDevice` and `dropUnlessResumedWith`; the check is read again on each resume (`LifecycleResumeEffect`). New here: `SettingsContent(…, onOpenLanguage: () -> Unit)`, and in `AppLanguage.kt`:

  ```kotlin
  /** Opens Android's language setting for this app, or else its App info (NF-12, Q28). */
  fun openAppLanguage(activity: Context)
  ```

### 4.3 Behaviour

#### 4.3.1 The Spanish files (D-18, P9-D1)

- **One Spanish file per English file**, same name, in `app/src/main/res/values-es/`. `values-es` is Spanish of every region (`NF-12`): no `values-es-rES`.
- **Every string and plural** of the English file is in the Spanish one, with the same name, and nothing else: Lint's `MissingTranslation` and `ExtraTranslation` fail the build otherwise (D-20).
- **Placeholders stay the same:** each Spanish text has exactly the placeholders of its English text, in any order. Non-breaking spaces (` `) stay where the English has them, around the time left ("en 5 h 30 min", "hace 5 min"), so that each stays on one line (P7). Apostrophes are escaped as in the English files (`\'`); Spanish rarely needs them.
- **Each file starts with one comment** naming its English file, which holds the comments on what each text is. The Spanish file repeats a comment only where the Spanish needs its own note.
- **Untranslatable:**
  - `app_name` ("Pills Reminder") gets `translatable="false"` in `values/strings.xml` (Q25). A Spanish `app_name` in `main` would also hide the debug build's own `app_name`, "Pills Reminder (debug)", which is in the debug source set's `values/`: on a Spanish phone, the more specific `values-es` would win over it.
  - The debug source set's texts stay in English (`NF-11`), and `./gradlew build` lints the debug variant, whose merged resources include them: its `app_name`, "Pills Reminder (debug)", gets `translatable="false"` like the app's, and `strings_debug.xml` gets `tools:ignore="MissingTranslation"` on `<resources>`.
- **`date_locale`** is `es` in the Spanish `strings_common.xml`, and the date patterns stay `EEE d MMM` and `EEE d MMM yyyy`: java.time writes "lun 23 nov" and "mar 30 nov 2027" with them (checked on the JVM in P6's `DateTimeTextTest`; on Android by `SpanishTextsTest`).
- **Plurals:** each Spanish plural has `one` and `other`, and every other form Lint's `MissingQuantity` asks for in Spanish. Recent CLDR gives Spanish a `many` form, for a million and its multiples ("1 millón de"); Lint asks for it (T1), and it gets the same text as `other`. Android falls back to `other` for a form a plural doesn't have, so a missing `many` would never crash, but D-20 wants Lint's word on it.

#### 4.3.2 Wording rules (NF-13, P9-D2)

- **Spain's Spanish, with "tú":** "Escribe un nombre", "Revisa cada uno", "Inténtalo de nuevo"; not "usted", and Spain's word where Latin America's differs.
- **The specification's terms** (§2's table) everywhere, with their gender: a *toma* is feminine ("Próximas tomas", "Tomada", "1 de 21 tomadas u omitidas"), a *tratamiento* and a *medicamento* masculine ("Activo", "Por empezar", "Terminado"; "Nuevo medicamento").
- **"hoy", "mañana" and "ayer" in lower case** (Q1), like the day and month names java.time writes ("lun 23 nov"), so a day reads the same in every form, and is right after a colon: "Empieza: mañana 08:00", "hoy 16:00 · hace 5 min", "lun 30 nov 00:00". English keeps "Today", as P6 chose.
- **A day or a time follows a colon, never "el" or "a las"** (P9-D2): "Tomada: 08:05", "La última: lun 30 nov, 00:00", "Prevista: hoy 16:00". "a las" before a time breaks at one o'clock ("a la 1:00", "a la 1:00 p. m."), and "el" before a day breaks with "hoy" and "mañana" ("el hoy"); a colon has neither problem, and the English texts already put most days after one (P6).
- **Settings and buttons named in a sentence** use their exact Spanish label: "Crea uno con Nuevo tratamiento." names Home's button as it reads in Spanish; HyperOS's and Android's settings as the phone shows them (§4.3.6).
- **Short where the space is short:** buttons, the reminder's actions and Home's lines use the shortest natural Spanish ("Ya tomada", not "Marcar como tomada antes de hora"); a longer text is fine in sentences, which wrap.

#### 4.3.3 The main texts

Read and agreed by the user in the SPEC's review (v0.2). The Spanish files are the source of the final wording, and the user's review in T7 may still change any of them without a new SPEC version. Terms the specification's §4.1 doesn't fix are marked †; Q2 agreed them.

| Where | English | Spanish |
|---|---|---|
| Dates (common) | Today, Tomorrow, Yesterday | hoy, mañana, ayer (Q1) |
| | Mon 23 Nov 16:00; Tue 30 Nov 2027 | lun 23 nov 16:00; mar 30 nov 2027 |
| Schedules (common) | Every 8 hours, for 7 days | Cada 8 horas, durante 7 días |
| | Every week, no end | Cada semana, sin fin |
| | No end | Sin fin |
| Take states | Pending, Due, Taken, Skipped, Missed | Programada, Pendiente, Tomada, Omitida, Olvidada |
| | Taken at 08:05; Taken: Yesterday 23:50 | Tomada: 08:05; Tomada: ayer 23:50 |
| Treatment statuses | Active, Upcoming, Finished | Activo, Por empezar, Terminado |
| Problems (common) | Not saved: the change couldn't be written. Try again. | No guardado: no se pudo escribir el cambio. Inténtalo de nuevo. |
| | The stored data can't be read, so nothing can be shown or changed. It is kept as it is. | No se pueden leer los datos guardados, así que no se puede mostrar ni cambiar nada. Se conservan tal como están. |
| Buttons (common) | Cancel, OK, Back | Cancelar, Aceptar, Atrás |
| Home | Next takes | Próximas tomas |
| | Due, Next, Upcoming (sections) | Pendientes, Próximas, Por empezar † |
| | Today 16:00 · in 5 h 30 min; 5 min ago; now | hoy 16:00 · en 5 h 30 min; hace 5 min; ahora |
| | Example · 1 of 21; Example · 5 answered · No end | Ejemplo · 1 de 21; Ejemplo · 5 registradas · sin fin † |
| | Starts: Tomorrow 08:00 · in 21 h 30 min | Empieza: mañana 08:00 · en 21 h 30 min |
| | Taken; Taken early | Tomada; Ya tomada † |
| | Mark as taken now? / Atrovent · 3 puffs, planned for Today 16:00. Its reminder won't alert. | ¿Marcar como tomada ahora? / Atrovent · 3 puffs, prevista: hoy 16:00. Su recordatorio no sonará. |
| | Reminders may not work: 2 settings to check. / Check | Puede que los recordatorios no funcionen: 2 ajustes por revisar. / Revisar |
| | No treatments active or upcoming. Create one with New treatment. | No hay tratamientos activos ni por empezar. Crea uno con Nuevo tratamiento. |
| | All treatments; New treatment; Settings | Todos los tratamientos; Nuevo tratamiento; Ajustes |
| Treatments | Treatments; Starts: …; Ended: …; Finished: … | Tratamientos; Empieza: …; Detenido: … †; Terminado: … |
| | No treatments yet / A treatment groups the medicines prescribed together. Create one to be reminded of each take. | Aún no hay tratamientos / Un tratamiento agrupa los medicamentos recetados juntos. Crea uno para que te recuerde cada toma. |
| Treatment | 5 of 21 taken or skipped; Last take: Mon 30 Nov 00:00 | 5 de 21 tomadas u omitidas; Última toma: lun 30 nov 00:00 |
| | Next: Today 16:00 · Due; Last answered: Today 08:00 · Taken at 08:05 | Próxima: hoy 16:00 · Pendiente; Última registrada: hoy 08:00 · Tomada: 08:05 † |
| | End early / End Example now? Its takes still to come are removed, and a take that is due now becomes missed. / End | Detener tratamiento † / ¿Detener Ejemplo ahora? Se quitan sus tomas futuras, y una toma pendiente pasa a olvidada. / Detener |
| | Delete treatment / Delete Example? Its medicines and every take recorded for it are deleted. This can't be undone. / Delete | Eliminar tratamiento / ¿Eliminar Ejemplo? Se eliminan sus medicamentos y todas sus tomas registradas. No se puede deshacer. / Eliminar |
| | No takes: the treatment ended before the first one. | Sin tomas: el tratamiento se detuvo antes de la primera. |
| Editors | New treatment; Edit treatment; Save; Name; Notes (optional); Medicines; Add medicine | Nuevo tratamiento; Editar tratamiento; Guardar; Nombre; Notas (opcional); Medicamentos; Añadir medicamento |
| | New medicine; Edit medicine; Done | Nuevo medicamento; Editar medicamento; Hecho |
| | Dose (optional), "1 capsule"; Instructions (optional), "with food" | Dosis (opcional), "1 cápsula"; Instrucciones (opcional), "con comida" |
| | Every [8] [hours]; For [7] [days]; No end; First take; Date; Time | Cada [8] [horas]; Durante [7] [días]; Sin fin; Primera toma; Fecha; Hora |
| | 21 takes. The last one is on Mon 30 Nov at 00:00. | 21 tomas. La última: lun 30 nov, 00:00. |
| | The first take is in the past. Its takes before now will be missed, apart from the latest while it is due. | La primera toma ya ha pasado. Las tomas anteriores a ahora quedarán olvidadas, salvo la última mientras esté pendiente. |
| | Enter a name for the treatment. / Enter a whole number, 1 or more, or choose No end. | Escribe un nombre para el tratamiento. / Escribe un número entero, 1 o más, o elige Sin fin. |
| | Remove Amoxicillin? When you save, its recorded takes are deleted. / Remove | ¿Quitar Amoxicillin? Al guardar, se eliminan sus tomas registradas. / Quitar |
| | Discard your changes? / Discard / Keep editing | ¿Descartar los cambios? / Descartar / Seguir editando |
| Take | Take; Planned: Mon 23 Nov 16:00; Missed if not answered by Today 00:00 | Toma; Prevista: lun 23 nov 16:00; Olvidada si no se registra antes de: hoy 00:00 |
| | Taken; Skip; Change time taken; Undo | Tomada; Omitir; Cambiar hora de la toma; Deshacer |
| | Time taken; The time taken can't be in the future. | Hora de la toma; La hora de la toma no puede ser futura. |
| | This take no longer exists. | Esta toma ya no existe. |
| Reminder | Amoxicillin: 1 capsule / Example · with food | (the user's texts, as entered) |
| | Taken, Snooze, Skip | Tomada, Posponer, Omitir |
| | 2 takes due (the group's summary) | 2 tomas pendientes |
| | Reminders / A reminder when a take is due (the category) | Recordatorios / Un aviso cuando toca una toma |
| Settings | Settings; Reminder check; Reminders depend on these settings. | Ajustes; Comprobación de recordatorios; Los recordatorios dependen de estos ajustes. |
| | Everything reminders need is set. / 2 settings to check. | Los recordatorios tienen todo lo que necesitan. / 2 ajustes por revisar. |
| | Set, Missing, To confirm, Confirmed (a line's status) | Correcto, Falta, Por confirmar, Confirmado |
| | Notifications: Allowed. / Not allowed: no reminder can appear. | Notificaciones: Permitidas. / No permitidas: no puede aparecer ningún recordatorio. |
| | Exact alarms: Allowed. / Not allowed: reminders may come late. | Alarmas exactas: Permitidas. / No permitidas: los recordatorios pueden llegar tarde. |
| | Battery optimisation: Off for this app. / On: Android may delay reminders. Turning it off costs no battery: the app runs only to alert. | Optimización de batería: Desactivada para esta aplicación. / Activada: Android puede retrasar los recordatorios. Desactivarla no gasta batería: la aplicación solo se ejecuta para avisar. |
| | The app can't read these. Check each one, then mark it done. | La aplicación no puede leer estos ajustes. Revisa cada uno y márcalo como hecho. |
| | Autostart; Floating notifications; Lock screen notifications | The phone's names (§4.3.6): Autoinicio; Notificaciones flotantes; Notificaciones en la Pantalla de bloqueo |
| | Open settings; Turn off; Done | Abrir ajustes; Desactivar; Hecho |

#### 4.3.4 The app's language (D-19, NF-12)

- **What decides it:** Android picks the app's resources from its configuration's locales: the app's own language from Android's setting for the app if one is set, or else the phone's languages. `values-es` matches Spanish of any region; any other language matches nothing and gets `values/`, English. `localeFilters` (`en`, `es`) keeps only those two languages from every library too, so the libraries fall back to English with the app (P6 Q8). Nothing in the app's code chooses a language.
- **The locale config:** `androidResources { generateLocaleConfig = true }` with `res/resources.properties` (`unqualifiedResLocale=en`) adds `android:localeConfig` to the merged manifest, pointing at a generated XML file that lists the app's languages. Android's language setting for the app lists exactly those. **T2 checks the generated file lists exactly `en` and `es`**: if it takes other languages from the libraries, the phase stops and asks, since D-19 would need to change.
- **Setting the app's language** on a device, for T2, the gallery and the acceptance: `$adb shell cmd locale set-app-locales <package> --locales es` (or `en`, or `fr` for "any other language"), and `--locales ""` to go back to the phone's languages; `cmd locale get-app-locales <package>` reads it. The debug build's package is `io.github.davamix.pillsreminder.debug`. **Put it back** after each run.
- **Measured in T2, on the emulator (API 36) and the phone (API 33, HyperOS):**
  1. `set-app-locales` works, and an open screen redraws in the new language at once.
  2. Android's language setting for the app is reachable, and where: on the emulator, Settings › System › Languages › App languages, and the app's App info. On the phone, read with the user whether HyperOS shows it, and where. **If it doesn't,** the phase stops: the user decides again (specification Q24), and the specification changes first. **Measured (T2):** on the phone the screen exists and works ("Idioma de la aplicación", opened with `ACTION_APP_LOCALE_SETTINGS`), but no HyperOS menu leads to it. The user decided on the Language line (§4.3.8, Q4, specification Q28).
  3. Whether the process survives a change of language (`pidof` before and after), which decides §4.3.5.
  4. Other languages: with `fr`, the app and its date picker are in English.

#### 4.3.5 A change of language (NF-12, Q26, P9-D3)

- **Screens:** Android recreates the activity with the new configuration, and every `stringResource` reads the new language. The navigation's back stack and each screen's saved state survive, as for any configuration change.
- **Reminders in the shade** keep their texts until their next post (Q26): a repeat, a silent re-post for a change of content, or the next take. Nothing to build.
- **The Reminders category's name** in Android's settings: `ReminderChannel.create` updates it, but only `Reminders.start()` calls it, once per process. If T2 shows that **the process survives** a change of language, the name would stay in the old language until the process ends, not "the next time the app opens". Then **the `APP_OPEN` reconcile prepares the shade first** (`shade.prepare()`, which creates or updates the channel), so its name follows the language each time the app comes to the front. Creating a channel that exists changes only its name and description (P5 SPEC §4.3.4): its sound, vibration, importance and the user's changes stay. `RemindersTest` checks it with `FakeShade`, counting `prepare()` per trigger. If T2 shows that Android ends the process on a change of language, `Reminders.start()` already does it, and the change isn't made: the handover says so.
- **Where the context comes from:** `AndroidReminderShade` holds the application context. T2 checks that a reminder posted after the change, with the process alive, is in the new language; if it isn't, the phase stops and asks (the application context's resources would not follow the change, and the shade would need a context per post).

#### 4.3.6 The settings' names in Spanish (NF-13)

The reminder check names settings of Android and HyperOS. In Spanish, it uses the names the phone shows in Spanish. P7 read some on the phone (HyperOS `OS1.0.6.0.TKHEUXM`, P7 T1):

| Setting | The phone's Spanish name (P7 T1) |
|---|---|
| HyperOS's app notifications: floating | "Notificaciones flotantes" |
| HyperOS's app notifications: lock screen | "Notificaciones en la Pantalla de bloqueo" |
| The Reminders category's own pop-up switch | "Notificaciones flotantes" |
| HyperOS's Autostart list (its title) | "Autoinicio en segundo plano" |
| Android's exact-alarm page | "Alarmas y recordatorios" |
| HyperOS's battery saver choices | "Sin restricciones", "Ahorro de batería (recomendado)" |
| Android's battery optimisation dialog | "¿Permitir que la aplicación se ejecute siempre en segundo plano?", DENEGAR and PERMITIR |

**T2 reads the rest on the phone** (`phone` skill, `screen_text`), only on the app's own pages: the row the Autostart list shows for the app, the battery saver page's own title, and the name of the category setting that `settings_notifications_no_pop_up` points to on stock Android, from the emulator in Spanish. The texts then name them exactly: for example "Activa el Autoinicio en segundo plano…", "…activa Notificaciones flotantes en la categoría Recordatorios". A sentence that both devices show, such as the category's pop-up, names the setting generically when the two names differ ("haz que la categoría Recordatorios aparezca en pantalla").

#### 4.3.7 Catching a missing or wrong translation

Three checks, from the cheapest:

1. **Lint** (D-20), in `./gradlew build` and CI: `MissingTranslation` (a name without its Spanish), `ExtraTranslation` (a Spanish name with no English), `MissingQuantity` (a plural form Spanish needs) and `StringFormatMatches` (a placeholder of another type). `app/build.gradle.kts` sets the first three as errors (`lint { error += … }`): Lint reported the Spanish plurals without `many` as warnings, though `MissingQuantity`'s default level is error, since it lowers a form that only serves large numbers, and the build passed (T1). T1 shows each fails the build: a string removed from a Spanish file, an extra one, and a plural form removed, one at a time, each put back.
2. **`TranslationsTest`** (JVM, §6.1), what Lint doesn't check: the same file names in `values/` and `values-es/`; each Spanish text has the same placeholders as its English one; no Spanish text left equal to its English, apart from a short list of texts that are the same in both (`%1$s · %2$s`, `%1$s: %2$s`, `%1$s %2$s`, `HyperOS`, the patterns); `date_locale` is `es`; every non-breaking space of the English text is in the Spanish one.
3. **`SpanishTextsTest`** (instrumented, §6.1), on Android's own java.time and plural rules: the Spanish dates, and every plural formatted with 1, 2 and 1,000,000 in Spanish.

#### 4.3.8 The Language line in Settings (NF-12, Q28, P9-D4)

- **Where:** the Settings screen, after the reminder check and HyperOS's steps, under a heading of its own. The first launch's check is the same screen, so it shows there too. On every device, not only on HyperOS: the button is a shorter way to the same setting on stock Android.
- **What it says** (suggestions; the files hold the final wording):

  | | English | Spanish |
  |---|---|---|
  | Heading | Language | Idioma |
  | Text | The app follows the phone's language, in English or Spanish. You can choose one for this app only. | La aplicación sigue el idioma del teléfono, en español o en inglés. Puedes elegir uno solo para esta aplicación. |
  | Button | Choose language | Elegir idioma |

- **The button** opens Android's language setting for the app: `Intent(Settings.ACTION_APP_LOCALE_SETTINGS, Uri.fromParts("package", packageName, null))`. If no activity handles it (`ActivityNotFoundException`), the app's App info (`ACTION_APPLICATION_DETAILS_SETTINGS`), as the check's lines fall back (P7). A tap counts only while the screen is resumed (`dropUnlessResumed`), so a double tap opens one screen.
- **Afterwards:** Android keeps the choice. When the user comes back, the activity has been rebuilt in the new language, if it changed (§4.3.5), and the screen reads the check again on resume, as it does after any other settings screen. The app reads, chooses and stores no language itself.
- **Layout:** a card like the check's lines, its button under its text, full width, so it meets `NF-7` and `NF-14` at font scale 2 too; its touch target is at least 48 dp.
- **No permission** is needed, and nothing is logged.

### 4.4 Dependencies

- **No new library.** AGP's `generateLocaleConfig` (AGP 8.1 and later; the project has 9.3) and the platform's per-app language (API 33) need nothing.
- **From earlier phases:** P5's `Reminders`, `ReminderChannel` and `FakeShade`; P6's `DateTimeText`, date picker and `UiTesting.kt` helpers; P7's reminder check and its measurements on the phone (§4.3.6); P8's release build, keystore and `release` skill.
- **Lessons from earlier phases that apply here:**
  - **The libraries' texts follow the app's resources' languages** (P6 Q8): without `es` in `localeFilters`, Material's date picker would stay in English in the Spanish app.
  - **The date picker's headline is the app's own** (P6), from `DateTimeText`, because Material's default headline formats with the phone's locale whatever the resources hold.
  - **Font scale 2 for the gallery:** set the system's `font_scale` (`settings put system font_scale 2.0`, and back to `1.0`); a `LocalDensity` around the content doesn't reach dialogs, which open in their own window (P6).
  - **The phone's content area is 392.7 × 796.4 dp,** smaller than the emulator's (P1, `phone` skill, "Devices"). A row's button goes under its texts from font scale 1.3 (`STACKED_FONT_SCALE`, P7), and "in 5 h 30 min" stays on one line through its non-breaking spaces (P7).
  - **Instrumented test names:** no ASCII punctuation but `-`, `_` and `$` (P1, P6). Name the new tests in English, like the others, even when they check Spanish texts.
  - **Material's texts are private resources:** Material 3 1.4's AAR has an empty `public.txt`, so its strings, such as `m3c_date_picker_switch_to_previous_month` ("Change to previous month", "Cambiar al mes anterior" in its `values-es`), are private. A test may read one through `androidx.compose.material3.R.string`, where Lint's `PrivateResource` would warn in app code; T8 checks that Lint accepts it in `androidTest`, or the test avoids needing the text.
  - **The reminder check's measurements on the phone** (P7 T1) touched only the app's own pages, never the lists of all apps: T2 does the same.

## 5. Security and privacy

- **No new permission** (plan §3): the per-app language needs none, and the build's allowlist check runs as before. No `INTERNET`.
- **No treatment content in logs:** this phase adds no log line. The reminder log keeps IDs and times only.
- **The repository is public:** the Spanish files hold the app's texts only. The gallery's screenshots stay out of the repo (`screen-gallery` skill); they show test data. The acceptance record holds times and conditions only, no treatment from real use and no device serial number, as P8's did.
- **The gallery's test data:** the specification's example, with Spanish names to look as a Spanish user's would ("Amoxicilina · 1 cápsula", "Ejemplo", "con comida"); committed tests keep the English example.
- **The release keystore** stays outside the repo and its password in the user-level `gradle.properties` only (P8). The `release` skill never prints it.

## 6. Testing

### 6.1 Automated

| Test | Type | Covers |
|---|---|---|
| Lint's `MissingTranslation`, `ExtraTranslation`, `MissingQuantity`, `StringFormatMatches` in `./gradlew build` (D-20), each shown to fail in T1 | Build (CI) | NF-11 |
| `TranslationsTest`: the same files in both folders; the same placeholders per text; no Spanish text equal to its English except the allowed list; `date_locale` is `es`; the non-breaking spaces kept (§4.3.7). It reads `src/main/res/values*/strings*.xml` from the module's directory, with the JDK's XML parser | Unit (JVM) | NF-11, NF-8 |
| `RemindersTest`: an `APP_OPEN` reconcile prepares the shade; the other triggers don't prepare it again (only if §4.3.5's change is made) | Unit (JVM) | NF-12 |
| `SpanishTextsTest`: in a Spanish configuration context (`context.createConfigurationContext` with `es`), `dateTimeText()`'s words and patterns give "lun 23 nov", "mar 30 nov 2027", "hoy 16:00" and "mañana 00:00"; every plural formats with 1, 2 and 1,000,000 without an error, and with the count in it; `date_locale` is `es`; in an English context, the same checks give the English texts. It runs on any device, whatever its language | Instrumented | NF-8, NF-11 |
| The instrumented suite with no English literal (`EndToEndTest`'s `PREVIOUS_MONTH` read in the app's language), passing on the emulator in English and on the phone in Spanish | Instrumented | NF-11, plan §4 |
| `LanguageLineTest` (Compose, `SettingsContent` with a check state): the Language line shows its heading, text and button, after the check; its button's touch height is at least 48 dp; a tap calls `onOpenLanguage` once | Instrumented | NF-12, NF-7 |

New tests that pass on their first run are shown to fail with deliberate bugs (`deliberate-bugs` skill), and the handover lists each bug and the tests that caught it. At least:

- `TranslationsTest`: a placeholder dropped from a Spanish text; a `%1$s` turned into `%1$d`; a Spanish text left in English; `date_locale` left `en`; a non-breaking space turned into a space; a Spanish file renamed.
- `SpanishTextsTest`: `date_pattern` changed to `d MMM` in Spanish; `date_locale` left `en` in Spanish; a plural's `%d` removed from its `other` form.
- `RemindersTest` (if made): the `APP_OPEN` reconcile not preparing; every reconcile preparing.
- `LanguageLineTest`: the button calling nothing; the line left out of `SettingsContent`; the button with a fixed small height.

**Manual check of the Language line** (T4), on the emulator and the phone, with the debug build: the button opens Android's language screen for the app (`top_activity`: `com.android.settings/.localepicker.AppLocalePickerActivity`); choosing English, then the system default, brings the app back in each language, Settings on screen.

### 6.2 Acceptance checks (manual)

Recorded in `ACCEPTANCE.md`, with the devices, the build, the APK's SHA-256 and the result of each row, as P8's record was. On the **phone** (Spanish, 24-hour clock, HyperOS) with the **signed release build** of 1.1.0, unless a row names the emulator.

| # | Check | Expected | Covers |
|---|---|---|---|
| L1 | Install 1.1.0 over 1.0.0 (`adb install -r`), with the user's treatments | It installs (same key, higher `versionCode`); every treatment, take and answer is kept; the reminders come back (`MY_PACKAGE_REPLACED`, with Autostart on); the app opens in Spanish | NF-11, NF-12 |
| L2 | Every screen in Spanish: Home (with Due, Next and Upcoming rows, the warning), Treatments, a Treatment, both editors with their pickers and dialogs, a Take with Change time, Settings with its HyperOS steps | No English text but the user's data and "Pills Reminder"; dates as "lun 23 nov" and "hoy 16:00"; the date picker's own texts in Spanish, weeks from Monday; the check's settings named as on the phone | NF-8, NF-11, NF-13 |
| L3 | A reminder in Spanish: from a test treatment, its heads-up, the shade, the lock screen; Posponer, then Tomada; two at once for the summary; the Reminders category in the app's notification settings | Actions "Tomada", "Posponer", "Omitir"; summary "2 tomas pendientes"; the category named "Recordatorios" | NF-11 |
| L4 | Android's language setting for the app, opened from the Language line in Settings (§4.3.8): English, then back | Android's "Idioma de la aplicación" opens; the app in English while the phone stays Spanish, including the date picker; after the app opens, the category's name in English; reminders posted from then on in English; back to Spanish the same way | NF-12 |
| L5 | The phone's larger font (1.4, its "big" size, with the user) in Spanish: Home, a Treatment, the medicine editor, Settings | Every text readable, nothing cut, buttons under their texts where P7's rule puts them | NF-14 |
| L6 | On the emulator (English, 12-hour clock): the app in English; then `set-app-locales fr`: still English; then `es`: Spanish, in 24-hour form, which Android takes from the language when the device has no setting of its own; then, with the emulator's clock set to 12-hour for the check (`settings put system time_12_24 12`, removed afterwards), "4:00 p. m." as Android writes a 12-hour time in Spanish | English for English and for any other language; Spanish when set | NF-12, NF-8 |
| L7 | A day of the user's own use in Spanish, with the release build (Q3) | The user reads every screen and reminder of that day; any wording to change goes into the files before the pull request, and the record says what changed | NF-13, NF-11 |

## 7. Tasks

| ID | Task |
|---|---|
| T1 | **The Spanish files** (§4.3.1–§4.3.3): every `values-es/` file; `app_name` untranslatable; the debug files out of the translation checks; `localeFilters` with `es`. `TranslationsTest`, with its deliberate bugs. Lint's checks shown to fail (§4.3.7), one at a time, and each put back. `./gradlew build` passes. |
| T2 | **The app's language, measured first** (§4.3.4–§4.3.6): `generateLocaleConfig` and `resources.properties`; the generated config and the merged manifest read (exactly `en` and `es`). On the emulator and the phone, with the debug build: `set-app-locales`; where Android's setting for the app is (on the phone, with the user); whether the process survives a change; a reminder posted after a change, with the process alive; the channel's name before and after opening the app (`dumpsys notification`); `fr` gives English. On the phone, the settings' Spanish names §4.3.6 still lacks. Record it all in the handover. If HyperOS has no language setting for the app, or the generated config lists other languages, stop and ask. |
| T3 | **The channel's name at app open** (§4.3.5), if T2 shows the process survives: the `APP_OPEN` reconcile prepares the shade; `RemindersTest` with its deliberate bugs; checked on the phone with `dumpsys notification`. If not needed, record why in the handover. |
| T4 | **The Language line in Settings** (§4.3.8, Q4): `openAppLanguage`, the line in `SettingsContent` and its three texts in both languages; `LanguageLineTest`, with its deliberate bugs; the manual check of §6.1 on the emulator and the phone. `./gradlew build` passes, with `TranslationsTest`. |
| T5 | **Gallery in Spanish, part 1** (`screen-gallery` skill, the debug app set to `es`): Home in every state (Due, Next, Upcoming, the warning, empty, unreadable, the Taken early dialog), Settings (every line's status, the HyperOS steps, the Language line, the first launch) and the Take screen (every state, Change time with its pickers). Emulator, light and dark, font scale 1 and 2. Fix any text that doesn't fit; show the sheets to the user. |
| T6 | **Gallery in Spanish, part 2:** Treatments (every group, empty), Treatment (every status, ended, no takes, the end and delete dialogs) and both editors (validation errors, the notes, the past first take, no end, the discard and remove dialogs, the date and time pickers, the unit dropdowns). The same devices and scales; then the phone once, light and dark, where the libraries' texts follow its language. Show the sheets to the user. |
| T7 | **The user's review of the wording** (NF-13): the user reads the sheets and the Spanish files; the changes go into the files; the gallery again for the screens they change. `TranslationsTest` and `./gradlew build` pass. |
| T8 | **Tests in both languages** (§6.1): `SpanishTextsTest`, with its deliberate bugs; `EndToEndTest`'s `PREVIOUS_MONTH` and any other English literal read in the app's language. Every instrumented test passes on the emulator (English) and the phone (Spanish). |
| T9 | **Release build 1.1.0 and the acceptance on the phone:** `versionName` 1.1.0, `versionCode` 2; `gradle assembleRelease`, signed, its signature checked with the same certificate as 1.0.0 (P8: SHA-256 digest `d28df13a…a5e7`) and its manifest as plan §3 says, `android:localeConfig` included. L1–L6, L6 on the emulator. Start `ACCEPTANCE.md`. |
| T10 | **A day of use, and the documents:** L7, set up with the user and read the next day; `ACCEPTANCE.md` finished, with the automated test totals; README (what 1.1 adds, installing 1.1.0); CLAUDE.md (status; the "Text" convention: English and Spanish, `localeFilters` with both, `values-es/`, `TranslationsTest`). Every instrumented test passes on the emulator and the phone. Then the `handover` skill opens the pull request. |
| T11 | **After the merge, with the user's go-ahead:** the `release` skill for 1.1.0: tag `v1.1.0`, the GitHub release with the APK, installed on the phone over the accepted build, keeping the treatments. Then the `phase-close` skill. |

## 8. Done criteria

Before the pull request:

- [ ] T1–T10 done
- [ ] Unit tests and lint pass locally and in CI; a string without its Spanish translation fails the build (shown in T1)
- [ ] Every instrumented test passes on the emulator, in English, and on the phone, in Spanish
- [ ] Every screen drawn in Spanish at font scale 1 and 2, and the user has reviewed the wording
- [ ] The signed release APK of 1.1.0: signed with 1.0.0's key, `versionCode` 2, its manifest as plan §3 says with the locale config
- [ ] Every row of `ACCEPTANCE.md` passes, on the device §6.2 names
- [ ] README and CLAUDE.md updated; HANDOVER.md up to date, and the plan's status table updated

After the merge (T11):

- [ ] The user's go-ahead
- [ ] `v1.1.0` tagged on `main`, and the GitHub release has the signed APK, its SHA-256 and the certificate's digest
- [ ] That APK installed on the phone over the accepted one, with the treatments kept

## 9. Open questions

None at the moment. New questions are numbered from Q6.

### Answered

| # | Question | Decision |
|---|---|---|
| Q1 | "Today", "Tomorrow" and "Yesterday" in Spanish: lower case or capitalised? | Lower case, like the day and month names java.time writes: "hoy 16:00", "lun 23 nov 16:00", "Empieza: mañana 08:00" (§4.3.2). English keeps them capitalised. |
| Q2 | Terms the specification's §4.1 doesn't fix (marked † in §4.3.3) | As proposed: an answered take is "registrada" ("Última registrada", "5 registradas"); Taken early is "Ya tomada"; End early is "Detener tratamiento", and an ended treatment's line "Detenido: …", apart from "Terminado: …" for one that finished; Home's sections are "Pendientes", "Próximas" and "Por empezar". T7's review can still change any of them. |
| Q3 | The acceptance's day of use (L7) | One day of the user's own use, reading the texts, with no alert timing: this phase changes no timing, and `NF-1` and `NF-2` were accepted in 1.0 (§6.2). |
| Q4 | T2: HyperOS has Android's language screen for an app ("Idioma de la aplicación"), which works, but no menu leads to it (the user looked). What now, since Q24 relied on that setting? | Decided by the user, from three options (this button, the app's own picker with `LocaleManager`, or no choice): Settings gets a Language line whose button opens Android's screen (§4.3.8, T4). Specification v0.16 (`NF-12`, Q28) and plan v0.13 (`D-19`) changed first. |
| Q5 | T8–T9: four points where the SPEC didn't match what was built: Lint's translation checks needed setting as errors (T1); 30 November 2027 is a Tuesday; L6's 12-hour Spanish time needs the emulator's 12-hour setting (T5, T9); `EditStartedTreatmentTest` needed its keyboard closed (T8). | Agreed by the user: v0.4 says so (§4.1, §4.3.1, §4.3.3, §4.3.7, §6.1, §6.2), with the debug build's `app_name` and Spanish's `many` items as built (T1). No change of course, and none to the specification or the plan. |

## 10. Change log

| Version | Date | Changes |
|---|---|---|
| 0.1 | 2026-11-29 | First draft, from plan v0.12 (P9, `D-18`–`D-20`) and specification v0.15 (`NF-8`, `NF-11`–`NF-14`). |
| 0.2 | 2026-11-29 | Review: Q1–Q3 answered, confirming the draft assumptions; §4.3.3's texts read and agreed by the user. No change to the specification or the plan. Ready. |
| 0.3 | 2026-11-29 | From T2 (Q4), decided by the user: the Language line in Settings, which opens Android's language setting for the app, since HyperOS's menus don't lead to it. §2 quotes specification v0.16 and plan v0.13; §3, §4.1, §4.2, §4.3.4, the new §4.3.8, §6.1, §6.2's L4 and §7 say so. A new T4; T4–T10 are now T5–T11. |
| 0.4 | 2026-11-29 | From T1–T9 (Q5): the `lint { error += … }` setting (§4.1, §4.3.7); "mar 30 nov 2027", not "lun" (§4.3.1, §4.3.3, §6.1); L6 with the emulator's 12-hour setting (§6.2); `EditStartedTreatmentTest` and the reminder tests among the changed files (§4.1); the debug build's `app_name` untranslatable and `tools:ignore` on `strings_debug.xml` only, and Spanish's `many` items (§4.1, §4.3.1). |
