-- Sample development seed data (idempotent)
USE library_management_system;

INSERT IGNORE INTO books (isbn, title, author, available) VALUES
    ('ISBN001', 'Clean Code', 'Robert C. Martin', TRUE),
    ('ISBN002', 'Effective Java', 'Joshua Bloch', TRUE),
    ('ISBN003', 'Design Patterns', 'Erich Gamma', FALSE),
    ('ISBN004', 'Refactoring', 'Martin Fowler', FALSE),
    ('ISBN005', 'Clean Architecture', 'Robert C. Martin', TRUE),
    ('ISBN006', 'Head First Design Patterns', 'Eric Freeman', TRUE),
    ('ISBN007', 'Java Concurrency in Practice', 'Brian Goetz', FALSE),
    ('ISBN008', 'Domain-Driven Design', 'Eric Evans', TRUE);

INSERT IGNORE INTO members (member_id, name, email, member_type) VALUES
    ('M001', 'Senura', 'senura@example.com', 'STUDENT'),
    ('M002', 'John', 'john@example.com', 'GUEST'),
    ('M003', 'Nimal Perera', 'nimal@university.edu', 'STUDENT'),
    ('M004', 'Kavindi Silva', 'kavindi@university.edu', 'STUDENT'),
    ('M005', 'Amal Fernando', 'amal@guest.org', 'GUEST');

-- Active on-time loan (ISBN003 -> M001)
INSERT INTO loans (isbn, member_id, borrow_date, due_date, return_date)
SELECT 'ISBN003', 'M001', CURDATE() - INTERVAL 3 DAY, CURDATE() + INTERVAL 11 DAY, NULL
WHERE NOT EXISTS (
    SELECT 1 FROM loans WHERE isbn = 'ISBN003' AND member_id = 'M001' AND return_date IS NULL
);

-- Active overdue loan (ISBN004 -> M003, 4 days overdue)
INSERT INTO loans (isbn, member_id, borrow_date, due_date, return_date)
SELECT 'ISBN004', 'M003', CURDATE() - INTERVAL 18 DAY, CURDATE() - INTERVAL 4 DAY, NULL
WHERE NOT EXISTS (
    SELECT 1 FROM loans WHERE isbn = 'ISBN004' AND member_id = 'M003' AND return_date IS NULL
);

-- Active on-time loan (ISBN007 -> M004)
INSERT INTO loans (isbn, member_id, borrow_date, due_date, return_date)
SELECT 'ISBN007', 'M004', CURDATE() - INTERVAL 1 DAY, CURDATE() + INTERVAL 13 DAY, NULL
WHERE NOT EXISTS (
    SELECT 1 FROM loans WHERE isbn = 'ISBN007' AND member_id = 'M004' AND return_date IS NULL
);

-- Completed historical loan (ISBN001 -> M001)
INSERT INTO loans (isbn, member_id, borrow_date, due_date, return_date)
SELECT 'ISBN001', 'M001', CURDATE() - INTERVAL 20 DAY, CURDATE() - INTERVAL 6 DAY, CURDATE() - INTERVAL 8 DAY
WHERE NOT EXISTS (
    SELECT 1 FROM loans WHERE isbn = 'ISBN001' AND member_id = 'M001' AND return_date IS NOT NULL
);
