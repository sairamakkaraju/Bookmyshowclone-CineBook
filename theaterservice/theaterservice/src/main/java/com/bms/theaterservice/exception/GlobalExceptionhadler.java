package com.bms.theaterservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.bms.theaterservice.dto.ResponseStructure;

// theateralreadyexist
@RestControllerAdvice
public class GlobalExceptionhadler {
	@ExceptionHandler(TheaterAlreadyExistWithContactException.class)
	public ResponseEntity<ResponseStructure<String>> handleTheaterAlreadyExistWithContactException(){
		ResponseStructure<String> resrestructure = new ResponseStructure<String>();
		resrestructure.setStatuscode(HttpStatus.NOT_FOUND.value());
		resrestructure.setMessage("Theater NOT FOUND");
		resrestructure.setData("Theater NOT FOUND");
		return new ResponseEntity<ResponseStructure<String>>(resrestructure,HttpStatus.FOUND);
	}

//	theaternotfound
	@ExceptionHandler(TheaterNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleTheaterNotFound(TheaterNotFoundException e) {

	    ResponseStructure<String> response = new ResponseStructure<>();

	    response.setStatuscode(HttpStatus.NOT_FOUND.value());
	    response.setMessage("THEATER NOT FOUND");
	    response.setData(e.getMessage());

	    return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
	}
	

	@RestControllerAdvice
	public class GlobalExceptionHandler {

	    // MOVIE ALREADY EXISTS
	    @ExceptionHandler(MovieAlreadyExistWithTitleException.class)
	    public ResponseEntity<ResponseStructure<String>> handleMovieAlreadyExists(MovieAlreadyExistWithTitleException exception) {

	        ResponseStructure<String> responseStructure = new ResponseStructure<String>();

	        responseStructure.setStatuscode(HttpStatus.CONFLICT.value());
	        responseStructure.setMessage(exception.getMessage());
	        responseStructure.setData("Duplicate movie title");

	        return new ResponseEntity<ResponseStructure<String>>(responseStructure, HttpStatus.CONFLICT);
	    }

	    // MOVIE NOT FOUND
	    @ExceptionHandler(MovieNotFoundException.class)
	    public ResponseEntity<ResponseStructure<String>> handleMovieNotFound(MovieNotFoundException exception) {

	        ResponseStructure<String> responseStructure = new ResponseStructure<String>();

	        responseStructure.setStatuscode(HttpStatus.NOT_FOUND.value());
	        responseStructure.setMessage(exception.getMessage());
	        responseStructure.setData("Movie does not exist");

	        return new ResponseEntity<ResponseStructure<String>>(responseStructure, HttpStatus.NOT_FOUND);
	    }
	}
//	
	@ExceptionHandler(ShowAlreadyExistsException.class)
	public ResponseEntity<ResponseStructure<String>> handleShowAlreadyExists(
	        ShowAlreadyExistsException ex) {

	    ResponseStructure<String> response = new ResponseStructure<>();

	    response.setStatuscode(HttpStatus.CONFLICT.value());
	    response.setMessage(ex.getMessage());
	    response.setData("SHOW ALREADY EXISTS");

	    return new ResponseEntity<>(response, HttpStatus.CONFLICT);
	}


	@ExceptionHandler(MovieNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleMovieNotFound( MovieNotFoundException ex) {

	    ResponseStructure<String> response = new ResponseStructure<>();

	    response.setStatuscode(HttpStatus.NOT_FOUND.value());
	    response.setMessage(ex.getMessage());
	    response.setData("MOVIE NOT FOUND");

	    return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
	}
	
//	shownot found
	
	@ExceptionHandler(ShowNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleShowNotFound(
	        ShowNotFoundException ex) {

	    ResponseStructure<String> responseStructure =
	            new ResponseStructure<String>();

	    responseStructure.setStatuscode(HttpStatus.NOT_FOUND.value());
	    responseStructure.setMessage(ex.getMessage());
	    responseStructure.setData("SHOW NOT FOUND");

	    return new ResponseEntity<ResponseStructure<String>>(
	            responseStructure, HttpStatus.NOT_FOUND);
	}
	
//	seats execption
	
	@ExceptionHandler(SeatNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleSeatNotFpun(){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.NOT_FOUND.value());
		rs.setMessage("seat is not found");
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(SeatNotAvailableException.class)
	public ResponseEntity<ResponseStructure<String>> handleSeatNotAvailable(){
		ResponseStructure<String> rs = new ResponseStructure<String>();
		rs.setStatuscode(HttpStatus.NOT_FOUND.value());
		rs.setMessage("seat is not available");
		rs.setData("");
		
		return new ResponseEntity<ResponseStructure<String>>(rs,HttpStatus.NOT_FOUND);
	}


}
