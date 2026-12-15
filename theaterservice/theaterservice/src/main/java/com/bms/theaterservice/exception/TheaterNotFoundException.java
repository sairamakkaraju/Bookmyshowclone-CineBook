package com.bms.theaterservice.exception;


public class TheaterNotFoundException extends RuntimeException {

    public TheaterNotFoundException(String message) {
        super(message);
    }
    

        public TheaterNotFoundException() {
            super("Theater not found with this ID");
        }
    }
