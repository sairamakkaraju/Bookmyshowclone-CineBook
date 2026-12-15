package com.bms.theaterservice.exception;





public class TheaterAlreadyExistWithContactException extends RuntimeException {

    public TheaterAlreadyExistWithContactException() {
        super("Theater already exists with this phone number");
    }
}