SELECT o.id, c.name AS customer, o.status
FROM orders o INNER JOIN customers c ON c.id = o.customer_id
ORDER BY o.id;

-- Keep customers without orders by filtering the right side in ON, not WHERE.
SELECT c.name, o.id AS paid_order_id
FROM customers c LEFT JOIN orders o ON o.customer_id = c.id AND o.status = 'PAID'
ORDER BY c.id, o.id;

SELECT e.name AS employee, m.name AS manager
FROM employees e LEFT JOIN employees m ON m.id = e.manager_id
ORDER BY e.id;

-- Cartesian product: 3 departments x 3 statuses.
SELECT d.name, s.status
FROM departments d CROSS JOIN (SELECT 'PAID' AS status UNION ALL SELECT 'PENDING' UNION ALL SELECT 'CANCELED') s
ORDER BY d.name, s.status;

-- MySQL has no FULL OUTER JOIN: union a left join with unmatched right rows.
SELECT d.name AS department, e.name AS employee
FROM departments d LEFT JOIN employees e ON e.department_id = d.id
UNION ALL
SELECT d.name, e.name
FROM employees e LEFT JOIN departments d ON d.id = e.department_id
WHERE d.id IS NULL;
