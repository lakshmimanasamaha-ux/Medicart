# MediCart – 10-minute presentation and live demo

## Suggested sequence

| Time | What to show |
|---|---|
| 0:00–1:00 | Project objective and four-sprint overview |
| 1:00–2:30 | ER diagram, six tables, constraints and sample row counts |
| 2:30–4:00 | Medicine abstract class, OTC/Rx subclasses, polymorphism and domain rules |
| 4:00–5:30 | Six service interfaces, seven exceptions, six reports and four concurrency scenarios |
| 5:30–8:30 | JDBC configuration, CRUD menu, prescription verification and order shipment hold |
| 8:30–10:00 | JUnit test summary, known schema boundaries and conclusion |

## Live prescription demo

1. Run the application and select `5. Prescription management`.
2. Choose `3. Upload / add prescription`; enter a valid customer ID and a document path/reference.
3. Choose `6. View pending verification queue`.
4. Choose `7. Approve prescription` or `8. Reject prescription`; enter the prescription ID and a positive pharmacist ID.
5. View the prescription again. Show status, reviewer ID and verification date.
6. Attempt a second decision on the same prescription. `PrescriptionAlreadyVerifiedException` should be shown.
7. In Order operations, try shipping an order linked to a pending/rejected prescription. It should be saved as `On Hold` and not shipped.

## Files to open

- `docs/medicart_er_diagram.png`
- `sql/sprint1_schema_and_seed.sql`
- `entity/Medicine.java`
- `entity/PrescriptionMedicine.java`
- `entity/Prescription.java`
- `dao/IPrescriptionService.java`
- `dao/PrescriptionService.java`
- `util/ReportGenerator.java`
- `util/ConcurrencyDemo.java`
- `util/DBConnection.java`
- `main/MainModule.java`
- `src/test/java/com/medicart/MediCartTests.java`

## Important accuracy note

Do not claim that actual database integration or JUnit execution passed until you run those commands on the evaluation computer. The supplied six-table schema does not persist OrderItem lines, order warehouse ID or prescription upload date. These report/data limitations are recorded in the README.
