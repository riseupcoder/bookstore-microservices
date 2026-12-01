package com.riseupcoder.catalogservice.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, String fieldName, String fieldId) {
        super(String.format("%s not found with %s: %s", resourceName, fieldName, fieldId));
    }
}
