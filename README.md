# Design-Patterns: Non-Profit Management System

A Java system for a non-profit organisation (CSE336 Major Assessment Task). It manages **donations, volunteers, events, beneficiaries and communication**, has a console menu and a JavaFX window over the same model, and exists to show the design patterns from the course.

This README is the team's **task sheet**. Each student owns one module and adds one Phase 2 design pattern to it, plus that module's admin tab. Before you start, read your own section and also [Shared rules](#shared-rules-for-everyone).

---

## 1. Where we are

### Phase 1 (class diagrams, basic patterns): done

| Rubric item | Status | Where |
|---|---|---|
| Class diagram | ✅ Done | `output/**/*.puml` (one per package + `output/overall/overall.puml`) |
| Strategy | ✅ Done | Volunteer assignment, beneficiary allocation, communication channels |
| Observer | ✅ Done | `core.observer.EventBus` (system-wide), `event.observer` (Event → Attendee) |
| Decorator | ✅ Done | Event tickets (VIP / Meal / Parking), message content (Urgent / Signature / Footer) |
| Factory | ✅ Done | Donations: Factory Method. Events: Simple Factory. |
| Singleton | ✅ Done | `DataStore`, `EventBus` |
| MVC | ✅ Done | A console MVC screen per module + JavaFX GUI (`gui.<module>`) |
| Client requirements | ✅ Done | `docs/SRS.docx` |
| CRUD lookup tables | ✅ Done | Create / read / update / delete screens for donors, volunteers, tasks, events, beneficiaries and needs (console + GUI) |

### Phase 2 (code implementation): done (every pattern and every admin tab is in; `App --demo` runs all 19 sections)

| Rubric item (1 mark each) | Status | Owner |
|---|---|---|
| Command Pattern | ✅ Done | **Student 4**: Beneficiary (`CommandHistory`: undo / redo + who-did-what history) |
| Adapter Pattern | ✅ Done | **Student 5**: Communication (SendGrid / Twilio / Facebook adapters) |
| Façade Pattern | ✅ Done | **Student 3**: Core / App (`NonProfitFacade`) |
| Template Method Pattern | ✅ Done | Donation, Volunteer, Beneficiary (Students 1, 2, 4 defend it) |
| Iterator Pattern | ✅ Done | **Student 2**: Volunteer (`VolunteerCollection` and its iterators) |
| State Pattern | ✅ Done | **Student 6**: Event (`event/state/`: `EventState` and six states; `Event` is the Context) |
| Proxy Pattern | ✅ Done | **Student 1**: Donation (`DonationServiceProxy`: role check + audit log) |
| Admin Pages | ✅ Done | ✅ **Student 3**: login, admin window, Users and Dashboard tabs. ✅ **Student 5**: Communication tab. ✅ **Student 1**: Donations tab. ✅ **Student 4**: Beneficiaries tab. ✅ **Student 2**: Volunteers tab. ✅ **Student 6**: Events tab. |
| Core module management | ✅ Done | **Student 3**: facade, wiring every module together |
| All system working | ✅ Done | **Everyone**. Console build, full GUI build and every demo run without errors. Not yet clicked through in the GUI by hand. ✅ **Student 1**: Proxy, Donations tab and `App --demo` section in. ✅ **Student 4**: Command, Beneficiaries tab and `App --demo` section in. ✅ **Student 6**: State, Events tab and `App --demo` section in. |

> **The oral discussion is individual and covers every pattern in the table above.** Each student must be able to explain all of them in our code, not only their own. Use the "How to explain it" lines below to study.

---

## 2. Summary: who does what

| Student | Module (package) | Already built (Phase 1) | **Phase 2 pattern to build** | Admin tab |
|---|---|---|---|---|
| **1** | Donation `org.nonprofit.donation` | Factory Method, Template Method, Observer, MVC | **Proxy** | Audit log of sensitive actions |
| **2** | Volunteer `org.nonprofit.volunteer` | Strategy, Template Method, MVC | **Iterator** | Browse volunteers by day / skill |
| **3** | Core / App `org.nonprofit.core`, `org.nonprofit.app`, `org.nonprofit.gui` (built Event in Phase 1) | Simple Factory, Decorator, Observer, MVC (Event module) | **Façade** + login, admin shell, wiring | Admin shell, login, users and roles, dashboard |
| **4** | Beneficiary `org.nonprofit.beneficiary` | Strategy, Template Method, MVC | **Command** | Command history, undo / redo |
| **5** | Communication `org.nonprofit.communication` | Strategy, Decorator, Observer, MVC | **Adapter** | Test a channel, provider log |
| **6** | Event `org.nonprofit.event` (built Core / App in Phase 1) | Singleton, Observer, MVC (main menu + GUI window) | **State** | Force event state changes |

### Order of work

1. ✅ **Student 3 goes first.** Done: `User`, `Role`, `Session` (in `core.security`), the `AdminTab` interface and the admin window are in. Everyone else builds on these.
2. **Students 1, 2, 4, 5 and 6** then build their pattern and their admin tab, in parallel. They don't depend on each other. ✅ Done: **Student 1** (Proxy + Donations tab, branch `student1-proxy`), **Student 4** (Command + Beneficiaries tab, branch `student4-command`), **Student 6** (State + Events tab, branch `finish-phase2`).
3. **Student 3** puts every new feature behind `NonProfitFacade` and runs the final whole-system check.

---

## 3. Student 1: Donation module + **Proxy**

**Package:** `org.nonprofit.donation` (+ `org.nonprofit.gui.donation`)

### Already done
Factory Method (`DonationCreator` + `Online/Check/InKindDonationCreator`), Template Method (`DonationDocument` → `DonationReceipt`, `TaxStatement`), Observer (publishes `DONATION_RECEIVED`), MVC (console + GUI). Donors, campaigns, receipts, tax statements.

### Phase 2 task: Proxy pattern (Protection Proxy)
**Problem it solves:** anyone using the app can delete donors and print tax statements. These are financial actions and should be limited to certain roles. Every sensitive call should also be logged.

**Create the folder `donation/proxy/` containing:**

| Class | Role in pattern | What it does |
|---|---|---|
| `DonationOperations` | **Subject** (interface) | The methods the screens call: `addDonor`, `removeDonor`, `donate`, `makeReceipt`, `makeTaxStatement`, `summaryReport`, … |
| `DonationService` (existing) | **RealSubject** | Change it to `implements DonationOperations`. Its logic stays the same. |
| `DonationServiceProxy` | **Proxy** | Holds a `DonationService`. Before passing a call on, it checks the signed-in user with `org.nonprofit.core.security.Session` (from Student 3), e.g. `Session.hasRole(Role.ADMIN, Role.FINANCE)`. `removeDonor` and `makeTaxStatement` need `ADMIN` or `FINANCE`, and anything else gets an `AccessDeniedException`. Every call is written to an audit log. |
| `AuditEntry` | helper | Time, user, operation and whether it was allowed or denied |

**Wiring:** `DataStore` / `NonProfitFacade` give the screens the **proxy**, typed as `DonationOperations`. The screens can't tell whether they have the proxy or the real service.

### Admin tab: "Donations"
A read-only **audit log** view from the proxy (time, user, operation, allowed / denied), with a filter for denied attempts.

### Phase 2 status: built (branch `student1-proxy`)
- **Proxy** (`donation/proxy/`): `DonationOperations` (Subject, every method the screens call), `DonationServiceProxy` (Proxy), `AuditEntry` (time, user, role, operation with its key argument, allowed / denied) and `AccessDeniedException`. `DonationService` now `implements DonationOperations` (RealSubject); its logic did not change.
- **Rules:** `removeDonor` and `makeTaxStatement` need `ADMIN` or `FINANCE` (`Session.hasRole`); anyone else gets `Access denied: ...` and the real service is not called. Every call, allowed or denied, goes in the audit log (`(nobody)` when nobody is signed in). `getAuditLog()` (newest last) and `getDeniedEntries()` are read-only.
- **Error path:** `AccessDeniedException` extends `IllegalStateException`, so the console (`Error: Access denied: ...`) and the GUI (error dialog through `ScreenActions`) show it like any other broken rule; their catch blocks did not change.
- **Wiring:** `DataStore` wraps its `DonationService` in the proxy (`getDonationOperations()`). `NonProfitFacade.donations()` returns the proxy as `DonationOperations`; `donationAuditLog()` / `deniedDonationAttempts()` (admin only) give the log. `DonationController` and `DonationGuiController` only know `DonationOperations`. `SampleData`, `recordDonation` and `dashboardSummary` still use the real service (`getDonationService()`), so sample data is never blocked.
- **Admin tab:** `gui.donation.DonationAdminTab` (+ `DonationAdminPanel`): read-only audit log table (time, user, role, operation, result), newest first, with **Show denied only** and **Refresh**.
- **Demo:** `DonationDemo` section 7 and `App --demo` section 16 (**PROXY**, last so the earlier sections are unchanged): volunteer is denied `removeDonor` and `makeTaxStatement`, admin removes the donor, finance prints the tax statement, then the audit log with both allowed and denied lines.
- **Diagrams:** `output/donation/proxy.puml` added; `donation`, `model`, `mvc`, `overall/overall`, `app/facade` and `app/singleton` updated, and their `.svg` files rendered.

### Done when
- [x] A volunteer-role user who tries to delete a donor sees "Access denied". An admin can delete.
- [x] The audit log shows both attempts.
- [x] `output/donation/proxy.puml` diagram added.

**How to explain it:** *"The proxy has the same interface as the real service, so the client can't tell them apart. It controls access to the real object and adds the role check and logging without changing `DonationService`."*

---

## 4. Student 2: Volunteer module + **Iterator**

**Package:** `org.nonprofit.volunteer` (+ `org.nonprofit.gui.volunteer`)

### Already done
Strategy (`AssignmentStrategy` → Skill / Availability / Preference-based), Template Method (`Certificate` → `HoursCertificate`, `EventParticipationCertificate`), MVC. Profiles, tasks, hours, leaderboard.

### Phase 2 task: Iterator pattern
**Problem it solves:** `VolunteerService` keeps volunteers in a `LinkedHashMap`, and code that needs "volunteers free on Monday" or "volunteers with First Aid" loops over the map itself. Our own collection with its own iterators hides how volunteers are stored and lets callers walk them in different ways.

**Create the folder `volunteer/iterator/` containing:**

| Class | Role in pattern | What it does |
|---|---|---|
| `VolunteerIterator` | **Iterator** (interface) | `hasNext()`, `next()` |
| `VolunteerAggregate` | **Aggregate** (interface) | `createIterator()`, `createAvailableOnIterator(DayOfWeek)`, `createSkillIterator(String)` |
| `VolunteerCollection` | **ConcreteAggregate** | Wraps the storage that `VolunteerService` uses today |
| `AllVolunteersIterator` | **ConcreteIterator** | Every volunteer, in registration order |
| `AvailableOnDayIterator` | **ConcreteIterator** | Only volunteers free on a given day |
| `SkillIterator` | **ConcreteIterator** | Only volunteers with a given skill |
| `TopHoursIterator` (optional) | **ConcreteIterator** | Highest logged hours first. Use it for the leaderboard. |

**Wiring:** `VolunteerService` stores volunteers in a `VolunteerCollection`. `freeOn(task)`, the leaderboard and the assignment strategies get their candidates **through iterators**, not by looping over the map.

### Admin tab: "Volunteers"
A "Browse" view where the admin picks a day or a skill (or "top hours") and the list is filled using the matching iterator.

### Phase 2 status: built (branch `volunteer-iterator-admin-tab`)
- **Iterators** (`iterator/`): the classes above, plus `UnbookedOnDayIterator` (volunteers without an unfinished task that day) and `FilteringIterator`, the shared base of the day, booking and skill iterators.
- **Available or unbooked?** `AvailableOnDayIterator` asks whether a volunteer works that day; `UnbookedOnDayIterator` asks whether they already have a task then. `freeOn(task)` uses the second one (the "one task per day" rule), and the strategies check availability themselves.
- **Wiring:** `VolunteerService` keeps a `VolunteerCollection`. `AssignmentStrategy.pick(task, candidates)` takes a `VolunteerIterator` instead of a list, and the leaderboard uses `TopHoursIterator`. `getVolunteers()` gives the screens the `VolunteerAggregate`, which can only be walked, not changed.
- **Screens:** console Volunteers menu option **18. Browse volunteers**, and the GUI admin tab `gui.volunteer.VolunteerAdminTab`.
- **Demo:** `VolunteerDemo` section 7 walks the same collection five ways. `NonProfitFacade.volunteers().getVolunteers()` feeds the Iterator section (19) of `App --demo`.
- **Diagrams:** `output/volunteer/iterator.puml` added; `strategy`, `model`, `mvc`, `volunteer` (with their `.svg` files), `overall/overall` and `app/admin` updated.

### Done when
- [x] No module code outside `VolunteerCollection` touches the volunteer map directly.
- [x] Assignment still gives the same results as before (the demo output is unchanged, apart from the new Iterator section).
- [x] `output/volunteer/iterator.puml` diagram added.

**How to explain it:** *"The iterator walks a collection without exposing how it is stored. We have one aggregate with several iterators, so the strategies don't care whether volunteers are in a map, a list or a database."*

---

## 5. Student 3: Core / App + **Façade**, Admin pages, Core module management

> Student 3 built the Events module in Phase 1 and takes over the core work in Phase 2, because the rest of the team depends on it and it has to be done first.

**Packages:** `org.nonprofit.core`, `org.nonprofit.app`, `org.nonprofit.gui` (`GuiApp`, `MainWindow`, `gui.common`), `App.java`

### Already done
Singleton (`DataStore`, `EventBus`), Observer (`EventBus`), MVC main menu + JavaFX main window, sample data, `App --demo`, overall diagram.

### Phase 2 status: built (branch `student3-facade-admin`)

#### A. Façade pattern ✅
**Problem it solves:** the screens reached into five different services through `DataStore`, and everyday jobs touch several modules at once (for example "staff this event with a volunteer and tell them" needs Events + Volunteers + Communication).

| Class | Role | What it does |
|---|---|---|
| `app.facade.NonProfitFacade` | **Façade** | The one entry point for the console, the GUI and the demo. Simple calls: `recordDonation`, `registerVolunteer`, `assignVolunteer`, `createEvent`, `distributeResources`, `broadcast`. Calls that use several modules: `registerAttendee` (put a person on file + register), `staffEvent` (Events + Volunteers + Communication), `dashboardSummary` (numbers from all five modules). Also sign-in (`login`, `logout`, `currentUser`, `isAdmin`, `users`). |
| `app.facade.DashboardSummary` | record | The dashboard numbers, plus `toText()` for the console. |
| the five services, `UserService`, `Session` | **Subsystems** | Unchanged. They do not know the façade exists. |

**Wiring:** `App`, `MainMenuController`, `MainWindow` and `SystemDemo` get everything from the façade. The module screens still use their own service for their detailed menus, but they get it from `facade.donations()`, `facade.volunteers()` and so on. **Student 1:** ✅ `facade.donations()` now returns the donation proxy (as `DonationOperations`). No screen had to change.

#### B. Admin pages ✅ (shell, login, users, dashboard)
- **`core.security`**: `Role` (`ADMIN`, `FINANCE`, `STAFF`, `VOLUNTEER`), `User` (password stored as a SHA-256 hash), `UserService` (CRUD; refuses a taken username, a password under 6 characters, deleting yourself, and deleting or demoting the last admin), `Session` (`currentUser()`, `hasRole(...)`, `require(...)`). It is in `core`, not `app`, so modules such as Student 1's proxy may use it.
- **Console** (`app.admin`): `LoginController`/`LoginView` before the main menu (3 tries); main menu option **6. Admin**, shown and allowed only for an admin; `AdminMenuController`/`AdminMenuView` with Dashboard and user CRUD.
- **GUI** (`gui.admin`): `LoginScreen` before the window, **Sign out** in the sidebar, an **Admin** sidebar entry for admins only, `AdminPanel` with the **Dashboard** and **Users** tabs.
- Sample accounts (in `SampleData`): `admin/admin123`, `finance/finance123`, `staff/staff123`, `volunteer/volunteer123`.

**How to plug in your admin tab (Students 1, 2, 4, 5, 6):**
1. In `gui/<module>/`, write a class that `implements org.nonprofit.gui.admin.AdminTab` (`title()`, `content()`, optional `refresh()`). Look at `gui/admin/DashboardTab.java` for a small example.
2. Add one line inside the `ADMIN TABS` block in `gui/MainWindow.java`, e.g. `adminTabs.add(new DonationAdminTab(facade::donationAuditLog, facade::deniedDonationAttempts, dialogs));`

#### C. Core module management ✅
`DataStore` creates and wires every module service and the `UserService`. `NonProfitFacade` is the only place the UI gets them from. The dependency rule still holds: `app` → modules → `core`.

#### D. All system working (ongoing)
- ✅ `SampleData` has one user per role.
- ✅ `App --demo` has a **FACADE** section (sign-in, access denied, user CRUD, `staffEvent`, `registerAttendee`, dashboard) and the scripted main menu also opens Admin.
- ✅ Diagrams: `output/app/facade.puml`, `output/app/admin.puml`, `output/core/security.puml`, `output/app/app.puml`, `output/core/core.puml` and `output/overall/overall.puml` updated, and every `.svg` rendered.
- ✅ Proxy denied: `App --demo` section 16 (**PROXY**), and the Donations admin tab is plugged in.
- ✅ Command undo: `App --demo` section 17 (**COMMAND**), and the Beneficiaries admin tab is plugged in.
- ✅ State transitions: `App --demo` section 18 (**STATE**), and the Events admin tab is plugged in.
- ⏳ When the other patterns are merged: add a demo section each (Iterator browse, Adapter send) if missing, then do the final clean build + demo + GUI click-through.

### Done when
- [x] Logging in as `STAFF` hides the admin window, and logging in as `ADMIN` shows it.
- [x] The main menu and dashboard work through `NonProfitFacade` only.
- [ ] `App --demo` shows all 13 patterns (10 have a section now, Proxy and Command included; waiting on Adapter, Iterator and State).
- [x] Clean build + demo + GUI run without errors (as of this branch).

**How to explain it:** *"The façade gives one simple interface to a complicated set of subsystems. The UI calls one method and the façade coordinates Donation, Volunteer, Event and Communication behind it."*

---

## 6. Student 4: Beneficiary module + **Command**

**Package:** `org.nonprofit.beneficiary` (+ `org.nonprofit.gui.beneficiary`)

### Already done
Strategy (`AllocationStrategy` → Urgency-first / FCFS / Equal share), Template Method (`ImpactReport` → `ProgramImpactReport`, `BeneficiaryProgressReport`), MVC. Beneficiaries, needs, distributions.

### Phase 2 task: Command pattern (with Undo / Redo)
**Problem it solves:** a staff member who hands out stock to the wrong people can't undo it. Every change to beneficiary data should also appear in a history list ("who did what").

**Create the folder `beneficiary/command/` containing:**

| Class | Role in pattern | Execute / Undo |
|---|---|---|
| `BeneficiaryCommand` | **Command** (interface) | `execute()`, `undo()`, `describe()` |
| `RegisterBeneficiaryCommand` | **ConcreteCommand** | Register / remove |
| `AddNeedCommand` | **ConcreteCommand** | Add the need / remove it |
| `UpdateNeedCommand` | **ConcreteCommand** | Save the new values / put back the old ones |
| `DistributeCommand` | **ConcreteCommand** | `distribute(...)` / take back the units it gave out |
| `GiveDirectlyCommand` | **ConcreteCommand** | `giveDirectly(...)` / take back the units it gave out |
| `CommandHistory` | **Invoker** | `run(cmd)`, `undo()`, `redo()`, `history()`. Two stacks. |
| `BeneficiaryService` (existing) | **Receiver** | Add the package-private "reverse" methods that undo needs (for example `revokeDistribution`). |

**Wiring:** the console `BeneficiaryController` and the GUI `BeneficiaryGuiController` create commands and pass them to `CommandHistory.run(...)` instead of calling the service directly. Add **Undo**, **Redo** and **History** to both screens.

### Admin tab: "Beneficiaries"
The command history log (each command's `describe()` text, newest first) with **Undo** and **Redo** buttons.

### Phase 2 status: built (branch `student4-command`)
- **Command** (`beneficiary/command/`): `BeneficiaryCommand` (Command: `execute`, `undo`, `describe`), `CommandHistory` (Invoker: `run`, `undo`, `redo`, `history`, two stacks) and `HistoryEntry` (time, user, Done / Undone / Redone, the command's `describe()` text).
- **Concrete commands:** the five above plus `UpdateBeneficiaryCommand`, `RemoveBeneficiaryCommand` and `RemoveNeedCommand`, so **every** change on the screens goes through the history and undo never meets data it doesn't expect.
- **Receiver:** `BeneficiaryService` gains public undo-support methods: `restoreBeneficiary`, `restoreNeed`, `revertNeed`, `revokeDistribution`, `restoreDistribution`. (Public, not package-private as planned above, because the commands live in `command/`, not `model/`.) They put back the **same** records, with the same ids and in the same place in every list (helper `model/IdOrder`), and send no messages. Its other logic did not change.
- **Rules:** a command that breaks a rule (for example removing someone who has received resources) changes nothing and is **not** added to the history. A new command clears the redo stack. Redo of a distribution gives back the same distributions (same ids and shares) even if the allocation rule changed since. Only the first run of Add / Update need raises an `URGENT_NEED` alert; undo and redo don't send it again.
- **Wiring:** `DataStore` owns one `CommandHistory`; `NonProfitFacade.beneficiaryHistory()` hands it out and `beneficiaryHistoryLog()` (admin only) gives the log. The console `BeneficiaryController` and the GUI `BeneficiaryGuiController` build commands and pass them to `history.run(...)` instead of calling the service. Both screens share the same history. `SampleData` and `facade.distributeResources` still call the service directly, so they are not in the history.
- **Console:** Beneficiaries menu options **15. Undo**, **16. Redo**, **17. History (who did what)**.
- **GUI:** a "Changes (Command)" bar on the Beneficiaries screen with **Undo**, **Redo** (tooltips say what they would do) and **History...**.
- **Admin tab:** `gui.beneficiary.BeneficiaryAdminTab` (+ `BeneficiaryAdminPanel`): the history log (time, user, action, change), newest first, with **Undo**, **Redo** and **Refresh**.
- **Demo:** `BeneficiaryDemo` section 7 and `App --demo` section 17 (**COMMAND**, last so the earlier sections are unchanged): staff distributes 4 food parcels, undo puts every need back exactly, redo gives the same distributions, a need is added and undone, then the admin reads the history.
- **Diagrams:** `output/beneficiary/command.puml` added; `beneficiary`, `model`, `mvc`, `overall/overall`, `app/facade`, `app/singleton` and `app/admin` updated, and their `.svg` files rendered.

### Done when
- [x] Distribute → Undo puts the needs back exactly as they were. Redo gives the units out again.
- [x] The history shows each command's `describe()` text.
- [x] `output/beneficiary/command.puml` diagram added.

**How to explain it:** *"Each action is an object that knows how to do and undo itself. The invoker keeps a history, so undo and redo don't need to know what the action was."*

---

## 7. Student 5: Communication module + **Adapter**

**Package:** `org.nonprofit.communication` (+ `org.nonprofit.gui.communication`)

### Already done
Strategy (`CommunicationChannel` → Email / SMS / Social media, `ChannelSelector`), Decorator (Urgent / Signature / Footer), Observer (subscribes to every `EventBus` topic), MVC.

### Phase 2 task: Adapter pattern
**Problem it solves:** real messaging services (SendGrid, Twilio, Facebook) come with their own classes and method names, none of which match our `CommunicationChannel.send(Message)`. We can't change their code, so each one gets an adapter.

**Create the folder `communication/adapter/` containing:**

| Class | Role in pattern | Notes |
|---|---|---|
| `CommunicationChannel` (existing) | **Target** | Our interface: `send(Message)`, `name()`, `decorate(...)` |
| `external/SendGridClient` | **Adaptee** | A fake third-party API: `sendMail(String from, String to, String subject, String html)` → returns a status code |
| `external/TwilioClient` | **Adaptee** | A fake API: `createMessage(String toNumber, String body)` → returns a `TwilioResponse` |
| `external/FacebookGraphApi` | **Adaptee** | A fake API: `postToPage(String pageId, Map<String,String> payload)` |
| `SendGridEmailAdapter` | **Adapter** | `implements CommunicationChannel` and wraps a `SendGridClient` |
| `TwilioSmsAdapter` | **Adapter** | `implements CommunicationChannel` and wraps a `TwilioClient` |
| `FacebookAdapter` | **Adapter** | `implements CommunicationChannel` and wraps a `FacebookGraphApi` |

The `external/` classes must **not** know about our interfaces. They stand in for a library we can't edit, so keep their method names different from ours on purpose.

**Wiring:** `ChannelSelector` uses the adapters in place of (or alongside) `EmailChannel` / `SmsChannel` / `SocialMediaChannel`. Strategy and Decorator keep working unchanged, which shows that the adapter fits behind our interface.

### Admin tab: "Communication"
A **"Test channel"** button that sends a sample message through a chosen adapter, and a log showing which provider (SendGrid / Twilio / Facebook) sent each message.

### Phase 2 status: built (branch `communication-2`)
- **Adaptees** (`adapter/external/`): `SendGridClient` answers with a status code (202 / 400 / 401), `TwilioClient` with a `TwilioResponse` (`queued` / `failed`), `FacebookGraphApi` with a map holding `id` or `error`. They import nothing of ours.
- **Adapters** (`adapter/`): each turns `send(Message)` into its client's call (HTML body for SendGrid, one 160-character text for Twilio, a payload map for Facebook) and turns the client's failure into the `IllegalArgumentException` our code expects. `name()` says which provider sent it: `Email (SendGrid)`, `SMS (Twilio)`, `Social (Facebook)`.
- **Wiring:** `ChannelSelector` hands out the three adapters in place of `EmailChannel` / `SmsChannel` / `SocialMediaChannel` (kept as the original concrete strategies). `CommunicationService`, Strategy and Decorator did not change.
- **Test a channel:** `CommunicationService.testChannel(ContactPreference)` sends a sample to a built-in test contact; also `NonProfitFacade.testChannel(...)` (for the "Adapter send" demo section), console menu option **5. Test a channel**, and the GUI admin tab `gui.communication.CommunicationAdminTab` (channel picker, Test channel, provider log with a count per provider).
- **Demo:** `CommunicationDemo` section 6 sends through each provider and shows SendGrid's status 400 becoming a skipped message.
- **Diagrams:** `output/communication/adapter.puml` added; `strategy`, `model`, `mvc`, `communication`, `overall/overall` and `app/admin` updated, and their `.svg` files rendered.

### Done when
- [x] Messages go out through the three adapters, and the log shows which provider sent each one.
- [x] `output/communication/adapter.puml` diagram added.

**How to explain it:** *"The adapter converts an interface we can't change into the one our code expects. The rest of the system still only knows `CommunicationChannel`."*

---

## 8. Student 6: Event module + **State**

> Student 6 built the core and app in Phase 1 and takes over the Event module's Phase 2 pattern. Ask Student 3 about anything in the existing Event code.

**Package:** `org.nonprofit.event` (+ `org.nonprofit.gui.event`)

### Already done
Simple Factory (`EventFactory`), Observer (`Event` → `Attendee`, `EventBusNotifier`), Decorator (tickets), MVC. Registration, waitlist, check-in, reminders.

### Phase 2 task: State pattern
**Problem it solves:** what an event allows depends on its status, and today that is checked with flags and if-statements (`cancelled` in `Event`, the "is cancelled / has started" checks in `EventService.java` lines ~121, 148, 277). Each new status would mean more if-statements spread around the code.

**Create the folder `event/state/` containing:**

| Class | Role in pattern | Allows |
|---|---|---|
| `EventState` | **State** (interface) | `register(...)`, `cancelRegistration(...)`, `checkIn(...)`, `sendReminder(...)`, `edit(...)`, `open()`, `start()`, `finish()`, `cancel()`, `name()` |
| `DraftState` | **ConcreteState** | Edit, open for registration, cancel. No registration yet. |
| `OpenState` | **ConcreteState** | Register, edit, remind, cancel. Moves to **Full** when capacity is reached. |
| `FullState` | **ConcreteState** | New people go on the **waitlist**. Moves back to **Open** when someone cancels or capacity grows. |
| `OngoingState` | **ConcreteState** | Check-in only. No registration or reminders. |
| `CompletedState` | **ConcreteState** | Read-only: attendance report and certificates. |
| `CancelledState` | **ConcreteState** | Refuses everything (gives the error message that is in `EventService` today). |

**Wiring:** `Event` (the **Context**) holds a `private EventState state` and delegates to it: `event.register(...)` becomes `state.register(this, ...)`. States call `event.setState(new FullState())` to change status. Remove the `cancelled` flag and the status if-checks in `EventService`. Show the current state in the console list and in the GUI table (a "Status" column).

### Admin tab: "Events"
A table of every event with its current state, and buttons to force a state change (Open / Start / Finish / Cancel) on the selected event. A change the current state doesn't allow shows the state's error message.

### Phase 2 status: built (branch `finish-phase2`)
- **State** (`event/state/`): `EventState` (State: `name`, `register`, `cancelRegistration`, `checkIn`, `sendReminder`, `edit`, `open`, `start`, `finish`, `cancel`, plus `requireRegistrationOpen`, `occupancyChanged`, `clockTick`, `upcoming`). Every operation is refused by default with "`<event> is <state> - cannot <action>`", and each state overrides only what it allows. `DraftState`, `OpenState`, `FullState`, `OngoingState`, `CompletedState` and `CancelledState` are the ConcreteStates.
- **Context:** `Event` holds `private EventState state` (no more `cancelled` flag) and delegates `register`, `cancelRegistration`, `checkIn`, `remind`, `cancel`, `open`, `start`, `finish` and every edit (`requireEditable`) to it. The states call `event.setState(...)`. `isCancelled()` is now just "is the state `CancelledState`".
- **Flow:** `EventFactory` makes a **Draft**. `EventService.createEvent(...)` opens it at once (so `SampleData`, the console and the GUI work as before); `createDraft(...)` leaves it as a Draft. **Open** moves to **Full** when the last seat is taken; **Full** puts newcomers on the waitlist and moves back to **Open** when a seat is freed (a cancellation, or more capacity) and nobody is waiting. `start()` gives **Ongoing** (check-in only), `finish()` gives **Completed** (read-only). Draft, Open and Full can be cancelled (everyone registered or waiting is told, as before).
- **Same messages as before:** a cancelled event still says "`X is cancelled`" on registering and "`X is cancelled - cannot rename it`" (etc.) on changes. The `register(..., now, ...)` and `sendReminder(..., now)` calls first let an Open or Full event whose start time has passed become Ongoing, so "`X has already started - registration is closed`" now comes from `OngoingState`, not from an `if` in `EventService`.
- **Decisions to know:** check-in is allowed in Open, Full and Ongoing (so doors can open before the start, as the demos already did); editing (including recording a pledge) is allowed in Draft, Open and Full only; a registration can only be cancelled while the event is Open or Full; an Ongoing event cannot be cancelled (finish it). Upcoming events and reminders only cover Open and Full events.
- **Status shown:** console event lists start with `[Open]`, `[Full]` ...; the GUI event table has a **Status** column.
- **Admin tab:** `gui.event.EventAdminTab` (+ `EventAdminPanel`): every event with its state, and **Open**, **Start**, **Finish**, **Cancel event** and **Refresh** buttons. A change the state refuses shows its message in a dialog. It works through `NonProfitFacade.eventsForAdmin()`, `openEvent`, `startEvent`, `finishEvent` and `cancelEvent` (admin only; they call the new `EventService.openEvent` / `startEvent` / `finishEvent`).
- **Demo:** `EventDemo` section 9 and `App --demo` section 18 (**STATE**, last so the earlier sections are unchanged): Draft refuses registration, Open, Full, Open again after a cancellation, Ongoing (refuses registration and reminders, check-in works), Completed (refuses cancelling and editing).
- **Diagrams:** `output/event/state.puml` added; `event`, `model`, `observer`, `output/app/admin`, `output/app/facade` and `output/overall/overall` updated, and their `.svg` files rendered.

### Done when
- [x] No `if (cancelled)` or "has started" checks remain in `EventService`. The states handle them.
- [x] Draft → Open → Full → Open (after a cancellation) → Ongoing → Completed works in the demo.
- [x] `output/event/state.puml` diagram added.

**How to explain it:** *"The event behaves differently depending on its state, so each state is its own class, and the event delegates to whichever one it currently holds. Adding a 'Postponed' status means adding one class instead of editing every method."*

---

## 9. Shared rules for everyone

- **One folder per pattern** inside your module (`proxy/`, `iterator/`, `state/`, `command/`, `adapter/`, `facade/`), like the existing `strategy/`, `decorator/` etc.
- **Use the lecture's role names** in a class comment at the top of each pattern class, e.g. `/** STATE pattern (ConcreteState): ... */`.
- **Modules never import each other.** Only `app` imports modules, and modules only import `core`. If you need data from another module, publish or subscribe on `EventBus` or ask Student 3 to add a façade method.
- **Model classes never print.** Return text and let the view print it (same as now).
- **Update both screens**: the console MVC (`<module>/mvc`) and the GUI (`gui/<module>`).
- **Update your diagram** in `output/<module>/` and your module's demo class (`<Module>Demo`).
- **Branch per student** (`student1-proxy`, `student2-iterator`, …) and open a PR into `main`. Build the project before you push.

---

## 10. Running

From the `SDP` folder:

```sh
javac --release 17 -d bin $(find src -name "*.java" -not -path "*/gui/*")
java -cp bin App            # main menu (whole system)
java -cp bin App --demo     # scripted walkthrough of every module and pattern
java -cp bin org.nonprofit.event.EventDemo
java -cp bin org.nonprofit.volunteer.VolunteerDemo
java -cp bin org.nonprofit.donation.DonationDemo
java -cp bin org.nonprofit.communication.CommunicationDemo
java -cp bin org.nonprofit.beneficiary.BeneficiaryDemo
```

The console app and the GUI both ask you to sign in first. Sample accounts: `admin/admin123` (sees the Admin pages), `finance/finance123`, `staff/staff123`, `volunteer/volunteer123`.

In VS Code use **Run and Debug** → **Console menu**, **Console demo (App --demo)** or **GUI (JavaFX)**.

### GUI (JavaFX)

JavaFX is not part of the JDK. One-time setup per teammate:

1. Download the **JavaFX 21 SDK** (the *SDK*, not *jmods*) for your OS from <https://gluonhq.com/products/javafx/>.
2. Unzip it so the jars are at **`SDP/lib/javafx-sdk-21/lib/`**.
3. The folder is in `.gitignore` because it differs per OS. Never commit it.
4. macOS: if Gatekeeper blocks it, run `xattr -dr com.apple.quarantine SDP/lib/javafx-sdk-21`.

macOS / Linux:

```sh
javac --release 17 --module-path lib/javafx-sdk-21/lib --add-modules javafx.controls -d bin $(find src -name "*.java")
java --module-path lib/javafx-sdk-21/lib --add-modules javafx.controls --enable-native-access=javafx.graphics -cp bin org.nonprofit.gui.GuiApp
```

Windows PowerShell:

```powershell
javac --release 17 --module-path lib\javafx-sdk-21\lib --add-modules javafx.controls -d bin (Get-ChildItem -Recurse -Filter *.java src | % FullName)
java --module-path lib\javafx-sdk-21\lib --add-modules javafx.controls --enable-native-access=javafx.graphics -cp bin org.nonprofit.gui.GuiApp
```

## 11. Diagrams

PlantUML files live in **`output/`**: one per pattern folder (`output/<module>/<folder>.puml`), one per module (`output/<module>/<module>.puml`) and `output/overall/overall.puml` for the whole system. They are kept up to date by hand, so when your code changes, update your diagram too. View them with the VS Code *PlantUML* extension or check them with `plantuml -checkonly output/**/*.puml`.

The class diagrams follow the UML rules from Lab 1 (each `.puml` repeats them in its header):

| Relationship | Arrow | Used when |
|---|---|---|
| Generalization | solid line, hollow triangle | `extends` |
| Realization | dashed line, hollow triangle | `implements` |
| Composition | filled diamond at the whole | the whole creates and owns the part, and the part dies with it (e.g. `DataStore` and its services, `Volunteer` and its `HourEntry` log) |
| Aggregation | hollow diamond at the whole | the whole holds parts that live on their own: passed in, shared or swappable (e.g. the main menu and its screens, a context and its strategy or state, a decorator and the component it wraps) |
| Directed association | solid arrow | a class only keeps a reference to another (e.g. a controller and its service, an adapter and its adaptee) |
| Dependency | dashed arrow with a label | `<<creates>>` and other uses that are not fields |

Multiplicities are `1`, `0..1`, `0..*`, `1..*`. Interfaces are marked `<<interface>>`, enums `<<enumeration>>`, and abstract class names are in italics.

Every `.puml` has an up-to-date `.svg` next to it. The Phase 2 pattern diagrams are `output/donation/proxy`, `output/volunteer/iterator`, `output/event/state`, `output/beneficiary/command`, `output/communication/adapter`, `output/app/facade` and `output/app/admin` (with `output/core/security`). If you change a `.puml`, render its `.svg` again. Without Graphviz, the jar that ships with the VS Code PlantUML extension works:

```bash
java -jar ~/.vscode/extensions/jebbs.plantuml-*/plantuml.jar -pipe -tsvg -Playout=smetana < output/donation/proxy.puml > output/donation/proxy.svg
```

Original design notes: [`docs/superpowers/specs/2026-10-24-nonprofit-system-design.md`](docs/superpowers/specs/2026-10-24-nonprofit-system-design.md).
