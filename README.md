# Assignment Management System (AMS) - Java Swing Edition

A desktop application for a school computer lab: one PC runs the MySQL
"server", and every other lab PC runs this Swing app to connect to it
over the local network. Students, teachers, and admins each get their
own dashboard after logging in.

This implements every use case from the use-case diagram and every
class from the class diagram you shared earlier in this conversation.

## How the code maps to your diagrams

| Diagram element                     | Where it lives in the code |
|--------------------------------------|-----------------------------|
| User / Student / Teacher / Admin     | `model/`, `dao/` (one class + DAO each) |
| Subject, ClassRoom, Assignment, Submission, Grade | `model/`, `dao/` |
| SystemLog, Report                    | `model/SystemLog.java`, `model/Report.java` |
| Login / logout / updateProfile / changePassword | `service/AuthService.java`, `ui/common/ProfilePanel.java`, `ui/common/ChangePasswordDialog.java` |
| Manage Users (+ Add/Edit/Delete user) | `ui/admin/ManageUsersPanel.java`, `UserFormDialog.java` |
| Manage Subjects (+ Add/Edit/Delete subject) | `ui/admin/ManageSubjectsPanel.java`, `SubjectFormDialog.java` |
| Manage classes                       | `ui/admin/ManageClassesPanel.java` |
| System Settings                      | `ui/admin/SystemSettingsPanel.java` |
| Generate reports                     | `ui/admin/ReportsPanel.java` |
| view systemlogs                      | `ui/admin/SystemLogsPanel.java` |
| Backup database                      | `ui/admin/BackupPanel.java` (shells out to `mysqldump`) |
| create assignment (+ upload assignment file) | `ui/teacher/CreateAssignmentPanel.java` |
| Grade Assignment (+ upload Checked Assignment, Add feedback) | `ui/teacher/GradeAssignmentPanel.java`, `GradeDialog.java` |
| view class performance               | `ui/teacher/ClassPerformancePanel.java` |
| view student Submissions / Download Submissions | `ui/teacher/StudentSubmissionsPanel.java` |
| View Dashboard                       | `ui/student/StudentHomePanel.java` |
| View Assignment (+ Download Assignment) | `ui/student/ViewAssignmentsPanel.java` |
| Upload assignment (+ Add description) | `ui/student/UploadDialog.java` |
| view results (+ View marked Paper)   | `ui/student/ViewResultsPanel.java` |
| View submission history              | `ui/student/SubmissionHistoryPanel.java` |

Package layout:
```
com.ams
 ├─ Main.java              entry point
 ├─ db/                    AppConfig (db.properties loader), DBConnection
 ├─ model/                 plain data classes matching each DB table
 ├─ dao/                   one Data-Access-Object class per table, all JDBC/SQL lives here
 ├─ service/                AuthService (login/logout)
 ├─ util/                  PasswordUtil, Session, FileStorage
 └─ ui/
     ├─ LoginFrame.java
     ├─ common/            shared dashboard shell, profile screen, styling
     ├─ admin/              7 screens
     ├─ teacher/            4 screens + 2 dialogs
     └─ student/            4 screens + 1 dialog
```

## 1. Prerequisites

- **Java 17 or newer (JDK, not just JRE)** on every lab PC that will run the app.
- **Maven** (to build the runnable jar) - only needed on the machine you build on, not every lab PC.
- **MySQL 8+** installed on ONE PC in the lab (the "server"). The rest just need network access to it.
- **mysqldump** available on whichever PC will perform backups (normally the server itself - it ships with MySQL Server, so this is usually already there).

## 2. Set up the database (on the server PC)

```bash
mysql -u root -p < sql/01_schema.sql
mysql -u root -p < sql/02_dummy_data.sql
```

Then create a dedicated, less-privileged app account instead of using `root` day-to-day:

```sql
CREATE USER 'ams_app'@'%' IDENTIFIED BY 'choose_a_strong_password';
GRANT ALL PRIVILEGES ON ams_db.* TO 'ams_app'@'%';
FLUSH PRIVILEGES;
```

