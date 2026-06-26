package com.example.bookintelligence.exception;

import org.springframework.http.HttpStatus;

public class BookIntelligenceException extends RuntimeException {
    private final HttpStatus status;
    private final String title;

    public BookIntelligenceException(HttpStatus status, String title, String message) {
        super(message);
        this.status = status;
        this.title = title;
    }

    public HttpStatus status() {
        return status;
    }

    public String title() {
        return title;
    }
}
