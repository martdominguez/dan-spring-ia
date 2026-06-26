package com.example.bookcatalog.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.bookcatalog.AbstractPostgresTest;
import com.example.bookcatalog.entity.Author;
import com.example.bookcatalog.entity.Book;
import com.example.bookcatalog.entity.Category;
import com.example.bookcatalog.entity.ReadingStatus;
import com.example.bookcatalog.entity.Tag;
import com.example.bookcatalog.specification.BookSpecifications;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

class BookRepositoryTest extends AbstractPostgresTest {

    @Autowired
    BookRepository bookRepository;

    @Autowired
    AuthorRepository authorRepository;

    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    TagRepository tagRepository;

    @Test
    void searchCombinesAuthorCategoryAndTagFilters() {
        Author author = new Author();
        author.setFirstName("Joshua");
        author.setLastName("Bloch");
        author = authorRepository.save(author);

        Category category = new Category();
        category.setName("Programming");
        category = categoryRepository.save(category);

        Tag tag = new Tag();
        tag.setName("Java");
        tag = tagRepository.save(tag);

        Book book = new Book();
        book.setTitle("Effective Java");
        book.setIsbn13("9780134685991");
        book.setReadingStatus(ReadingStatus.COMPLETED);
        book.getAuthors().add(author);
        book.getCategories().add(category);
        book.getTags().add(tag);
        bookRepository.save(book);

        var specification = BookSpecifications.titleContains("effective")
                .and(BookSpecifications.authorContains("bloch"))
                .and(BookSpecifications.categoryContains("programming"))
                .and(BookSpecifications.tagContains("java"));

        var results = bookRepository.findAll(specification, PageRequest.of(0, 10));

        assertThat(results.getContent()).extracting(Book::getTitle).containsExactly("Effective Java");
    }
}
