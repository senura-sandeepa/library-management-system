-- Sample development seed data (idempotent)
USE library_management_system;

INSERT IGNORE INTO books (isbn, title, author, available) VALUES
    ('ISBN001', 'Clean Code', 'Robert C. Martin', TRUE),
    ('ISBN002', 'Effective Java', 'Joshua Bloch', TRUE);

INSERT IGNORE INTO members (member_id, name, email, member_type) VALUES
    ('M001', 'Senura', 'senura@example.com', 'STUDENT'),
    ('M002', 'John', 'john@example.com', 'GUEST');
