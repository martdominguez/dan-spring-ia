package com.example.bookcatalog.service;

import com.example.bookcatalog.dto.BookRequest;
import com.example.bookcatalog.dto.BookResponse;
import com.example.bookcatalog.entity.Book;
import com.example.bookcatalog.entity.ReadingStatus;
import com.example.bookcatalog.exception.ResourceNotFoundException;
import com.example.bookcatalog.mapper.BookMapper;
import com.example.bookcatalog.repository.AuthorRepository;
import com.example.bookcatalog.repository.BookRepository;
import com.example.bookcatalog.repository.CategoryRepository;
import com.example.bookcatalog.repository.PublisherRepository;
import com.example.bookcatalog.repository.TagRepository;
import com.example.bookcatalog.specification.BookSpecifications;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final PublisherRepository publisherRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final BookMapper bookMapper;

    @Transactional(readOnly = true)
    public Page<BookResponse> findAll(Pageable pageable) {
        return bookRepository.findAll(pageable).map(bookMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public BookResponse findById(Long id) {
        return bookMapper.toResponse(getBook(id));
    }

    @Transactional(readOnly = true)
    public Page<BookResponse> search(String title, String author, String isbn, String category, String tag, Pageable pageable) {
        Specification<Book> specification = Specification.allOf(
                BookSpecifications.titleContains(title),
                BookSpecifications.authorContains(author),
                BookSpecifications.isbnContains(isbn),
                BookSpecifications.categoryContains(category),
                BookSpecifications.tagContains(tag));
        return bookRepository.findAll(specification, pageable).map(bookMapper::toResponse);
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        Book book = new Book();
        applyRequest(book, request);
        return bookMapper.toResponse(bookRepository.save(book));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = getBook(id);
        applyRequest(book, request);
        return bookMapper.toResponse(book);
    }

    @Transactional
    public void delete(Long id) {
        bookRepository.delete(getBook(id));
    }

    private Book getBook(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book", id));
    }

    private void applyRequest(Book book, BookRequest request) {
        book.setIsbn10(blankToNull(request.isbn10()));
        book.setIsbn13(blankToNull(request.isbn13()));
        book.setTitle(request.title());
        book.setSubtitle(request.subtitle());
        book.setDescription(request.description());
        book.setPublicationDate(request.publicationDate());
        book.setEdition(request.edition());
        book.setLanguage(request.language());
        book.setPageCount(request.pageCount());
        book.setPersonalRating(request.personalRating());
        book.setReadingStatus(request.readingStatus() == null ? ReadingStatus.NOT_STARTED : request.readingStatus());
        book.setPurchaseDate(request.purchaseDate());
        book.setPurchasePrice(request.purchasePrice());
        book.setPurchaseLocation(request.purchaseLocation());
        book.setNotes(request.notes());
        book.setEbook(Boolean.TRUE.equals(request.ebook()));
        book.setPhysicalBook(request.physicalBook() == null || request.physicalBook());
        book.setFavorite(Boolean.TRUE.equals(request.favorite()));

        book.setPublisher(request.publisherId() == null
                ? null
                : publisherRepository.findById(request.publisherId())
                        .orElseThrow(() -> new ResourceNotFoundException("Publisher", request.publisherId())));
        book.setAuthors(new HashSet<>(findAllOrThrow(authorRepository, request.authorIds(), "Author", author -> author.getId())));
        book.setCategories(new HashSet<>(findAllOrThrow(categoryRepository, request.categoryIds(), "Category", category -> category.getId())));
        book.setTags(new HashSet<>(findAllOrThrow(tagRepository, request.tagIds(), "Tag", tag -> tag.getId())));
    }

    private <T> List<T> findAllOrThrow(
            JpaRepository<T, Long> repository,
            Set<Long> ids,
            String resourceName,
            Function<T, Long> idReader) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<T> resources = repository.findAllById(ids);
        Set<Long> foundIds = resources.stream().map(idReader).collect(Collectors.toSet());
        ids.stream()
                .filter(id -> !foundIds.contains(id))
                .findFirst()
                .ifPresent(id -> {
                    throw new ResourceNotFoundException(resourceName, id);
                });
        return resources;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
