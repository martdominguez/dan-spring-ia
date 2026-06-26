package com.example.bookintelligence.exception;

import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.reactive.function.client.WebClientRequestException;

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(BookIntelligenceException.class)
    ProblemDetail handleDomain(BookIntelligenceException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(ex.status(), ex.getMessage());
        detail.setTitle(ex.title());
        detail.setType(URI.create("https://example.com/problems/" + ex.title().toLowerCase().replace(" ", "-")));
        return detail;
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
    ProblemDetail handleValidation(Exception ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        detail.setTitle("Validation failed");
        return detail;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ProblemDetail handleTooLarge(MaxUploadSizeExceededException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.PAYLOAD_TOO_LARGE, "The uploaded file is larger than the configured limit.");
        detail.setTitle("File too large");
        return detail;
    }

    @ExceptionHandler(WebClientRequestException.class)
    ProblemDetail handleWebClient(WebClientRequestException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "A downstream service is unavailable or timed out.");
        detail.setTitle("Downstream service unavailable");
        return detail;
    }
}
