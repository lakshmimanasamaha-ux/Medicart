# MediCart – Final Project Report

## Project overview

MediCart is a Java 21 and MySQL console-based online pharmacy management application. It manages customer, medicine, warehouse, stock, prescription and order records. It demonstrates prescription holds, stock validation, expiry monitoring, reports, concurrency and database CRUD operations.

## Sprint 1 – Database

The project uses the six case-study tables: Customer, Medicine, Warehous, Stock, Prescription and Order. The SQL scripts create keys and constraints, insert sample data and provide verification queries. The stock seed creates 200 rows from 20 medicines × 10 warehouses.

## Sprint 2 – Object-oriented programming

Entity classes use encapsulation, constructors, accessors, inheritance, abstraction, polymorphism and composition. `Medicine` is abstract; OTC and prescription medicines extend it. Domain rules cover price validation, expiry, prescription approval/rejection, stock reservation/release, warehouse capacity and order holds.

## Sprint 3 – Advanced Java

Six service interfaces define 30 CRUD methods. Seven custom exceptions represent pharmacy business errors. `ReportGenerator` implements six collection-based reports. `ConcurrencyDemo` implements parallel warehouse stock lookup, bulk expiry sweep, prescription queue processing and dashboard loading.

## Sprint 4 – JDBC, testing and integration

`PropertyUtil`, `DBConnection` and `DatabaseContext` provide database configuration and connection/transaction support. Six JDBC service classes implement the CRUD contracts through `CrudRepository` and `PreparedStatement`. `MainModule` provides the loop-driven console menu, including pharmacist approval/rejection and shipment validation. JUnit 5 tests cover TC01–TC10 and additional positive, negative and boundary cases.

## Prescription verification

New prescriptions are saved with Pending status. The pharmacist can view the pending queue and approve or reject a prescription. The JDBC service updates only records whose current status is Pending, recording reviewer ID and verification date. A second decision is rejected. An order linked to a pending or rejected prescription is changed to On Hold and cannot be shipped by the database-backed shipment method.

## How to run

See the root `README.md`. In short: install JDK 21, Maven and MySQL; run `sql/sprint1_schema_and_seed.sql`; copy `db.properties.example` to `db.properties`; then run `mvn clean test`, `mvn package` and `java -jar target/medicart-final-1.0.0.jar`.

## Verification status

Production Java sources compiled successfully with JDK 21. Test source syntax compiled against temporary JUnit/Mockito API stubs, and domain smoke checks plus console startup/exit checks passed. Maven was not installed in the preparation environment, and no MySQL server was configured, so actual JUnit execution and live MySQL integration have not been claimed as passed. Run the commands in README on the evaluation computer.

## Schema limitations retained from the case study

The specified database has six tables and no OrderItem table, no order warehouse fulfilment column and no prescription upload-date column. These values can exist in the domain model/in-memory report input but cannot be reloaded from the unchanged schema. The project documents this boundary instead of silently altering the case-study ER model.
