# AcadPulse

**Smart Student Attendance & Performance Tracking System**

A desktop application built with Java Swing and SQLite for managing student records, tracking attendance, recording exam marks, and generating performance analytics — designed for faculty and administrators at educational institutions.

---

## Features

**Student Management** — Full CRUD operations with auto-generated student IDs, class/section organization, and search functionality across name, ID, email, and phone.

**Attendance Tracking** — Mark attendance by date and subject with present/absent/late status. Tracks per-subject attendance percentages and flags students below the 75% threshold.

**Marks & Grading** — Record exam scores (midterm, final, assignment, quiz, practical) with automatic grade computation (A+ through F). Live grade preview while entering marks. Edit and delete records by tracked database IDs.

**Analytics Engine** — Weak subject detection (below 50%), strong subject recognition (above 85%), low attendance alerts, and class-wide performance summaries. Subject-wise bar charts rendered with Java2D Graphics.

**Report Generation** — Export student performance reports as TXT files containing marks tables, attendance summaries, grade breakdowns, and smart alerts.

**Authentication** — Role-based login (Admin/Teacher) with SHA-256 password hashing. Session management throughout the application.

---

## Architecture

```
com.acadpulse
├── main/          Main.java (entry point)
├── db/            DBConnection (thread-safe singleton), DatabaseInitializer (schema + seeds)
├── model/         Student, Attendance, Marks, Subject, User (POJOs)
├── dao/           StudentDAO, AttendanceDAO, MarksDAO, SubjectDAO, UserDAO (JDBC)
├── service/       StudentService, AttendanceService, MarksService, AuthService, AnalyticsService
├── ui/            LoginScreen, MainFrame, DashboardPanel, StudentPanel, AttendancePanel,
│                  MarksPanel, AnalyticsPanel, ReportPanel
└── util/          UITheme (design system), ValidationUtil, ReportGenerator
```

The project follows a layered architecture: **UI (Swing)** → **Service (business logic & validation)** → **DAO (JDBC queries)** → **SQLite database**. Each layer is independently testable and maintains clear separation of concerns.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| GUI | Java Swing + Java2D |
| Database | SQLite via JDBC (`sqlite-jdbc-3.51.3.0`) |
| Security | SHA-256 password hashing |
| Reports | FileWriter / BufferedWriter (TXT export) |

---

## Database Schema

Five normalized tables with foreign key constraints and cascading deletes:

- **users** — login credentials, roles (ADMIN/TEACHER), hashed passwords
- **students** — student ID, name, contact info, class, section, enrollment date
- **subjects** — subject name, code, associated class
- **attendance** — student × subject × date with status, marked-by reference
- **marks** — student × subject × exam type with obtained/total marks and exam date

---

## Getting Started

### Prerequisites

- Java 21 (JDK)
- Any Java IDE (IntelliJ IDEA, Eclipse, VS Code)

### Setup

1. Clone the repository
   ```bash
   git clone https://github.com/your-username/AcadPulse.git
   cd AcadPulse
   ```

2. Add `lib/sqlite-jdbc-3.51.3.0.jar` to your project's build path

3. Run `com.acadpulse.main.Main`

4. The database (`acadpulse.db`) is created automatically on first run with seed data

### Default Login Credentials

| Username | Password | Role |
|----------|----------|------|
| `admin` | `admin123` | ADMIN |
| `teacher` | `teacher123` | TEACHER |

---

## Java Concepts Demonstrated

- **OOP** — Encapsulation in model classes, inheritance in UI components, polymorphism in service layer
- **Collections Framework** — HashMap, ArrayList, LinkedHashMap for analytics aggregation and data processing
- **JDBC** — Parameterized queries with PreparedStatement, try-with-resources for resource management
- **Exception Handling** — Custom validation errors, SQL exception handling with meaningful error messages
- **File I/O** — BufferedWriter/FileWriter for report generation
- **Swing GUI** — CardLayout navigation, custom table models, GridBagLayout forms, Java2D bar charts
- **Concurrency** — Synchronized singleton database connection for SwingWorker thread safety

---

## Project Structure

```
AcadPulse/
├── src/
│   └── com/acadpulse/
│       ├── main/        # Application entry point
│       ├── db/          # Database connection & schema initialization
│       ├── model/       # Data model classes (5 POJOs)
│       ├── dao/         # Data access objects (5 DAOs)
│       ├── service/     # Business logic & validation (5 services)
│       ├── ui/          # Swing GUI panels (8 screens)
│       └── util/        # Theme, validation, report utilities
├── lib/
│   └── sqlite-jdbc-3.51.3.0.jar
├── reports/             # Generated student reports (TXT)
├── docs/                # Setup guide
└── acadpulse.db         # SQLite database (auto-created)
```

---

## Team

Built as a university PBL project at **Graphic Era University, Dehradun**.

| Name | Role |
|------|------|
| Arjit Mishra | Team Lead — Architecture, Database, Analytics, Code Review |
| Rishabh Ahuja | Attendance Module, Report Generation |
| Praveen Singh | Student Module, UI Theme, Charts |
| Naman Chaudhary | Marks Module, Login & Security |

---

## License

This project was built for academic purposes as part of a Java PBL course.
