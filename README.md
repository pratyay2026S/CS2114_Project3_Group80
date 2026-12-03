
# CS2114_Project3_Group80
# README – CS2114 Project 3 (Group 80)

Public repo: https://github.com/pratyay2026S/CS2114_Project3_Group80

## Overview

CareSync is a patient health-management app built by Group 80 for CS 2114 Project 3. It lets a patient track their medications and manage their doctor appointments. It reminds them when a dose is due, an appointment is coming up or a medication is running low, and it can export appointments to Google Calendar or Outlook.

The code is split into model, view and controller classes. The views are a Java Swing GUI: a login and registration window, a dashboard, a medications window and an appointments window. `Main` opens the login window. Each model class has a JUnit test class beside it.

## Features

**Patient accounts**

- Register with a patient ID, username, password, email, phone number and date of birth.
- `Patient` checks every field. A blank username or password, a badly formed email, a phone number that is not 10 digits, or a birth date in the future or more than 130 years ago throws an `IllegalArgumentException`, and the GUI shows an error pop-up.
- Log in with the username and password. `checkLogin` checks them.
- Each patient owns one medication tracker and one appointment manager.

**Medication tracking**

- Add, update and remove medications (removal is by name, ignoring case).
- Each medication stores a name, dosage, dosage unit (mg by default), frequency and quantity. A blank name, a dosage or frequency of 0 or less, or a negative quantity throws an `IllegalArgumentException`.
- Adding a medication queues one week of doses (frequency × 7) in a linked queue.
- Select a medication and click **Take Selected Dose**. `takeDose(name)` removes that medication's next dose from the queue, lowers its quantity by one and saves a `DoseRecord` with the time, for example "Took 200 mg Ibuprofen".
- **Dose History** lists every dose taken, and each medication shows "Last taken".
- `takeNextDose` skips a medication that has run out, so it no longer blocks the doses behind it.
- `getLowSupply` lists medications with 5 or fewer doses left.

**Appointment management**

- Schedule, reschedule and cancel appointments with a doctor, date, time and location.
- Appointments in the past are rejected, and so is booking the same date and time twice.
- A blank doctor or location, or a null date or time, throws an `IllegalArgumentException`.
- The appointments window has a **Calendar** tab and a **List** tab. `CalendarPanel` shows a month grid, marks every day with an appointment, and lists a day's appointments when you click it.

**Dashboard and reminders**

- The dashboard shows the calendar on one side and today's medications on the other, each with a **Take** button. A medication that has run out shows "Out of supply - refill needed".
- `NotificationManager` checks every 60 seconds and opens a reminder pop-up for:
  - an appointment today or tomorrow, and again within 60 minutes of it,
  - a dose that is due (doses are spread between 8:00 and 20:00),
  - a medication that is running low or has run out.

**Calendar export (Google Calendar and Outlook)**

- **Export to Calendar** on the dashboard saves the appointments as `caresync-appointments.ics`. Each appointment lasts 60 minutes in the file.
- Google Calendar: Settings, then Import and export, then choose the file. Outlook: File, then Open and Export, then Import/Export, or drag the file onto the calendar.
- This is a one-way export. Two-way sync would need OAuth sign-in and API keys for each service, so we left it out.

**Look (Theme)**

- One `Theme` class holds the colors, fonts and button styles. Every window calls it, so each person styled their own views without editing anyone else's layout.

**Change notifications (Observer pattern)**

- Anything implementing `Observer` can register with the tracker or the manager.
- It receives a list of text summaries each time a medication or appointment is added, removed, changed or taken. The medication list, appointment list, calendar and dashboard all refresh this way.

## Project structure

`Patient` is the model's entry point: it owns a `MedicationTracker` and an `AppointmentManager`. The tracker keeps its doses in a `LinkedQueue` built from `Node` objects. Controllers pass user actions to the model, and views show what the model sends them through `Observer`.

