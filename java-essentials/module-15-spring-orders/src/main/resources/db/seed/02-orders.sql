-- Run after 01-catalog.sql: foreign keys refer to the customers and products above.
INSERT INTO purchase_orders (moment, status, customer_id, version)
SELECT CURRENT_TIMESTAMP, 'PAID', id, 0 FROM customers WHERE email = 'ada@example.test';

INSERT INTO order_items (order_id, product_id, quantity, price)
SELECT o.id, p.id, 2, p.price FROM purchase_orders o
JOIN customers c ON c.id = o.customer_id
JOIN products p ON p.name = 'Java Handbook'
WHERE c.email = 'ada@example.test';

INSERT INTO order_items (order_id, product_id, quantity, price)
SELECT o.id, p.id, 1, p.price FROM purchase_orders o
JOIN customers c ON c.id = o.customer_id
JOIN products p ON p.name = 'Laptop'
WHERE c.email = 'ada@example.test';

INSERT INTO payments (moment, order_id)
SELECT CURRENT_TIMESTAMP, o.id FROM purchase_orders o
JOIN customers c ON c.id = o.customer_id
WHERE c.email = 'ada@example.test';
