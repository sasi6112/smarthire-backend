package com.smarthire.exception;

import com.smarthire.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Build error with field name - used for validation errors
    private ResponseEntity<ErrorResponse> buildFieldError(String field, String message,
                                                          int status, HttpStatus httpStatus) {
        ErrorResponse error = new ErrorResponse();
        error.setField(field);
        error.setMessage(message);
        error.setStatus(status);
        return new ResponseEntity<>(error, httpStatus);
    }

    // Build error without field - used for general errors
    private ResponseEntity<ErrorResponse> buildError(String message, int status, HttpStatus httpStatus) {
        ErrorResponse error = new ErrorResponse();
        error.setMessage(message);
        error.setStatus(status);
        return new ResponseEntity<>(error, httpStatus);
    }

    // Catches ALL validation exceptions (email, password, name, salary etc.)
    // ValidationException is the parent - all custom field exceptions extend it
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(ValidationException ex) {
        return buildFieldError(ex.getField(), ex.getMessage(), 400, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailExists(EmailAlreadyExistsException ex) {
        return buildFieldError("email", ex.getMessage(), 409, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
        return buildError(ex.getMessage(), 404, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(CompanyNotApprovedException.class)
    public ResponseEntity<ErrorResponse> handleNotApproved(CompanyNotApprovedException ex) {
        return buildError(ex.getMessage(), 403, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(CompanyBlockedException.class)
    public ResponseEntity<ErrorResponse> handleBlocked(CompanyBlockedException ex) {
        return buildError(ex.getMessage(), 403, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return buildError(ex.getMessage(), 404, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException ex) {
        return buildError(ex.getMessage(), 400, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        return buildError("Something went wrong. Please try again.", 500, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
