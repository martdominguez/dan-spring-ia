package com.example.bookcatalog.controller;

import com.example.bookcatalog.dto.BookRequest;
import com.example.bookcatalog.dto.BookResponse;
import com.example.bookcatalog.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@Tag(name = "Books", description = "Manage catalog books")
public class BookController {

    private final BookService bookService;

    @GetMapping
    @Operation(
            summary = "List books",
            description = "Returns a paginated and sortable list of books.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Books returned successfully")
            })
    public Page<BookResponse> findAll(@ParameterObject @PageableDefault(sort = "title") Pageable pageable) {
        return bookService.findAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get a book",
            description = "Returns one book by its identifier, including publisher, authors, categories, and tags.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Book found"),
                    @ApiResponse(responseCode = "404", description = "Book not found", content = @Content)
            })
    public BookResponse findById(@Parameter(description = "Book id", example = "1") @PathVariable Long id) {
        return bookService.findById(id);
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search books",
            description = "Searches books by any combination of title, author, ISBN, category, and tag using Spring Data Specifications.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Search results returned successfully")
            })
    public Page<BookResponse> search(
            @Parameter(example = "spring") @RequestParam(required = false) String title,
            @Parameter(example = "bloch") @RequestParam(required = false) String author,
            @Parameter(example = "9780134685991") @RequestParam(required = false) String isbn,
            @Parameter(example = "cloud") @RequestParam(required = false) String category,
            @Parameter(example = "kubernetes") @RequestParam(required = false) String tag,
            @ParameterObject @PageableDefault(sort = "title") Pageable pageable) {
        return bookService.search(title, author, isbn, category, tag, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a book",
            description = "Creates a book. Relationships are supplied as publisherId, authorIds, categoryIds, and tagIds.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(schema = @Schema(implementation = BookRequest.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "isbn13": "9780134685991",
                                      "title": "Effective Java",
                                      "subtitle": "Best Practices for the Java Platform",
                                      "publicationDate": "2018-01-06",
                                      "language": "English",
                                      "pageCount": 416,
                                      "publisherId": 1,
                                      "authorIds": [1],
                                      "categoryIds": [1],
                                      "tagIds": [1],
                                      "personalRating": 5,
                                      "readingStatus": "COMPLETED",
                                      "physicalBook": true,
                                      "favorite": true
                                    }
                                    """))),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Book created"),
                    @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content),
                    @ApiResponse(responseCode = "404", description = "Related resource not found", content = @Content)
            })
    public BookResponse create(@Valid @RequestBody BookRequest request) {
        return bookService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a book",
            description = "Replaces the editable fields and relationships of an existing book.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Book updated"),
                    @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content),
                    @ApiResponse(responseCode = "404", description = "Book or related resource not found", content = @Content)
            })
    public BookResponse update(@Parameter(example = "1") @PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return bookService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete a book",
            description = "Deletes a book and its join-table relationships.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Book deleted"),
                    @ApiResponse(responseCode = "404", description = "Book not found", content = @Content)
            })
    public void delete(@Parameter(example = "1") @PathVariable Long id) {
        bookService.delete(id);
    }
}
