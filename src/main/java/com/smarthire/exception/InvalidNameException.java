package com.smarthire.exception;

public class InvalidNameException extends ValidationException {

    public InvalidNameException(String message) {
        super("name", message);
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }
}
