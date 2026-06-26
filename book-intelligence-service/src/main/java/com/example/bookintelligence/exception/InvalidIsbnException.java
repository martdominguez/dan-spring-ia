package com.example.bookintelligence.exception;

import org.springframework.http.HttpStatus;

public class InvalidIsbnException extends BookIntelligenceException {
    public InvalidIsbnException(String isbn) {
        super(HttpStatus.BAD_REQUEST, "Invalid ISBN", "The value is not a valid ISBN-10 or ISBN-13: " + isbn);
    }
}
