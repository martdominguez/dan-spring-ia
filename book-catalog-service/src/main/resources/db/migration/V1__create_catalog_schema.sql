CREATE TABLE publishers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    website VARCHAR(500),
    country VARCHAR(120)
);

CREATE TABLE authors (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(120) NOT NULL,
    last_name VARCHAR(120) NOT NULL,
    biography TEXT,
    birth_date DATE,
    death_date DATE,
    nationality VARCHAR(120),
    CONSTRAINT uk_authors_name UNIQUE (first_name, last_name)
);

CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    description TEXT
);

CREATE TABLE tags (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE books (
    id BIGSERIAL PRIMARY KEY,
    isbn10 VARCHAR(10) UNIQUE,
    isbn13 VARCHAR(13) UNIQUE,
    title VARCHAR(255) NOT NULL,
    subtitle VARCHAR(255),
    description TEXT,
    publication_date DATE,
    edition VARCHAR(80),
    language VARCHAR(80),
    page_count INTEGER,
    publisher_id BIGINT REFERENCES publishers(id),
    personal_rating INTEGER,
    reading_status VARCHAR(30) NOT NULL,
    purchase_date DATE,
    purchase_price NUMERIC(12, 2),
    purchase_location VARCHAR(255),
    notes TEXT,
    ebook BOOLEAN NOT NULL DEFAULT FALSE,
    physical_book BOOLEAN NOT NULL DEFAULT TRUE,
    favorite BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT chk_books_page_count_positive CHECK (page_count IS NULL OR page_count > 0),
    CONSTRAINT chk_books_personal_rating_range CHECK (personal_rating IS NULL OR personal_rating BETWEEN 1 AND 5),
    CONSTRAINT chk_books_purchase_price_positive CHECK (purchase_price IS NULL OR purchase_price > 0),
    CONSTRAINT chk_books_isbn10_length CHECK (isbn10 IS NULL OR length(isbn10) = 10),
    CONSTRAINT chk_books_isbn13_length CHECK (isbn13 IS NULL OR length(isbn13) = 13)
);

CREATE TABLE book_authors (
    book_id BIGINT NOT NULL REFERENCES books(id) ON DELETE CASCADE,
    author_id BIGINT NOT NULL REFERENCES authors(id) ON DELETE RESTRICT,
    PRIMARY KEY (book_id, author_id)
);

CREATE TABLE book_categories (
    book_id BIGINT NOT NULL REFERENCES books(id) ON DELETE CASCADE,
    category_id BIGINT NOT NULL REFERENCES categories(id) ON DELETE RESTRICT,
    PRIMARY KEY (book_id, category_id)
);

CREATE TABLE book_tags (
    book_id BIGINT NOT NULL REFERENCES books(id) ON DELETE CASCADE,
    tag_id BIGINT NOT NULL REFERENCES tags(id) ON DELETE RESTRICT,
    PRIMARY KEY (book_id, tag_id)
);

CREATE INDEX idx_books_isbn10 ON books (isbn10);
CREATE INDEX idx_books_isbn13 ON books (isbn13);
CREATE INDEX idx_books_title_lower ON books (lower(title));
CREATE INDEX idx_authors_last_name_lower ON authors (lower(last_name));
CREATE INDEX idx_authors_first_name_lower ON authors (lower(first_name));
CREATE INDEX idx_categories_name_lower ON categories (lower(name));
CREATE INDEX idx_tags_name_lower ON tags (lower(name));
CREATE INDEX idx_books_publisher_id ON books (publisher_id);
CREATE INDEX idx_book_authors_author_id ON book_authors (author_id);
CREATE INDEX idx_book_categories_category_id ON book_categories (category_id);
CREATE INDEX idx_book_tags_tag_id ON book_tags (tag_id);
