-- Run only as MySQL root inside this disposable lab, after creating
-- exercises/08-schema-design/02-views-and-migrations.sql.
-- RANDOM PASSWORD prints a generated password when the user is first created.
-- Save that password privately if you want to test the account.
CREATE ROLE IF NOT EXISTS 'sql_lab_reader_role';
CREATE USER IF NOT EXISTS 'sql_lab_reader'@'localhost' IDENTIFIED BY RANDOM PASSWORD;

-- Grant access only to the summary view, not to the underlying tables.
GRANT SELECT ON sql_lab.v_customer_order_totals TO 'sql_lab_reader_role';
GRANT 'sql_lab_reader_role' TO 'sql_lab_reader'@'localhost';
SET DEFAULT ROLE 'sql_lab_reader_role' TO 'sql_lab_reader'@'localhost';
SHOW GRANTS FOR 'sql_lab_reader'@'localhost';
SHOW GRANTS FOR 'sql_lab_reader_role';

-- Remove and restore one permission to see REVOKE's effect.
REVOKE SELECT ON sql_lab.v_customer_order_totals FROM 'sql_lab_reader_role';
SHOW GRANTS FOR 'sql_lab_reader_role';
GRANT SELECT ON sql_lab.v_customer_order_totals TO 'sql_lab_reader_role';
SHOW GRANTS FOR 'sql_lab_reader_role';

-- Verify using a separate session after this script:
-- docker compose exec mysql mysql -u sql_lab_reader -p sql_lab
-- SELECT * FROM v_customer_order_totals;
-- SELECT * FROM customers; -- should be denied
