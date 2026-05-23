package com.smarthire.exception;

public class InvalidJobTitleException extends ValidationException {

    public InvalidJobTitleException(String message) {
        super("title", message);
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }
}
