package com.bms.theaterservice.exception;

public class ShowNotFoundException extends RuntimeException {

    public ShowNotFoundException() {
        super("Show not found");
    }

    public ShowNotFoundException(String message) {
        super(message);
    }
}