package com.example.bookintelligence.service;

import com.example.bookintelligence.dto.ApiDtos.MetadataExtractionResponse;
import com.example.bookintelligence.exception.UnsupportedBookFormatException;
import com.example.bookintelligence.metadata.BookMetadataExtractor;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MetadataExtractionService {
    private final List<BookMetadataExtractor> extractors;

    public MetadataExtractionService(List<BookMetadataExtractor> extractors) {
        this.extractors = extractors;
    }

    public MetadataExtractionResponse extract(MultipartFile file) {
        return extractors.stream()
                .filter(extractor -> extractor.supports(file))
                .findFirst()
                .orElseThrow(() -> new UnsupportedBookFormatException(file.getOriginalFilename()))
                .extract(file);
    }
}
