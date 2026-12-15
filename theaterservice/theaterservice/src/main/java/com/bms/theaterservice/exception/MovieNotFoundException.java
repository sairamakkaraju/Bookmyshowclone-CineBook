package com.bms.theaterservice.exception;

public class MovieNotFoundException extends RuntimeException {

    public MovieNotFoundException() {
        super("Movie not found with this ID");
    }
} 