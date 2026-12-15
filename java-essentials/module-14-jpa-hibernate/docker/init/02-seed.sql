INSERT INTO department (id, name) VALUES (1, 'Computers'), (2, 'Books');

INSERT INTO seller (id, name, email, birth_date, base_salary, version, department_id) VALUES
    (1, 'Ada', 'ada@example.test', '1990-12-10', 5000.00, 0, 1),
    (2, 'Grace', 'grace@example.test', '1985-12-09', 6000.00, 0, 1);

INSERT INTO seller_profile (biography, seller_id) VALUES ('Enjoys teaching Java.', 1);
INSERT INTO skill (id, name) VALUES (1, 'Java'), (2, 'SQL');
INSERT INTO seller_skill (seller_id, skill_id) VALUES (1, 1), (1, 2), (2, 2);
