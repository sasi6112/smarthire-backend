package com.smarthire.exception;

public class InvalidEmailException extends ValidationException {

    public InvalidEmailException(String message) {
        super("email", message);
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }
}
