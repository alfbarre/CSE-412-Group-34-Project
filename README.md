# CSE 412 Fall 2026 Group 34 Project - Student Grade Manager

Student Grade Manager is a command-line application developed for CSE 412: Database Management. The application allows users to interact with a PostgreSQL database through a text-based menu and interactive prompts.

## Team Members

- Alfonso Barrera
- John Ixcoy
- Sultan Almotiri

## Features

### Student Management
- Add, view, update, and delete students.
- Automatically assign student IDs.

### Instructor Management
- Add, view, update, and delete instructors.
- Automatically assign instructor IDs.

### Course Management
- Add, view, update, and delete courses.
- Automatically assign course IDs.
- Assign and reassign instructors to courses.

### Enrollment and Grade Management
- Enroll students in courses.
- View all enrollments.
- View individual student grades.
- View course rosters.
- Assign, update, and clear grades.
- Remove student enrollments.
- Prevent duplicate enrollments.

## Technology Stack

- Java 21
- Apache Maven
- PostgreSQL
- PostgreSQL JDBC Driver

## Requirements

- Java Development Kit (JDK) 21
- Apache Maven
- PostgreSQL 18
- Git
- IntelliJ IDE (optional but recommended and used for development)
- pgAdmin (optional)

## Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/alfbarre/CSE-412-Group-34-Project.git
cd CSE-412-Group-34-Project
```
### 2. Set Up the Database

Ensure PostgreSQL is installed and running.

#### Using pgAdmin

1. Connect to your local PostgreSQL server in pgAdmin.
2. Right-click Databases and select Create > Database.
3. Create a new, empty database named `CSE412_Group34`.
4. Right-click the newly created database and select Restore.
5. Set the format to Plain.
6. Browse to `database/CSE412_Group34.sql` within the cloned repository.
7. Leave the remaining settings at their defaults and click Restore.
8. Refresh the database once restoration is complete.

#### Using the Command Line

Create a new, empty database named `CSE412_Group34`:

```bash
createdb -h localhost -U postgres CSE412_Group34
```

Restore the provided SQL backup by running the following command from the project root:

```bash
psql -X -v ON_ERROR_STOP=1 -h localhost -U postgres -d CSE412_Group34 -f database/CSE412_Group34.sql
```

Enter your PostgreSQL password when prompted.

The SQL backup contains the database schema, constraints, and sample data developed during Phase 02.

The restored database should contain:

| Table | Records |
|-------|---------|
| student | 10 |
| instructor | 5 |
| course | 8 |
| enrolled | 20 |

If PostgreSQL uses a different username, hostname, or port, adjust the commands accordingly.

### 3. Run the Application

#### Using IntelliJ IDEA

1. Open the project directory in IntelliJ IDEA.
2. Configure the project SDK to Java 21.
3. Allow Maven to download the required dependencies.
4. Open `src/main/java/org/example/Main.java`.
5. Click the green Run icon next to the `main()` method.

If the Run icon is unavailable, open the Maven tool window on the right sidebar and select Reload All Maven Projects.

#### Using Maven

Ensure Maven is installed and available from your terminal.

From the project root, run:

```bash
mvn compile exec:java "-Dexec.mainClass=org.example.Main"
```

## Database Configuration

When the application starts, the following menu is displayed:

```text
--- Database Connection ---
1. Connect using saved configuration
2. Connect manually
0. Exit
```

### Option 1: Saved Configuration

Copy `db.properties.example` to a new file named `db.properties` in the project root.

Update the file with your local PostgreSQL connection information:

```properties
db.url=jdbc:postgresql://localhost:5432/CSE412_Group34
db.user=postgres
db.password=YOUR_POSTGRESQL_PASSWORD
```

Select option 1 when starting the application.

(The `db.properties` file is excluded from Git version control to prevent database credentials from being committed.)

### Option 2: Manual Connection

Select option 2 and enter your PostgreSQL connection information when prompted.

The application provides the following default values:

| Setting | Default Value |
|---------|---------------|
| Host | localhost |
| Port | 5432 |
| Database | CSE412_Group34 |
| Username | postgres |

Press Enter to accept a default value. Enter your PostgreSQL password when prompted.
(Note that the password will be typed in plaintext in IntelliJ :( ...)

A configuration file is not required when connecting manually.

## Using the Application

After successfully connecting to the database, the main menu is displayed:

```text
==============================
    STUDENT GRADE MANAGER
==============================
1. Manage Students
2. Manage Instructors
3. Manage Courses
4. Manage Enrollments and Grades
0. Exit
```

Select an option to access its corresponding management menu.

## Database Design

The application uses four relational tables:

- `student` - Stores student information.
- `instructor` - Stores instructor information.
- `course` - Stores course information and assigned instructors.
- `enrolled` - Stores student-course relationships and grades.

The database itself enforces primary key, foreign key, unique, NOT NULL, and CHECK constraints.

The `enrolled` table uses a composite primary key consisting of `student_id` and `course_id` to prevent duplicate enrollments.

Grades are stored as integers between 0 and 100. A NULL grade represents an unassigned grade.

## Project Structure

```text
CSE-412-Group-34-Project/
├── database/
│   └── CSE412_Group34.sql
├── src/
│   └── main/
│       └── java/
│           └── org/
│               └── example/
│                   ├── Main.java
│                   ├── Database.java
│                   ├── StudentManager.java
│                   ├── InstructorManager.java
│                   ├── CourseManager.java
│                   └── EnrollmentManager.java
├── db.properties.example
├── .gitignore
├── pom.xml
└── README.md
```

## Project Status

- Phase 01: Application Requirements and Database Design - Complete
- Phase 02: Database Implementation - Complete
- Phase 03: Application Development - Complete

Thank you! :)
