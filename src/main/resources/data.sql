INSERT INTO book (title, total_copies, published_year)
VALUES ('Mathematics Textbook', 1, 2022);
INSERT INTO book (title, total_copies, published_year)
VALUES ('History Textbook', 5, 2021);
INSERT INTO book (title, total_copies, published_year)
VALUES ('English Textbook', 3, 2023);
INSERT INTO book (title, total_copies, published_year)
VALUES ('Korean Textbook', 4, 2024);

-- Week 10: three accounts. Passwords (for class only): mina1234, omar1234, admin1234
INSERT INTO app_user (username, password_hash, role)
VALUES ('mina', '$2a$10$ix/.xals1cT5fBy84xYGd./rBgU.YjsOFZ0hS649iIxeUqTiiOLzK', 'USER');
INSERT INTO app_user (username, password_hash, role)
VALUES ('omar', '$2a$10$50tuC8ry/VwJ7KOPT6EDb.1ncKve70rMAeSz9td9eL0Ow6UGeVUX6', 'USER');
INSERT INTO app_user (username, password_hash, role)
VALUES ('admin', '$2a$10$8GIuHc2cp55HDtQXKnmAIeCe96sDjVCRtFkrfR2LbwFzvt5k507ze', 'ADMIN');

INSERT INTO loan (book_id, owner_id, created_at, return_by, returned)
VALUES (1, 1, NOW(), CURDATE() + INTERVAL 7 DAY, FALSE);
INSERT INTO loan (book_id, owner_id, created_at, return_by, returned)
VALUES (2, 1, NOW(), CURDATE() + INTERVAL 14 DAY, FALSE);
INSERT INTO loan (book_id, owner_id, created_at, return_by, returned)
VALUES (3, 1, NOW(), CURDATE() + INTERVAL 10 DAY, FALSE);
INSERT INTO loan (book_id, owner_id, created_at, return_by, returned)
VALUES (2, 2, NOW(), CURDATE() + INTERVAL 21 DAY, FALSE);
INSERT INTO loan (book_id, owner_id, created_at, return_by, returned)
VALUES (3, 2, NOW(), CURDATE() + INTERVAL 5 DAY, TRUE);
INSERT INTO loan (book_id, owner_id, created_at, return_by, returned)
VALUES (4, 2, NOW(), CURDATE() + INTERVAL 12 DAY, FALSE);