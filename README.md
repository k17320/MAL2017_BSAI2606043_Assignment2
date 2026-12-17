# Shared Office Space Booking App

An Android app (Java, Android Studio) for booking meeting and seminar
rooms in a shared office. It has two user roles, Employee and Manager, a
local SQLite database, and a separate set of CRUD testing tools that
work on a second local database and on the coursework RESTful API (using
Volley).

## 1. Requirements

  -----------------------------------------------------------------------
  Item                                Needed
  ----------------------------------- -----------------------------------
  Android Studio                      A recent stable version that
                                      supports Android Gradle Plugin 9.4
                                      (Studio will offer to update if
                                      yours is older)

  Java                                JDK 11 or newer. The JDK bundled
                                      with Android Studio is fine

  Android                             Emulator or phone with Android 8.0
                                      (API 26) or newer. Target SDK 37

  Internet                            Only for the first Gradle sync, and
                                      for the REST API CRUD screen

  Network for the REST API            Require connect with University of
                                      Plymouth Restful API
  -----------------------------------------------------------------------

## 2. How to Run

### Option 1: Android Studio

1.  Install Android Studio.
2.  Clone the repository:
    `git clone https://github.com/k17320/MAL2017_BSAI2606043_Assignment2.git`
    OR download the Zip file and unzip the repository.
3.  In Android Studio choose **File \> Open** and select the project
    root folder (the one containing `settings.gradle.kts`).
4.  Wait for Gradle Sync to finish. If it does not start, use **File \>
    Sync Project with Gradle Files**.
5.  Choose an emulator or a connected phone and press **Run**.

### Option B: Command Line

``` bash
./gradlew assembleDebug      # builds app/build/outputs/apk/debug/app-debug.apk
./gradlew test               # runs the unit tests
```

1.  On Windows use `gradlew.bat`.
2.  The database and the sample data are created automatically the first
    time the app opens. No server setup is needed for the booking
    system.

## 3. Test Accounts

  Name----------Role -------------Email --------------Password -----------Login button
  ------- ---------- -------------------- ------------- -------------------
  1. Sarah --        Manager     --    manager@office.com  --    manager123    --     Log in (manager)
  2. Ali  -- --        Employee    --    ali@office.com    ---------     password123   --    Log in (employee)
  3. Mei   --        Employee    --    mei@office.com    ---------     password123   --     Log in (employee)


-   The role button must match the account, otherwise login is refused.
-   **Register:** on the login page tap **Not registered yet? Register
    here** to create a new employee account.
-   Every fresh start of the app opens the login page (**the saved
    session is cleared when the app starts**).

## 4. Features

### Employee

-   Dashboard with a reminder for the next approved booking (room, date,
    time and a live countdown), counts of Pending, Approved and Rejected
    bookings, and upcoming bookings.
-   Rooms: choose a date and time and see only the rooms that are free.
-   Request booking for a room, with the room photo, then a confirmation
    screen (status Pending until a manager decides).
-   Booking conflict screen when the time is taken: it shows the clash,
    suggests the next free time and another free room, and lets you
    adjust the times.
-   My bookings: status of every booking. Cancel a Pending booking
    straight away, or request cancellation of an Approved one (the
    manager must approve it). Both ask for confirmation first.

### Manager

-   Dashboard with the manager's own next booking, rooms booked/vacant
    now, a pending requests card and today's schedule.
-   Rooms (room status): all 7 rooms (5 meeting rooms, 2 seminar rooms)
    marked Booked or Vacant for a chosen time. Tap a booked room to see
    who booked it.
-   Book: book a room for yourself or on behalf of an employee. A
    manager booking is approved immediately.
-   Requests: a Booking tab and a Cancellation tab. Approve or reject
    (rejecting asks for confirmation). Approval re-checks for overlaps.
-   My booking: the manager's own bookings, with Cancel.

### Both Roles

-   Role-based access enforced in code on every screen, not only by
    hiding buttons.
-   Overlap prevention: two approved bookings for the same room cannot
    overlap.
-   Light / dark mode button (sun and moon icon) next to Log Out. The
    choice is remembered.
-   Layouts scroll and keep the chosen date and time when the phone is
    rotated.

## 5. CRUD Testing Tools

**Manager only.**

Only the manager sees the button **CRUD testing tools** on the
dashboard. It opens a page with two choices. Both use their own data, so
nothing done here changes rooms, bookings or accounts.

  -----------------------------------------------------------------------
  Choice                              Where the data is stored
  ----------------------------------- -----------------------------------
  Local database (SQLite)             A separate file on the phone:
                                      `crud_sandbox.db`

  RESTful API (Volley)                The coursework server (your own
                                      student database)
  -----------------------------------------------------------------------

