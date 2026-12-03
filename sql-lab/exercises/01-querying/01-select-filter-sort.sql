-- WHERE filters rows before ORDER BY and LIMIT. Ties are broken by id.
SELECT id, name, salary FROM employees
WHERE salary >= 6000
ORDER BY salary DESC, id
LIMIT 3;

-- DISTINCT applies to the whole selected tuple, not just its first column.
SELECT DISTINCT city FROM customers ORDER BY city;

SELECT name, email FROM customers
WHERE name LIKE 'A%' OR email IN ('bob@example.test', 'carol@example.test')
ORDER BY name;

-- BETWEEN includes both endpoints. IS NULL tests missing values.
SELECT name, salary FROM employees WHERE salary BETWEEN 6000 AND 7000 ORDER BY id;
SELECT name FROM customers WHERE city IS NULL;

-- Offset pagination needs deterministic ordering; large offsets can be costly.
SELECT id, name FROM products ORDER BY id LIMIT 2 OFFSET 2;
