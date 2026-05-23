package com.smarthire.exception;

public class InvalidFileException extends ValidationException {

    public InvalidFileException(String message) {
        super("file", message);
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }
}
