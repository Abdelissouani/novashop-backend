package com.novashop.common.exception;

/** Levée quand une ressource demandée n'existe pas. Traduite en HTTP 404 par le GlobalExceptionHandler. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
