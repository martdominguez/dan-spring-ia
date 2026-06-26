package com.example.bookcatalog.controller;

import com.example.bookcatalog.dto.TagRequest;
import com.example.bookcatalog.dto.TagResponse;
import com.example.bookcatalog.service.TagService;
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
@RequestMapping("/api/tags")
@RequiredArgsConstructor
@Tag(name = "Tags", description = "Manage book tags")
public class TagController {

    private final TagService tagService;

    @GetMapping
    @Operation(summary = "List tags", description = "Returns paginated tags.", responses = @ApiResponse(responseCode = "200", description = "Tags returned"))
    public Page<TagResponse> findAll(@ParameterObject @PageableDefault(sort = "name") Pageable pageable) {
        return tagService.findAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a tag", description = "Returns one tag by id.", responses = {
            @ApiResponse(responseCode = "200", description = "Tag found"),
            @ApiResponse(responseCode = "404", description = "Tag not found", content = @Content)
    })
    public TagResponse findById(@Parameter(example = "1") @PathVariable Long id) {
        return tagService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a tag", description = "Creates a tag.", responses = {
            @ApiResponse(responseCode = "201", description = "Tag created"),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content)
    })
    public TagResponse create(@Valid @RequestBody TagRequest request) {
        return tagService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a tag", description = "Updates an existing tag.", responses = {
            @ApiResponse(responseCode = "200", description = "Tag updated"),
            @ApiResponse(responseCode = "404", description = "Tag not found", content = @Content)
    })
    public TagResponse update(@Parameter(example = "1") @PathVariable Long id, @Valid @RequestBody TagRequest request) {
        return tagService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a tag", description = "Deletes a tag when no books still reference it.", responses = {
            @ApiResponse(responseCode = "204", description = "Tag deleted"),
            @ApiResponse(responseCode = "404", description = "Tag not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Tag is still referenced", content = @Content)
    })
    public void delete(@Parameter(example = "1") @PathVariable Long id) {
        tagService.delete(id);
    }
}
