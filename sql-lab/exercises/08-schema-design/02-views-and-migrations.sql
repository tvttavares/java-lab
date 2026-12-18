-- A view stores a query definition, not a precomputed result set.
CREATE OR REPLACE VIEW v_customer_order_totals AS
SELECT c.id AS customer_id, c.name AS customer_name,
       COUNT(DISTINCT o.id) AS order_count,
       COALESCE(SUM(i.quantity * i.unit_price), 0.00) AS order_total
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.id
LEFT JOIN order_items i ON i.order_id = o.id
GROUP BY c.id, c.name;

SELECT customer_id, customer_name, order_count, order_total
FROM v_customer_order_totals
ORDER BY customer_id;

-- A simple view can be updatable, but aggregate/join views generally are not.
CREATE OR REPLACE VIEW v_active_products AS
SELECT id, name, category_id, price
FROM products
WHERE active = TRUE;

SELECT id, name, price FROM v_active_products ORDER BY id;

-- Inspect schema evolution on a temporary copy. Real ALTER statements may implicitly commit.
CREATE TEMPORARY TABLE migration_demo LIKE products;
ALTER TABLE migration_demo ADD COLUMN sku VARCHAR(40) NULL;
ALTER TABLE migration_demo ADD CONSTRAINT uq_migration_demo_sku UNIQUE (sku);
SHOW COLUMNS FROM migration_demo;
DROP TEMPORARY TABLE migration_demo;
