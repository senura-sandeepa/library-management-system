-- V1: Initial database structure for the Library Management System
-- This migration represents the database before SOLID refactoring.

CREATE DATABASE IF NOT EXISTS library_management_system;

USE library_management_system;

-- Books table
CREATE TABLE books (
                       isbn VARCHAR(20) PRIMARY KEY,
                       title VARCHAR(150) NOT NULL,
                       author VARCHAR(100) NOT NULL,
                       available BOOLEAN DEFAULT TRUE
);

-- Members table
CREATE TABLE members (
                         member_id VARCHAR(20) PRIMARY KEY,
                         name VARCHAR(100) NOT NULL,
                         email VARCHAR(150) NOT NULL,
                         member_type ENUM('STUDENT', 'GUEST') NOT NULL
);

-- Loans table
CREATE TABLE loans (
                       loan_id INT AUTO_INCREMENT PRIMARY KEY,
                       isbn VARCHAR(20) NOT NULL,
                       member_id VARCHAR(20) NOT NULL,
                       borrow_date DATE NOT NULL,
                       due_date DATE NOT NULL,
                       return_date DATE,

                       CONSTRAINT fk_loan_book
                           FOREIGN KEY (isbn) REFERENCES books(isbn),

                       CONSTRAINT fk_loan_member
                           FOREIGN KEY (member_id) REFERENCES members(member_id)
);