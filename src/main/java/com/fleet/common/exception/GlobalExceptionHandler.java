package com.fleet.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Catches exceptions thrown across the app and maps them to appropriate HTTP
 * responses
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles DuplicateEntityException and returns 409 Conflict
     *
     * @param e the thrown exception
     * @return 409 response with the exception message
     */
    @ExceptionHandler(DuplicateEntityException.class)
    public ResponseEntity<String> handleDuplicate(DuplicateEntityException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }

    /**
     * Handles NotFoundException and returns 404 Not Found
     *
     * @param e the thrown exception
     * @return 404 response with the exception message
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<String> handleNotFound(NotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    /**
     * Handles CarNotAvailableException and returns 409 Conflict
     *
     * @param e the thrown exception
     * @return 409 response with the exception message
     */
    @ExceptionHandler(CarNotAvailableException.class)
    public ResponseEntity<String> handleCarNotAvailable(CarNotAvailableException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }

    /**
     * Handles LicenseValidationException and returns 400 Bad Request
     *
     * @param e the thrown exception
     * @return 400 response with the exception message
     */
    @ExceptionHandler(LicenseValidationException.class)
    public ResponseEntity<String> handleLicenseValidation(LicenseValidationException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }
}