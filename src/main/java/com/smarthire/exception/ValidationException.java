package com.smarthire.exception;

// Base validation exception - all field validation exceptions extend this
public class ValidationException extends RuntimeException {

    private String field;
    private String message;

    public ValidationException(String field, String message) {
        super(message);
        this.field = field;
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public String getField() {
        return field;
    }
}
