# Online Exam Portal

A desktop app for running multiple-choice exams, built with JavaFX and Oracle Database. Teachers create exams from a PDF of questions, students take them against a timer, and results are graded as soon as they submit.

| Taking an exam | Teacher dashboard |
| --- | --- |
| ![Exam screen with timer and options](docs/attempt-exam.png) | ![Teacher dashboard listing exams](docs/teacher-dashboard.png) |

## Features

- **Students** see the available exams, move between questions without losing answers, and view their results. An exam submits itself when time runs out, and each exam can be submitted once.
- **Teachers** create scheduled exams from a PDF and see how their students did. "Upload Questions PDF" makes an exam with no schedule or time limit.
- **Admins** view all students, teachers and results.

## Setup

You need JDK 21 or newer and an Oracle database, such as the free Oracle Database XE. Maven is included through `mvnw`.

1. As an administrator, create a database user for the app. Don't use `SYSTEM`.

   ```sql
   ALTER SESSION SET CONTAINER = XEPDB1;
   CREATE USER exam_portal IDENTIFIED BY "choose-a-password" QUOTA UNLIMITED ON USERS;
   GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO exam_portal;
   ```

2. Connect as `exam_portal` and run [`db/schema.sql`](db/schema.sql). To start over later, run `db/drop_schema.sql` first. It deletes all the app's data.

3. Set the connection details and start the app (PowerShell):

   ```powershell
   $env:EXAM_DB_USER = "exam_portal"
   $env:EXAM_DB_PASSWORD = "choose-a-password"
   .\mvnw javafx:run
   ```

   On macOS or Linux, use `export` and `./mvnw javafx:run`. The app connects to `jdbc:oracle:thin:@//localhost:1521/XEPDB1` unless you set `EXAM_DB_URL`.

### Demo logins

| Role | Username | Password |
| --- | --- | --- |
| Admin | `admin` | `admin123` |
| Teacher | `ravi` | `teach101` |
| Teacher | `sita` | `teach102` |
| Student | `karthik` | `stud123` |
| Student | `meena` | `stud234` |

These are for trying the app out. Remove them before real use.

There is no sign-up screen, so new users are added with SQL. Passwords are stored as salted PBKDF2 hashes. After building, this prints one to put in the `password` column:

```
java -cp target/classes Utils.PasswordHasher
```

## Question PDF format

Start each question on a new line with its number. Every question needs four options and an answer:

```
1. Which keyword prevents a class from being extended?
A) static  B) final  C) private  D) sealed
Answer: B
```

If a question doesn't fit, the import stops, names the question, and saves nothing. Scanned PDFs won't work because they contain no text.

## Tests

```
./mvnw test
```

The tests use an in-memory H2 database in Oracle mode, so they don't need Oracle. The screen tests open real windows for a few seconds and are skipped on machines without a display.

## Project layout

| Path | Contents |
| --- | --- |
| `src/main/java/GUI` | Login and admin screens |
| `src/main/java/Student` | Student screens, exam attempts |
| `src/main/java/Teacher` | Teacher screens, PDF import |
| `src/main/java/Utils` | Question parser, grading, schedule, password hashing |
| `src/main/resources` | FXML layouts |
| `db` | Oracle schema and demo data |

## Limitations

The app talks to the database directly, so anyone with the database credentials can read the answers. Use it for learning and demos, not for exams that count.
