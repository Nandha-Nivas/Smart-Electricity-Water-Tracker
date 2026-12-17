# Smart Electricity & Water Usage Tracker

A clean, simple JavaFX + MySQL/SQLite desktop application covering **all 5 Advanced Java units** and built to match the **Outstanding (Max 15 Marks)** project rubric.

---

## How to Run the Project

1. Double-click **`run.bat`** (or run `.\run.bat` from Command Prompt / PowerShell inside `e:\java maxx`).
2. It compiles all source files in `src/` into `bin/` and opens the JavaFX application window.

### Connecting to MySQL Workbench (Optional / Automatic Fallback Included)
- On startup, the app checks **`db.properties`** (`db.mode=MYSQL`).
- If MySQL is running and accepts the credentials in `db.properties`, it connects directly to MySQL and creates the database **`utility_tracker_db`** and all 4 tables automatically.
- If MySQL password differs or MySQL is stopped, the app **automatically falls back to embedded SQLite** (`utility_tracker.db`) so it never crashes during demo!
- You can enter your MySQL password live anytime by clicking **`DB Settings`** in the top toolbar -> **`Test & Connect MySQL`**.
- You can also inspect the tables and sample queries directly in MySQL Workbench using **`sql/mysql_setup.sql`**.

---

## Mapping to All 5 Advanced Java Units (Viva & Descriptive Test Guide)

### Unit 1 – OOP and Java Fundamentals
- **Interface (`Billable`)**: `src/tracker/model/Billable.java`
  - Declares `calculateBill(double units)` and `getUnitName()`.
- **Abstract Class (`Utility`)**: `src/tracker/model/Utility.java`
  - Base abstract class for utility billing with `protected` fields and abstract `calculateBill(double units)`.
- **Inheritance**:
  - `ElectricityUtility` and `WaterUtility` extend `Utility`.
  - `ElectricityReading` (adds `loadKw`) and `WaterReading` (adds `familyMembers`) extend `MeterReading`.
- **Encapsulation**:
  - `User`, `MeterReading`, and `UtilityBill` use `private` fields, constructors, and getters/setters.

### Unit 2 – Polymorphism and Exception Handling
- **Method Overriding (Dynamic Method Dispatch)**:
  - `ElectricityUtility.calculateBill(double units)` and `WaterUtility.calculateBill(double units)` override `Utility.calculateBill(...)` with separate slab tariffs.
  - `ElectricityReading.getExtraDetails()` and `WaterReading.getExtraDetails()` override `MeterReading.getExtraDetails()`.
- **Method Overloading**:
  - Inside `Utility.java`:
    1. `calculateBill(double units)` (abstract / slab-based)
    2. `calculateBill(double units, double customRatePerUnit)` (flat rate)
    3. `calculateBill(double units, double customRatePerUnit, double discountPercent)` (flat rate + subsidy discount)
- **Custom Exception Handling**:
  - `InvalidReadingException` (`src/tracker/exception/InvalidReadingException.java`) catches negative values, `current < previous`, invalid month format (`YYYY-MM`), and empty inputs using `try-catch`.
  - `DatabaseException` (`src/tracker/exception/DatabaseException.java`) wraps JDBC `SQLException` errors cleanly.

### Unit 3 – Advanced Java Programming (Multithreading, Synchronization, Events, File I/O)
- **Multithreading**:
  - `ReportAndAnalysisTask.java` spawns background `Thread` workers (`runMonthlyAnalysisInBackground`, `exportReportToFile`, `exportReadingsToCsv`) and updates the JavaFX UI safely using `Platform.runLater(...)`.
- **Synchronization**:
  - `ReportAndAnalysisTask.recordAnalysisResult(...)`, `getLastAnalysisSummary()`, and `getSharedStatusLine()` use `synchronized` methods to protect shared summary counters across threads.
- **Java File I/O**:
  - Writes `.txt` monthly reports and `.csv` reading exports using `BufferedWriter` & `FileWriter`.
  - Reads saved `.txt` reports back into the UI using `BufferedReader` & `FileReader`.
- **Event Handling**:
  - `MainApp.java` attaches event handlers to `Button`, `MenuItem`, `ComboBox`, `DatePicker`, and `TableView` selection listeners.

### Unit 4 – Database and Collections
- **JDBC & Rich SQL Operations**:
  - `DatabaseConnection.java` manages MySQL & SQLite connections via `DriverManager` and `db.properties`.
  - `UtilityDao.java` performs full CRUD (`INSERT`, `UPDATE`, `DELETE`, `SELECT`), dynamic search/filtering (`LIKE`), bill payment status toggles, tariff slab updates, and `GROUP BY` / `SUM` aggregations across `users`, `tariff_rates`, `meter_readings`, and `utility_bills`.
- **Collections Framework**:
  - `ArrayList<MeterReading>`, `ArrayList<UtilityBill>`, `ArrayList<User>`
  - `HashMap<String, Double>` for month-wise consumption (`getMonthlyUsageMap`) and category cost split (`getCategoryCostMap`).
  - `Collections.sort(...)` (using `Comparable<MeterReading>` and month strings) and `Collections.max(...)` (to find the peak single reading).

### Unit 5 – Generics and JavaFX GUI
- **Generics**:
  - `Repository<T>` (`src/tracker/dao/Repository.java`) is a generic CRUD interface implemented as `public class UtilityDao implements Repository<MeterReading>`.
- **JavaFX Controls & Charts**:
  - `MainApp.java` uses `MenuBar`, `TabPane`, `TitledPane`, `GridPane`, `ComboBox`, `DatePicker`, `TextField`, `Button`, `TableView`, `TextArea`, `BarChart`, and `PieChart`.