`'%'` allows connections from any host on the network - fine for a closed lab LAN.
If MySQL's `bind-address` is set to `127.0.0.1` in `my.cnf`/`my.ini`, change it to
`0.0.0.0` (or your lab's subnet) and restart MySQL, or other PCs won't be able to reach it.

Test logins seeded by `02_dummy_data.sql` (see the file for the full list):
- Admin: `isuru.b` / `admin123`
- Teacher: `farah.j` / `teach123`
- Student: `alice.p` / `stud123`

## 3. Set up shared file storage (on the server PC, or any shared drive)

Assignment files, submissions, and marked papers are stored as files on disk, with
just the path saved in the database. Every lab PC needs to see the *same* folder, so:

1. On the server PC, create a folder, e.g. `C:\ams_files` (Windows) or `/srv/ams_files` (Linux).
2. Share it on the network (Windows: right-click → Properties → Sharing; Linux: Samba/NFS).
3. Every lab PC's `db.properties` should point `storage.path` at that shared location,
   e.g. `\\SERVER-PC\ams_files` on Windows clients.

## 4. Build the app

```bash
cd ams-swing
mvn clean package
```

This produces `target/ams-swing.jar` - a single "fat jar" with the MySQL driver
bundled in, so lab PCs don't need Maven installed at all, just a JRE.

**No internet on the lab PCs / can't use Maven?** Download
`mysql-connector-j-8.4.0.jar` from https://dev.mysql.com/downloads/connector/j/
on any machine with internet, drop it in `lib/`, and compile manually instead:

```bash
javac -d out -cp lib/mysql-connector-j-8.4.0.jar $(find src -name "*.java")
jar cfe ams-swing.jar com.ams.Main -C out . -C lib mysql-connector-j-8.4.0.jar
```

## 5. Deploy to each lab PC

Copy these two things to every lab PC (same folder):
```
ams-swing.jar
config/db.properties   <- edit db.host to the server's IP address on THIS copy
```

Find the server's IP on the server PC: `ipconfig` (Windows) or `hostname -I` (Linux).

Run it:
```bash
java -jar ams-swing.jar
```
(Double-clicking the jar works too, if `.jar` files are associated with `java -jar` on that PC.)

## 6. Everyday use

- **Admin** logs in → creates classes (grades), creates subjects (each subject
  belongs to one grade, e.g. "Grade 10 Mathematics"), creates teacher/student
  accounts, and uses **Assign Subjects to Teachers** to decide who teaches what.
- **Teacher** logs in → creates assignments for subjects they've been assigned
  to teach, grades submissions, checks class performance.
- **Student** logs in → uses **Browse / Enroll Subjects** to see every subject
  in the school and enroll - but the Enroll button only works for subjects
  matching their own grade. Subjects from other grades show up as "Not your
  grade" so they're visible but not joinable. Once enrolled, assignments for
  that subject appear under View Assignments as usual.

### Grade-locked enrollment

Every subject belongs to exactly one grade (`subjects.class_id`). A student's
own grade is `students.class_id`. `BrowseSubjectsPanel` shows all subjects
with a status of `Enrolled` / `Available` / `Not your grade`, and the Enroll
button re-checks the grade match server-side before writing the enrollment -
so this isn't just a UI-level restriction.

## 7. Demo mode - running it all on one PC, no server needed

You don't need a second computer to demo this. Since `db.host` in
`db.properties` can just be `localhost`, everything can run on your own
machine:

1. Install MySQL locally (e.g. MySQL Community Server, or XAMPP/WAMP which
   bundle it) and run the two SQL scripts from section 2 against it.
2. Leave `storage.path` in `config/db.properties` as a local folder, e.g.
   `./ams_files` (a network share is only needed once you have multiple
   physical PCs).
3. Build once with `mvn clean package` (section 4).
4. Open a terminal and run `java -jar target/ams-swing.jar` two or three
   times - each launch opens its **own independent window** with its own
   login screen, because each is a separate process. Arrange the windows
   side by side and log in as a different role in each:
   - Window 1 → log in as `isuru.b` (admin) → assign a subject to a teacher.
   - Window 2 → log in as `farah.j` (teacher) → create an assignment for
     that subject.
   - Window 3 → log in as `alice.p` (student) → enroll in the subject,
     view the assignment, upload a submission.
   - Switch back to Window 2 → grade the submission.
   - Switch back to Window 3 → check the result.

No code changes are needed for this - it's exactly how the app already works,
just demonstrated with multiple windows on one screen instead of multiple
physical PCs. When you're ready to actually deploy it in the lab, the only
thing that changes is `db.host`/`storage.path` in `db.properties` on each PC.

## Notes, simplifications, and good next steps

- **Enrollment/teaching-assignment management** (which students take which
  subject, which teacher teaches which subject) has DAOs (`EnrollmentDAO`,
  `TeachingDAO`) ready, but no dedicated admin screen yet - ask and I'll add
  "Assign Teacher to Subject" / "Enroll Students in Subject" panels.
- **Passwords** are hashed with SHA-256. That's a reasonable step up from
  plaintext for an internal lab tool; if this ever leaves the school network,
  switch to bcrypt/argon2 (e.g. via the jBCrypt library).
- **Backup Database** requires `mysqldump` on PATH of whichever PC clicks the
  button - simplest to only use this feature from the server PC itself.
- Each DAO method opens/closes its own JDBC connection - simple and fine for
  a lab-sized user base; if you scale up significantly, consider a connection
  pool (e.g. HikariCP).