Both screens manage the same fields: username, password, first name,
last name, email, contact, user type (student, staff or admin).

### 5.1 CRUD with the Local Database

1.  Dashboard (manager) \> CRUD testing tools \> Local database
    (SQLite).
2.  **Create:** tap **Add user**, fill in the form and tap **Create**.
3.  **Read:** the list loads automatically. **Read all** reloads it.
4.  **Update:** tap **Edit** on a user, change something and tap
    **Save** (leave the password blank to keep the old one).
5.  **Delete:** tap **Delete** on a user and confirm **Yes, delete**.

Passwords are stored as a salted hash and are never shown. The status
line under the buttons reports what happened.

### 5.2 CRUD with the RESTful API (Volley)

#### Before Start

-   Connect to the university network VPN. The server address is
    private. On an emulator, connect the VPN on the computer running it.
-   Server: `http://10.240.72.28/comp2000/coursework/`
-   Need student ID (for example: `BSAI2606043`). The app keeps it for
    next time.

#### Steps

1.  Dashboard (manager) \> CRUD testing tools \> RESTful API (Volley).
2.  Type the Student ID.
3.  Tap **Test connection**.
    -   **Green text:** the server answered, so the connection works (it
        shows the HTTP code and the time taken).
    -   **Red text:** the server could not be reached. Check the VPN and
        the address (see Troubleshooting).
4.  Tap **Create student DB** once to create your personal database on
    the server.
5.  **Create:** Add user \> fill in the form \> Create.
6.  **Read:** Read all loads the users from the server.
7.  **Update:** Edit a user \> change a field \> Save. If the password
    is left blank the app reads the current one first and sends it back.
8.  **Delete:** Delete \> Yes, delete.

#### Endpoints Used

  Operation                 Method and path
  ------------------------- ----------------------------------------------
  Create student database   `POST /create_student/{student_id}`
  Create user               `POST /create_user/{student_id}`
  Read all users            `GET /read_all_users/{student_id}`
  Read one user             `GET /read_user/{student_id}/{user_id}`
  Update user               `PUT /update_user/{student_id}/{user_id}`
  Delete user               `DELETE /delete_user/{student_id}/{user_id}`

## 6. Data and Databases

Two SQLite files, created on first launch, in
`/data/data/com.example.sharedoffice/databases/`:

  -----------------------------------------------------------------------
  File                                Content
  ----------------------------------- -----------------------------------
  `shared_office.db`                  users, rooms, bookings,
                                      cancellations

  `crud_sandbox.db`                   `crud_users` (CRUD testing,
                                      separate from the Office booking
                                      data)
  -----------------------------------------------------------------------

## 7. Project Structure

``` text
app/src/main/java/com/example/sharedoffice/
  AppContainer.java        wires the objects together (simple dependency injection)
  OfficeApp.java           applies the saved theme, clears the old session at app start
  model/                   Booking, Room, User, Role, results and outcomes
  database/                AppDatabaseHelper (SQLite schema and sample data)
  repository/              repository interfaces + SQLite implementations
  service/                 BookingService (booking rules), AuthService (login, register)
  policy/                  RolePolicy: Employee and Manager behaviour (Strategy)
  session/                 SessionManager (SharedPreferences)
  ui/                      Activities and adapters (Login, Register, Dashboard, Rooms,
                           booking, conflict, My bookings, Requests, CRUD screens)
  util/                    AppExecutors (background thread), ThemeManager, helpers
  api/                     Volley: ApiConstants, ApiClient, ApiService, JsonStringRequest
  crud/                    CRUD tools: local sandbox + API data sources, validator
app/src/main/res/          layouts, menus, colours (day and night), drawables
app/src/test/              unit tests and in-memory fake repositories
docs/                      scenario, API document and design files
```

## 8. Running the Tests

In Android Studio: right-click `app/src/test/java` \> **Run Tests**. Or
from the command line:

``` bash
./gradlew test
```

There are 28 unit tests for the project (plus the template's example
test). They run on the computer without a phone, using in-memory fake
repositories. They cover:

-   overlap rules (full, partial, back-to-back, different rooms) and the
    re-check when a manager approves
-   invalid times, role enforcement and what each role can see
-   the cancellation workflow (cancel, request, approve, reject)
-   CRUD input validation (including student IDs that try to change the
    URL), password hashing and reminder text

## 9. Libraries and Licences

  -----------------------------------------------------------------------
  Library                             Licence
  ----------------------------------- -----------------------------------
  Android Jetpack (AppCompat,         Apache License 2.0
  RecyclerView, ConstraintLayout) and 
  Material Components for Android     

  Volley                              Apache License 2.0

  JUnit 4 (tests only)                Eclipse Public License 1.0
  -----------------------------------------------------------------------
