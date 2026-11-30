# Pills Reminder 1.1.0: Acceptance record

| | |
|---|---|
| **Status** | Every requirement passes, as each row of §4 says (2026-11-30) |
| **App** | Version 1.1.0 (`versionCode` 2), release build, signed |
| **Commit** | The app's code as of `22b431d` ("P9 T9: version 1.1.0, versionCode 2") |
| **APK SHA-256** | `9319b0400095e7029bde498d9658437e79ee909a3e24c3794eff0f01f53069fd`: the build checked here, from `22b431d`, installed on the phone over 1.0.0 on 29 November at 11:52 (L1) and on the emulator (L6). The release's own APK, `pills-reminder-1.1.0.apk` on the [v1.1.0 release](https://github.com/davamix/pills-reminder/releases/tag/v1.1.0), was built again from the tagged merge commit `6be4a79`, the same app code, with the same key: SHA-256 `43ee8306ef2043296b0de12f9654370565b115239ad492c95cb4745509437f6f`. It was installed on the phone over the accepted build on 30 November at 18:47, and the treatments were kept. |
| **Certificate** | `CN=Pills Reminder`, RSA 4096; SHA-256 digest `d28df13a9531debbba7c7d73eb2305121cea03bce885157ae533b4c4a263a5e7`, the same key as 1.0.0 |
| **Specification** | [SPECIFICATION.md](../../SPECIFICATION.md) v0.16 |
| **How** | [P9 SPEC](SPEC.md) v0.4, §6.2: checks L1–L7 |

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
| NF-8 | English or Spanish; text in resources; the 24-hour setting; day and month names in the UI's language | P6, P9 | L2, L4, L6 | 2026-11-29 | Pass |
| NF-11 | Every text in Spanish, the libraries' too; the user's texts as written; the debug tools in English | P9 | L1, L2, L3 | 2026-11-29 | Pass |
| NF-12 | Spanish for a Spanish phone, English for any other language; Android's setting for the app, opened from Settings | P9 | L1, L4, L6 | 2026-11-29 | Pass; reminders already in the shade keep their language until posted again (L4) |
| NF-13 | Spain's Spanish with "tú"; the settings' names as the phone shows them | P9 (the user's review, T7) | L2, L7 | 2026-11-30 | Pass |
| NF-14 | Every screen meets NF-7 in Spanish, at large font sizes too | P9 (galleries, T5 and T6) | L5 | 2026-11-29 | Pass |

## 5. Checks

### L1–L5. The phone (2026-11-29, 11:51 to 12:19)

The release build of §2, on the phone, with the user. The app's screens were driven over adb while in front, and read as text; the shade and the lock screen, which show other apps' notifications too, only by the user. The test treatment of L2–L5 was the specification's example in Spanish names; adb types no accented letter, so its doses were "1 comprimido" and "3 inhalaciones". It was deleted afterwards.

### L1. Installing 1.1.0 over 1.0.0 (11:52)

**Before** (NF-11, NF-12): 1.0.0, the published release, installed on 25 November, with the user's treatments, Autostart on (`MIUIOP(10008): allow`), no language set for the app. Its Treatments screen was read and kept as a fingerprint.

**The update:** `adb install -r` at 11:52:38: Android took it, `versionCode` 2, `versionName` 1.1.0, the same key. Android ended the process for the install (`installPackageLI`, 11:52:38.751) and removed the app's notifications; `MY_PACKAGE_REPLACED` started `SystemEventReceiver` at 11:52:39.712, and every reminder that was in the shade was posted again by 11:52:40.688, silently, with its summary: no new alert. Those posts were in Spanish, the phone's language: summary "7 tomas pendientes", actions "Tomada", "Posponer", "Omitir".

**After:** the app opened in Spanish ("Próximas tomas", "Pendientes", "Todos los tratamientos", "Tomada"). Its Treatments screen read the same as before, text for text, apart from its own labels now in Spanish ("Activo", "Tratamientos"): every treatment kept. The single alarm clock still set. The reminder check: "Los recordatorios tienen todo lo que necesitan.", the HyperOS steps still confirmed. The Reminders category, "Reminders" under 1.0.0, read "Recordatorios" once the app had opened (P9 T3).

**Result:** pass.

### L2. Every screen in Spanish (11:53 to 12:06)

**The treatment editor** (NF-11, NF-13): "Nuevo tratamiento", "Nombre", "Notas (opcional)", "Medicamentos", "Añadir medicamento", "Guardar". Saving it empty: "Escribe un nombre para el tratamiento." and "Añade al menos un medicamento." With a name typed, Atrás asked "¿Descartar los cambios?", with "Seguir editando" and "Descartar".

**The medicine editor:** "Nuevo medicamento", "Dosis (opcional)", "Instrucciones (opcional)", "Cada 8 horas", "Durante 7 días", "Sin fin", "Primera toma", "Fecha: dom 29 nov", "Hora: 12:00" (the next full hour, 24-hour as the phone is set), "21 tomas. La última: dom 6 dic, 04:00." Hecho with no name: "Escribe un nombre para el medicamento." The interval's unit menu: "horas", "días", "semanas". A duration of 75 days: "225 tomas. La última: vie 12 feb 2027, 04:00.", the year when it isn't this year's. The date picker: "Fecha", "Noviembre de 2026", day cells such as "Domingo, 1 de noviembre de 2026", "Cambiar al mes anterior", weeks from Monday (Sunday 1 in the last column); the time picker: "Hora", "Cancelar", "Aceptar".

**The Treatment screen:** "Tratamiento", "Por empezar · Empieza: hoy 12:00", "Cada 8 horas, durante 7 días", "0 de 21 tomadas u omitidas", "Última toma: dom 6 dic 04:00", "Próxima: hoy 12:00 · Programada"; from 12:00, "Activo" and "Pendiente". "Detener tratamiento": "¿Detener Ejemplo ahora? Se quitan sus tomas futuras, y una toma pendiente pasa a olvidada.", Cancelar and Detener; "Eliminar tratamiento": "¿Eliminar Ejemplo? Se eliminan sus medicamentos y todas sus tomas registradas. No se puede deshacer.", Cancelar and Eliminar.

**Home and Treatments:** before 12:00, under "Por empezar", "Ejemplo", "Empieza: hoy 12:00 · en 3 min"; the user's rows under "Pendientes" and "Próximas". After Atrovent was taken, its row under "Próximas": "hoy 20:00 · en 7 h 43 min", "Ejemplo · 1 de 15", "Ya tomada", whose dialog read "¿Marcar como tomada ahora?", "Atrovent · 3 inhalaciones, prevista: hoy 20:00. Su recordatorio no sonará." The Treatments list: "Tratamientos", "Activo", "Ejemplo", "Amoxicilina, Atrovent", "Nuevo tratamiento".

**A take:** "Toma", "Prevista: hoy 12:00", "Pendiente", "Olvidada si no se registra antes de: hoy 20:00", "Tomada" and "Omitir"; after Tomada, "Tomada: 12:04", "Cambiar hora de la toma", "Deshacer"; Change time's dialog "Hora de la toma", "Fecha", "Hora", "Cancelar", "Guardar".

**Settings:** "Ajustes", "Comprobación de recordatorios", "Los recordatorios dependen de estos ajustes.", "Notificaciones: Permitidas.", "Alarmas exactas: Permitidas.", "Optimización de batería: Desactivada para esta aplicación."; under HyperOS, "La aplicación no puede leer estos ajustes. Revisa cada uno y márcalo como hecho.", and the steps named as the phone shows them: "Autoinicio en segundo plano", "Notificaciones flotantes", "Notificaciones en la Pantalla de bloqueo", each with "Abrir ajustes" and "Hecho"; then "Idioma", its text and "Elegir idioma".

**Not seen here:** Home's warning, since every setting was in place and changing one on the user's phone wasn't worth it; T5's gallery drew it on the phone. No English text but the user's own and "Pills Reminder".

**Result:** pass.

### L3. A reminder in Spanish (12:00 to 12:13)

**Two at once** (NF-11, RM-1, RM-4): the test treatment's two medicines, both from today at 12:00. The alarm woke the phone at 12:00:00.003; both reminders were posted at 12:00:00.14, and Android played one alert for them at 12:00:00.620, with sound and without vibration (`beep=1`, `buzz=0`). The user saw the pop-up and heard it. In the shade: "Amoxicilina: 1 comprimido" / "Ejemplo · con comida" and "Atrovent: 3 inhalaciones" / "Ejemplo", each with "Tomada", "Posponer", "Omitir"; the group's summary "9 tomas pendientes", the user's own pending takes counted too.

**Posponer, then Tomada:** a first try from the pop-up's buttons reached no app (no `notification_action_clicked`), as P8 found on this phone; from the shade, the user tapped Posponer on both, and each left the shade (12:02:16 and 12:02:22), the summary "7 tomas pendientes", the alarm moved to 12:12:16. Atrovent was then marked taken on its Take screen (L2). With the phone locked, Amoxicilina's reminder came back at the end of its snooze, 12:12:21.560, with sound, and the user saw it on the lock screen; Tomada from the shade at 12:12:59.841 removed it at 12:12:59.916.

**The category:** "Recordatorios", in the app's notification settings as Android holds them.

**Result:** pass.

### L4. Android's language setting for the app (12:13 to 12:16)

**To English** (NF-12): Settings › "Elegir idioma" opened Android's "Idioma de la aplicación" for Pills Reminder (`AppLocalePickerActivity`), in the phone's Spanish, with "Predeterminado del sistema", "Español (España)", English and Español. English, then "United Kingdom": the app's language `[en-GB]`, and the app came back on its Settings, in English ("Language", "Choose language"), while the phone stayed Spanish. The category's name read "Reminders" at once.

**In English:** Home "Next takes", "Due"; the medicine editor "Sun 29 Nov", "13:00" (the phone's 24-hour setting), "21 takes. The last one is on Sun 6 Dec at 05:00."; its date picker in English, "November 2026", "Sunday, 1 November 2026", weeks still from Monday (the phone's region). The Treatment screen "Active", "Every 8 hours, for 7 days", "1 of 21 taken or skipped", "Last answered: Today 12:00 · Taken at 12:12".

**A reminder posted in English:** Undo on that take, at 12:15:38: Due again, its reminder posted at 12:15:38.261 and alerted at 12:15:38.580, with "Taken", "Snooze", "Skip", and the summary "8 takes due". Taken in the app again at 12:15. The user's reminders already in the shade kept their Spanish texts (Q26), and so did the group's summary posted in English: it read "7 takes due" after the return to Spanish, until its next post.

**Back to Spanish:** "Elegir idioma" again, then "Predeterminado del sistema": the app's language `[]`, the app back on Settings in Spanish, the category "Recordatorios" again.

**Result:** pass.

### L5. The phone's large font (12:17 to 12:18)

The system's font scale at 1.4, HyperOS's "big" font, then back to 1.0 (NF-14, NF-7). Home: each row's "Ya tomada" under its texts, "en 7 h 43 min" on one line. The Treatment screen: "Última registrada: hoy 12:00 ·" then "Tomada: 12:15" on the next line, kept together. The medicine editor: the first take's date and time one under the other (P9 T6), "dom 29 nov" on one line; the notes and "21 tomas. La última: dom 6 dic, 04:00." wrapping whole. Settings: every line's text and button readable, "Notificaciones en la Pantalla de bloqueo" wrapping onto a second line, the Idioma line with "Elegir idioma" under its text. Nothing cut, no word broken.

**Result:** pass.

**Afterwards:** the test treatment deleted (its reminders and alarm with it); the Treatments list again as before L1; the font scale 1.0, the light theme and the app's language `[]`, as found.

### L7. A day of use in Spanish (29 November 12:20 to 30 November 18:30)

The user used 1.1.0, the build of §2, as usual, with the phone in Spanish, and read the app's screens and its reminders of that day (NF-13, NF-11; Q3: no alert timing).

**The user's reading:** the texts of the app and of its reminders were correct, and the rest of the app worked as before. No wording changed, so the files are those of the user's review (T7) and of L1–L6.

**The phone's record of the day,** from Android's events for the app, times only: one reminder of the user's, for 21:00 on 29 November, alerted at 21:00:02.2 with sound and without vibration, and again at 21:10:02.8, 21:20:02.3 and 21:30:02.7 while unanswered (RM-5); each time, the app's alarm had woken the phone less than a second before. The user's answers in the app removed reminders from the shade four times.

**Result:** pass.

### L6. The emulator: English, any other language, Spanish (2026-11-29)

The release build, installed with `adb install -r` over the emulator's 1.0.0 release app, which held the specification's example, kept through the update. The app's language set with `cmd locale set-app-locales`.

**English** (NF-12): the phone's language, no language set for the app (`[]`): Home in English, "Today 8:00 AM · 1 h 36 min ago", "Example · 0 of 21", Taken.

**Any other language** (NF-12): `fr`: Home the same, in English. The medicine editor in English, "Sun 29 Nov", "10:00 AM", "21 takes. The last one is on Sun 6 Dec at 2:00 AM."; its date picker in English too, "November 2026", "Sunday, November 1, 2026", "Change to previous month".

**Spanish** (NF-12, NF-8): `es`, with the date picker open: it was rebuilt open in Spanish, "Fecha", "dom 29 nov", "Noviembre de 2026", "Domingo, 1 de noviembre de 2026", "Cambiar al mes anterior". The medicine editor: "Primera toma", "Hora", "10:00", "21 tomas. La última: dom 6 dic, 02:00.": with no 24-hour setting on the emulator, Android takes the hour format from the language, 24-hour for Spanish. With the emulator's clock set to 12-hour for this check, Home read "Pendientes", "hoy 8:00 a. m. · hace 1 h 37 min", "Example · 0 de 21", Tomada: Android's 12-hour Spanish form, with the user's texts as written.

**Afterwards:** the emulator's clock setting removed again (none, as before), and the app's language back to `[]`: Home in English.

**Result:** pass.
