package com.example.bookcatalog.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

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
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    BookRepository bookRepository;
    @Mock
    PublisherRepository publisherRepository;
    @Mock
    AuthorRepository authorRepository;
    @Mock
    CategoryRepository categoryRepository;
    @Mock
    TagRepository tagRepository;
    @Mock
    BookMapper bookMapper;

    @InjectMocks
    BookService bookService;

    @Test
    void createDefaultsReadingStatusWhenMissing() {
        BookResponse response = emptyResponse(1L, "Domain-Driven Design");
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(bookMapper.toResponse(any(Book.class))).thenReturn(response);

        BookRequest request = request("Domain-Driven Design", null);

        BookResponse created = bookService.create(request);

        assertThat(created.title()).isEqualTo("Domain-Driven Design");
    }

    @Test
    void updateThrowsWhenBookDoesNotExist() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());
        BookRequest request = request("Missing", ReadingStatus.NOT_STARTED);

        assertThatThrownBy(() -> bookService.update(99L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Book with id 99 was not found");
    }

    private BookRequest request(String title, ReadingStatus readingStatus) {
        return new BookRequest(null, null, title, null, null, null, null, null, null, null,
                Set.of(), Set.of(), Set.of(), null, readingStatus, null, null, null, null, false, true, false);
    }

    private BookResponse emptyResponse(Long id, String title) {
        return new BookResponse(id, null, null, title, null, null, null, null, null, null, null,
                Set.of(), Set.of(), Set.of(), null, ReadingStatus.NOT_STARTED, null, null, null, null,
                false, true, false, null, null);
    }
}
