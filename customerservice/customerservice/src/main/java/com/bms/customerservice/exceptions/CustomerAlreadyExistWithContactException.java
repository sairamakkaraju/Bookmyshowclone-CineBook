package com.bms.customerservice.exceptions;

public class CustomerAlreadyExistWithContactException extends RuntimeException {

		    public CustomerAlreadyExistWithContactException() {
		        super("Customer already exists with this phone number");
		    }
		}
