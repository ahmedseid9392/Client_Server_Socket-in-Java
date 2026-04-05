-- Create database
CREATE DATABASE IF NOT EXISTS employee_db;
USE employee_db;

-- Create employees table
CREATE TABLE IF NOT EXISTS employees (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    salary DECIMAL(10,2) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    join_date DATE NOT NULL
);

-- Insert sample data
INSERT INTO employees (name, department, salary, email, join_date) VALUES
('John Doe', 'IT', 75000.00, 'john.doe@company.com', '2023-01-15'),
('Jane Smith', 'HR', 65000.00, 'jane.smith@company.com', '2023-02-20'),
('Mike Johnson', 'IT', 80000.00, 'mike.johnson@company.com', '2023-03-10'),
('Sarah Williams', 'Finance', 70000.00, 'sarah.williams@company.com', '2023-01-05'),
('Robert Brown', 'Marketing', 68000.00, 'robert.brown@company.com', '2023-04-01');

-- Create departments table
CREATE TABLE IF NOT EXISTS departments (
    dept_id INT PRIMARY KEY AUTO_INCREMENT,
    dept_name VARCHAR(50) NOT NULL,
    location VARCHAR(100) NOT NULL
);

INSERT INTO departments (dept_name, location) VALUES
('IT', 'Building A, 3rd Floor'),
('HR', 'Building B, 1st Floor'),
('Finance', 'Building A, 2nd Floor'),
('Marketing', 'Building B, 2nd Floor');