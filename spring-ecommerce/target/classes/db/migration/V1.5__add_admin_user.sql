MERGE INTO users (username, password, email, role, enabled, login_count)
KEY(username)
VALUES ('ADMIN', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'admin@example.com', 'ROLE_ADMIN', true, 0);