| File | Purpose |
| --- | --- |
| `Patient.java` | Account details (including email, phone and date of birth), their checks, login, and access to the tracker and manager |
| `Medication.java` | One medication: name, dosage and unit, frequency, quantity, dose times, input checks, low-supply check |
| `MedicationTracker.java` | Medication list, weekly dose queue, take a dose by name, dose history, low-supply list, observer updates |
| `DoseRecord.java` | One dose taken: medication, dosage, unit and time |
| `Appointment.java` | One appointment: doctor, date, time, location, input checks |
| `AppointmentManager.java` | Schedule, reschedule, cancel, double-booking checks, appointments on a day or in a range, observer updates |
| `LinkedQueue.java` | Generic linked-list queue (enqueue, dequeue, peek, size) |
| `Node.java` | Generic node used by the queue |
| `Observer.java` | Interface with `update(List<String>)` for change notifications |
| `LoginView.java` | Swing window with the login and Create Account screens |
| `DashboardView.java` | Swing dashboard: calendar, today's medications, and the medications, appointments, export and logout buttons |
| `MedicationView.java` | Swing window listing medications (an `Observer`), with add, update, remove, take-dose and dose-history actions |
| `AppointmentView.java` | Swing window with Calendar and List tabs, and schedule, reschedule and cancel forms |
| `CalendarPanel.java` | Month grid that marks days with appointments and lists the selected day's appointments (an `Observer`) |
| `PatientController.java` | Registers a patient, checks login, opens the dashboard, exports the calendar, logs out |
| `MedicationController.java` | Add, update, remove and take-dose actions; sends errors to the view |
| `AppointmentController.java` | Schedule, reschedule and cancel actions; sends errors to the view |
| `NotificationManager.java` | Checks every minute for due doses, upcoming appointments and low supply, and shows reminder pop-ups |
| `CalendarExport.java` | Writes appointments to an `.ics` file for Google Calendar and Outlook |
| `Theme.java` | Shared colors, fonts and styling methods used by every window |
| `Main.java` | Starts the GUI by opening `LoginView` |
| `Referenced Library/student.jar` | CS 2114 student library, needed by the tests |

## How to run

**Compile and run the program (Eclipse)**

1. Clone the repo, then in Eclipse choose **File > Import > Existing Projects into Workspace** and select the cloned folder.
2. Make sure `Referenced Library/student.jar` is on the build path (right-click the project, **Build Path > Configure Build Path > Libraries**).
3. Right-click `src/Main.java` and choose **Run As > Java Application**. The login window opens.
4. Click **Register**, fill in the form (birth date as `MM/DD/YYYY`) and click **Create Account**.
5. Log in with that username and password. The dashboard opens.
6. Use **Manage Medications**, **Manage Appointments** and **Export to Calendar**. Appointment dates use `YYYY-MM-DD` and times use `HH:MM`.

**Run the tests**

In Eclipse, right-click the `src` folder (or any `*Test.java` file) and choose **Run As > JUnit Test**. All 186 tests in 11 test classes pass. The model runs on its own, with no view, so the tests are its driver.

| Test class | Tests | Result | Covers |
| --- | --- | --- | --- |
| `LinkedQueueTest` | 16 | Pass | `enqueue`, `dequeue`, `peek`, `isEmpty`, `getSize`, first-in first-out order, null, empty-queue, refill and interleaved cases, an `Integer` queue |
| `MedicationTest` | 28 | Pass | Getters, setters, units, dose history, `isRunningLow` boundaries, bad input |
| `MedicationTrackerTest` | 39 | Pass | Add, update, remove, take next dose, take a dose by name, dose history, an empty medication not blocking others, low supply, observers |
| `DoseRecordTest` | 3 | Pass | Stored values, keeping the dosage at the time taken, null input |
| `AppointmentTest` | 15 | Pass | Getters, setters, past-date check, bad input |
| `AppointmentManagerTest` | 21 | Pass | Schedule, reschedule, cancel, double-booking, bad index, appointments on a day or in a range, observers |
| `PatientTest` | 35 | Pass | Constructor checks, login, email, phone and birth-date validation, getters, setters |
| `CalendarPanelTest` | 6 | Pass | Starts on today, month navigation, marked days, selected day's appointments, null input |
| `NotificationManagerTest` | 9 | Pass | Dose times, doses due, next dose time, appointment, supply and dose reminders, start and stop, null input |
| `CalendarExportTest` | 9 | Pass | `.ics` format, event details, several or no events, escaping, long-line folding, null input, writing the file |
| `ThemeTest` | 5 | Pass | Button, label, field, list and panel styling |

## Reflection

The spec planned seven model classes, four views and three controllers. We built the model and its tests first, then the Swing GUI and controllers. For the final build we split the remaining work three ways (medications; appointments, calendar and dashboard; account, look and outside connections), with one owner per file so we could work in parallel without merge conflicts.

### What changed from the spec

