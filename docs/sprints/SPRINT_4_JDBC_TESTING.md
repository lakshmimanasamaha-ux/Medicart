# Sprint 4 – JDBC, testing and integration

## Goal
Connect the Java services to MySQL, provide the complete console menu, handle invalid input and test the business rules.

## Utility classes

- `PropertyUtil.getPropertyString()` reads host, port and database settings and builds the JDBC URL.
- `DBConnection.getConnection()` provides a reusable connection; `openConnection()` creates an independent connection for each repository operation.
- `DatabaseContext` tests connectivity and provides a transaction helper.

## JDBC services

`CustomerService`, `MedicineService`, `WarehousService`, `StockService`, `PrescriptionService` and `OrderService` implement the six service interfaces. Shared CRUD SQL is centralised in `CrudRepository`. Values are bound through `PreparedStatement` parameters.

## Menu

`MainModule` is a loop-driven console application. It contains all six CRUD menus, domain operations, reports and concurrency demonstrations. Prescription management adds upload, pending queue, approve and reject options. Order management adds shipment validation.

## Prescription verification persistence

Approval/rejection uses a conditional SQL update where the existing status is Pending. This prevents two reviewers from making conflicting decisions. Reviewer ID and verification date are stored in the case-study Prescription columns. New prescriptions are always inserted with Pending status.

## Tests

`MediCartTests.java` contains more than 20 JUnit 5 tests and covers TC01–TC10, positive/negative business cases, reports, boundary values, composition and a Mockito-based service test. Actual test execution is `mvn clean test`.

## Integration checklist

- [ ] Configure `db.properties`.
- [ ] Run the Sprint 1 SQL script.
- [ ] Confirm database connectivity from MainModule.
- [ ] Exercise CRUD for all six services.
- [ ] Upload and approve/reject a prescription.
- [ ] Attempt to verify the same prescription twice.
- [ ] Attempt to ship an order with a pending/rejected prescription.
- [ ] Run reports and all concurrency demonstrations.
- [ ] Run `mvn clean test` and inspect the Surefire test summary.

The preparation environment used for this ZIP did not have Maven or a configured MySQL server. Production Java compilation and a menu startup/exit smoke test were completed; live MySQL integration and real JUnit execution remain to be verified on the evaluation computer.
