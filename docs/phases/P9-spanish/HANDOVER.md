# P9 — Spanish translation and v1.1: Handover

| | |
|---|---|
| **Status** | In progress |
| **Spec** | [SPEC.md](SPEC.md), version v0.2 |
| **Branch** | `phase/p9-spanish` |
| **Last session** | 2026-11-29 |

This document tracks the phase as it's built. Update it at the end of every session, so the next one can continue from here.

## Prompt to start or continue

Paste this prompt into a new Claude Code session to start or continue the phase. When the phase is done, replace it with "Phase done: no prompt needed."

```text
Start or continue phase P9 (Spanish translation and v1.1) of the pills reminder.

1. Use the phase-start skill for P9. Read only docs/phases/P9-spanish/HANDOVER.md and SPEC.md; they contain everything needed.
2. Carry on from "Next steps" in the handover. Work through the tasks in SPEC.md §7 in order, on branch phase/p9-spanish. Commit after each task, once the build passes.
3. Follow SPEC.md. If something in it is wrong or unclear, stop and ask me before changing course. Record every decision or deviation in the handover.
4. T1 needs no device. T2 needs the emulator and the phone, and me with the phone to find Android's language setting for the app in HyperOS; if HyperOS doesn't have one, or the generated locale config lists other languages, stop and ask (SPEC §4.3.4). T4 and T5 draw screens on the emulator, with the debug app's language set to Spanish (cmd locale set-app-locales; put it back afterwards), and T5 on the phone once; show me the sheets, since I review the Spanish wording (T6). T7–T9 need the phone, unlocked, for the instrumented tests and the acceptance. Ask before changing anything on the phone; put the app's language, the font scale and the dark theme back as found. ACCEPTANCE.md is public: times and conditions only. The keystore's password never goes in the repo or in your output. Tag and release only after I've merged the pull request and said go (T10).
5. Before the session ends, or once T1–T9 are done, use the handover skill. When the done criteria before the pull request pass, open the pull request and wait for me to merge it.
```

## Current state

T1 is done: every text has its Spanish in `values-es/`, `localeFilters` holds `en` and `es`, and the build fails on a missing or extra Spanish text, a missing plural form or a placeholder of another type. `TranslationsTest` checks what Lint doesn't. Not yet checked on a device: T2 measures the app's language on both, and the settings' Spanish names are still the ones P7 read, with two texts left generic until then (Decisions, 29 Nov).

## Next steps

1. T2, with the emulator and the phone, and the user for HyperOS's language setting. Add `generateLocaleConfig = true` in `androidResources` and `res/resources.properties` (`unqualifiedResLocale=en`); read the generated config and the merged manifest (exactly `en` and `es`, or stop and ask). Then SPEC §4.3.4's four measurements, and §4.3.5's reminder and channel name after a change with the process alive, on both devices; then the settings' names §4.3.6 still lacks, on the phone. Record it all here.

## Tasks

The task IDs come from SPEC.md §7.

| Task | Status | Notes |
|---|---|---|
| T1 | Done | The Spanish files, `TranslationsTest` (8 tests, 10 deliberate bugs caught), Lint's checks shown to fail (5 bugs) |
| T2 | To do | The app's language measured on both devices; the settings' Spanish names |
| T3 | To do | The channel's name at app open, if T2 shows it's needed |
| T4 | To do | Gallery in Spanish: Home, Settings, Take |
| T5 | To do | Gallery in Spanish: Treatments, Treatment, the editors; the phone once |
| T6 | To do | The user's review of the wording |
| T7 | To do | `SpanishTextsTest`; the instrumented suite in both languages |
| T8 | To do | Release build 1.1.0; acceptance L1–L6 |
| T9 | To do | A day of use (L7); ACCEPTANCE.md, README, CLAUDE.md; the pull request |
| T10 | To do | After the merge, with the go-ahead: the release |

## Decisions and deviations

Anything decided during implementation that isn't in SPEC.md, or that changes it. A change to a requirement goes into SPEC.md or SPECIFICATION.md first.

