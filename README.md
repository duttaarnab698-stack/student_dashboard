# Student Management System Desktop App

Java Swing desktop application using a clean MVC structure, dark theme UI, login screen, sortable JTable, CSV export, and optional MySQL storage through JDBC.

## Features

- Login screen before dashboard
- Add, update, delete and search students
- Display all students in a sortable `JTable`
- Reset form fields
- Input validation for empty fields and email format
- Export student table data to CSV
- Optional MySQL database layer
- In-memory fallback so the app runs even without MySQL

## Login

The first username and password entered in the login screen are saved as the
only allowed account. After that, the same username and password can be used to
log in again.

The login details are stored in:

```text
data/login.properties
```

## Project Structure

```text
src/
  Main.java
  controller/
    LoginController.java
    StudentController.java
  database/
    StudentDatabase.java
  model/
    Student.java
  view/
    LoginView.java
    StudentManagementView.java
    Theme.java
```

## MySQL Setup

This step is optional. Without it, the app runs in memory with sample data.

1. Install MySQL Server.
2. Create the database:

```sql
CREATE DATABASE student_management;
```

3. Update these values in `src/database/StudentDatabase.java` if needed:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/student_management";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "";
```

4. Add MySQL Connector/J to your VS Code Java project classpath.

The app creates the `students` table automatically.

## Run in VS Code

1. Open this folder in VS Code: `a:\project\java`
2. Install the **Extension Pack for Java** if it is not installed.
3. Open `src/Main.java`.
4. Click **Run** above the `main` method.

## Run from Terminal

Compile:

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

Run:

```powershell
java -cp out Main
```

If using MySQL Connector/J from terminal, include the connector jar in the classpath.
