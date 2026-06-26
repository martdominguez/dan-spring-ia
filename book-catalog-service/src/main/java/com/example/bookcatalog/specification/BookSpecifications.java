package com.example.bookcatalog.specification;

import com.example.bookcatalog.entity.Book;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class BookSpecifications {

    private BookSpecifications() {
    }

    public static Specification<Book> titleContains(String title) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(title)) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get("title")), like(title));
        };
    }

    public static Specification<Book> isbnContains(String isbn) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(isbn)) {
                return cb.conjunction();
            }
            String value = like(isbn);
            return cb.or(
                    cb.like(cb.lower(root.get("isbn10")), value),
                    cb.like(cb.lower(root.get("isbn13")), value));
        };
    }

    public static Specification<Book> authorContains(String author) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(author)) {
                return cb.conjunction();
            }
            query.distinct(true);
            var authors = root.join("authors", JoinType.LEFT);
            String value = like(author);
            return cb.or(
                    cb.like(cb.lower(authors.get("firstName")), value),
                    cb.like(cb.lower(authors.get("lastName")), value));
        };
    }

    public static Specification<Book> categoryContains(String category) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(category)) {
                return cb.conjunction();
            }
            query.distinct(true);
            return cb.like(cb.lower(root.join("categories", JoinType.LEFT).get("name")), like(category));
        };
    }

    public static Specification<Book> tagContains(String tag) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(tag)) {
                return cb.conjunction();
            }
            query.distinct(true);
            return cb.like(cb.lower(root.join("tags", JoinType.LEFT).get("name")), like(tag));
        };
    }

    private static String like(String value) {
        return "%" + value.toLowerCase().trim() + "%";
    }
}