| Date | Decision | Reason |
|---|---|---|
| 2026-11-29 | `lint { error += listOf("MissingTranslation", "ExtraTranslation", "MissingQuantity") }` in `app/build.gradle.kts`. To fold into SPEC §2.1 and §4.3.7 at the end: D-20's "stay errors" needs them set. | Lint reported the 15 Spanish plurals without `many` as **warnings**, though `MissingQuantity`'s default level is error: it lowers a form that only serves large numbers. The build passed. With the setting, it failed on all 15. |
| 2026-11-29 | Every Spanish plural has a `many` item, with its `other` text ("Cada %d minutos"). | Lint asks for it in Spanish: CLDR's `many`, for a million and its multiples. SPEC §4.3.1 foresaw it. |
| 2026-11-29 | Two counts follow a colon, not the table's "5 registradas": `home_row_progress_no_end` is "%1$s · registradas: %2$s · sin fin", `treatment_progress_no_end` "Tomadas u omitidas: %1$s · sin fin". UI text, so no SPEC change; for the user's review in T6. | They are strings, not plurals, so "5 registradas" would read "1 registradas"; a plural would need a code change, which `NF-8` rules out for a translation. After a colon the word agrees with any count (SPEC §4.3.2's rule). |
| 2026-11-29 | The debug build's `app_name` is `translatable="false"` too, and only `strings_debug.xml` has `tools:ignore="MissingTranslation"`. | The same name in both languages, like the app's; the debug tools' texts stay English (`NF-11`). Without the ignore, Lint found 35 `MissingTranslation` errors in the debug texts. |
| 2026-11-29 | Until T2: `settings_notifications_no_pop_up` names the category's pop-up generically ("haz que la categoría Recordatorios aparezca en pantalla"), `settings_battery_hyperos` names HyperOS's battery saver in lower case, and `settings_autostart` is "Autoinicio". | SPEC §4.3.6: T2 reads the phone's names for these. |

## Known issues

- **For the skills review** (`phase-close`): the Write and Edit tools write a ` ` typed in a file's text as the raw character (bytes `C2 A0`). In the Spanish XML, Android reads it the same, but the files no longer read like the English ones, and a bugs file's `old` text with the escape no longer matched. T1 wrote the escapes back with a scratchpad script, and wrote `Char(0xA0)` in Kotlin. CLAUDE.md's "Environment" could say so.

- From earlier phases: AGP's Gradle 10 deprecation notice and ktlint's `sun.misc.Unsafe` warnings on JDK 25 are harmless (P1).
- The emulator's debug app keeps two notification categories from P5's probes ("Probe reminders" and `reminders-mutant`). They aren't the app's Reminders category, so L3's and T2's readings of the category's name ignore them.

## Pending wiring

None: no earlier phase left anything for P9, and P9 leaves nothing for later.

## How to verify

- `./gradlew build`: compiles, runs the unit tests (`TranslationsTest` included, from T1) and Lint, whose translation checks fail on a missing Spanish text.
- From T7: every instrumented test, on the emulator (English) and on the phone (Spanish), with the `phone` skill's `instrument`.

## Session log

Newest first.

### 2026-11-29 (T1)

- Done: T1. Nine `values-es/` files, from SPEC §4.3.3 with the decisions above; `localeFilters += listOf("en", "es")`; `app_name` untranslatable (main and debug); the debug texts out of the translation check; Lint's three checks set as errors. `TranslationsTest`, 8 tests. `./gradlew build` passes: `:app` 268 tests, `:core` 177, no Lint finding.
- Deliberate bugs, `TranslationsTest` (10 of 10 caught): `placeholder-dropped` ("Prevista: %1$s" without it), `placeholder-type` (`%1$s` to `%1$d`) and `many-placeholder-dropped` (a `many` item without `%d`) by the placeholders test; `left-in-english` ("Undo") by the left-in-English test; `nbsp-lost` (`en %1$s`) by the non-breaking spaces test; `date-locale-english` (Spanish `date_locale` `en`) by the Spanish day names test and the left-in-English test; `english-date-locale-spanish` by the English day names test and the left-in-English test; `string-missing` and `string-extra` by the mirrored files test; `listed-same-translated` (`home_minutes` translated) by the same-in-both test.
- Lint's checks, each stopping `lintDebug` (one bug at a time, each file restored): a Spanish string removed, `MissingTranslation`; an extra one, `ExtraTranslation`; a `many` item removed, `MissingQuantity`; `%1$s` to `%1$d`, `StringFormatMatches`; `tools:ignore` removed from the debug texts, 35 `MissingTranslation`.

### 2026-11-29

- Done: SPEC.md v0.1 and this handover written (`phase-docs`), from plan v0.12 and specification v0.15; the review gave v0.2, Ready (Q1–Q3 as assumed, §4.3.3's texts agreed).
- Notes: before the SPEC, the release was planned: specification v0.14–v0.15 (`NF-8`, `NF-11`–`NF-14`, Q24–Q27) and plan v0.11–v0.12 (`D-18`–`D-20`, P9).
