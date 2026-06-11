USE ems_db;

-- Disable FK checks to allow clean reseed
SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM users WHERE role = 'EMPLOYEE';
DELETE FROM employees;
SET FOREIGN_KEY_CHECKS = 1;

-- Reset auto_increment so IDs start from 1
ALTER TABLE employees AUTO_INCREMENT = 1;

-- Insert sample employees
INSERT INTO employees (name, email, department, salary, phone, address) VALUES
('Rahul Sharma', 'rahul@company.com', 'IT', 55000.00, '9876543210', 'Mumbai'),
('Priya Patel',  'priya@company.com', 'HR', 48000.00, '9876543211', 'Ahmedabad'),
('Amit Kumar',   'amit@company.com',  'Finance', 62000.00, '9876543212', 'Delhi');

-- Insert employee logins linked to employee IDs
INSERT INTO users (username, password, role, employee_id) VALUES
('rahul', 'emp123', 'EMPLOYEE', 1),
('priya', 'emp123', 'EMPLOYEE', 2),
('amit',  'emp123', 'EMPLOYEE', 3);

-- Verify
SELECT u.username, u.password, u.role, u.employee_id, e.name
FROM users u LEFT JOIN employees e ON u.employee_id = e.id;
