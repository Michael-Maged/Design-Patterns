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

### Phase 2 (code implementation): mostly missing

| Rubric item (1 mark each) | Status | Owner |
|---|---|---|
| Command Pattern | ❌ Missing | **Student 4**: Beneficiary |
| Adapter Pattern | ❌ Missing | **Student 5**: Communication |
| Façade Pattern | ❌ Missing | **Student 3**: Core / App |
| Template Method Pattern | ✅ Done | Donation, Volunteer, Beneficiary (Students 1, 2, 4 defend it) |
| Iterator Pattern | ❌ Missing | **Student 2**: Volunteer |
| State Pattern | ❌ Missing | **Student 6**: Event |
| Proxy Pattern | ❌ Missing | **Student 1**: Donation |
| Admin Pages | ❌ Missing | **Student 3** builds the shell + login; **every student** adds their module's admin tab |
| Core module management | ⚠️ Partial | **Student 3**: facade, wiring every module together |
| All system working | ⚠️ Partial | **Everyone**. Student 3 runs the final end-to-end check. |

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

1. **Student 3 goes first.** Within the first few days, push `User`, `Role`, `Session`, the `AdminTab` interface and an empty admin window with a tab slot. Everyone else builds on these.
2. **Students 1, 2, 4, 5 and 6** then build their pattern and their admin tab, in parallel. They don't depend on each other.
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
| `DonationServiceProxy` | **Proxy** | Holds a `DonationService`. Before passing a call on, it checks `Session.currentUser().getRole()` (from Student 3). `removeDonor` and `makeTaxStatement` need `ADMIN` or `FINANCE`, and anything else gets an `AccessDeniedException`. Every call is written to an audit log. |
| `AuditEntry` | helper | Time, user, operation and whether it was allowed or denied |

**Wiring:** `DataStore` / `NonProfitFacade` give the screens the **proxy**, typed as `DonationOperations`. The screens can't tell whether they have the proxy or the real service.

### Admin tab: "Donations"
A read-only **audit log** view from the proxy (time, user, operation, allowed / denied), with a filter for denied attempts.

### Done when
- [ ] A volunteer-role user who tries to delete a donor sees "Access denied". An admin can delete.
- [ ] The audit log shows both attempts.
- [ ] `output/donation/proxy.puml` diagram added.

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

### Done when
- [ ] No module code outside `VolunteerCollection` touches the volunteer map directly.
- [ ] Assignment still gives the same results as before (the demo output is unchanged).
- [ ] `output/volunteer/iterator.puml` diagram added.

**How to explain it:** *"The iterator walks a collection without exposing how it is stored. We have one aggregate with several iterators, so the strategies don't care whether volunteers are in a map, a list or a database."*

---

## 5. Student 3: Core / App + **Façade**, Admin pages, Core module management


> Student 3 built the Events module in Phase 1 and takes over the core work in Phase 2, because the rest of the team depends on it and it has to be done first.
**Packages:** `org.nonprofit.core`, `org.nonprofit.app`, `org.nonprofit.gui` (`GuiApp`, `MainWindow`, `gui.common`), `App.java`

### Already done
Singleton (`DataStore`, `EventBus`), Observer (`EventBus`), MVC main menu + JavaFX main window, sample data, `App --demo`, overall diagram.

### Phase 2 task A: Façade pattern
**Problem it solves:** the screens reach into five different services through `DataStore`, and everyday tasks touch several modules at once. For example "register a new volunteer and assign them to tomorrow's event, then notify them" involves Volunteer + Event + Communication.

**Create the folder `app/facade/` containing:**

| Class | Role | What it does |
|---|---|---|
| `NonProfitFacade` | **Façade** | One simple entry point: `recordDonation(...)`, `registerVolunteer(...)`, `assignVolunteer(...)`, `createEvent(...)`, `registerAttendee(...)`, `distributeResources(...)`, `broadcast(...)`, `dashboardSummary()`, plus calls that use more than one module, such as `onboardVolunteerForEvent(...)` |
| the five services | **Subsystems** | Unchanged. The façade calls them. |

**Wiring:** `MainMenuController` and `MainWindow` use `NonProfitFacade`. The module controllers can still use their own service for detailed screens, but every **cross-module** action and the dashboard go through the façade. The façade gives out **Student 1's proxy**, not the raw `DonationService`.

### Phase 2 task B: Admin pages (shell + security)
Create `app/admin/` and `gui/admin/`:
- `User`, `Role` (`ADMIN`, `FINANCE`, `STAFF`, `VOLUNTEER`), `UserService` with CRUD, `Session` (the logged-in user)
- **Login screen** before the main window (console: before the main menu)
- **Admin window** (only for `ADMIN`) with a tab per module. Students 1, 2, 4, 5 and 6 plug their tabs in by implementing an `AdminTab` interface (`title()`, `content()`). Student 3 also makes the **Users** tab (CRUD users, reset password, change role).
- A **Dashboard** tab: totals from `NonProfitFacade.dashboardSummary()` (money raised, volunteers, upcoming events, open needs, messages sent)

### Phase 2 task C: Core module management
- `DataStore` creates and wires every module service (including Student 1's proxy and Student 5's adapters), and `NonProfitFacade` is the only place the UI gets them from.
- Keep the dependency rule: `app` → modules → `core`. No module imports another module.

### Phase 2 task D: All system working
- Update `SampleData` with users (one per role) and the new data.
- Extend `App --demo` (`SystemDemo`) with a section for **every** Phase 2 pattern (Command undo, Adapter send, Façade call, Iterator browse, State transitions, Proxy access denied).
- Final check before submission: build both console and GUI from a clean `bin`, run the demo, click through every admin tab.
- Update `output/overall/overall.puml` with the new packages and add `output/app/facade.puml`.

### Done when
- [ ] Logging in as `STAFF` hides the admin window, and logging in as `ADMIN` shows it.
- [ ] The main menu and dashboard work through `NonProfitFacade` only.
- [ ] `App --demo` shows all 13 patterns.
- [ ] Clean build + demo + GUI run without errors.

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

### Done when
- [ ] Distribute → Undo puts the needs back exactly as they were. Redo gives the units out again.
- [ ] The history shows each command's `describe()` text.
- [ ] `output/beneficiary/command.puml` diagram added.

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

### Done when
- [ ] Messages go out through the three adapters, and the log shows which provider sent each one.
- [ ] `output/communication/adapter.puml` diagram added.

**How to explain it:** *"The adapter converts an interface we can't change into the one our code expects. The rest of the system still only knows `CommunicationChannel`."*

---

## 8. Student 6: Event module + **State**


> Student 6 built the core and app in Phase 1 and takes over the Event module's Phase 2 pattern. Ask Student 3 about anything in the existing Event code.
**Package:** `org.nonprofit.event` (+ `org.nonprofit.gui.event`)

### Already done
Simple Factory (`EventFactory`), Observer (`Event` → `Attendee`, `EventBusNotifier`), Decorator (tickets), MVC. Registration, waitlist, check-in, reminders. Full module doc: [`docs/event-module.md`](docs/event-module.md).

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

### Done when
- [ ] No `if (cancelled)` or "has started" checks remain in `EventService`. The states handle them.
- [ ] Draft → Open → Full → Open (after a cancellation) → Ongoing → Completed works in the demo.
- [ ] `output/event/state.puml` diagram added. Update `docs/event-module.md`.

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

Original design notes: [`docs/superpowers/specs/2026-10-24-nonprofit-system-design.md`](docs/superpowers/specs/2026-10-24-nonprofit-system-design.md).
