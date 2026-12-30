# Java UI-Based Application Using MySQL

## NetBeans Desktop Project

## 📌 Project Description

This project is a Java-based desktop application developed using NetBeans IDE.
It provides a graphical user interface (GUI) built with Java Swing and uses MySQL as the backend database.

The application lets a registered user log in, add student records and view or search them, using JDBC with prepared statements.

## 🛠️ Technologies Used

- Java (JDK 17 or higher)
- Java Swing (GUI)
- MySQL Database
- JDBC (Java Database Connectivity)
- NetBeans IDE

## 🎯 Objectives

- To understand Java GUI programming
- To connect Java application with MySQL database
- To insert and query records safely using JDBC prepared statements
- To develop a user-friendly desktop application

## 📂 Project Structure
```
UI-StudentRecordSystem/
├── src/studentmanagementsystem/
│   ├── StudentManagementSystem.java  # Entry point (opens LoginForm)
│   ├── DBConnection.java             # JDBC connection (settings from env vars)
│   ├── Validation.java               # Input validation helpers
│   ├── PasswordHasher.java           # Salted PBKDF2 password hashing
│   ├── StudentTableFormatter.java    # Text table used by ViewStudent
│   ├── LoginForm / RegisterForm      # Account screens
│   ├── Menu                          # Main menu
│   ├── SaveDetailForm                # Add a student record
│   └── ViewStudent                   # List / search student records
├── test/studentmanagementsystem/     # Unit tests (no external deps)
├── db/schema.sql                     # MySQL schema
├── db/sample_data.sql                # Optional demo students
├── lib/                              # Put mysql-connector-j.jar here (git-ignored)
├── nbproject/, build.xml             # NetBeans / Ant project files
└── Makefile                          # Build without NetBeans
```

## ⚙️ Software Requirements

- Java JDK 17 or newer
- MySQL Server 8+
- MySQL Connector/J
- NetBeans IDE (optional – the Makefile works without it)

## 🗄️ Database Setup

```bash
mysql -u root -p < db/schema.sql
mysql -u root -p studentdb < db/sample_data.sql   # optional demo students
```

Download MySQL Connector/J and save it as `lib/mysql-connector-j.jar`
(see `lib/README.md`); the Makefile and the NetBeans project both use that path.

Credentials are **not** stored in the code. Set them as environment variables
before running the app (defaults shown):

| Variable      | Default                                   |
|---------------|-------------------------------------------|
| `SRS_DB_URL`  | `jdbc:mysql://localhost:3306/studentdb?connectTimeout=5000` |
| `SRS_DB_USER` | `root`                                    |
| `SRS_DB_PASS` | *(empty)*                                 |

## ▶️ How to Run the Project

**From the command line**

```bash
export SRS_DB_PASS=your_mysql_password
make help                                         # list the targets
make test                                         # run unit tests
make run                                          # launch the GUI (uses lib/mysql-connector-j.jar)
make run MYSQL_JAR=/path/to/mysql-connector-j.jar # ...or a jar elsewhere
make jar                                          # build out/StudentRecordSystem.jar
java -jar out/StudentRecordSystem.jar             # run it (finds lib/mysql-connector-j.jar)
```

The Makefile compiles with `--release 17`, so the classes and jar run on any
Java 17+ runtime even if you build with a newer JDK.

If MySQL is not running, the app reports a connection error after about
5 seconds (`connectTimeout=5000` in the default URL) instead of freezing.

**From NetBeans**: File → Open Project, add the MySQL Connector JAR to
Libraries, set the environment variables, then Run.

**From Windows PowerShell**

The Makefile is not required. Set the database password and compile directly
with the JDK:

```powershell
$env:SRS_DB_PASS = "your_mysql_password"
New-Item -ItemType Directory -Force out/classes | Out-Null
javac --release 17 -encoding UTF-8 -d out/classes src/studentmanagementsystem/*.java
java -cp "out/classes;lib/mysql-connector-j.jar" studentmanagementsystem.StudentManagementSystem
```

## 🩺 Troubleshooting

| Message or symptom | What to check |
|--------------------|---------------|
| MySQL JDBC driver not found | Put Connector/J in `lib/mysql-connector-j.jar`, or pass `MYSQL_JAR=...` to `make run`. |
| Access denied for user | Check `SRS_DB_USER` and `SRS_DB_PASS` in the same terminal that starts the app. |
| Unknown database `studentdb` or missing table | Run `db/schema.sql` first. |
| Communications link failure | Start the MySQL server and check the host and port in `SRS_DB_URL`. |
| Needs a graphical desktop session | Launch the app from a desktop session; `make test` also works without a display. |

## 🔐 Passwords

Login passwords are stored as salted PBKDF2-HMAC-SHA256 hashes
(`pbkdf2$<iterations>$<salt>$<hash>`), never as plain text.

Accounts created with an older version of the app hold a plain-text
password. They can still log in, and on that first successful login the
stored value is replaced with a hash automatically. To clear old
plain-text rows without waiting for a login, delete them
(`DELETE FROM users WHERE password NOT LIKE 'pbkdf2$%';`) and re-register.

## ✅ Input Validation

| Field               | Rule                                        |
|---------------------|---------------------------------------------|
| Registration Number | letters, digits, `-` (at least one letter or digit); up to 20 chars; stored upper-case |
| Full Name           | 2–100 characters: letters (including accent marks), spaces, `.`, `'`, `-`; starts with a letter; repeated spaces collapsed and typographic apostrophes converted |
| Year                | whole number 1–5                            |
| Semester            | whole number 1–10; must match the year (year 1: 1–2, year 2: 3–4, … year 5: 9–10) |
| CGPA                | 0–10, at most 2 decimal places (e.g. `8.75`) |
| Username            | 3–30 letters, digits, `_`, `.`              |
| Password            | 6–128 characters, not only spaces           |

## 🖥️ User Interface

- Designed using Java Swing
- Created using NetBeans GUI Builder
- Simple and interactive layout

**Keyboard shortcuts**

- Login / Register: press Enter in either field to submit.
- Add Student: Enter moves to the next field; Enter in CGPA saves. After a
  save the cursor goes back to Registration Number for the next entry.
- View Students: Enter in the search box runs the search. "Load Students"
  ends with a count (e.g. `5 students`) or `No students found.`

## ✨ Features

- Login and registration (hashed passwords)
- Add a student record
- View all students, or search one by registration number
- Input validation and clear error messages (duplicate keys, missing JDBC driver)

## 🧪 Testing

`make test` compiles the project and runs every `*Test` class under `test/`
(dependency-free, no database or GUI needed):

- `ValidationTest`: form input rules
- `PasswordHasherTest`: hashing, verification, malformed values
- `StudentTableFormatterTest`: table layout (including 20-character reg numbers), CGPA formatting and the summary line
- `DBConnectionTest`: env-var fallback, JDBC URL check and the missing-driver message

The Swing forms and SQL itself are tested manually against a local MySQL.

## 🚀 Future Enhancements

- Update and delete student records
- Improved UI using JavaFX
- Data export functionality
- Role-based access control

## 👨‍💻 Developed By

Aniket Mahto

## 📄 License

Released under the MIT License (see `LICENSE`). Built as an educational project.
