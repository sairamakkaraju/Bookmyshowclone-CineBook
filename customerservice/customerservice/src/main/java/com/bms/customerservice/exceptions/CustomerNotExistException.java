package com.bms.customerservice.exceptions;

public class CustomerNotExistException extends RuntimeException {

	public CustomerNotExistException(String message) {
		super(message);
	}

}