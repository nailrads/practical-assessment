-- Organization Data Export Service Database Schema
-- MySQL 8.0+

CREATE DATABASE IF NOT EXISTS org_db;
USE org_db;

-- Organization Unit Table
CREATE TABLE IF NOT EXISTS org_unit (
    org_unit_id INT NOT NULL AUTO_INCREMENT,
    org_unit_code VARCHAR(20) NOT NULL,
    org_unit_name VARCHAR(100) NOT NULL,
    parent_id INT NOT NULL DEFAULT 0,
    is_active TINYINT(1) DEFAULT 1,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (org_unit_id),
    UNIQUE KEY uk_org_unit_code (org_unit_code),
    INDEX idx_parent_id (parent_id),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Employee Table
CREATE TABLE IF NOT EXISTS employee (
    employee_id INT NOT NULL AUTO_INCREMENT,
    employee_code VARCHAR(20) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    job_title VARCHAR(100),
    org_unit_id INT NOT NULL,
    hire_date DATE NOT NULL,
    salary DECIMAL(10,2),
    is_active TINYINT(1) DEFAULT 1,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (employee_id),
    UNIQUE KEY uk_employee_code (employee_code),
    UNIQUE KEY uk_email (email),
    INDEX idx_org_unit_id (org_unit_id),
    INDEX idx_is_active (is_active),
    INDEX idx_hire_date (hire_date),
    CONSTRAINT fk_employee_org_unit FOREIGN KEY (org_unit_id) 
        REFERENCES org_unit(org_unit_id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;



