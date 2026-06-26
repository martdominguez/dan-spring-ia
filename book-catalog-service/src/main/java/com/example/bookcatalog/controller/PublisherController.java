package com.example.bookcatalog.controller;

import com.example.bookcatalog.dto.PublisherRequest;
import com.example.bookcatalog.dto.PublisherResponse;
import com.example.bookcatalog.service.PublisherService;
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
@RequestMapping("/api/publishers")
@RequiredArgsConstructor
@Tag(name = "Publishers", description = "Manage book publishers")
public class PublisherController {

    private final PublisherService publisherService;

    @GetMapping
    @Operation(summary = "List publishers", description = "Returns paginated publishers.", responses = @ApiResponse(responseCode = "200", description = "Publishers returned"))
    public Page<PublisherResponse> findAll(@ParameterObject @PageableDefault(sort = "name") Pageable pageable) {
        return publisherService.findAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a publisher", description = "Returns one publisher by id.", responses = {
            @ApiResponse(responseCode = "200", description = "Publisher found"),
            @ApiResponse(responseCode = "404", description = "Publisher not found", content = @Content)
    })
    public PublisherResponse findById(@Parameter(example = "1") @PathVariable Long id) {
        return publisherService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a publisher", description = "Creates a publisher.", responses = {
            @ApiResponse(responseCode = "201", description = "Publisher created"),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content)
    })
    public PublisherResponse create(@Valid @RequestBody PublisherRequest request) {
        return publisherService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a publisher", description = "Updates an existing publisher.", responses = {
            @ApiResponse(responseCode = "200", description = "Publisher updated"),
            @ApiResponse(responseCode = "404", description = "Publisher not found", content = @Content)
    })
    public PublisherResponse update(@Parameter(example = "1") @PathVariable Long id, @Valid @RequestBody PublisherRequest request) {
        return publisherService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a publisher", description = "Deletes a publisher when no books still reference it.", responses = {
            @ApiResponse(responseCode = "204", description = "Publisher deleted"),
            @ApiResponse(responseCode = "404", description = "Publisher not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Publisher is still referenced", content = @Content)
    })
    public void delete(@Parameter(example = "1") @PathVariable Long id) {
        publisherService.delete(id);
    }
}