| Area | Spec said | What we built | Why (what prompted it) |
| --- | --- | --- | --- |
| Views and controllers | `LoginView`, `DashboardView`, `MedicationView`, `AppointmentView`, plus three controllers | All four as Swing windows, plus `CalendarPanel`, all styled by one `Theme` class | The GUI was our biggest unknown, so we first used console views to test the wiring, then replaced them with Swing. |
| `LinkedQueue.enqueue` | Described as adding to the front | Adds to the back; `dequeue` and `peek` use the front | First-in, first-out only works if entries join at the back. The spec wording was a slip. |
| Queue API | `enqueue`, `dequeue`, `peek`, `isEmpty` | The same four, plus `getSize()`, with defined exceptions for null and empty cases | Writing the empty-queue and null tests showed the queue needed defined failures. |
| `Node` class | Not in the class design | `Node<T>` with `getData`, `getNext`, `setNext` | A linked queue needs a node type. |
| Weekly doses | Tracks daily and weekly medications | `addMedication` queues frequency × 7 doses | A queue of doses needs a fixed amount to hold, so we chose one week. |
| Taking a dose | Take the next dose | Take a dose of the medication the patient selects, saved as a `DoseRecord` with the time and dosage | Taking from the front meant one empty medication blocked every dose behind it, and patients take a specific pill, not "the next one". |
| Registration | ID, username and password | Also email, phone and date of birth, each validated in `Patient` | Our scope asked for more patient information at sign-up. |
| Notifications | Remind the patient when something is due | `NotificationManager` reminder pop-ups for doses, appointments and low supply | This was an open unknown and our committed stretch goal. |
| Google and Outlook | Connect to outside calendars | One-way `.ics` export | Two-way sync needs OAuth and API keys for each service, which was too big for the time left. |
| Bad-input handling | Prompt for a valid date and suggest the next open slot; prompt a refill | The model throws an exception and the GUI shows it in a pop-up; low supply and out-of-supply show as reminders | Our MVC rule is that the model reports the error and the view shows it. The next-slot suggestion is not built. |
| Main class | Not in the spec | `Main` opens the login window | The app needs a starting point. |

### Change feature: what we predicted and what we edited

Our Deliverable 3 plan was skip-and-requeue for doses. We replaced it with taking a dose of the selected medication, because it fixed a real bug (one empty medication blocking the queue) and matches how a patient actually takes pills.

| Class | Predicted for skip-and-requeue | What we actually edited for take-by-selection |
| --- | --- | --- |
| `MedicationTracker` | New `skipNextDose()` | New `takeDose(name)`, `getDoseHistory()`, `getLastTaken(name)`; `takeNextDose()` now skips empty medications |
| `MedicationController` | New `skipDose()` | Passes the selected medication's name to `takeDose` |
| `MedicationView` | New Skip button | Take Selected Dose and Dose History buttons |
| `Medication` | No change | Changed: dosage unit and its own dose history |
| `LinkedQueue`, `Node` | No change | No change |
| New class | None | `DoseRecord` |

The queue itself did not change, but `MedicationTracker` now rebuilds the queue to pull out one medication's dose, because a first-in, first-out queue has no way to remove from the middle. If we started over, we would give each medication its own queue.

### Did the model stand alone?

Yes. No model class refers to a view or controller class, and all 186 tests run without one. The only connection back from the model is the `Observer` interface.

Two things still lean toward the view. `notifyObservers` in both managers builds display text itself, and `NotificationManager` both decides which reminders are due (`checkNow`, tested) and shows the pop-up (`checkAndShow`). Both should be split.

### What happened to our unknowns

| Unknown | Status | Detail |
| --- | --- | --- |
| Getting backend changes to the front end | Figured out | The Observer pattern. The lists, calendar and dashboard refresh after every change. |
| Notifications when something is due | Figured out | `NotificationManager` checks every minute and shows reminder pop-ups. |
| Multi-page GUI | Figured out | A Swing window for each MVP part, plus the calendar. |
| GUI on a phone | Still open | Swing runs on desktop only. |

### Bad input

**Handled**

