# Employee Management System

A console-based **Employee Management System** built using **Core Java**, **JDBC**, **MySQL**, and **Maven**. The project demonstrates CRUD operations, the DAO design pattern, input validation, external configuration management, and clean code organization.

---

## Features

* View all employees
* Search employee by ID
* Add a new employee
* Update employee name and email
* Delete employee with confirmation
* Console-based formatted tables
* Input validation for all user inputs
* External database configuration using `config.properties`

---

## Technologies Used

* Java 21
* JDBC
* MySQL
* Maven
* IntelliJ IDEA

---

# Screenshots

## Main Menu

<p>
    <img alt="home-menu" src="images/home-menu.png" width="950">
</p>

---

## View All Employees

Displays all employees in a formatted console table.

<p>
    <img src="images/employee-list.png" width="950" alt="employee-list">
</p>

---

## Search Employee

Displays complete employee information for a selected Employee ID.

<p>
    <img src="images/employee-details.png" width="850" alt="search-employee">
</p>

---

## Add Employee

Allows selecting a department, entering employee information, salary, and optionally assigning a manager.

<p >
    <img src="images/add-employee-part-1.png" width="900">
</p>
<p >
    <img src="images/add-employee-part-2.png" width="900">
</p>

---

## Delete Employee

Displays employee details and asks for confirmation before deleting the record.

<p align="center">
    <img src="images/delete-employee.png" width="850">
</p>

---

## Project Structure

```text
src
└── main
    ├── java
    │   └── com.maninder.employeemanagement
    │       ├── constants
    │       ├── dao
    │       ├── model
    │       ├── util
    │       └── EmployeeApp.java
    │
    └── resources
        ├── config.properties.example
        └── config.properties (ignored)
```

---

## Architecture

```text
EmployeeApp (Console UI)
          │
          ▼
     EmployeeDAO
          │
          ▼
     MySQL Database
```

Utility classes:

* `DBUtils`
* `ConfigUtil`
* `ConsoleTableUtils`
* `ConsoleDetailUtils`

---

## Database

The project uses two database tables:

* Employees
* Departments

Employee information is retrieved using SQL JOIN queries to display department names and manager names.

## Database Schema

### Employees

| Column | Type |
|---------|------|
| employee_id | INT |
| employee_name | VARCHAR |
| email | VARCHAR |
| salary | DECIMAL |
| department_id | INT |
| manager_id | INT |

### Departments

| Column | Type |
|---------|------|
| department_id | INT |
| department_name | VARCHAR |

---

## Current Functionality

### View Employees

Displays all employees in a formatted table.

### Search Employee

Search employee using Employee ID.

### Add Employee

Allows entering:

* Department
* Name
* Email
* Salary
* Optional Manager

### Update Employee

Currently supports updating:

* Employee Name
* Employee Email

### Delete Employee

Deletes an employee after confirmation.

---

## Input Validation

The application validates:

* Positive integer values
* Employee name
* Email format
* Salary

  * Positive value
  * Maximum allowed value
  * Precision
  * Decimal scale
* Department ID
* Manager ID

---

## Configuration

Create a local configuration file:

```text
src/main/resources/config.properties
```

using the provided template:

```text
src/main/resources/config.properties.example
```

Example:

```properties
db.url=jdbc:mysql://localhost:3306/employee_db
db.username=user_name
db.password=your_password
```

The actual `config.properties` file is excluded from version control using `.gitignore`.

---

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/maninder-kaur-21/employee-management-system.git
```

### 2. Configure the database

Copy:

```text
config.properties.example
```

to

```text
config.properties
```

and update your MySQL credentials.

### 3. Create the database

Create the required MySQL database and tables.

### 4. Run the application

Run `EmployeeApp.java`.

---

## Future Improvements

* Update employee department
* Update employee manager
* Department CRUD operations
* Service layer
* Logging framework (SLF4J / Logback)
* Unit testing (JUnit)
* Spring Boot REST API
* Docker support

---

## Learning Objectives

This project was built to practice:

* Core Java
* Object-Oriented Programming
* JDBC
* MySQL
* Maven
* DAO Design Pattern
* Input Validation
* Exception Handling
* Console Application Development
* Clean Code Principles

---

## Author

**Maninder Kaur**

GitHub: https://github.com/maninder-kaur-21
