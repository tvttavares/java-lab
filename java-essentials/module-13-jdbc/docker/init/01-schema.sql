CREATE TABLE department (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE seller (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    birth_date DATE NOT NULL,
    base_salary DECIMAL(12, 2) NOT NULL,
    department_id INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_seller_email UNIQUE (email),
    CONSTRAINT chk_seller_salary CHECK (base_salary >= 0),
    CONSTRAINT fk_seller_department FOREIGN KEY (department_id)
        REFERENCES department (id) ON DELETE RESTRICT,
    INDEX idx_seller_department (department_id)
) ENGINE=InnoDB;
