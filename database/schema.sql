-- Employee Management System - MySQL Schema
-- Run this script before deploying the application

CREATE DATABASE IF NOT EXISTS ems_db;
USE ems_db;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'EMPLOYEE') NOT NULL,
    employee_id INT NULL
);

CREATE TABLE employees (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    department VARCHAR(50) NOT NULL,
    salary DECIMAL(12, 2) NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

ALTER TABLE users
    ADD CONSTRAINT fk_users_employee
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE SET NULL;

-- Sample admin: username=admin, password=admin123
INSERT INTO users (username, password, role, employee_id) VALUES
('admin', 'admin123', 'ADMIN', NULL);

-- Sample employees
INSERT INTO employees (name, email, department, salary, phone, address) VALUES
('Rahul Sharma', 'rahul@company.com', 'IT', 55000.00, '9876543210', 'Mumbai'),
('Priya Patel', 'priya@company.com', 'HR', 48000.00, '9876543211', 'Ahmedabad'),
('Amit Kumar', 'amit@company.com', 'Finance', 62000.00, '9876543212', 'Delhi'),
('Sneha Reddy', 'sneha@company.com', 'IT', 58000.00, '9876543213', 'Hyderabad'),
('Vikram Singh', 'vikram@company.com', 'Sales', 45000.00, '9876543214', 'Jaipur');

-- Employee logins linked to employee records
INSERT INTO users (username, password, role, employee_id) VALUES
('rahul', 'emp123', 'EMPLOYEE', 1),
('priya', 'emp123', 'EMPLOYEE', 2),
('amit', 'emp123', 'EMPLOYEE', 3);
