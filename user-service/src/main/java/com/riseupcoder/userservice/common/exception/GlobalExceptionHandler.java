package com.riseupcoder.userservice.common.exception;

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

    @ExceptionHandler(APIException.class)
    public ResponseEntity<ProblemDetail> handleAPIException(APIException ex) {
        ProblemDetail pd = createProblemDetail(ex.getTitle(), ex.getMessage(),
                ex.getStatus()
        );

        return ResponseEntity.status(ex.getStatus()).body(pd);
    }

    // -------------------------- Utils ------------------------------------------
    private ProblemDetail createProblemDetail(String title, String message, HttpStatus status) {

        ProblemDetail pd = ProblemDetail.forStatus(status);

        pd.setTitle(title);
        pd.setDetail(message);
        pd.setProperty("timestamp", Instant.now());
        pd.setProperty("success", false);

        return pd;
    }
}
