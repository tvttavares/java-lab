-- This temporary flat export repeats customer and product facts for every order line.
CREATE TEMPORARY TABLE denormalized_order_export (
    order_id INT NOT NULL,
    customer_id INT NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_email VARCHAR(150) NOT NULL,
    product_id INT NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    current_product_price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    sale_unit_price DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (order_id, product_id)
);

INSERT INTO denormalized_order_export VALUES
    (1, 1, 'Alice', 'alice@example.test', 1, 'Laptop', 1000.00, 1, 1000.00),
    (1, 1, 'Alice', 'alice@example.test', 2, 'Mouse', 25.00, 2, 25.00),
    (2, 1, 'Alice', 'alice@example.test', 4, 'SQL Book', 50.00, 2, 50.00);

-- Repeated customer attributes create update anomalies.
SELECT order_id, customer_id, customer_name, customer_email
FROM denormalized_order_export ORDER BY order_id, product_id;

-- Order-line facts depend on the complete composite key.
SELECT order_id, product_id, quantity, sale_unit_price,
       quantity * sale_unit_price AS line_total
FROM denormalized_order_export ORDER BY order_id, product_id;

-- The normalized design stores each fact once and joins it when needed.
SELECT o.id AS order_id, c.name AS customer_name, p.name AS product_name,
       i.quantity, i.unit_price,
       i.quantity * i.unit_price AS line_total
FROM orders o
JOIN customers c ON c.id = o.customer_id
JOIN order_items i ON i.order_id = o.id
JOIN products p ON p.id = i.product_id
WHERE o.id IN (1, 2)
ORDER BY o.id, p.id;

DROP TEMPORARY TABLE denormalized_order_export;
