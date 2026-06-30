# Vehicle Rental Management System

A Java Swing desktop application for managing a vehicle rental fleet backed by MySQL via JDBC.

---

## Features

| Section | What you can do |
|---------|----------------|
| **Dashboard** | Live summary cards — total fleet, available, rented, total revenue |
| **Vehicles** | Add, edit, delete vehicles (Car / Bike / Truck) |
| **Rent** | Rent any available vehicle; see live cost estimate |
| **Return** | Mark a rented vehicle as returned |
| **History** | Full rental history with active-rental highlighting |

---

## Prerequisites

| Requirement | Where to get it |
|-------------|----------------|
| JDK 11 or later | https://adoptium.net |
| MySQL 8.x | https://dev.mysql.com/downloads/ |
| FlatLaf JAR | https://www.formdev.com/flatlaf/ → **flatlaf-x.x.x.jar** |
| MySQL Connector/J JAR | https://dev.mysql.com/downloads/connector/j/ → **mysql-connector-j-x.x.x.jar** |

---

## Setup Steps

### 1 — Create the database

```sql
mysql -u root -p < schema.sql
```

This creates the `vehicle_rental` database, the `vehicles` and `rentals` tables, and inserts 5 seed vehicles.

### 2 — Add JARs to the `lib/` folder

```
VEHIREGI/
  lib/
    flatlaf-3.x.x.jar
    mysql-connector-j-8.x.x.jar
```

### 3 — Edit `db.properties`

Open `db.properties` in the project root and set your MySQL credentials:

```properties
db.url=jdbc:mysql://localhost:3306/vehicle_rental?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=YOUR_MYSQL_PASSWORD
```

### 4 — Compile and run

```bat
compile.bat
```

The script will:
1. Detect the JAR filenames automatically
2. Compile all Java sources (`src/` → `out/`)
3. Copy `db.properties` to the output directory
4. Launch the application

---

## Project Structure

```
VEHIREGI/
├── src/
│   ├── model/
│   │   ├── Rentable.java        — Interface (abstraction layer)
│   │   ├── Vehicle.java         — Abstract base class
│   │   ├── Car.java             — Concrete: long-stay discount pricing
│   │   ├── Bike.java            — Concrete: flat daily rate
│   │   ├── Truck.java           — Concrete: surcharge-based pricing
│   │   └── RentalRecord.java    — POJO for rental transactions
│   ├── dao/
│   │   ├── DBConnection.java    — Singleton JDBC connection
│   │   └── VehicleDAO.java      — All SQL / CRUD operations
│   ├── service/
│   │   ├── RentalException.java — Custom checked exception
│   │   └── RentalService.java   — Business rules layer
│   ├── ui/
│   │   ├── MainFrame.java       — Root JFrame + sidebar navigation
│   │   ├── DashboardPanel.java  — Summary stat cards
│   │   ├── VehiclePanel.java    — Fleet table + add/edit/delete
│   │   ├── RentPanel.java       — Rent form with cost preview
│   │   ├── ReturnPanel.java     — Return form
│   │   └── HistoryPanel.java    — Rental history log
│   └── util/
│       ├── VehicleFactory.java  — Static factory for Vehicle subclasses
│       └── UIConstants.java     — Centralised colours / fonts / spacing
├── lib/                         — (place JARs here)
├── schema.sql                   — DDL + seed data
├── db.properties                — DB credentials (edit before running)
├── compile.bat                  — Windows build & run script
└── README.md
```

---

## OOP Design Summary

| Concept | Implementation |
|---------|---------------|
| **Interface** | `Rentable` — `calculateRent()`, `isAvailable()`, `markAsRented()`, `markAsReturned()` |
| **Abstract class** | `Vehicle implements Rentable` — shared state, `calculateRent()` abstract |
| **Inheritance** | `Car`, `Bike`, `Truck` extend `Vehicle` |
| **Polymorphism** | Each subclass overrides `calculateRent()` with distinct logic |
| **Encapsulation** | All fields `private`; accessed via getters/setters |
| **Custom exception** | `RentalException` — thrown by service, caught by UI |
| **Layering** | GUI → RentalService → VehicleDAO → MySQL |

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| "db.properties not found" | Ensure `db.properties` is in the project root and `compile.bat` has copied it to `out/` |
| "Communications link failure" | MySQL is not running — start the MySQL service |
| "Access denied for user" | Wrong password in `db.properties` |
| FlatLaf JAR missing | Download and place in `lib/` as described above |
