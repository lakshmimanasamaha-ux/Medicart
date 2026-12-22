# Sprint 3 – Advanced Java

## Goal
Define service contracts, add business exceptions, implement collection-based reports and demonstrate concurrent operations.

## Service interfaces

Six interfaces are provided: `ICustomerService`, `IMedicineService`, `IWarehousService`, `IStockService`, `IPrescriptionService` and `IOrderService`. Each has five CRUD methods (30 CRUD contracts). Domain-specific service operations are also exposed where appropriate, including prescription approval/rejection and order shipment validation.

## Custom exceptions

The seven case-study exceptions are in `com.medicart.exception`: `PrescriptionRequiredException`, `InsufficientStockException`, `ExpiredMedicineException`, `PrescriptionAlreadyVerifiedException`, `InvalidMedicineDataException`, `OrderNotFoundException` and `WarehouseCapacityException`.

## Reports

`ReportGenerator` contains six methods: near-expiry medicines, low stock, top-selling medicines, pending prescriptions sorted by upload date, monthly revenue by warehouse/month, and frequent customers. Methods handle empty/null collections.

## Collection-based logic

`CartService`, `OrderApplicationService`, entity methods and `ReportGenerator` demonstrate business logic using Java collections, streams and `Optional` values before/alongside JDBC persistence.

## Concurrency

`ConcurrencyDemo` uses a fixed `ExecutorService` worker pool and futures for:

1. Parallel warehouse stock lookup.
2. Bulk expiry sweep (prints before/after timestamps).
3. Prescription verification queue processing.
4. Dashboard loading of four independent summaries.

## Demonstration

Run MainModule options 7, 8 and 9. Reports and concurrency data are loaded from MySQL, so configure the database first for a full data-backed demonstration.
