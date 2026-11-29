# Pills Reminder — Specification

| | |
|---|---|
| **Status** | v0.16, agreed: the base for the [implementation plan](IMPLEMENTATION_PLAN.md) |
| **Last updated** | 2026-11-29 |
| **Platform** | Android phone, single user, personal use |
| **Releases** | 1.0.0 (2026-11-25) |

This document describes *what* the app does. Once it is agreed, it is the base for the implementation plan.

It is a living document: one specification for every release of the app, not a copy per release. [§2](#2-scope) says what each release holds, and [§10](#10-future-ideas) holds the ideas no release has taken yet. This document's version numbers are its own, not the app's; a release's tag keeps the document as it was then (`git show v1.0.0:docs/SPECIFICATION.md`).

How to read it:

- Every requirement has an ID (`TR-1`, `RM-3`, …) so that the implementation plan and later discussions can refer to it. IDs are never reused. Discarded proposals keep their ID and are listed in [§9.2](#92-discarded-proposals).
- The **Source** column says where a requirement comes from:
  - **Requested**: asked for in the original brief or in review answers.
  - **Agreed**: a proposal accepted in review.
  - **Proposed**: a suggestion still waiting for review.
- Unresolved points are listed in [§8 Open questions](#8-open-questions), each with the assumption this version makes for now.
- The app's own terms (treatment, medicine, take, …) are defined in [§4.1](#41-glossary).

---

## Contents

1. [Purpose](#1-purpose)
2. [Scope](#2-scope)
3. [Target device](#3-target-device)
4. [Concepts](#4-concepts)
5. [Functional requirements](#5-functional-requirements)
6. [Screens](#6-screens)
7. [Non-functional requirements](#7-non-functional-requirements)
8. [Open questions](#8-open-questions)
9. [Decisions](#9-decisions)
10. [Future ideas](#10-future-ideas)
11. [Change log](#11-change-log)

---

## 1. Purpose

An app that keeps track of medical **treatments** and reminds you when to take each **medicine**. A treatment groups the medicines prescribed together, each with its own dose, how often it is taken and for how long. For example:

- Amoxicillin, 1 capsule every 8 hours for 7 days.
- Atrovent, 3 puffs every 8 hours for 5 days.

From that, the app works out every planned take, and:

- shows when the next take of each medicine is due;
- alerts you on the phone when a take is due, even when the app is closed;
- records each take as taken or skipped.

The app is a reminder. It doesn't give medical advice, check doses or know anything about medicines: it reminds you of what you enter. It runs on one specific phone (see §3) and is installed directly from the development machine; it is not published on an app store.

## 2. Scope

What each release holds. A later release lists the requirements it adds or changes, by ID.

### In 1.0

- Creating, editing and deleting treatments and their medicines in the app.
- Interval schedules: a dose every N hours, days or weeks, from a first take, for N days or weeks, or with no end.
- A reminder for every take, which works with the app closed, the screen off, and after the phone restarts.
- A home screen with the next take of each medicine.
- Recording each take as taken or skipped.
- Storing everything on the phone only.

### Planned for the next release

**1.1.0: the app in Spanish**, with these requirements:

- Every text the app shows has a Spanish translation, the libraries' own texts included (`NF-11`).
- The app shows the phone's language, Spanish or English, and Android's language setting for the app, which the app's Settings opens, can choose either one on its own (`NF-12`, Q24, Q28).
- The Spanish is Spain's, with the terms in [§4.1](#41-glossary) (`NF-13`, Q27). The app's name stays "Pills Reminder" (Q25).
- Every screen still fits in Spanish, whose texts are often longer (`NF-14`).
- `NF-8` changes: the UI is in English or Spanish.

An idea from [§10](#10-future-ideas) picked for a later release moves here the same way, as requirements with new IDs.

### Out of scope

Until a release plans it here:

- Accounts, cloud sync, or any network use.
- Publishing on Google Play.
- Medical content: a database of medicines, dose checks, interactions or advice.
- Other kinds of schedule: fixed times of day, days of the week, "as needed", or doses that change during a treatment (see [§10](#10-future-ideas) and Q2).
- A history of past takes, or statistics (`TK-6`, discarded).
- Counting the pills left, or reminding you to buy more.
- Treatments for several people, or profiles: you manage every treatment in the app yourself (Q14).
- Backups and exports (Q17).
- Tablets, landscape layout, smartwatches and home-screen widgets.
- Languages other than English and Spanish.

## 3. Target device

Information read from the phone with `adb` on 2026-11-19.

| Property | Value |
|---|---|
| Device | POCO F3 (model `M2012K11AG`, codename `alioth`) |
| OS | Android 13, **API level 33**, Xiaomi HyperOS `OS1.0.6.0.TKHEUXM`, security patch 2024-03-01 |
| CPU ABI | `arm64-v8a` |
| Screen | 1080 × 2400 px, 440 dpi → about **393 × 873 dp in portrait** |
| System language | Spanish (`es-ES`), time zone Europe/Madrid, 24-hour clock |
| Connection to the PC | USB debugging and wireless debugging |

For development there is also an emulator, `PillsReminder_API_36`: Android 16 (API 36), with Google Play, and the same screen size and density as the phone.

What this means for the app:

- **Notifications need a permission.** Since Android 13, an app must ask the user at runtime before it can show notifications. Without it, no reminder can appear (`RM-9`).
- **Exact alarms.** A reminder at a precise time needs Android's exact alarms. On Android 13 that permission is granted at install, but the user can revoke it. From Android 14 it is denied by default, so the app must be able to ask for it if the phone is ever updated. The emulator, at API 36, covers that case. The app is never published on Google Play (`NF-9`), so Google Play's rules on declaring that permission don't apply.
- **HyperOS restricts apps in the background.** For an app installed outside the store, HyperOS turns *Autostart* off and limits its battery use. Either can stop reminders after the app is swiped away or the phone restarts. The app can't change these settings, and can't read Autostart at all, so it guides you to them (`RM-9`). This was seen on this same phone in the owner's earlier project, [IAmOk](https://github.com/davamix/IAmOk/blob/main/docs/testing/device-matrix.md), which also found that a *Force stop* cancels every alarm (`NF-2`).
- **Installing from the PC** needs *Install via USB* turned on in HyperOS's developer options.
- **The emulator can't answer the riskiest question.** It has no HyperOS power management, and its Doze is not a real phone's. Whether reminders arrive on time is checked on the phone (`NF-1`).
- **The system language is Spanish.** 1.0 is in English, with every text ready for a translation (`NF-8`). From 1.1 the app follows the phone's language, so on this phone it is in Spanish (`NF-12`).
- The layout targets a phone in portrait, about 393 dp wide.

## 4. Concepts

### 4.1 Glossary

| Term | Meaning |
|---|---|
| **Treatment** | A named group of medicines prescribed together, for example for one illness. |
| **Medicine** | One medicine in a treatment, with its dose, interval, duration and first take. The same medicine in two treatments is two separate entries. |
| **Dose** | How much is taken each time, as free text, such as "1 capsule", "3 puffs" or "1/3 tablet". |
| **Interval** | The time between two takes of a medicine: a whole number of hours, days or weeks, such as "every 8 hours", "every 2 days" or "every week". |
| **Duration** | How long a medicine is taken: a number of days or weeks, counted from its first take, or **no end**. |
| **First take** | The date and time of a medicine's first take. Every later take follows from it. |
| **Take** | One planned intake: a medicine and its dose, at a date and time. For example "Amoxicillin, 1 capsule, Monday 16:00". |
| **Reminder** | The phone's alert for a take that is due. |
| **Due** | A take whose time has come, and which hasn't been answered yet. |
| **Snooze** | Asking a reminder to alert again a few minutes later. |

**In Spanish** (`NF-13`, from 1.1), the app uses these terms (Q27).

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

### 4.2 Structure

```
Treatment
├── name
├── notes (optional)
└── medicines (at least 1)
    ├── name
    ├── dose (free text)
    ├── instructions (optional), e.g. "with food"
    ├── interval (a number of hours, days or weeks)
    ├── duration (a number of days or weeks, or no end)
    ├── first take (date and time)
    └── takes (worked out from the values above)
        ├── planned time
        ├── state: Pending, Due, Taken, Skipped or Missed
        └── time taken (when Taken)
```

### 4.3 Scheduling rules

1. A medicine's first take is at its first-take time.
2. Each following take is one interval after the planned time of the one before.
3. With a duration in days or weeks, the medicine's period runs from its first take for that long; a week is 7 days. The last take is the last one that falls inside that period. Every 8 h for 7 days gives 7 × 24 / 8 = **21 takes**. When the interval doesn't divide the period evenly, the count rounds up: every 5 h for 1 day gives takes at 0, 5, 10, 15 and 20 h, so 5 takes, and every 2 days for 7 days gives takes on days 0, 2, 4 and 6, so 4 takes.
4. With **no end**, takes carry on until the treatment is ended or the medicine is removed from it (`SC-5`).
5. Planned times are fixed: taking one late or early doesn't move the others (`SC-3`).
6. Planned times are clock times on the phone, including across daylight saving changes (`SC-4`). An interval in days or weeks keeps the time of day of the first take: every 2 days from Monday 08:00 is Wednesday 08:00, Friday 08:00, and so on.
7. A treatment is **Upcoming** until its first take, **Active** while it has takes still to come or unanswered, and **Finished** after that, or once it is ended early (`TR-11`). A treatment with a medicine that has no end stays Active until it is ended.

Each take moves through these states:

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Pending
    Pending --> Due : planned time reached
    Pending --> Taken : marked early (TK-4)
    Due --> Due : snoozed (RM-3)
    Due --> Taken : Taken
    Due --> Skipped : Skip
    Due --> Missed : no answer in time (TK-3), or ended (TR-11)
```

An answered take can be corrected later (`TK-5`).

### 4.4 Example

Treatment "Example", started on Monday 23 November 2026:

- Amoxicillin: 1 capsule every 8 h for 7 days, first take Monday 08:00.
- Atrovent: 3 puffs every 8 h for 5 days, first take Monday 08:00.

| Medicine | Takes | First take | Last take | Times each day |
|---|---|---|---|---|
| Amoxicillin | 21 (7 days × 3) | Mon 23 Nov, 08:00 | Mon 30 Nov, 00:00 | 08:00, 16:00, 00:00 |
| Atrovent | 15 (5 days × 3) | Mon 23 Nov, 08:00 | Sat 28 Nov, 00:00 | 08:00, 16:00, 00:00 |

The last take of each falls at midnight, on the calendar day after the last full day: a 7-day period that starts on Monday at 08:00 ends the next Monday at 08:00, and the 00:00 take is the last one before that.

On Monday at 10:30, with both 08:00 takes marked Taken, the home screen shows:

| Next take | Medicine | Dose | Progress |
|---|---|---|---|
| Today 16:00 (in 5 h 30 min) | Amoxicillin | 1 capsule | 1 of 21 |
| Today 16:00 (in 5 h 30 min) | Atrovent | 3 puffs | 1 of 15 |

At 16:00 two reminders alert, "Amoxicillin: 1 capsule" and "Atrovent: 3 puffs", and each is answered on its own (`RM-4`).

## 5. Functional requirements

### 5.1 Treatments and medicines

| ID | Requirement | Source |
|---|---|---|
| TR-1 | The app manages several treatments. More than one can be active at the same time. | Requested |
| TR-2 | A treatment has one or more medicines. | Requested |
| TR-3 | Each medicine has a name, a dose per take written as free text (such as "1 capsule" or "3 puffs"), an interval in hours, days or weeks ("every 8 hours", "every 2 days", "every week") and a duration: a number of days or weeks ("for 7 days", "for 12 weeks"), or no end. | Requested |
| TR-4 | Each medicine has its own first take, a date and a time. Medicines in the same treatment can start at different times. The editor suggests the next full hour. The first take can be in the past, for a treatment that started before it was entered. Its takes already past are then Missed, except the latest one while it is still Due (`TK-3`). | Agreed |
| TR-5 | A treatment has a name, and optional notes. | Agreed |
| TR-6 | A medicine can have optional instructions, such as "with food", which its reminder shows. | Agreed |
| TR-7 | The dose is free text, such as "1 capsule", "3 puffs" or "1/3 tablet". There is no list of units, and no limit on the amount. | Agreed |
| TR-8 | Validation: the treatment and each medicine need a name, and a treatment has at least one medicine. The interval is a whole number of hours, days or weeks, and the duration a whole number of days or weeks, each at least 1, with no upper limit; or the duration is set to no end. | Agreed |
| TR-9 | Treatments can be created, edited and deleted in the app. Deleting asks for confirmation, and also deletes every take recorded for the treatment. | Agreed |
| TR-10 | Editing a treatment that has already started changes only what is still to come. Takes that are due or answered keep their state; takes not yet due are worked out again from the new values. | Agreed |
| TR-11 | A treatment can be ended early, for example when the doctor stops it. Its takes not yet due are removed and their reminders cancelled, and it shows as Finished. A take that is due at that moment becomes Missed, and its reminder is removed. A take already marked Taken early (`TK-4`) keeps its answer. A treatment ended early can't be edited any more, only deleted. | Agreed |
| TR-12 | Finished treatments stay in the app until you delete them. | Agreed |
| TR-13 | Leaving the editor with unsaved changes asks for confirmation before discarding them. | Agreed |

### 5.2 Schedule

| ID | Requirement | Source |
|---|---|---|
| SC-1 | A medicine is taken once every interval, a number of hours, days or weeks, from its first take, for its duration. | Requested |
| SC-2 | The app works out every planned take as in §4.3. The editor shows each medicine's number of takes and the date and time of its last take, before saving. | Agreed |
| SC-3 | Planned times are fixed. Taking a dose late or early doesn't move the later takes. | Agreed |
| SC-4 | Planned times are clock times on the phone. When the clocks change for daylight saving, a take planned at 08:00 still alerts at 08:00, so one interval that night is an hour longer or shorter. After a change of time zone, takes keep the same clock times in the new zone. | Agreed |
| SC-5 | A medicine with no end keeps its schedule until its treatment is ended (`TR-11`) or the medicine is removed from the treatment. Where the app shows a number of takes or a last take (`SC-2`, `HM-3`), it shows "No end" instead. | Agreed |

### 5.3 Reminders

| ID | Requirement | Source |
|---|---|---|
| RM-1 | When a take is due, the phone alerts with a reminder that names the medicine, the dose and the treatment, for example "Amoxicillin: 1 capsule" and "Example". It also shows the medicine's instructions, if it has any. | Requested |
| RM-2 | A reminder is a heads-up notification with sound, without vibration. In vibrate mode it vibrates instead of sounding, as Android does with every notification. It alerts whether the app is open or closed, the screen is on or off, the phone is locked, or the phone has restarted since the treatment was saved. | Agreed |
| RM-3 | A reminder has three actions: **Taken**, **Snooze** and **Skip**. Taken and Skip record the answer (`TK-2`) and remove the reminder. Snooze removes it, and alerts again 10 minutes later. From then on it repeats as in `RM-5`, every 10 minutes, up to 3 times, and it can be snoozed again. | Agreed |
| RM-4 | Each take has its own reminder, so takes due at the same time are answered separately. Android groups them in the notification shade. Reminders that alert at the same moment may play a single sound. | Agreed |
| RM-5 | A reminder that isn't answered stays in the notification shade, and alerts again every 10 minutes, up to 3 times. After that it stays there silently, until it is answered or the take becomes Missed (`TK-3`). Each repeat comes 10 minutes after the alert before it, so a reminder whose first alert came late, for example after the phone restarted, still repeats 3 times. Swiping a reminder away doesn't answer or snooze its take: the reminder comes back with its next repeat, or, once its repeats are over, silently the next time the app updates its reminders, for example when the app is opened. | Agreed |
| RM-6 | Tapping a reminder opens the app on that take. | Agreed |
| RM-7 | When a take is answered in the app, or becomes Missed, its reminder is removed from the shade. | Agreed |
| RM-8 | Reminders follow the phone's Do Not Disturb and silent mode settings: in either one, a reminder appears without sound. | Agreed |
| RM-9 | **Reminder check:** the app checks what its reminders depend on: the notification permission; its Reminders notification category, which must be on and allowed to pop up and sound; the exact-alarm permission; and Android's battery optimisation for the app, which HyperOS's battery saver at "No restrictions" also turns off. It shows what is missing, each with a button that opens the right settings screen, or Android's own dialog for battery optimisation. On HyperOS, the settings the app can't read (Autostart, Floating notifications and Lock screen notifications) are listed as steps for you to confirm. The check is shown on first launch, where Android's dialog asks for the notification permission, and in Settings. The home screen warns while something is missing or a step isn't confirmed. | Agreed |
| RM-11 | The lock screen shows a reminder's full content. | Agreed |

### 5.4 Takes

| ID | Requirement | Source |
|---|---|---|
| TK-1 | Each planned take has a state: Pending (not yet due), Due, Taken, Skipped or Missed (§4.3). | Agreed |
| TK-2 | Marking a take Taken records the time it was marked. That time can be corrected afterwards, for example to "taken at 08:20". | Agreed |
| TK-3 | A take still unanswered one interval after its planned time becomes Missed. With an interval of 8 h, the 08:00 take becomes Missed at 16:00; with an interval of a week, a week later. After an edit (`TR-10`), it becomes Missed as soon as the medicine's next take is due, if that comes sooner, so a medicine never has more than one Due take. | Agreed |
| TK-4 | A medicine's next take can be marked Taken before it is due, from the app, for example before going out. Its reminder is then cancelled. The next take is the medicine's Due take, if it has one, or else its first unanswered take still to come. Only one take of a medicine can be marked ahead of its time: the one after it can be marked early once the marked take's planned time has passed. | Agreed |
| TK-5 | The last answered take of each medicine can be changed later, for example after pressing Taken by mistake: to Taken, to Skipped, or back to unanswered. The Treatment screen shows it. Older takes can't be seen or changed. A take set back to unanswered that is Due again gets its reminder back, which alerts at once, as when the take fell due. | Agreed |

### 5.5 Home screen

| ID | Requirement | Source |
|---|---|---|
| HM-1 | The home screen shows the next take of each medicine in the active treatments: its date and time, how long until then ("in 2 h 15 min"), the medicine and the dose. | Requested |
| HM-2 | Due takes come first, highlighted, each with a **Taken** button. The others follow, ordered by time. | Agreed |
| HM-3 | Each medicine shows its progress, such as "5 of 21" (takes answered out of the total), and its treatment's name. | Agreed |
| HM-4 | Upcoming treatments show when they start. With no treatment active or upcoming, the screen says so and offers to create one. | Agreed |
| HM-5 | While the home screen is open, the times left and the states stay current, without leaving and coming back. | Agreed |

## 6. Screens

All screens are portrait.

| Screen | Purpose | Main actions |
|---|---|---|
| **Home: next takes** | The next take of each medicine, due takes first (`HM-1` to `HM-5`) | Mark a due take Taken, or a next take Taken early (`TK-4`, with confirmation); open a treatment, new treatment, all treatments, settings |
| **Treatments** | Every treatment, grouped as Active, Upcoming and Finished | Open one, new treatment |
| **Treatment** | One treatment: its medicines, with their schedule and progress, each medicine's next take, and its last answered take (`TK-5`) | Edit (not once ended early), end early (`TR-11`, with confirmation), delete (with confirmation), open a medicine's next take or its last answered take |
| **Treatment editor** | The treatment's name, notes and medicines | Add, edit or remove a medicine (removing one that has started asks for confirmation); save; cancel (asks for confirmation if there are unsaved changes) |
| **Medicine editor** | Name, dose, instructions, interval, duration (days or weeks, or no end) and first take. Shows the number of takes and the last one (`SC-2`, `SC-5`). | Done: back to the treatment editor, whose Save stores the treatment; cancel (asks for confirmation if there are unsaved changes) |
| **Take** | One take: planned time, state, and time taken | Taken, Skip, change the time taken, undo (`TK-2`, `TK-5`) |
| **Settings** | The reminder check (`RM-9`), and the app's language (`NF-12`) | Open Android's settings, confirm HyperOS's steps, open Android's language setting for the app, back |
| **Reminder** (a notification, not a screen) | A due take (`RM-1`) | Taken, Snooze, Skip; tap to open the take |

Sketches (low fidelity, layout only), from the example in §4.4.

Home, on Monday at 16:05: Amoxicillin's 16:00 take is due, and Atrovent's was taken at 16:01.

```
+------------------------------------------+
| Next takes                          [⚙]  |
|                                          |
|  DUE                                     |
|  Amoxicillin · 1 capsule                 |
|  Today 16:00 · 5 min ago    [ Taken ]    |
|  Example · 1 of 21                       |
|                                          |
|  NEXT                                    |
|  Atrovent · 3 puffs                      |
|  Tomorrow 00:00 · in 7 h 55 min          |
|  Example · 2 of 15                       |
|                                          |
|                                          |
|  [ Treatments ]              [ + New ]   |
+------------------------------------------+
```

Medicine editor:

```
+------------------------------------------+
| ←  Medicine                      [ Done ]|
|                                          |
|  Name          [ Amoxicillin          ]  |
|  Dose          [ 1 capsule            ]  |
|  Instructions  [ with food            ]  |
|  Every         [ 8 ] [ hours ▾ ]         |
|  For           [ 7 ] [ days ▾ ]          |
|                [ ] No end                |
|  First take    [ Mon 23 Nov ]  [ 08:00 ] |
|                                          |
|  21 takes. The last one is on            |
|  Mon 30 Nov at 00:00.                    |
+------------------------------------------+
```

Reminder:

```
+------------------------------------------+
| [icon] Pills Reminder · now              |
| Amoxicillin: 1 capsule                   |
| Example · with food                      |
|  [ TAKEN ]     [ SNOOZE ]     [ SKIP ]   |
+------------------------------------------+
```

## 7. Non-functional requirements

| ID | Requirement | Source |
|---|---|---|
| NF-1 | **On time:** a reminder alerts within 1 minute of its planned time, also when the phone is idle (Doze), the screen is off, the app was swiped away from Recents, or the phone has restarted, as long as the reminder check (`RM-9`) passes. This is checked on the phone, not only on the emulator. | Agreed |
| NF-2 | **Reminders survive events:** they are set again after the phone restarts, after an app update, after a change of time or time zone, and after Android ends the app's process. A *Force stop* from Android's settings cancels every alarm, and Android gives the app no chance to undo that until it is opened again; when it is, it sets them again at once. | Agreed |
| NF-3 | **Offline and private:** no network permission, no accounts, no analytics, no ads. Treatment data stays on the phone. Android's cloud backup is turned off. | Agreed |
| NF-4 | **Data is kept safe:** treatments and takes survive app restarts, phone restarts and app updates. A save interrupted halfway, for example by a flat battery, never loses or damages what was saved before. There is no backup: uninstalling the app deletes everything. | Agreed |
| NF-5 | **Battery:** nothing runs in the background between reminders. The app wakes only to alert. | Agreed |
| NF-6 | **Compatibility:** runs on Android 13 (API 33) on the target phone, and keeps working if the phone is updated to a later Android version. The lowest version supported is set in the implementation plan. | Agreed |
| NF-7 | **Phone layout:** portrait only, for a screen about 393 dp wide. Touch targets are at least 48 dp. Text stays usable with the system's larger font sizes. | Agreed |
| NF-8 | **Language and formats:** the UI is in English or Spanish (`NF-11`, `NF-12`). All user-facing text lives in resource files, so a translation needs no code changes. Times follow the phone's 24-hour clock setting. Day and month names are in the UI's language, such as "Mon 23 Nov" in English and "lun 23 nov" in Spanish, so a translation brings its own. (Changed for 1.1; in 1.0 the UI was in English only.) | Agreed |
| NF-9 | **Distribution:** installed as an APK from the development machine (`adb` or Android Studio). It is never published on Google Play. | Agreed |
| NF-10 | **Theme:** follows the system's light or dark setting. | Agreed |
| NF-11 | **Spanish translation:** every text the app shows has a Spanish translation: its screens and dialogs, its reminders and their actions, its Reminders notification category in Android's settings, and the texts of the libraries it uses, such as the date picker's. Texts you enter (names, doses, instructions, notes) are shown as you wrote them. The app's name stays "Pills Reminder" in both languages (Q25). The debug tools (plan `D-15`) stay in English. | Agreed |
| NF-12 | **Which language:** the app shows Spanish when the phone's language is Spanish, of any region, and English for any other language. Android's language setting for the app (Android 13 and later) can set it to English or Spanish without changing the phone's language. The app's Settings has a Language line whose button opens that setting, since HyperOS's menus don't lead to it; the app itself chooses and stores no language (Q24, Q28). A change of language shows on the app's screens at once. Reminders already in the shade keep their texts until they are posted again, at their next repeat or for the next take, and the Reminders category's name in Android's settings changes the next time the app opens (Q26). | Agreed |
| NF-13 | **Spanish wording:** Spanish as written in Spain, addressing you as "tú", as Android's own Spanish texts do, with the terms in [§4.1](#41-glossary). Where the reminder check (`RM-9`) names a setting of Android or HyperOS, it uses the name the phone shows in Spanish. | Agreed |
| NF-14 | **Layout in Spanish:** Spanish texts are often longer than English ones; every screen, dialog and reminder still meets `NF-7` in Spanish, with the system's larger font sizes too. | Agreed |

## 8. Open questions

None at the moment. New questions are numbered from Q29, and each one lists the assumption the document uses until it is answered.

## 9. Decisions

### 9.1 Answered questions

| # | Question | Decision |
|---|---|---|
| Q1 | "The number of takes of each" medicine | The dose each time. The app works out the total number of takes from the interval and the duration (`TR-3`, `SC-2`). |
| Q2 | Kinds of schedule | Only interval schedules in v1: "every N hours", changed by Q19 to "every N hours, days or weeks" (`SC-1`). Other schedules are future ideas (§10). |
| Q3 | Length of a medicine | A number of days, or no end (`TR-3`, `SC-5`). Q23 adds weeks. |
| Q4 | A late take | Later takes keep their planned times (`SC-3`). |
| Q5 | Daylight saving and time zones | Keep the clock times (`SC-4`). |
| Q6 | How insistent a reminder is | A notification with sound, without vibration. No full-screen alarm. (`RM-2`) |
| Q7 | Do Not Disturb and silent mode | Reminders follow the phone's settings (`RM-8`). |
| Q8 | Snooze and repeats | A 10-minute snooze; an unanswered reminder alerts again every 10 minutes, up to 3 times. Fixed values, not settings. (`RM-3`, `RM-5`) |
| Q9 | Takes due at the same time | One reminder each (`RM-4`). |
| Q10 | When a take is Missed | One interval after its planned time (`TK-3`). |
| Q11 | Marking a take early | Only each medicine's next take, at any time before it's due (`TK-4`). |
| Q12 | Editing a started treatment | Changes apply from now on (`TR-10`). |
| Q13 | Dose units | Free text, with no list of units and no limit on the amount, so thirds or any other fraction can be written (`TR-3`, `TR-7`). |
| Q14 | Several people | No profiles. You manage every treatment in the app yourself (§2). |
| Q15 | UI language | English first, with every text in resource files for a later Spanish translation (`NF-8`). 1.1 plans that translation (`NF-11`–`NF-14`). |
| Q16 | Lock screen | It shows the reminder's full content (`RM-11`). |
| Q17 | Backups | No backup and no export. Uninstalling the app deletes everything. (`NF-3`, `NF-4`) |
| Q18 | Distribution | Installed from the PC only. It won't be published on Google Play. (`NF-9`) |
| Q19 | Long intervals | The interval is a number of hours, days or weeks, because working out long periods in hours is hard. This replaces Q2's "hours only". (`TR-3`, `TR-8`, `SC-1`) |
| Q20 | Vibrate mode | Reminders never vibrate. They play their sound unless the phone is in Do Not Disturb or silent mode, and then only appear on screen. (`RM-2`, `RM-8`) Changed in v0.8, from P5's measurements: in vibrate mode a reminder vibrates instead of sounding. Android turns a notification's sound into a vibration in that mode, and the app can't prevent it without also losing the heads-up. |
| Q21 | Missed takes with long intervals | A take becomes Missed one interval after its planned time, whatever the interval's length (`TK-3`). |
| Q22 | Where an answered take is changed | Only each medicine's last answered take can be changed, from the Treatment screen (`TK-5`). |
| Q23 | Duration units | A number of days or weeks, or no end. No months: a number of months is easy to give in weeks. (`TR-3`, `TR-8`) |
| Q24 | How the language is chosen (1.1) | The phone's language, and Android's language setting for the app (Android 13); no language choice inside the app (`NF-12`). Whether HyperOS shows Android's setting is checked on the phone; if it doesn't, the question comes back. Changed by Q28: the app's Settings opens that setting. |
| Q25 | The app's name in Spanish (1.1) | It stays "Pills Reminder" in both languages (`NF-11`). |
| Q26 | Reminders in the shade when the language changes (1.1) | They keep their texts until they are posted again, at their next repeat or for the next take. The Reminders category's name changes the next time the app opens. (`NF-12`) |
| Q27 | The Spanish terms (1.1) | The table in §4.1, as proposed: take states Programada, Pendiente, Tomada, Omitida and Olvidada; treatment statuses Activo, Por empezar and Terminado; "sin fin" for no end (`NF-13`). |
| Q28 | Choosing the language on HyperOS (1.1) | P9 T2 found that HyperOS has Android's language screen for an app, which works, but no menu leads to it. The app's Settings gets a Language line whose button opens that screen; the app itself chooses and stores no language (`NF-12`, §6). Decided by the user; it changes Q24's "no choice inside the app". |

### 9.2 Discarded proposals

| ID | Proposal | Reason |
|---|---|---|
| RM-10 | **Test reminder:** in Settings, a button schedules a test reminder 1 minute later, to check that the phone delivers it with the app closed. | Not needed: reminder delivery is tested during the implementation. |
| TK-6 | Each treatment shows its history: every take, with its planned time, its state and, when Taken, the time taken. A summary per medicine says how many takes were taken, skipped and missed, out of the total. | Not needed for now. Kept as a future idea (§10). |

## 10. Future ideas

The backlog: ideas no release plans yet, listed so they are not lost. An idea picked for a release becomes requirements with new IDs in that release's part of [§2](#2-scope), and leaves this list.

- Other schedules: fixed times of day, certain days of the week, "as needed" with a minimum gap, and doses that change during a treatment (Q2).
- A history of the takes of each treatment, with a summary per medicine, and statistics across treatments (`TK-6`).
- Counting the pills left, with a reminder to buy more.
- Exporting and importing treatments, as a backup (Q17).
- A home-screen widget with the next takes.
- An optional early warning a few minutes before a take.
- A photo of the medicine or its box, to recognise it.
- The reminder check (`RM-9`) also warns when the phone's notification volume is muted or very low: reminders play at that volume, and at 2 of 15 none was heard during P8's acceptance.

## 11. Change log

| Version | Date | Changes |
|---|---|---|
| 0.1 | 2026-11-19 | First draft, from the initial brief and the phone's information. |
| 0.2 | 2026-11-20 | First review: Q1–Q18 answered. `RM-10` (test reminder) and `TK-6` (history) discarded. Changed: `TR-3` (a duration can have no end, and the dose is free text), `TR-7` (free-text dose, no list of units), `TR-8` (validates only the names and at least one medicine; no upper limit on the interval or the duration), `RM-2` (no vibration). `TR-9` and `TR-12` no longer mention a history. Added `SC-5` (medicines with no end). Every other proposal agreed. New questions Q19–Q22. |
| 0.3 | 2026-11-20 | Second review: Q19–Q22 answered. Q19 revises Q2: the interval is a number of hours, days or weeks (`TR-3`, `TR-8`, `SC-1`, §4.3 and the editor sketch). `TK-5` now applies only to each medicine's last answered take. `RM-8` says what Do Not Disturb and silent mode do. `SC-5` agreed. New question Q23. |
| 0.4 | 2026-11-20 | Q23 answered: a duration is a number of days or weeks, or no end (`TR-3`, `TR-8`, §4.1–§4.3 and the editor sketch). No open questions remain. |
| 0.5 | 2026-11-20 | From the P2 spec review (P2 Q1–Q4), confirming its draft assumptions. `TK-3`: after an edit, a take becomes Missed as soon as the medicine's next take is due, if that comes sooner. `TK-4`: which take is the next one, and only one take marked early at a time. `TR-11`: a take due when the treatment is ended becomes Missed, and one marked Taken early keeps its answer. `TR-4`: the first take can be in the past. The state diagram in §4.3 shows the end of a treatment. |
| 0.6 | 2026-11-20 | From the P4 spec review (P4 Q1–Q3), confirming its draft assumptions. `RM-3`: after a snooze, the reminder repeats as in `RM-5`, and can be snoozed again. `RM-5`: each repeat comes 10 minutes after the alert before it, also when the first alert came late. `TK-5`: a take set back to unanswered that is Due again gets its reminder back, which alerts at once. |
| 0.7 | 2026-11-20 | From the P5 spec review (P5 Q2 and Q4), confirming its draft assumptions. `RM-5`: swiping a reminder away doesn't answer or snooze its take, and the reminder comes back with its next repeat, or silently once its repeats are over. `RM-4`: reminders that alert at the same moment may play a single sound. |
| 0.8 | 2026-11-21 | From P5's measurements on the phone (P5 Q7), decided by the user. `RM-2`: in vibrate mode a reminder vibrates instead of sounding, as Android does with every notification; Q20's decision notes the change. `RM-8` stays as it is: P5 keeps reminders silent in Do Not Disturb (P5 Q6). |
| 0.9 | 2026-11-22 | From the P6 spec review (P6 Q1 and Q4–Q7), confirming its draft assumptions. `TR-11`: a treatment ended early can't be edited any more, only deleted. `NF-8`: times follow the phone's 24-hour clock setting, and day and month names are in the UI's language. §6: the medicine editor's button is Done, and only the treatment editor's Save stores the treatment; both editors confirm before discarding changes; End early, and removing a medicine that has started, ask for confirmation; the Treatment screen opens each medicine's next take and its last answered take. |
| 0.10 | 2026-11-22 | From the P7 spec review (P7 Q2–Q6), confirming its draft assumptions. `RM-9`: the check also reads the app's Reminders notification category; battery optimisation counts, through Android's own dialog, and on HyperOS it is the app's battery saver; HyperOS's steps to confirm are Autostart, Floating notifications and Lock screen notifications; Android's dialog asks for the notification permission at the first launch; the home screen warns while a step isn't confirmed. §6: Home marks a next take Taken early, with a confirmation; Settings confirms HyperOS's steps. |
| 0.11 | 2026-11-22 | From P7's measurements on the phone (P7 T1), decided by the user. `RM-9`: HyperOS's battery saver at "No restrictions" also turns Android's battery optimisation off, rather than being the same setting: going back to HyperOS's default doesn't undo an exemption given in Android's dialog. |
| 0.12 | 2026-11-25 | From P8's acceptance on the phone (A11), decided by the user: a future idea in §10, a warning in the reminder check when the notification volume is muted or very low. Not in v1.0; no requirement changes. |
| 0.13 | 2026-11-29 | How releases after 1.0 are organised, decided by the user: this specification is a living document for every release. §2 lists what each release holds ("In 1.0", "Planned for the next release", "Out of scope"), §10 is the backlog, and the document's versions stay its own. The header lists the releases. No requirement changes. |
| 0.14 | 2026-11-29 | For 1.1, a Spanish translation, taken from §10 (Q15). Proposed: `NF-11` (every text in Spanish, the libraries' too; the debug tools stay in English), `NF-12` (the phone's language, or Android's setting for the app), `NF-13` (Spain's Spanish, with "tú", and the terms in a new Spanish table in §4.1), `NF-14` (every screen fits in Spanish); `NF-8` changed (English or Spanish). §2 lists them under the next release, and "Languages other than English and Spanish" is out of scope. §3 and Q15 updated. New questions Q24–Q27. |
| 0.15 | 2026-11-29 | For 1.1: review of v0.14, Q24–Q27 answered, confirming the draft assumptions. `NF-8` and `NF-11`–`NF-14` agreed. `NF-11`: the app's name stays "Pills Reminder" (Q25). `NF-12`: no language choice inside the app (Q24); reminders in the shade keep their texts until posted again, and the Reminders category's name changes when the app next opens (Q26). §4.1's Spanish terms agreed (Q27). |
| 0.16 | 2026-11-29 | For 1.1, from P9 T2's measurements on the phone, decided by the user: Q28 (HyperOS has no menu to Android's language screen for an app). `NF-12`: the app's Settings has a Language line whose button opens that screen; the app chooses and stores no language itself. §2 and §6's Settings say so, and Q24's decision notes the change. |
