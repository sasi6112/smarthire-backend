package com.smarthire.exception;

public class InvalidLocationException extends ValidationException {

    public InvalidLocationException(String message) {
        super("location", message);
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }
}
