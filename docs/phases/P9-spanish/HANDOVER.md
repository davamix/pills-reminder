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

Not started. SPEC.md v0.2 is Ready: Q1–Q3 answered, and §4.3.3's texts agreed. 1.0.0 is released (P8); the app has English texts only, all in resources, with `localeFilters += "en"`.

## Next steps

1. T1. Write the `values-es/` files from SPEC §4.3.1–§4.3.3, add `es` to `localeFilters`, mark `app_name` untranslatable and the debug files out of Lint's translation checks, then write `TranslationsTest`.

## Tasks

The task IDs come from SPEC.md §7.

| Task | Status | Notes |
|---|---|---|
| T1 | To do | The Spanish files, `TranslationsTest`, Lint's checks shown to fail |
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

## Known issues

- From earlier phases: AGP's Gradle 10 deprecation notice and ktlint's `sun.misc.Unsafe` warnings on JDK 25 are harmless (P1).
- The emulator's debug app keeps two notification categories from P5's probes ("Probe reminders" and `reminders-mutant`). They aren't the app's Reminders category, so L3's and T2's readings of the category's name ignore them.

## Pending wiring

None: no earlier phase left anything for P9, and P9 leaves nothing for later.

## How to verify

- `./gradlew build`: compiles, runs the unit tests (`TranslationsTest` included, from T1) and Lint, whose translation checks fail on a missing Spanish text.
- From T7: every instrumented test, on the emulator (English) and on the phone (Spanish), with the `phone` skill's `instrument`.

## Session log

Newest first.

### 2026-11-29

- Done: SPEC.md v0.1 and this handover written (`phase-docs`), from plan v0.12 and specification v0.15; the review gave v0.2, Ready (Q1–Q3 as assumed, §4.3.3's texts agreed).
- Notes: before the SPEC, the release was planned: specification v0.14–v0.15 (`NF-8`, `NF-11`–`NF-14`, Q24–Q27) and plan v0.11–v0.12 (`D-18`–`D-20`, P9).
