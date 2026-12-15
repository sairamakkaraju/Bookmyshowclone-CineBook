
package com.bms.theaterservice.exception;

public class ShowAlreadyExistsException extends RuntimeException {

    public ShowAlreadyExistsException() {
        super("Show already exists for this date, time and screen");
    }
}
