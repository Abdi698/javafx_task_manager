# DerbyFX Task Manager

A simple JavaFX Task Manager application that stores users and tasks in an Apache Derby database.

## Summary

This is a lightweight desktop task-manager built with JavaFX. It provides user signup/login and basic CRUD operations for tasks (create, view, edit, delete) scoped to the logged-in user.

## Features

- User registration and login
- Add, view, edit, delete tasks
- Tasks have title, details and due date
- Uses Apache Derby (network mode) as the persistence layer

## Project Structure

- `src/` — Java source files including `MainApp.java`, `LoginForm.java`, `SignupForm.java`, `TaskManager.java`, `TaskDAO.java`, `Task.java`, `Database.java`, `Session.java`.

## Requirements

- Java 11+ (JDK)
- JavaFX (compatible version for your JDK)
- Apache Derby running in network/server mode

The app expects a Derby server reachable at `jdbc:derby://localhost:1527/Task` and connects using database credentials `ab` / `ab` (see `Database.java`).

## Database Schema (example)

Run the following SQL (using `ij` or any SQL client connected to Derby) to create the minimal schema:

```sql
CREATE TABLE Users (
  Username VARCHAR(100) PRIMARY KEY,
  Password VARCHAR(100),
  FirstName VARCHAR(100),
  MiddleName VARCHAR(100),
  LastName VARCHAR(100),
  Email VARCHAR(200)
);

CREATE TABLE TASKS (
  ID INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  TITLE VARCHAR(255),
  DETAILS CLOB,
  DUE_DATE DATE,
  USERNAME VARCHAR(100)
);

-- Example user
INSERT INTO Users (Username, Password, FirstName, LastName, Email) VALUES ('test', 'test', 'Test', 'User', 'test@example.com');
```

Note: The application connects to the Derby database using the database user `ab` / `ab`. Ensure that the Derby server has a database named `Task` accessible to that account, or adapt `Database.java` to match your environment.

## Build & Run

Recommended: Open the project in NetBeans (this project contains NetBeans metadata) and click Run. NetBeans will handle classpath and JavaFX configuration.

Command-line (general guidance):

1. Ensure the Derby server is running and the `Task` database/schema exists.
2. Compile the sources (from project root):

```bash
javac -d build/classes -cp "path/to/javafx/lib/*;." src/*.java
```

3. Run the application (adjust JavaFX modules/classpath for your JDK):

```bash
java --module-path path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -cp build/classes MainApp
```

If you prefer, use NetBeans to handle the build/run details.

## Notes & Troubleshooting

- If login fails, verify the `Users` table contains a matching username/password.
- If the app cannot connect to the DB, check that Derby is running in network mode at port 1527 and that the `Task` database exists.
- Passwords are stored in plaintext in this prototype — consider hashing for production.

## Next steps (suggested)

- Add hashed password storage
- Provide a bundled embedded Derby option so users don't need a running server
- Improve input validation and error handling

---

Created from the project's Java sources. To upload to GitHub:

1. Initialize a git repo in the project root: `git init`
2. Commit files: `git add . && git commit -m "Initial import: DerbyFX Task Manager"`
3. Create a remote and push.

If you want, I can initialize a git repo and make the initial commit for you.
