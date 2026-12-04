package com.riseupcoder.userservice.common.exception;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@Getter
@Setter
public class APIException extends RuntimeException {

    private final String title;
    private final String message;
    private final HttpStatus status;

    public APIException(String title, String message, HttpStatus status) {
        this.title = title;
        this.message = message;
        this.status = status;
    }
}
