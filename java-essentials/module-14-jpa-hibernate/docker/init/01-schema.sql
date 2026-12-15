CREATE TABLE department (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE seller (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    birth_date DATE NOT NULL,
    base_salary DECIMAL(12, 2) NOT NULL,
    version BIGINT NOT NULL,
    department_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_seller_email UNIQUE (email),
    CONSTRAINT chk_seller_salary CHECK (base_salary >= 0),
    CONSTRAINT fk_seller_department FOREIGN KEY (department_id)
        REFERENCES department (id) ON DELETE RESTRICT,
    INDEX idx_seller_department (department_id)
) ENGINE=InnoDB;

CREATE TABLE seller_profile (
    id BIGINT NOT NULL AUTO_INCREMENT,
    biography VARCHAR(500) NOT NULL,
    seller_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_profile_seller UNIQUE (seller_id),
    CONSTRAINT fk_profile_seller FOREIGN KEY (seller_id)
        REFERENCES seller (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE skill (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_skill_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE seller_skill (
    seller_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    PRIMARY KEY (seller_id, skill_id),
    CONSTRAINT fk_seller_skill_seller FOREIGN KEY (seller_id)
        REFERENCES seller (id) ON DELETE RESTRICT,
    CONSTRAINT fk_seller_skill_skill FOREIGN KEY (skill_id)
        REFERENCES skill (id) ON DELETE RESTRICT
) ENGINE=InnoDB;
