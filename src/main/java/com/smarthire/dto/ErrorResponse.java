package com.smarthire.dto;

public class ErrorResponse {
    private String message;
    private String field;
    private int status;

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getField() { return field; }
    public void setField(String field) { this.field = field; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
}
