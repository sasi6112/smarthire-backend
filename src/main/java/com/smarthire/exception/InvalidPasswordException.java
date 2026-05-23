package com.smarthire.exception;

public class InvalidPasswordException extends ValidationException {

    public InvalidPasswordException(String message) {
        super("password", message);
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }
}
