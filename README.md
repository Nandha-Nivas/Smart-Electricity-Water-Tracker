# Smart Electricity & Water Usage Tracker

A JavaFX-based desktop application designed to monitor electricity and water consumption, calculate utility bills, manage tariff rates, and analyze monthly household usage. Developed using Java, JavaFX, JDBC, SQLite, and MySQL.

## Overview

The Smart Electricity & Water Usage Tracker provides a centralized platform for managing household electricity and water consumption.

Users can maintain household information, record meter readings, calculate bills using configurable tariff slabs, monitor payment statuses, and visualize monthly consumption patterns.

The application supports both MySQL and SQLite databases, with automatic SQLite fallback when MySQL is unavailable.

## Features

### 1. Meter Readings & Bill Calculator
- Add, update, delete, and manage meter readings.
- Support for electricity and water consumption.
- Calculate consumed units using previous and current meter readings.
- Validate meter readings and billing month formats.
- Calculate estimated bills before saving readings.
- Support standard slab-based billing, custom rates, and a 10% subsidy calculation.
- Search and filter readings by utility type and billing month.
- Automatically generate a utility bill when a new reading is added.

### 2. Utility Bills & Tariff Management
- View household electricity and water bills.
- Track payment statuses as PAID or UNPAID.
- Update bill payment status.
- Configure electricity and water tariff slabs.
- Store configurable slab rates and fixed charges in the database.

**Default tariff structure:**

| Utility | Consumption Slabs |
|---|---|
| Electricity | 0–100 kWh, 101–300 kWh, Above 300 kWh |
| Water | 0–15 kL, 16–30 kL, Above 30 kL |

### 3. Charts & Monthly Comparison
- Visualize monthly electricity and water consumption using JavaFX Bar Charts.
- Compare total electricity and water usage.
- Display cost distribution using Pie Charts.
- View total consumption and billing summaries.
- Identify high-consumption spikes through usage alerts.

### 4. Usage Analysis & File Reports
- Run monthly consumption analysis in background threads.
- Identify unusual increases in electricity and water consumption.
- Generate monthly usage reports in TXT format.
- Export meter readings into CSV files.
- Load previously saved reports.
- Track analysis status and shared synchronization statistics.
- Calculate total consumption, peak readings, billing costs, and pending unpaid bills.

### 5. Database Management
- Support for MySQL and SQLite using JDBC.
- Automatically create the required database tables.
- Automatically switch to SQLite when MySQL connectivity fails.
- Configure MySQL connection details through the application.
- Maintain household, tariff, meter-reading, and billing records.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Core application development |
| JavaFX 25.0.1 | Desktop user interface |
| JDBC | Database connectivity |
| SQLite | Embedded database |
| MySQL | Relational database |
| MySQL Connector/J 9.1.0 | MySQL connectivity |
| SQLite JDBC 3.45.1.0 | SQLite connectivity |
| SLF4J 2.0.16 | Logging |

## Project Structure

```text
Smart-Electricity-Water-Tracker/
│
├── src/
│   └── tracker/
│       ├── MainApp.java
│       │
│       ├── dao/
│       │   ├── DatabaseConnection.java
│       │   ├── Repository.java
│       │   └── UtilityDao.java
│       │
│       ├── exception/
│       │   ├── DatabaseException.java
│       │   └── InvalidReadingException.java
│       │
│       ├── model/
│       │   ├── Billable.java
│       │   ├── ElectricityReading.java
│       │   ├── ElectricityUtility.java
│       │   ├── MeterReading.java
│       │   ├── User.java
│       │   ├── Utility.java
│       │   ├── UtilityBill.java
│       │   ├── WaterReading.java
│       │   └── WaterUtility.java
│       │
│       └── service/
│           └── ReportAndAnalysisTask.java
│
├── lib/
│   ├── JavaFX libraries
│   ├── MySQL Connector/J
│   ├── SQLite JDBC
│   └── SLF4J libraries
│
├── sql/
│   └── mysql_setup.sql
│
├── run.bat
├── README_VIVA_GUIDE.md
├── README.md
└── .gitignore
```

## Advanced Java Concepts Implemented

This project demonstrates concepts across five Advanced Java units.

| Core Area | Concepts |
|---|---|
| Java Fundamentals | OOP, encapsulation, abstraction, inheritance and interfaces |
| Polymorphism | Method overloading, method overriding, dynamic method dispatch and custom exception handling |
| Advanced Programming | Multithreading, synchronization, event handling and file I/O |
| Database & Collections | JDBC, SQL CRUD operations, joins, aggregation queries, ArrayList, HashMap and Collections |
| Generics & GUI | Generic Repository interface, JavaFX controls, event listeners and charts |

## Getting Started

### Prerequisites

- Windows operating system.
- Java Development Kit (JDK) with `java` and `javac` available in PATH.
- Visual Studio Code or another Java-compatible IDE.

The required JavaFX and JDBC libraries are included in the `lib` directory.

### 1. Clone the Repository

```bash
git clone https://github.com/Nandha-Nivas/Smart-Electricity-Water-Tracker.git
```

### 2. Navigate to the Project

```bash
cd Smart-Electricity-Water-Tracker
```

### 3. Open in VS Code

```bash
code .
```

### 4. Run the Application

Open the VS Code terminal and execute:

```powershell
.\run.bat
```

The batch file automatically:

1. Creates the `bin` directory.
2. Identifies all Java source files.
3. Compiles the source code using the bundled JavaFX libraries.
4. Launches the application through `tracker.MainApp`.

No manual compilation commands are required.

## Database Setup

The application supports two database modes.

**SQLite (Automatic Fallback)**

SQLite is used automatically when the MySQL server is unavailable. The local database is stored in:

```text
utility_tracker.db
```

**MySQL**

MySQL can be configured through the application's DB Settings option.

The application supports automatic creation of the following four tables:

- `users`
- `tariff_rates`
- `meter_readings`
- `utility_bills`

For manual MySQL database setup and sample SQL queries, refer to:

```text
sql/mysql_setup.sql
```

Database credentials are stored in the local `db.properties` configuration file. Do not upload this file or actual database credentials to GitHub.

## Documentation

Additional documentation is available in:

- `README.md` – Project overview, features, technology stack and execution instructions.
- `README_VIVA_GUIDE.md` – Detailed explanation of the Advanced Java concepts implemented in the project.

## Future Enhancements

- Advanced consumption forecasting.
- Improved graphical analytics and reporting.
- Additional household comparison features.
- Enhanced bill analysis and usage recommendations.
- Improved database configuration and management.

## Author

**Nandha Nivas**

GitHub: [Nandha-Nivas](https://github.com/Nandha-Nivas)

---

*Developed as an academic project using Java, JavaFX, JDBC, SQLite and MySQL.*
