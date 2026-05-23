package com.smarthire.exception;

public class InvalidSalaryException extends ValidationException {

    public InvalidSalaryException(String message) {
        super("salary", message);
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }
}
