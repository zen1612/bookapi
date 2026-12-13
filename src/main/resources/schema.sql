USE bookdb;

DROP TABLE IF EXISTS loan;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS app_user;CREATE TABLE book
                              (
                                  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  title          VARCHAR(100) NOT NULL,
                                  total_copies   INT          NOT NULL,
                                  published_year INT          NOT NULL,
                                  CONSTRAINT chk_book_total_copies CHECK (total_copies >= 1)
                              );
CREATE TABLE app_user
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(20)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    CONSTRAINT uq_app_user_username UNIQUE (username)
);
CREATE TABLE loan
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id    BIGINT   NOT NULL,
    owner_id   BIGINT   NOT NULL,
    created_at DATETIME NOT NULL,
    return_by  DATE     NOT NULL,
    returned   BOOLEAN  NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_loan_book FOREIGN KEY (book_id) REFERENCES book (id),
    CONSTRAINT fk_loan_owner FOREIGN KEY (owner_id) REFERENCES app_user (id)
);

