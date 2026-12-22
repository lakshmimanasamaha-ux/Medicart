# Sprint 1 – Database

## Goal
Create and verify the MediCart relational database using the six entities and five relationships in the case study.

## Tables

| Table | Main columns | Key relationships |
|---|---|---|
| `customer` | customerid, firstname, lastname, email, address | Parent of prescription and order |
| `medicine` | medicineid, name, requiresprescription, price, expirydate, warehouseid | Parent of stock |
| `warehous` | warehouseid, warehousename, city | Parent of stock |
| `stock` | stockid, medicineid, warehouseid, quantityavailable | FK to medicine and warehous |
| `prescription` | prescriptionid, customerid, documentpath, verifiedby, verifiedon, status | FK to customer |
| `order` | orderid, customerid, orderdate, prescriptionid, status, totalamount | FK to customer and prescription |

## Relationships

- One medicine can have many stock rows.
- One warehouse can have many stock rows.
- One customer can have many prescriptions.
- One customer can have many orders.
- One prescription can be linked to many orders.

## Constraints

The schema uses auto-generated primary keys, foreign keys, a unique customer email, non-null required columns, a non-negative medicine price check, a non-negative stock quantity check, and default values for prescription requirement and statuses.

## Sample data

The seed script creates 10 customers, 20 medicines, 10 warehouses, 200 stock records, 10 prescriptions and 10 orders. Stock rows are generated from every medicine/warehouse pair.

## Run

1. Execute `sql/sprint1_schema_and_seed.sql` (it drops/recreates `medicartdb`).
2. Execute `sql/verify_database.sql`.
3. Execute `sql/constraint_validation_tests.sql` separately. Invalid statements are commented; uncomment and run one at a time.
