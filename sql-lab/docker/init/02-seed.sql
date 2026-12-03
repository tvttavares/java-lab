INSERT INTO departments (id, name) VALUES
    (1, 'Sales'), (2, 'Engineering'), (3, 'Support');

INSERT INTO employees (id, name, email, department_id, manager_id, salary, hired_on) VALUES
    (1, 'Ada', 'ada@example.test', 1, NULL, 8000.00, '2020-01-15'),
    (2, 'Grace', 'grace@example.test', 1, 1, 6000.00, '2021-06-01'),
    (3, 'Linus', 'linus@example.test', 2, NULL, 9000.00, '2019-04-10'),
    (4, 'Alan', 'alan@example.test', 2, 3, 7000.00, '2022-03-20'),
    (5, 'Katherine', 'katherine@example.test', 2, 3, 7000.00, '2023-08-05'),
    (6, 'Sam', 'sam@example.test', NULL, NULL, 4500.00, '2024-01-01');

INSERT INTO customers (id, name, email, city, created_at) VALUES
    (1, 'Alice', 'alice@example.test', 'London', '2024-01-01 10:00:00'),
    (2, 'Bob', 'bob@example.test', 'Paris', '2024-01-02 10:00:00'),
    (3, 'Carol', 'carol@example.test', NULL, '2024-01-03 10:00:00'),
    (4, 'Dana', 'dana@example.test', 'London', '2024-01-04 10:00:00');

INSERT INTO categories (id, name, parent_id) VALUES
    (1, 'Technology', NULL), (2, 'Computers', 1),
    (3, 'Accessories', 1), (4, 'Books', NULL);

INSERT INTO products (id, name, category_id, price, active) VALUES
    (1, 'Laptop', 2, 1000.00, TRUE),
    (2, 'Mouse', 3, 25.00, TRUE),
    (3, 'Keyboard', 3, 75.00, TRUE),
    (4, 'SQL Book', 4, 50.00, TRUE),
    (5, 'Retired Cable', 3, 10.00, FALSE);

INSERT INTO orders (id, customer_id, employee_id, ordered_at, status) VALUES
    (1, 1, 2, '2024-01-10 09:00:00', 'PAID'),
    (2, 1, 2, '2024-02-10 09:00:00', 'PAID'),
    (3, 2, 1, '2024-02-15 12:00:00', 'PENDING'),
    (4, 3, NULL, '2024-03-01 08:00:00', 'CANCELED');

INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
    (1, 1, 1, 1000.00), (1, 2, 2, 25.00),
    (2, 4, 2, 50.00), (3, 3, 1, 75.00), (4, 2, 1, 25.00);
