package com.bms.customerservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bms.customerservice.dto.BookSeatDto;
import com.bms.customerservice.dto.ConfirmTicketDto;
import com.bms.customerservice.dto.ResponseStructure;
import com.bms.customerservice.dto.SeatDto;
import com.bms.customerservice.dto.createCustomerDto;
import com.bms.customerservice.dto.createMovieDto;
import com.bms.customerservice.entity.Customer;
import com.bms.customerservice.entity.Ticket;
import com.bms.customerservice.repository.CustomerRepository;
import com.bms.customerservice.service.CustomerService;

@RestController
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping("/create/customer")
    public ResponseEntity<ResponseStructure<Customer>> createCustomer(@RequestBody createCustomerDto dto) {
    	ResponseEntity<ResponseStructure<Customer>> createCustomer = customerService.createCustomerAccount(dto);
    	System.out.println(dto);
    	return createCustomer;
        
    }
//    customer find
    @GetMapping("/customer/find")
    public ResponseEntity<ResponseStructure<Customer>> findCustomerById( @RequestParam Long id) {

        return customerService.findCustomerById(id);
    }
//    customer delete
    @DeleteMapping("/customer/delete")
    public ResponseEntity<ResponseStructure<String>> deleteCustomer(@RequestParam Long id) {

        return customerService.deleteCustomer(id);
    }
    
//    find movie with theater
    
    @GetMapping("/customer/findmovie")
    public ResponseEntity<ResponseStructure<List<createMovieDto>>> findMovieByName( @RequestParam String movieName) {

        return customerService.findMovieByName(movieName);
    }
    
//	 available seats / select seats
	 @GetMapping("/customer/shows/seats/available")
	    public ResponseEntity<ResponseStructure<List<SeatDto>>> getAvailableSeats(@RequestParam long showId) {
	        return customerService. findAvailableSeats(showId);
	    }
	 
//	 book seats / freezee
	 @PostMapping("/customer/bookseat")
	    public ResponseEntity<ConfirmTicketDto> bookSeats(@RequestBody BookSeatDto dto) {

		 ConfirmTicketDto result = customerService.bookSeats(
	                dto.getCustomerId(),
	                dto.getShowId(),
	                dto.getSeat()
	        );

	        return ResponseEntity.ok(result);
	    }
	 
//	 book ticket and pay
	    @PutMapping("/customer/confirmticket/pay")
	    public ResponseEntity<Ticket> bookTicketPayment(
	            @RequestParam long custid) {

	        Ticket ticket = customerService. confirmTicketAndPay(custid);

	        return ResponseEntity.ok(ticket);
	    }
	    
//	    cancel
	    @DeleteMapping("/customer/cancelSeatSelection")
	    public ResponseEntity<ResponseStructure<List<SeatDto>>> cancelSeatSelection(
	            @RequestParam long custId) {
	    	
	               return customerService.cancelSeatSelection(custId);
	    }
	    
//	    ticket purchase history
	    @GetMapping("/customer/ticketpurchase/history")
	    public ResponseEntity<ResponseStructure<List<Ticket>>> ticketPurchaseHistory(@RequestParam Long custId){
	    	return customerService.getTicketPurchaseHistory(custId);
	    }
	    
//		get ticket by ticket id    
	    @GetMapping("/customer/ticketpurchase/find")
	    public ResponseEntity<ResponseStructure<Ticket>>getTicket(@RequestParam long ticketId){
	    	return customerService.getTicket(ticketId);
	    }
	    
//		  ticket status
		    @GetMapping("/customer/ticketpurchase/status")
		    public ResponseEntity<ResponseStructure<Ticket>> getTicketStatus(@RequestParam int ticketId){
		    	
		    	return customerService.getTicketStatus(ticketId);
		    }
		    
//		    cancel confirmed ticket 
		    @DeleteMapping("/customer/ticket/cancel")
		    public ResponseEntity<ResponseStructure<Ticket>> cancelTicket(
		            @RequestParam long ticketId) {

		        return customerService.cancelTicket(ticketId);
		    }
		    
//		    cancellation detailss
		    @GetMapping("/customer/ticket/cancellation/details")
		    public ResponseEntity<ResponseStructure<Ticket>> getCancellationDetails(@RequestParam long ticketId) {

		        return customerService.getCancellationDetails(ticketId);
		    }
		    
//		    refund 
		    @GetMapping("/customer/ticket/refund/status")
		    public ResponseEntity<ResponseStructure<String>> getRefundStatus(@RequestParam long ticketId) {

		        return customerService.getRefundStatus(ticketId);
		    }

		    @Autowired
		    private CustomerRepository customerRepository;
		    
		    @GetMapping("/customer/findByEmail")
		    public ResponseEntity<Customer> findByEmail(@RequestParam String email) {
		        return customerRepository.findByEmail(email)
		                .map(ResponseEntity::ok)
		                .orElse(ResponseEntity.notFound().build());
		    }
		    
}