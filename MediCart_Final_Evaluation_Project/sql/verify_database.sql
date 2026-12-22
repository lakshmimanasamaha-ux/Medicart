use medicartdb;
show tables;
select 'customer' as table_name,count(*) as total_records from customer
union all select 'medicine',count(*) from medicine
union all select 'warehous',count(*) from warehous
union all select 'stock',count(*) from stock
union all select 'prescription',count(*) from prescription
union all select '`order`',count(*) from `order`;
select * from customer;
select * from medicine;
select * from warehous;
select * from stock;
select * from prescription;
select * from `order`;
