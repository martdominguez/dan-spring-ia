package com.example.bookintelligence.controller;

import com.example.bookintelligence.dto.ApiDtos.MetadataExtractionResponse;
import com.example.bookintelligence.dto.ApiDtos.MetadataSuggestionResponse;
import com.example.bookintelligence.dto.ApiDtos.PartialMetadataRequest;
import com.example.bookintelligence.service.MetadataExtractionService;
import com.example.bookintelligence.service.MetadataSuggestionService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/metadata")
class MetadataController {
    private final MetadataExtractionService extractionService;
    private final MetadataSuggestionService suggestionService;

    MetadataController(MetadataExtractionService extractionService, MetadataSuggestionService suggestionService) {
        this.extractionService = extractionService;
        this.suggestionService = suggestionService;
    }

    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    MetadataExtractionResponse extract(@RequestPart("file") MultipartFile file) {
        return extractionService.extract(file);
    }

    @PostMapping("/suggest")
    MetadataSuggestionResponse suggest(@Valid @RequestBody PartialMetadataRequest request) {
        return suggestionService.suggest(request);
    }
}
