# MediCart – Case-study task mapping

This checklist follows the four-sprint plan and task IDs in the supplied MediCart case study. Java naming conventions are used (`camelCase`).

## Sprint 1 – Database

| Task | Case-study requirement | Project location / evidence |
|---|---|---|
| S1-T1 | Repository and layered project structure | `pom.xml`, `src/main/java/com/medicart/{entity,dao,exception,util,main}`, `src/test/java` |
| S1-T2 | Six entities and five relationships in ER diagram | `docs/medicart_er_diagram.png` |
| S1-T3 | DDL for Customer, Medicine, Warehous, Stock, Prescription and Order with keys and constraints | `sql/sprint1_schema_and_seed.sql` |
| S1-T4 | At least 10 rows per table and at least 200 in the highest-volume table | Seed script: 10 customers, 20 medicines, 10 warehouses, 200 stock rows, 10 prescriptions, 10 orders |
| S1-T5 | Valid and invalid UNIQUE, CHECK, DEFAULT and FK examples | `sql/constraint_validation_tests.sql`; invalid statements are commented so they can be executed one at a time |
| S1-T6 | Sprint review | `docs/sprints/SPRINT_1_DATABASE.md` |

## Sprint 2 – Object-oriented programming

| Task | Case-study requirement | Project location / evidence |
|---|---|---|
| S2-T1 | Entity classes, private fields, constructors, getters/setters | `src/main/java/com/medicart/entity/` |
| S2-T2 | Abstract class, inheritance, interfaces and composition | Abstract `Medicine`; `OverTheCounterMedicine` and `PrescriptionMedicine`; `Customer` contains orders, `Warehouse` contains stock, `Order` contains order items |
| S2-T3 | Medicine validation, expiry, prescription approval/rejection, stock reserve/release, order hold/shipping rules | Entity methods and `CartService` |
| S2-T4 | Console domain demonstration without needing database data | Main menu option 7 (`domainDemo`) |
| S2-T5 | Sprint review | `docs/sprints/SPRINT_2_OOP.md` |

## Sprint 3 – Advanced programming

| Task | Case-study requirement | Project location / evidence |
|---|---|---|
| S3-T1 | Six service interfaces and 30 CRUD signatures | `dao/ICustomerService`, `IMedicineService`, `IWarehousService`, `IStockService`, `IPrescriptionService`, `IOrderService` |
| S3-T2 | Seven custom exceptions | `src/main/java/com/medicart/exception/` |
| S3-T3 | Six collection-based reports with empty-input handling | `util/ReportGenerator.java` |
| S3-T4 | In-memory service/domain business rules before DB integration | `dao/CartService.java`, `OrderApplicationService.java`, entity methods |
| S3-T5 | Four concurrency scenarios and before/after timestamp | `util/ConcurrencyDemo.java` |
| S3-T6 | Naming, collection/exception usage and shared CRUD refactor | `dao/CrudRepository.java` and service classes |
| S3-T7 | Sprint review | `docs/sprints/SPRINT_3_ADVANCED_JAVA.md` |

## Sprint 4 – Database connectivity, testing and integration

| Task | Case-study requirement | Project location / evidence |
|---|---|---|
| S4-T1 | Settings file and PropertyUtil | `src/main/resources/db.properties.example`, `util/PropertyUtil.java` |
| S4-T2 | DBConnection and connection check | `util/DBConnection.java`, `util/DatabaseContext.java` |
| S4-T3 | Customer and Medicine JDBC methods | `dao/CustomerService.java`, `dao/MedicineService.java` |
| S4-T4 | Warehous and Stock JDBC methods | `dao/WarehousService.java`, `dao/StockService.java` |
| S4-T5 | Prescription and Order JDBC methods | `dao/PrescriptionService.java`, `dao/OrderService.java` |
| S4-T6 | Loop-driven menu covering each service method | `main/MainModule.java` |
| S4-T7 | Input validation and exception handling | `main/MainModule.java` |
| S4-T8 / S4-T9 | TC01–TC10 and at least 20 unit tests | `src/test/java/com/medicart/MediCartTests.java` |
| S4-T10 | Integration testing and bug fixing | JDBC implementations included; run the live integration steps in README on a configured MySQL instance |
| S4-T11 | Setup and run documentation | `README.md` |
| S4-T12 | ZIP/GitHub submission and demo | This complete project archive and `docs/PRESENTATION_AND_DEMO.md` |

## Seven required custom exceptions

1. `PrescriptionRequiredException`
2. `InsufficientStockException`
3. `ExpiredMedicineException`
4. `PrescriptionAlreadyVerifiedException`
5. `InvalidMedicineDataException`
6. `OrderNotFoundException`
7. `WarehouseCapacityException`

## Six required reports

1. `getMedicinesNearExpiry(medicines, daysThreshold)`
2. `getLowStockMedicines(stock, threshold)`
3. `getTopSellingMedicines(items, topN)`
4. `getPendingPrescriptions(prescriptions)`
5. `getMonthlyRevenueByWarehouse(orders)`
6. `getFrequentCustomers(orders, minOrders)`

## Four required concurrency scenarios

1. Parallel warehouse stock lookup.
2. Bulk expiry sweep.
3. Prescription verification queue processing.
4. Dashboard load (low stock, near expiry, pending prescriptions, today's orders).

## TC01–TC10 coverage

The JUnit class includes prescription-required and approved paths, insufficient stock without decrement, expired medicine, duplicate prescription verification, invalid medicine data, warehouse capacity, missing order and message, report edge cases, and a mocked order-service test.

## Known case-study schema gaps

The case study's six-table schema does not persist order items, order fulfilment warehouse ID or prescription upload date, although some report/domain requirements refer to these values. The project retains the six-table ER design. These values are represented in memory where applicable and the database-backed report limitations are documented in README rather than silently adding tables or columns.
