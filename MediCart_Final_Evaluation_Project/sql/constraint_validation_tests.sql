-- =====================================================
-- 4. CONSTRAINT TESTING
-- =====================================================

-- Remove only rows created by this validation script so it can be rerun.
delete from customer where email = 'test@example.com';
delete from medicine where name in (
    'test valid medicine', 'default test medicine', 'default override medicine'
);

-- A. UNIQUE CONSTRAINT

-- VALID: INSERT A CUSTOMER WITH A NEW EMAIL

insert into customer
(firstname, lastname, email, address)
values
('test', 'customer', 'test@example.com', 'test address');

-- INVALID: DUPLICATE EMAIL
-- EXPECTED RESULT: UNIQUE CONSTRAINT ERROR

-- To test rejection, uncomment this duplicate-email insert:
-- insert into customer
-- (firstname, lastname, email, address)
-- values
-- ('duplicate', 'customer', 'test@example.com', 'test address');


-- B. CHECK CONSTRAINT

-- VALID: POSITIVE MEDICINE PRICE

insert into medicine
(name, requiresprescription, price, expirydate, warehouseid)
values
('test valid medicine', false, 100.00, '2029-12-31', 1);

-- INVALID: NEGATIVE MEDICINE PRICE
-- EXPECTED RESULT: CHECK CONSTRAINT ERROR

-- To test rejection, uncomment this negative-price insert:
-- insert into medicine
-- (name, requiresprescription, price, expirydate, warehouseid)
-- values
-- ('test invalid medicine', false, -100.00, '2029-12-31', 1);


-- C. DEFAULT CONSTRAINT

-- VALID: OMIT requiresprescription
-- DEFAULT VALUE SHOULD BE FALSE

insert into medicine
(name, price, expirydate, warehouseid)
values
('default test medicine', 50.00, '2029-12-31', 1);

select medicineid, name, requiresprescription
from medicine
where name = 'default test medicine';

-- EXPLICIT VALUE OVERRIDES THE DEFAULT

insert into medicine
(name, requiresprescription, price, expirydate, warehouseid)
values
('default override medicine', true, 75.00, '2029-12-31', 1);

select medicineid, name, requiresprescription
from medicine
where name in
('default test medicine', 'default override medicine');


-- D. FOREIGN KEY CONSTRAINT

-- VALID: EXISTING MEDICINE AND WAREHOUSE IDS

insert into stock
(medicineid, warehouseid, quantityavailable)
values
(1, 1, 100);

-- INVALID: NON-EXISTING MEDICINE ID
-- EXPECTED RESULT: FOREIGN KEY CONSTRAINT ERROR

-- To test rejection, uncomment this invalid medicine FK insert:
-- insert into stock
-- (medicineid, warehouseid, quantityavailable)
-- values
-- (9999, 1, 100);

-- INVALID: NON-EXISTING WAREHOUSE ID
-- EXPECTED RESULT: FOREIGN KEY CONSTRAINT ERROR

-- To test rejection, uncomment this invalid warehouse FK insert:
-- insert into stock
-- (medicineid, warehouseid, quantityavailable)
-- values
-- (1, 9999, 100);

-- INVALID: NON-EXISTING CUSTOMER ID
-- EXPECTED RESULT: FOREIGN KEY CONSTRAINT ERROR

-- To test rejection, uncomment this invalid customer FK insert:
-- insert into prescription
-- (customerid, documentpath, status)
-- values
-- (9999, '/prescriptions/invalid.pdf', 'Pending');


-- =====================================================
-- 5. VERIFY ALL TABLES
-- =====================================================

select * from customer;

select * from medicine;

select * from warehous;

select * from stock;

select * from prescription;

select * from `order`;


-- =====================================================
-- 6. VERIFY RECORD COUNTS
-- =====================================================

select 'customer' as table_name, count(*) as total_records
from customer

union all

select 'medicine', count(*)
from medicine

union all

select 'warehous', count(*)
from warehous

union all

select 'stock', count(*)
from stock

union all

select 'prescription', count(*)
from prescription

union all

select '`order`', count(*)
from `order`;


-- =====================================================
-- 7. VERIFY TABLE STRUCTURE
-- =====================================================

show tables;

describe customer;

describe medicine;

describe warehous;

describe stock;

describe prescription;

describe `order`;


-- =====================================================
-- END OF SPRINT 1
-- =====================================================
