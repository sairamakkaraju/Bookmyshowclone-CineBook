package com.bms.customerservice.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.bms.customerservice.dto.ResponseStructure;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomerAlreadyExistWithContactException.class)
    public ResponseEntity<ResponseStructure<String>> handleCustomerAlreadyExist(CustomerAlreadyExistWithContactException exception) {

        ResponseStructure<String> responseStructure = new ResponseStructure<String>();

        responseStructure.setStatuscode(HttpStatus.CONFLICT.value());
        responseStructure.setMessage(exception.getMessage());
        responseStructure.setData("Customer already exists");

        return new ResponseEntity<ResponseStructure<String>>(responseStructure, HttpStatus.CONFLICT);
    }
    
    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ResponseStructure<String>> handleCustomerNotFound(CustomerNotFoundException exception) {

        ResponseStructure<String> responseStructure = new ResponseStructure<String>();

        responseStructure.setStatuscode(HttpStatus.NOT_FOUND.value());
        responseStructure.setMessage(exception.getMessage());
        responseStructure.setData("Customer does not exist");

        return new ResponseEntity<ResponseStructure<String>>(responseStructure, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(TicketNotFoundException.class)
    public ResponseEntity<ResponseStructure<String>> handleTicketNotFound(
            TicketNotFoundException ex) {

        ResponseStructure<String> response = new ResponseStructure<>();

        response.setStatuscode(HttpStatus.NOT_FOUND.value());
        response.setMessage(ex.getMessage());
        response.setData(null);

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(PaymentFailedException.class)
    public ResponseEntity<ResponseStructure<String>> handlePaymenetFailed() {

        ResponseStructure<String> response = new ResponseStructure<>();

        response.setStatuscode(HttpStatus.NOT_FOUND.value());
        response.setMessage("payment failed");
        response.setData(null);

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(NoLockedSeatsFoundException.class)
    public ResponseEntity<ResponseStructure<String>> handleLockedSeats() {

        ResponseStructure<String> response = new ResponseStructure<>();

        response.setStatuscode(HttpStatus.NOT_FOUND.value());
        response.setMessage("No locked seats found ");
        response.setData(null);

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
}