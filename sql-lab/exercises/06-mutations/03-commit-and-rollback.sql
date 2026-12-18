-- The temporary InnoDB table belongs only to this session and disappears on disconnect.
CREATE TEMPORARY TABLE transaction_demo (
    id INT PRIMARY KEY,
    balance DECIMAL(10,2) NOT NULL
) ENGINE=InnoDB;

START TRANSACTION;
INSERT INTO transaction_demo (id, balance) VALUES (1, 100.00);
COMMIT;

START TRANSACTION;
UPDATE transaction_demo SET balance = 60.00 WHERE id = 1;
SELECT balance AS before_rollback FROM transaction_demo WHERE id = 1;
ROLLBACK;
SELECT balance AS after_rollback FROM transaction_demo WHERE id = 1;

DROP TEMPORARY TABLE transaction_demo;
