--CREATE DATABASE distributed_db;
USE distributed_db;

-- USERS
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    email VARCHAR(100)
);

INSERT INTO users (name, email) VALUES
('Alice', 'alice@gmail.com'),
('Bob', 'bob@gmail.com'),
('John', 'john@gmail.com');

-- COURSES
CREATE TABLE courses (
    id INT PRIMARY KEY AUTO_INCREMENT,
    course_name VARCHAR(100)
);

INSERT INTO courses (course_name) VALUES
('Distributed Systems'),
('Database Systems'),
('Operating Systems');

-- ENROLLMENTS (relationship)
CREATE TABLE enrollments (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    course_id INT,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (course_id) REFERENCES courses(id)
);

INSERT INTO enrollments (user_id, course_id) VALUES
(1,1),(1,2),(2,2),(3,3);