# MediCart – application workflow

## Application layers

```text
Console user
    |
    v
MainModule (main layer: menu, input and output)
    |
    v
Service contracts and implementations (dao layer)
    |
    v
CrudRepository / DatabaseContext
    |
    v
DBConnection + PropertyUtil
    |
    v
MySQL medicartdb (six case-study tables)
```

Entity classes hold state and domain behaviour. The exception package contains the seven business exceptions. `ReportGenerator` and `ConcurrencyDemo` provide reporting and concurrency demonstrations.

## Customer creation example

1. The user selects Customer operations → Add.
2. `MainModule` reads customer fields.
3. `CustomerService.addCustomer()` receives a `Customer` object.
4. `CrudRepository` prepares a parameterised `INSERT` statement.
5. JDBC executes the statement and reads the generated key.
6. The created customer is returned to the console.

## Prescription verification example

1. A customer adds a prescription reference. `PrescriptionService.addPrescription()` always sets status to `Pending` and clears verification fields.
2. The pharmacist opens the pending queue.
3. Approve or Reject asks for prescription ID and pharmacist ID.
4. `PrescriptionService` performs one conditional SQL update: only a row whose status is Pending can change.
5. The update records status, reviewer ID and verification date.
6. A second decision cannot update the same row; the service raises `PrescriptionAlreadyVerifiedException`.
7. `OrderService.shipOrder()` checks a linked prescription. If it is not Approved, the order is saved as `On Hold` and shipment is rejected.

## Important persistence boundary

The six-table case-study database has no `OrderItem` table and no `uploadedOn` column. Order item composition and upload date are modelled in memory, but cannot be reconstructed from MySQL after the application restarts. The order table also has no warehouse fulfilment column. See README for report implications.
