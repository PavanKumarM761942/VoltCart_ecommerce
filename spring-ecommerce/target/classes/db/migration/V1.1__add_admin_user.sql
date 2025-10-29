-- Insert test user (password is 'password' encoded with BCrypt)
INSERT INTO users (username, password, enabled, role, login_count) VALUES
('admin', '$2a$10$rY7c0NmFnZa.zqR3nBQZJOPv1WXnbq3.bn7XzZ.FSGRk5dxrCKQm2', true, 'ADMIN', 0);