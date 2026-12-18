-- Changes are isolated to this transaction; final rollback leaves seed data unchanged.
START TRANSACTION;
INSERT INTO customers (name, email, city) VALUES ('Practice', 'practice@example.test', 'Rome');
SELECT id, name, city FROM customers WHERE email = 'practice@example.test';
SAVEPOINT before_update;
UPDATE customers SET city = 'Paris' WHERE email = 'practice@example.test';
SELECT city AS after_update FROM customers WHERE email = 'practice@example.test';
ROLLBACK TO SAVEPOINT before_update;
SELECT city AS after_savepoint_rollback FROM customers WHERE email = 'practice@example.test';
DELETE FROM customers WHERE email = 'practice@example.test';
ROLLBACK;
SELECT COUNT(*) AS remaining_practice_customers FROM customers WHERE email = 'practice@example.test';
