-- Temporary tables are private to this connection; this script never drops shared lab tables.
CREATE TEMPORARY TABLE ddl_child (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    CONSTRAINT chk_ddl_quantity CHECK (quantity > 0)
);
INSERT INTO ddl_child (name) VALUES ('Example');
ALTER TABLE ddl_child ADD COLUMN note VARCHAR(100) NULL;
UPDATE ddl_child SET note = 'Changed by ALTER' WHERE name = 'Example';
SELECT * FROM ddl_child;
DROP TEMPORARY TABLE ddl_child;
