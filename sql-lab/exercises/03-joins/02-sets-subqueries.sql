-- UNION removes duplicates; UNION ALL retains them.
SELECT city AS location FROM customers WHERE city IS NOT NULL
UNION
SELECT 'London';
SELECT city AS location FROM customers WHERE city IS NOT NULL
UNION ALL
SELECT 'London';

-- INTERSECT and EXCEPT are available in MySQL 8.0.31+ (including 8.4).
SELECT name FROM customers WHERE id IN (1, 2)
INTERSECT SELECT name FROM customers WHERE id IN (2, 3);
SELECT name FROM customers WHERE id IN (1, 2)
EXCEPT SELECT name FROM customers WHERE id IN (2, 3);

-- Scalar subquery, derived table, correlated EXISTS, and NOT EXISTS.
SELECT name, salary FROM employees WHERE salary > (SELECT AVG(salary) FROM employees) ORDER BY id;
SELECT counts.customer_id, counts.order_count
FROM (SELECT customer_id, COUNT(*) AS order_count FROM orders GROUP BY customer_id) counts
WHERE counts.order_count >= 2;
SELECT c.name FROM customers c WHERE EXISTS (SELECT 1 FROM orders o WHERE o.customer_id = c.id) ORDER BY c.id;
SELECT c.name FROM customers c WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.customer_id = c.id) ORDER BY c.id;
SELECT name FROM customers WHERE id IN (SELECT customer_id FROM orders WHERE status = 'PAID') ORDER BY id;
