package com.example.bookintelligence.metadata;

import com.example.bookintelligence.dto.ApiDtos.MetadataExtractionResponse;
import org.springframework.web.multipart.MultipartFile;

public interface BookMetadataExtractor {
    boolean supports(MultipartFile file);

    MetadataExtractionResponse extract(MultipartFile file);
}