| Case | Result | Where |
| --- | --- | --- |
| Wrong username or password | `checkLogin` returns false; error pop-up | `Patient.checkLogin`, `PatientController.login` |
| Bad email, phone or birth date at registration | `IllegalArgumentException`; error pop-up | `Patient` setters |
| Appointment in the past | `IllegalArgumentException`; error pop-up | `AppointmentManager`, `Appointment.setDateTime`, `AppointmentView` |
| Double-booking a slot | `IllegalArgumentException`; error pop-up | `AppointmentManager.scheduleAppointment`, `reschedule` |
| Dose of a medication that has run out | `IllegalStateException`; pop-up tells the patient to refill | `MedicationTracker.takeDose` |
| More doses than this week's queue holds | `IllegalStateException`; error pop-up | `MedicationTracker.takeDose` |
| One empty medication blocking the others | Skipped, so other doses can still be taken | `MedicationTracker.takeNextDose` |
| Negative pill count, dosage or frequency | `IllegalArgumentException` | `Medication` |
| Blank required fields | `IllegalArgumentException` | `Patient`, `Medication`, `Appointment` |

**Not handled yet**

- Suggesting the next open slot after a double-booking.
- Undoing a dose taken by mistake.
- Passwords are stored as plain text.

### Stretch goals

- **Reached:** the low-supply notification, plus dose-due and appointment reminders, the calendar view and the `.ics` export.
- **Dropped:** the chatbot.

## Attribution

Team: Abigail, Pratyay and Abhinav.

| File | Who | How |
| --- | --- | --- |
| `Patient.java` | Pratyay, Abigail | Pratyay wrote; Abigail added email, phone and birth date with validation |
| `Medication.java` | Abhinav, Pratyay | Abhinav wrote; Pratyay added units and dose history |
| `MedicationTracker.java` | Pratyay, Abhinav | Pratyay wrote and added take-by-selection and dose history; Abhinav reviewed |
| `DoseRecord.java` | Pratyay | Wrote |
| `Appointment.java` | Abhinav | Wrote |
| `AppointmentManager.java` | Abhinav, Abigail | Abhinav wrote and added day and range lookups; Abigail revised |
| `LinkedQueue.java` | Pratyay | Wrote |
| `Node.java` | Pratyay | Wrote |
| `Observer.java` | Abigail | Wrote |
| `LoginView.java` | Abhinav, Abigail | Abhinav wrote (GenAI-assisted); Abigail added the new registration fields and Theme styling |
| `DashboardView.java` | Abigail, Abhinav | Abigail wrote (GenAI-assisted); Abhinav added the calendar and today's medications |
| `MedicationView.java` | Pratyay | Wrote (GenAI-assisted); added Take Selected Dose and Dose History |
| `AppointmentView.java` | Abhinav | Wrote (GenAI-assisted); added the Calendar tab |
| `CalendarPanel.java` | Abhinav | Wrote |
| `NotificationManager.java` | Abhinav | Wrote |
| `PatientController.java` | Abigail | Wrote (GenAI-assisted); added registration fields and calendar export |
| `MedicationController.java` | Abhinav, Pratyay | Abhinav wrote (GenAI-assisted); Pratyay added take-by-selection |
| `AppointmentController.java` | Pratyay | Wrote (GenAI-assisted) |
| `Theme.java` | Abigail | Wrote |
| `CalendarExport.java` | Abigail | Wrote |
| `Main.java` | Pratyay | Wrote (GenAI-assisted) |
| `PatientTest.java` | Abigail | Wrote |
| `MedicationTest.java` | Abhinav, Pratyay | Abhinav wrote; Pratyay added unit and history tests |
| `MedicationTrackerTest.java` | Pratyay, Abigail | Pratyay wrote; Abigail tested |
| `DoseRecordTest.java` | Pratyay | Wrote |
| `AppointmentTest.java` | Abhinav | Wrote |
| `AppointmentManagerTest.java` | Abigail, Abhinav | Abigail wrote; Abhinav added day and range tests |
| `LinkedQueueTest.java` | Pratyay, Abhinav | Pratyay wrote; Abhinav reviewed |
| `CalendarPanelTest.java` | Abhinav | Wrote |
| `NotificationManagerTest.java` | Abhinav | Wrote |
| `ThemeTest.java` | Abigail | Wrote |
| `CalendarExportTest.java` | Abigail | Wrote |

### GenAI note (since Deliverable 4)

We used Claude to plan the three-way work split so each person owned separate files, to draft the presentation slides from our demo outline and the rubric, and to update this README against the code. [Add how GenAI was used on the new classes, for example: "It helped draft `CalendarPanel` and the `.ics` format in `CalendarExport`; we checked the output against Google Calendar and wrote the tests ourselves."] We compiled and ran all 186 tests ourselves after every merge.
