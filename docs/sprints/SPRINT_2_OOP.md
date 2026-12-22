# Sprint 2 – Object-oriented programming

## Goal
Represent the pharmacy domain as Java objects and enforce the business rules inside domain classes.

## Entity classes

`Customer`, abstract `Medicine`, `OverTheCounterMedicine`, `PrescriptionMedicine`, `Prescription`, `Warehouse`, `Stock`, `Order` and `OrderItem` are in `src/main/java/com/medicart/entity/`.

## OOP concepts

- **Encapsulation:** entity state is private and accessed through methods.
- **Abstraction:** `Medicine` is abstract and defines shared medicine state/behaviour.
- **Inheritance:** OTC and prescription medicine classes extend Medicine.
- **Runtime polymorphism:** `MainModule.domainDemo()` iterates through `List<Medicine>` and invokes the subtype's `getMedicineType()` implementation.
- **Composition:** Customer keeps its orders, Warehouse keeps stock records, Order keeps order items, and OrderItem can reference its Medicine.

## Business rules

- Medicine name must not be blank and price must be non-negative.
- Expired medicines cannot be added to a cart or shipped.
- Prescription medicines require an Approved prescription.
- A prescription can be approved or rejected only once.
- Stock cannot become negative.
- Warehouse restocking cannot exceed the configured per-item capacity.
- An order containing a prescription medicine is held until the linked prescription is approved.

## Demonstration

Run MainModule and choose option 7 to demonstrate medicine polymorphism, near-expiry checking and duplicate prescription-verification protection without needing database records.
