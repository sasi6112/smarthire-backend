package com.smarthire.exception;

public class InvalidCompanyNameException extends ValidationException {

    public InvalidCompanyNameException(String message) {
        super("companyName", message);
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }
}
