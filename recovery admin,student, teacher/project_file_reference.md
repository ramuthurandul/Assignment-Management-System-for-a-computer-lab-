# AMS Project - File Reference Guide

A plain-English rundown of every file in the project: what it is, what
it does, and how it connects to the others. Read this top-to-bottom
once and the whole codebase should click into place before you start
moving things into NetBeans.

## The big picture

The app has 5 layers, and data flows through them in one direction:

```
ui  ──calls──>  service / dao  ──calls──>  db  ──talks to──>  MySQL
 |                    |
 uses               uses
 v                    v
model  <──────────────┘
```

- **`ui`** - everything Swing: windows, panels, buttons, tables. This is the only
  layer that knows about `JFrame`/`JPanel`/`JButton` etc.
- **`service`** - a thin layer for logic that's more than "just talk to the
  database" (right now, just login/logout).
- **`dao`** (Data Access Objects) - one class per database table. This is the
  *only* place SQL queries live. UI code never writes SQL directly.
- **`model`** - plain data-holder classes (a `Student` object, a `Subject`
  object, etc.) with no logic - just fields and getters/setters. These are
  what get passed between `dao` and `ui`.
- **`db`** - the low-level plumbing: reads `db.properties` and opens JDBC
  connections.
- **`util`** - small helpers used everywhere (password hashing, remembering
  who's logged in, copying files to shared storage).

---

## `com.ams` (root package)

| File | What it does |
|---|---|
| `Main.java` | The entry point - the `main()` method Java actually runs. Sets the look-and-feel, then opens `LoginFrame`. That's it, 5 lines of real logic. |

---

## `com.ams.db` - configuration & connections

| File | What it does |
|---|---|
| `AppConfig.java` | Loads `config/db.properties` once at startup and hands out its values (DB host/port/name/user/password, shared storage folder path, mysqldump path). Every other class that needs a config value calls a method here instead of reading the file itself. |
| `DBConnection.java` | Opens a fresh JDBC `Connection` to MySQL whenever a DAO asks for one, using the values from `AppConfig`. Every DAO method opens one, uses it, and closes it (via try-with-resources) rather than sharing a single long-lived connection. |

---

## `com.ams.model` - plain data classes

Each of these mirrors one database table almost exactly - a field per
column, plus getters/setters, plus a couple of "convenience" fields
filled in by joins (e.g. `Assignment` also carries `subjectName` even
though that column actually lives in the `subjects` table).

| File | Mirrors table | Notable extra (join) fields |
|---|---|---|
| `User.java` | `users` | - |
| `Student.java` | `students` | `className` (from `classes`), `fullName`/`username`/`email` (from `users`) |
| `Teacher.java` | `teachers` | same pattern as `Student` |
| `Admin.java` | `admins` | `fullName`/`username`/`email` (from `users`) |
| `ClassRoom.java` | `classes` | named `ClassRoom` instead of `Class` to avoid clashing with `java.lang.Class` |
| `Subject.java` | `subjects` | `className` = the grade it belongs to |
| `Assignment.java` | `assignments` | `subjectName`, `teacherName` |
| `Submission.java` | `submissions` | `assignmentTitle`, `studentName`, `maxMarks` |
| `SystemLog.java` | `system_logs` | `performedBy` (resolved username) |
| `Report.java` | `reports` | - |

---

## `com.ams.dao` - one class per table, all the SQL lives here

Every DAO follows the same shape: a `findX(...)` method returns model
object(s) built from a `ResultSet`, and `insert`/`update`/`delete`
methods write changes back. If you ever need to change *how* something
is queried, this is the only place to look.

| File | Talks to table(s) | Key methods |
|---|---|---|
| `UserDAO.java` | `users` | `findByUsername`, `findById`, `findAll`, `insert`, `updateProfile`, `updatePassword`, `setActive`, `delete` |
| `StudentDAO.java` | `students` (joined with `users`, `classes`) | `findAll`, `findById`, `findByUserId`, `findBySubject`, `insert`, `updateClass` |
| `TeacherDAO.java` | `teachers` (joined with `users`, `classes`) | `findAll`, `findById`, `findByUserId`, `insert` |
| `AdminDAO.java` | `admins` (joined with `users`) | `findByUserId`, `insert` |
| `ClassDAO.java` | `classes` | `findAll`, `insert`, `update`, `delete` |
| `SubjectDAO.java` | `subjects` (joined with `classes`) | `findAll`, `findByClassId`, `findByTeacher`, `findByStudent`, `insert`, `update`, `delete` |
| `EnrollmentDAO.java` | `enrollments` (Student<->Subject M:N) | `enroll`, `unenroll`, `isEnrolled` |
| `TeachingDAO.java` | `teaching_assignments` (Teacher<->Subject M:N) | `findAll` (joined, for the admin screen), `assign`, `unassign`, `teaches` |
| `AssignmentDAO.java` | `assignments` (joined with `subjects`, `teachers`, `users`) | `findAll`, `findById`, `findByTeacher`, `findByStudent`, `insert`, `updateDescription`, `updateFilePath`, `delete` |
| `SubmissionDAO.java` | `submissions` (joined with `assignments`, `students`, `users`) | `findByAssignment`, `findByStudent`, `findByTeacher`, `findByAssignmentAndStudent`, `upload` (insert-or-update), `grade` |
| `SystemLogDAO.java` | `system_logs` | `log` (write an entry - never throws, just prints on failure so logging can't crash the app), `findRecent` |
| `ReportDAO.java` | `reports` | `insert`, `findAll`, plus a handful of `countX()` helpers (`countStudents`, `countUngradedSubmissions`, etc.) used to build the summary report |
| `SettingsDAO.java` | `settings` (key/value table) | `findAll` (returns a `Map<String,String>`), `set` |

---

## `com.ams.service` - logic that's more than plain CRUD

| File | What it does |
|---|---|
| `AuthService.java` | Handles login: looks up the user by username, checks the password hash, checks the account is active, then figures out their `student_id`/`teacher_id`/`admin_id` and stores everything in `Session`. Returns an enum (`SUCCESS`, `BAD_CREDENTIALS`, `ACCOUNT_DISABLED`, `ERROR`) that `LoginFrame` reacts to. Also handles `logout()`. |

---

## `com.ams.util` - small helpers used everywhere

| File | What it does |
|---|---|
| `PasswordUtil.java` | Hashes passwords with SHA-256 (`hash(plainText)`) and checks a plaintext guess against a stored hash (`matches(...)`). No plaintext passwords are ever stored. |
| `Session.java` | A static holder for "who's currently logged in" - the `User` object plus their role-specific ID (`studentId`/`teacherId`/`adminId`). Since this is a single-user-per-process desktop app, a static holder is enough (no session tokens needed). |
| `FileStorage.java` | Copies a file the user picked (via `JFileChooser`) into the shared storage folder from `db.properties`, adding a timestamp prefix so filenames never collide. Only the resulting relative path gets saved to the database - the DB never stores file bytes. |

---

## `com.ams.ui` - the login screen

| File | What it does |
|---|---|
| `LoginFrame.java` | The very first window shown. Username + password fields, a Login button, calls `AuthService.login(...)`, and on success opens the right dashboard (`AdminDashboard`/`TeacherDashboard`/`StudentDashboard`) based on the logged-in user's role. |

---

## `com.ams.ui.common` - shared UI building blocks (used by all 3 roles)

| File | What it does |
|---|---|
| `UIStyle.java` | Not a screen - just a bag of shared constants and helper methods: colors, fonts, `primaryButton(...)`/`secondaryButton(...)`/`dangerButton(...)` factory methods, `styleTable(...)` to make every `JTable` look consistent, and the Nimbus look-and-feel setup. Every screen in the app imports this. |
| `BaseDashboardFrame.java` | The shared "shell" every dashboard is built on: a top bar (shows who's logged in + Logout button), a left sidebar, and a `CardLayout` content area on the right. `AdminDashboard`/`TeacherDashboard`/`StudentDashboard` all extend this and just call `addSection(key, label, panel)` to register each screen - **this is the one thing I'd leave as hand-written code rather than converting to a GUI Builder form**, since the sidebar buttons are generated in a loop. |
| `ProfilePanel.java` | The "Update Profile" + "Change Password" screen, shared by all three roles (registered once in each dashboard). Shows username/role (read-only) and editable name/email fields, plus a button that opens `ChangePasswordDialog`. |
| `ChangePasswordDialog.java` | Popup for changing your password: current password, new password, confirm - checks the current one matches before allowing the change. |

---

## `com.ams.ui.admin` - Admin-only screens (7 sections + 2 dialogs)

| File | Use case it implements |
|---|---|
| `AdminDashboard.java` | The admin's version of the sidebar shell - registers all 7 admin sections listed below plus the shared Profile screen. |
| `ManageUsersPanel.java` | "Manage Users": a table of every user with Refresh/Add/Edit/Enable-Disable/Delete buttons. |
| `UserFormDialog.java` | The popup used by both "Add User" and "Edit User" - one form, the fields just get pre-filled and the username/role locked when editing an existing user. Creating a user also creates the matching row in `students`/`teachers`/`admins` depending on the role picked. |
| `ManageSubjectsPanel.java` | "Manage Subjects": table of every subject (with its grade) plus Add/Edit/Delete. |
| `SubjectFormDialog.java` | The popup for "Add Subject"/"Edit Subject" - includes picking which grade/class the subject belongs to. |
| `TeachingAssignmentsPanel.java` | "Assign Subjects to Teachers" - pick a teacher + subject, assign or remove the link (the Teacher<->Subject M:N relationship). |
| `ManageClassesPanel.java` | "Manage Classes" - simple table of grades/classes with Add/Rename/Delete. |
| `SystemSettingsPanel.java` | "System Settings" - editable key/value pairs from the `settings` table (school name, late-submission policy, max upload size). |
| `ReportsPanel.java` | "Generate Reports" - button that tallies up counts (students, teachers, subjects, assignments, submissions, ungraded count) into a text file and logs it in the `reports` table. |
| `SystemLogsPanel.java` | "View System Logs" - read-only table of the most recent 200 log entries (every significant admin action gets logged via `SystemLogDAO.log(...)`). |
| `BackupPanel.java` | "Backup Database" - runs `mysqldump` in the background (via `SwingWorker` so the UI doesn't freeze) and lists existing backup files. |

---

## `com.ams.ui.teacher` - Teacher-only screens (4 sections + 1 dialog)

| File | Use case it implements |
|---|---|
| `TeacherDashboard.java` | The teacher's sidebar shell - registers the 4 sections below plus the shared Profile screen. |
| `CreateAssignmentPanel.java` | "create assignment" (+ "upload assignment file") - form to create a new assignment for one of the subjects this teacher is assigned to teach, with an optional file attachment. |
| `GradeAssignmentPanel.java` | "Grade Assignment" - pick an assignment from a dropdown, see everyone's submissions in a table, select one and open `GradeDialog` to grade it. |
| `GradeDialog.java` | The actual grading popup - enter marks + feedback, optionally attach a "checked"/marked-up file (+ "upload Checked Assignment", "Add feedback"). |
| `ClassPerformancePanel.java` | "view class performance" - pick a subject, see each enrolled student's submission count, graded count, and average marks. |
| `StudentSubmissionsPanel.java` | "view student Submissions" + "Download Submissions" - every submission across all of this teacher's assignments, with a download button. |

---

## `com.ams.ui.student` - Student-only screens (5 sections + 1 dialog)

| File | Use case it implements |
|---|---|
| `StudentDashboard.java` | The student's sidebar shell - registers the 5 sections below plus the shared Profile screen. |
| `StudentHomePanel.java` | "View Dashboard" - 4 quick stat cards (enrolled subjects, assignments available, my submissions, overdue count). |
| `BrowseSubjectsPanel.java` | Lets a student see **every** subject in the school, but the Enroll button only works for subjects matching their own grade - shows a clear "not your grade" status otherwise. This is where the grade-lock rule actually gets enforced (re-checked in code, not just hidden in the UI). |
| `ViewAssignmentsPanel.java` | "View Assignment" (+ "Download Assignment") - table of assignments for subjects the student is enrolled in, with a download button and a button that opens `UploadDialog`. |
| `UploadDialog.java` | "Upload assignment" (+ "Add description to Assignment") - popup to pick a file and add an optional description; automatically marks the submission "late" if past the due date. |
| `ViewResultsPanel.java` | "view results" (+ "View marked Paper") - table of marks/feedback per assignment, with a button to download the teacher's marked-up file. |
| `SubmissionHistoryPanel.java` | "View submission history" - simple read-only table of every submission this student has made and its status. |

---

## Files that AREN'T Java source (also in the project)

| File/folder | What it's for |
|---|---|
| `pom.xml` | Maven build file - declares the MySQL connector dependency and configures the "fat jar" packaging so the connector ships bundled inside `ams-swing.jar`. |
| `config/db.properties` | Your local connection settings - DB host/port/name/user/password, shared file storage folder, mysqldump path. This is what you edit per-machine; nothing in the Java code needs to change between deployments. |
| `sql/01_schema.sql` | Creates the MySQL database and every table, with foreign keys and indexes. |
| `sql/02_dummy_data.sql` | Seeds sample users/subjects/assignments/submissions so you can log in and test immediately (includes the test account passwords). |
| `lib/` | Empty folder (with a README) for manually placing the MySQL connector jar if you ever build without Maven. |
| `README.md` | Full setup and deployment instructions (this is the "how do I get this running" document, separate from this "what does each file do" one). |

---

## Suggested reading order if you want to trace one full feature end-to-end

To see how all the layers connect, follow the "student uploads a submission" path:

1. `ui/student/ViewAssignmentsPanel.java` - the "Upload Submission" button opens...
2. `ui/student/UploadDialog.java` - user picks a file, clicks Submit, which calls...
3. `util/FileStorage.java` - `store(...)` copies the file into the shared folder, returning a path, which gets passed to...
4. `dao/SubmissionDAO.java` - `upload(...)` writes (or updates) the row in the `submissions` table, using...
5. `db/DBConnection.java` - to actually open the connection, configured by...
6. `db/AppConfig.java` - reading `config/db.properties`

That's the whole round trip, and every other feature in the app follows the same shape.
