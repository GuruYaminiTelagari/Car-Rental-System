# Car Rental System

A desktop application built with **Java Swing**, **MySQL**, and **JDBC**. It supports customer registration/login, live vehicle availability, bookings, cancellations, and an administrator console for car and booking management.

## Setup

1. Install MySQL Server and create the database by running `database.sql` in MySQL Workbench or the MySQL command line.
2. In `src/main/java/com/carrental/Database.java`, update `URL`, `USER`, and `PASSWORD` if your local MySQL settings differ.
3. Open the project in NetBeans as a Maven project, or run:

```bash
mvn compile exec:java
```

## Demo accounts

| Role | Email | Password |
|---|---|---|
| Administrator | admin@carrental.com | admin123 |
| Customer | aarav@example.com | customer123 |

> This academic/demo application stores passwords as plain text for simplicity. Use hashed passwords (e.g. BCrypt) in a production system.
