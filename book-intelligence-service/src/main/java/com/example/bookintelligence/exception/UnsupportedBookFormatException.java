package com.example.bookintelligence.exception;

import org.springframework.http.HttpStatus;

public class UnsupportedBookFormatException extends BookIntelligenceException {
    public UnsupportedBookFormatException(String filename) {
        super(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported file format", "Only PDF and EPUB files are supported: " + filename);
    }
}
