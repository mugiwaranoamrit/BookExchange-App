CREATE TABLE IF NOT EXISTS books (
  id             BIGINT PRIMARY KEY AUTO_INCREMENT,
  owner_id       VARCHAR(64)  NOT NULL,
  title          VARCHAR(255) NOT NULL,
  author         VARCHAR(255),
  isbn           VARCHAR(32),
  book_condition VARCHAR(32),
  book_value     INT NOT NULL,
  description    TEXT,
  cover_path     VARCHAR(512),
  created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT chk_books_value2 CHECK (book_value BETWEEN 1 AND 4)
);

CREATE INDEX idx_books_owner ON books(owner_id);
CREATE INDEX idx_books_title ON books(title);
CREATE INDEX idx_books_isbn  ON books(isbn);
