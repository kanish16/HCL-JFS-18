ALTER TABLE books
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

CREATE TABLE IF NOT EXISTS borrow_records (
                                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                              book_id BIGINT NOT NULL,
                                              borrower_name VARCHAR(100) NOT NULL,
    borrowed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
    );