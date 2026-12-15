package com.bms.theaterservice.exception;

public class MovieAlreadyExistWithTitleException extends RuntimeException {

    public MovieAlreadyExistWithTitleException() {
        super("Movie already exists with this title");
    }
}