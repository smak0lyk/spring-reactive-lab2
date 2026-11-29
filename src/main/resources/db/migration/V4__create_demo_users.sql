-- Local teaching accounts: 1111/1111 and 2222/2222, stored as BCrypt hashes.
INSERT INTO users (username, password) VALUES
('1111', '$2b$12$fpJ0OyBII5mSmE4YX/jvVec.73TXDgN6ORHD5i1kRcyfbAyfmnHbC'),
('2222', '$2b$12$2y/rH72icaxN1Lpf39Efxu5KUqBaDpKHdWn2YobHC5NVBDyp4kxTC');
INSERT INTO roles (name) VALUES ('ROLE_User'), ('ROLE_Admin');
INSERT INTO roles_has_users (user_id, role_id)
SELECT u.id, r.id FROM users u CROSS JOIN roles r
WHERE (u.username = '1111' AND r.name IN ('ROLE_User','ROLE_Admin'))
   OR (u.username = '2222' AND r.name = 'ROLE_User');
