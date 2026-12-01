package com.riseupcoder.catalogservice.exception;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleResourceNotFoundException(ResourceNotFoundException ex) {
        ProblemDetail pd = createProblemDetail("Resource not found", ex.getMessage(),
                HttpStatus.NOT_FOUND
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(pd);
    }


    // ------------------------------ Util ------------------------------------
    public ProblemDetail createProblemDetail(String title, String message, HttpStatus status) {
        ProblemDetail pd = ProblemDetail.forStatus(status);

        pd.setTitle(title);
        pd.setDetail(message);
        pd.setProperty("timestamp", Instant.now());
        pd.setProperty("success", false);
        return pd;
    }
}
