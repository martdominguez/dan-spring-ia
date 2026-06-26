package com.example.bookcatalog.controller;

import com.example.bookcatalog.dto.AuthorRequest;
import com.example.bookcatalog.dto.AuthorResponse;
import com.example.bookcatalog.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
@Tag(name = "Authors", description = "Manage book authors")
public class AuthorController {

    private final AuthorService authorService;

    @GetMapping
    @Operation(summary = "List authors", description = "Returns paginated authors.", responses = @ApiResponse(responseCode = "200", description = "Authors returned"))
    public Page<AuthorResponse> findAll(@ParameterObject @PageableDefault(sort = "lastName") Pageable pageable) {
        return authorService.findAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an author", description = "Returns one author by id.", responses = {
            @ApiResponse(responseCode = "200", description = "Author found"),
            @ApiResponse(responseCode = "404", description = "Author not found", content = @Content)
    })
    public AuthorResponse findById(@Parameter(example = "1") @PathVariable Long id) {
        return authorService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an author", description = "Creates an author.", responses = {
            @ApiResponse(responseCode = "201", description = "Author created"),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content)
    })
    public AuthorResponse create(@Valid @RequestBody AuthorRequest request) {
        return authorService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an author", description = "Updates an existing author.", responses = {
            @ApiResponse(responseCode = "200", description = "Author updated"),
            @ApiResponse(responseCode = "404", description = "Author not found", content = @Content)
    })
    public AuthorResponse update(@Parameter(example = "1") @PathVariable Long id, @Valid @RequestBody AuthorRequest request) {
        return authorService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an author", description = "Deletes an author when no books still reference it.", responses = {
            @ApiResponse(responseCode = "204", description = "Author deleted"),
            @ApiResponse(responseCode = "404", description = "Author not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Author is still referenced", content = @Content)
    })
    public void delete(@Parameter(example = "1") @PathVariable Long id) {
        authorService.delete(id);
    }
}
