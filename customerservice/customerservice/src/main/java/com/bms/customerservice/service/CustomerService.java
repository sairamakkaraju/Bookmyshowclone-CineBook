
package com.bms.customerservice.service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.bms.customerservice.dto.ConfirmTicketDto;
import com.bms.customerservice.dto.ResponseStructure;
import com.bms.customerservice.dto.SeatDto;
import com.bms.customerservice.dto.ShowDto;
import com.bms.customerservice.dto.createCustomerDto;
import com.bms.customerservice.dto.createMovieDto;

import com.bms.customerservice.entity.Customer;
import com.bms.customerservice.entity.Ticket;
import com.bms.customerservice.exceptions.CustomerAlreadyExistWithContactException;
import com.bms.customerservice.exceptions.CustomerNotExistException;
import com.bms.customerservice.exceptions.CustomerNotFoundException;
import com.bms.customerservice.exceptions.NoLockedSeatsFoundException;
import com.bms.customerservice.exceptions.PaymentFailedException;
import com.bms.customerservice.exceptions.SeatNotAvailableException;
import com.bms.customerservice.exceptions.TicketNotFoundException;
import com.bms.customerservice.repository.CustomerRepository;
import com.bms.customerservice.repository.TicketRepository;

import tools.jackson.databind.ObjectMapper;

@Service
public class CustomerService {
	@Value("${theater.url:https://bookmyshowclone-cinebook-3.onrender.com}")
	private String theaterUrl;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private TicketRepository ticketRepository;


    // Create Customer Account
    public ResponseEntity<ResponseStructure<Customer>> createCustomerAccount(
            createCustomerDto createCustomerDto) {

        Optional<Customer> customerOptional =
                customerRepository.findByPhone(createCustomerDto.getPhone());

        if (customerOptional.isPresent()) {
            throw new CustomerAlreadyExistWithContactException();
        }

        Customer newCustomer = new Customer();

        newCustomer.setName(createCustomerDto.getName());
        newCustomer.setEmail(createCustomerDto.getEmail());
        newCustomer.setPhone(createCustomerDto.getPhone());
        newCustomer.setAge(createCustomerDto.getAge());
        newCustomer.setGender(createCustomerDto.getGender());

        Customer savedCustomer = customerRepository.save(newCustomer);

        ResponseStructure<Customer> responseStructure =
                new ResponseStructure<Customer>();

        responseStructure.setStatuscode(HttpStatus.CREATED.value());
        responseStructure.setMessage("NEW CUSTOMER CREATED SUCCESSFULLY");
        responseStructure.setData(savedCustomer);

        return new ResponseEntity<ResponseStructure<Customer>>(
                responseStructure, HttpStatus.CREATED);
    }


    // Find Customer By Id
    public ResponseEntity<ResponseStructure<Customer>> findCustomerById(Long id) {

        Optional<Customer> customerOptional =
                customerRepository.findById(id);

        if (customerOptional.isEmpty()) {
            throw new CustomerNotFoundException();
        }

        Customer customer = customerOptional.get();

        ResponseStructure<Customer> responseStructure =
                new ResponseStructure<Customer>();

        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("CUSTOMER FOUND SUCCESSFULLY");
        responseStructure.setData(customer);

        return new ResponseEntity<ResponseStructure<Customer>>(
                responseStructure, HttpStatus.OK);
    }


    // Delete Customer
    public ResponseEntity<ResponseStructure<String>> deleteCustomer(Long id) {

        Optional<Customer> customerOptional =
                customerRepository.findById(id);

        if (customerOptional.isEmpty()) {
            throw new CustomerNotFoundException();
        }

        customerRepository.delete(customerOptional.get());

        ResponseStructure<String> responseStructure =
                new ResponseStructure<String>();

        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("CUSTOMER DELETED SUCCESSFULLY");
        responseStructure.setData("Customer ID: " + id);

        return new ResponseEntity<ResponseStructure<String>>(
                responseStructure, HttpStatus.OK);
    }


    // Find Movie By Name
    public ResponseEntity<ResponseStructure<List<createMovieDto>>> findMovieByName(
            String name) {

        String url =
                "https://bookmyshowclone-cinebook-3.onrender.com/customer/findMovie?movieName=" + name;

        ResponseEntity<ResponseStructure<List<createMovieDto>>> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<ResponseStructure<List<createMovieDto>>>() {}
                );

        return response;
    }


    // Find Available Seats From Theater Service
    public ResponseEntity<ResponseStructure<List<SeatDto>>> findAvailableSeats(
            long id) {

        String url =
                "https://bookmyshowclone-cinebook-3.onrender.com/shows/seats/available?showId=" + id;

        ResponseEntity<ResponseStructure<List<SeatDto>>> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<ResponseStructure<List<SeatDto>>>() {}
                );

        if (response.getBody() == null ||
                response.getBody().getData() == null) {
            throw new RuntimeException("AVAILABLE SEATS NOT FOUND");
        }

        List<SeatDto> seats = response.getBody().getData();

        List<SeatDto> availableSeats = new ArrayList<>();

        for (SeatDto seat : seats) {

            String key = getSeatKey(id, seat.getSeatno());

            String value = redisTemplate.opsForValue().get(key);

            if (value == null) {
                availableSeats.add(seat);
            }
        }

        return ResponseEntity.ok(
                new ResponseStructure<>(
                        HttpStatus.OK.value(),
                        "AVAILABLE SEATS FETCHED SUCCESSFULLY",
                        availableSeats
                )
        );
    }


    // Helper Method To Get Seat Key
    private String getSeatKey(long showId, String seatNo) {

        return "lockseat:" + showId + ":" +
                seatNo.toUpperCase(Locale.ROOT);
    }


   // Book Seats
    public ConfirmTicketDto bookSeats(
            long customerId,
            long showId,
            List<String> seats) {

        // 1. Validate Selected Seats
        if (seats == null || seats.isEmpty()) {
            throw new IllegalArgumentException("PLEASE SELECT SEATS");
        }

        if (seats.stream().anyMatch(
                seat -> seat == null || seat.isBlank())) {

            throw new IllegalArgumentException("INVALID SEAT NUMBER");
        }

        Set<String> uniqueSeats = new HashSet<>();

        for (String seat : seats) {

            if (!uniqueSeats.add(seat.toUpperCase(Locale.ROOT))) {
                throw new IllegalArgumentException(
                        "DUPLICATE SEATS SELECTED");
            }
        }


        // 2. Find Customer
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new CustomerNotExistException("CUSTOMER NOT FOUND"));

        String value = "customer:" + customerId;

        List<String> lockedKeys = new ArrayList<>();

        try {

            // 3. Get Show Details From Theater Service
            String showUrl =
                    "https://bookmyshowclone-cinebook-3.onrender.com/theater/findShow?showId=" + showId;

            ResponseEntity<ResponseStructure<ShowDto>> showResponse =
                    restTemplate.exchange(
                            showUrl,
                            HttpMethod.GET,
                            null,
                            new ParameterizedTypeReference<ResponseStructure<ShowDto>>() {}
                    );

            if (showResponse.getBody() == null ||
                    showResponse.getBody().getData() == null) {

                throw new RuntimeException("SHOW DETAILS NOT FOUND");
            }

            ShowDto show = showResponse.getBody().getData();


            // 4. Get Available Seats From Theater Service
            String seatUrl =
                    "https://bookmyshowclone-cinebook-3.onrender.com/shows/seats/available?showId=" + showId;

            ResponseEntity<ResponseStructure<List<SeatDto>>> seatResponse =
                    restTemplate.exchange(
                            seatUrl,
                            HttpMethod.GET,
                            null,
                            new ParameterizedTypeReference<ResponseStructure<List<SeatDto>>>() {}
                    );

            if (seatResponse.getBody() == null ||
                    seatResponse.getBody().getData() == null) {

                throw new RuntimeException("AVAILABLE SEATS NOT FOUND");
            }

            List<SeatDto> availableSeats =
                    seatResponse.getBody().getData();


            // 5. Validate Selected Seats
            for (String selectedSeat : seats) {

                boolean found = false;

                for (SeatDto seat : availableSeats) {

                    if (seat.getSeatno() != null &&
                            seat.getSeatno().equalsIgnoreCase(selectedSeat)) {

                        found = true;
                        break;
                    }
                }

                if (!found) {

                    throw new SeatNotAvailableException(
                            selectedSeat +
                            " SEAT DOES NOT EXIST OR IS NOT AVAILABLE");
                }
            }


            // 6. Freeze Seats In Redis
            for (String seat : seats) {

                String key = getSeatKey(showId, seat);
                Boolean result = redisTemplate.opsForValue()
                        .setIfAbsent(
                                key,
                                value,
                                Duration.ofMinutes(2)
                        );

                if (!Boolean.TRUE.equals(result)) {

                    throw new SeatNotAvailableException(
                            seat + " IS ALREADY RESERVED");
                }

                lockedKeys.add(key);
            }


         // 7. Create ConfirmTicketDto

            ConfirmTicketDto dto = new ConfirmTicketDto();

            dto.setMoviename(show.getTitle());
            dto.setDate(show.getDate());
            dto.setTime(show.getTime());
            dto.setLanguage(show.getLanguage());

            dto.setNoOfSeats(seats.size());
            dto.setSeatno(String.join(",", seats));

            dto.setShowId(showId);

            // IMPORTANT: Set Theater ID
            dto.setTheaterId(show.getTheaterId());
            dto.setTheatreName(show.getTheaterName());

            dto.setTicketPrice(show.getPrice());
            dto.setConvenienceFees(0.0);


            dto.setScreenNo(show.getScreenno());

            double totalPrice =
                    (show.getPrice() * seats.size())
                    + dto.getConvenienceFees();

            dto.setTotalPrice(totalPrice);

            dto.setCustomer(customer.getName());
            dto.setCustomerNo(String.valueOf(customer.getPhone()));


            // 8. Store Confirmation Details In Redis
            String confirmKey = "confirmticket:" + customerId;

            String json = objectMapper.writeValueAsString(dto);

            redisTemplate.opsForValue().set(
                    confirmKey,
                    json,
                    Duration.ofMinutes(2)
            );


            // 9. Return Ticket Details
            return dto;

        } catch (SeatNotAvailableException e) {

            // Release Locks If Booking Fails
            for (String key : lockedKeys) {

                String existingValue =
                        redisTemplate.opsForValue().get(key);

                if (value.equals(existingValue)) {
                    redisTemplate.delete(key);
                }
            }

            throw e;

        } catch (Exception e) {

            // Release Locks If Any Other Error Occurs
            for (String key : lockedKeys) {

                String existingValue =
                        redisTemplate.opsForValue().get(key);

                if (value.equals(existingValue)) {
                    redisTemplate.delete(key);
                }
            }

            throw new RuntimeException(
                    "TICKET CONFIRMATION FAILED: " + e.getMessage(), e);
        }
    }
    
    
	
//	confirm ticket and pay
	public Ticket confirmTicketAndPay(long custId) {

	    String confirmKey = "confirmticket:" + custId;

	    String json = redisTemplate.opsForValue().get(confirmKey);

	    if (json == null) {
	        throw new TicketNotFoundException("TICKET CONFIRMATION EXPIRED OR NOT FOUND");
	    }

	    try {

	        ConfirmTicketDto dto =
	                objectMapper.readValue(json, ConfirmTicketDto.class);

	        String[] seats = dto.getSeatno().split(",");

	        String lockValue = "customer:" + custId;

	        //Check Redis seat locks
	        for (String seat : seats) {

	            String key = getSeatKey(dto.getShowId(), seat.trim());

	            String value = redisTemplate.opsForValue().get(key);

	            if (!lockValue.equals(value)) {
	                throw new SeatNotAvailableException(
	                        seat + " RESERVATION EXPIRED");
	            }
	        }

	     
	        boolean payment = true;

	        if (payment) {

	        	Ticket ticket = new Ticket();

	        	ticket.setCustomerId(custId);
	        	ticket.setUsername(dto.getCustomer());
	        	ticket.setSeatno(dto.getSeatno());
	        	ticket.setShowtime(dto.getTime());
	        	ticket.setMoviename(dto.getMoviename());
	        	ticket.setScreenno(dto.getScreenNo());
	        	ticket.setTotalamount(dto.getTotalPrice());
	        	ticket.setDate(LocalDate.parse(dto.getDate()));
	        	ticket.setLanguge(dto.getLanguage());
	        	ticket.setBookingdate(LocalDate.now());
	        	ticket.setPaymentStatus(true);
	        	ticket.setShowId(dto.getShowId());

	        	ticket.setTheaterId(dto.getTheaterId());

	        	Ticket savedTicket = ticketRepository.save(ticket);

	            try {

	                // Send selected seats to Theater Service
	                List<String> seatNumbers = new ArrayList<>();

	                for (String seat : seats) {
	                    seatNumbers.add(seat.trim().toUpperCase());
	                }

	                String seatUrl =
	                	    "https://bookmyshowclone-cinebook-3.onrender.com/theater/show/bookSeats?showId="
	                	    + dto.getShowId();

	                HttpEntity<List<String>> request =
	                        new HttpEntity<>(seatNumbers);

	                restTemplate.exchange(
	                        seatUrl,
	                        HttpMethod.POST,
	                        request,
	                        String.class
	                );

	            } catch (Exception e) {

	                ticketRepository.delete(savedTicket);

	                throw e;
	            }

	            // Delete temporary Redis locks
	            for (String seat : seats) {

	                String key = getSeatKey(dto.getShowId(), seat.trim());

	                String value = redisTemplate.opsForValue().get(key);

	                if (lockValue.equals(value)) {
	                    redisTemplate.delete(key);
	                }
	            }
	            redisTemplate.delete(confirmKey);

	            return savedTicket;
	        }

	        throw new PaymentFailedException("PAYMENT FAILED");

	    } catch (SeatNotAvailableException e) {
	        throw e;
	    } catch (PaymentFailedException e) {
	        throw e;
	    } catch (Exception e) {
	        e.printStackTrace();

	        throw new PaymentFailedException(
	            "PAYMENT PROCESSING FAILED: " + e.getMessage()
	        );
	    }
	}
	
//	cancel
	public ResponseEntity<ResponseStructure<List<SeatDto>>> cancelSeatSelection(long custId) {

	    String customer = "customer:" + custId;

	    // Get all locked seat keys from Redis
	    Set<String> keys = redisTemplate.keys("lockseat:*");

	    Long showId = null;

	    // Find seats locked by this customer
	    if (keys != null) {

	        for (String key : keys) {

	            String value = redisTemplate.opsForValue().get(key);

	            if (customer.equals(value)) {
	               
	                String[] parts = key.split(":");

	                showId = Long.parseLong(parts[1]);

	                // Remove seat lock
	                redisTemplate.delete(key);
	            }
	        }
	    }

	   
	    redisTemplate.delete("confirmticket:" + custId);

	    //Check whether any locked seats were found
	    if (showId == null) {
	        throw new NoLockedSeatsFoundException("NO LOCKED SEATS FOUND");
	    }

	    //Return updated available seats
	    return findAvailableSeats(showId);
	}
	
//	get ticket purchase history
	public ResponseEntity<ResponseStructure<List<Ticket>>> getTicketPurchaseHistory(long custId) {

	    List<Ticket> tickets = ticketRepository.findByCustomerId(custId);

	    if (tickets.isEmpty()) {
	        throw new TicketNotFoundException("NO TICKET HISTORY FOUND");
	    }
	    ResponseStructure<List<Ticket>> rs = new ResponseStructure<List<Ticket>>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("History fetched successfulyy");
        rs.setData(tickets);
	    return new ResponseEntity<ResponseStructure<List<Ticket>>>(rs,HttpStatus.OK);
	}
	
//	find ticket
	public ResponseEntity<ResponseStructure<Ticket>> getTicket(Long ticketId) {
		
		Ticket ticket = ticketRepository.findById(ticketId)
				    .orElseThrow(()-> new TicketNotFoundException("ticket not found exception"));
		
		ResponseStructure<Ticket> rs = new ResponseStructure<Ticket>();
		 rs.setStatuscode(HttpStatus.OK.value());
		 rs.setMessage("Ticket fetched successfulyy");
	     rs.setData(ticket);
		 return new ResponseEntity<ResponseStructure<Ticket>>(rs,HttpStatus.OK);
	}
	
//	ticket purchase status
	public ResponseEntity<ResponseStructure<Ticket>> getTicketStatus(long ticketId) {
		
		Ticket ticket = ticketRepository.findById(ticketId)
				.orElseThrow(()-> new TicketNotFoundException("Ticket not found"));
		
		ResponseStructure<Ticket> rs = new ResponseStructure<>();
		rs.setStatuscode(HttpStatus.OK.value());
		rs.setMessage("Ticket Status : ");
		rs.setData(ticket);
		
		return new ResponseEntity<>(rs,HttpStatus.OK);
	}
	
//	cancel confirm ticket 

	public ResponseEntity<ResponseStructure<Ticket>> cancelTicket(long ticketId) {

	    Ticket ticket = ticketRepository.findById(ticketId)
	            .orElseThrow(() ->
	                    new TicketNotFoundException("TICKET NOT FOUND"));

	    // Check payment status
	    if (!ticket.isPaymentStatus()) {
	        throw new TicketNotFoundException("TICKET IS NOT CONFIRMED");
	    }

	    // Check whether already cancelled
	    if ("CANCELLED".equalsIgnoreCase(ticket.getCancellationStatus())) {
	        throw new TicketNotFoundException("TICKET ALREADY CANCELLED");
	    }

	    // Get booked seat numbers
	    String[] seats = ticket.getSeatno().split(",");

	    List<String> seatNumbers = new ArrayList<>();

	    for (String seat : seats) {
	        seatNumbers.add(seat.trim().toUpperCase());
	    }

	    // Send request to Theater Service to release seats
	    String url = "https://bookmyshowclone-cinebook-3.onrender.com/shows/seats/cancel?showId="
	            + ticket.getShowId();

	    HttpEntity<List<String>> request = new HttpEntity<>(seatNumbers);

	    restTemplate.exchange(
	            url,
	            HttpMethod.PUT,
	            request,
	            new ParameterizedTypeReference<List<SeatDto>>() {}
	    );

	    //  cancellation status
	    ticket.setCancellationStatus("CANCELLED");

	    Ticket updatedTicket = ticketRepository.save(ticket);

	    ResponseStructure<Ticket> response = new ResponseStructure<>();

	    response.setStatuscode(HttpStatus.OK.value());
	    response.setMessage("TICKET CANCELLED SUCCESSFULLY");
	    response.setData(updatedTicket);

	    return ResponseEntity.ok(response);
	}
	
//	get cancellation detailsss
	public ResponseEntity<ResponseStructure<Ticket>> getCancellationDetails(long ticketId) {

	    Ticket ticket = ticketRepository.findById(ticketId)
	            .orElseThrow(() ->
	                    new TicketNotFoundException("TICKET NOT FOUND"));

	    if (!ticket.isPaymentStatus()) {
	        throw new TicketNotFoundException("TICKET IS NOT CONFIRMED");
	    }

	    if ("CANCELLED".equalsIgnoreCase(ticket.getCancellationStatus())) {
	        throw new TicketNotFoundException("TICKET ALREADY CANCELLED");
	    }

	    ResponseStructure<Ticket> response = new ResponseStructure<>();

	    response.setStatuscode(HttpStatus.OK.value());
	    response.setMessage("TICKET IS ELIGIBLE FOR CANCELLATION");
	    response.setData(ticket);

	    return ResponseEntity.ok(response);
	}
	
//	refund status
	public ResponseEntity<ResponseStructure<String>> getRefundStatus(long ticketId) {

	    Ticket ticket = ticketRepository.findById(ticketId)
	            .orElseThrow(() -> new TicketNotFoundException("Ticket not found"));

	    String refundStatus;

	    if (!ticket.isPaymentStatus()) {
	        refundStatus = "NO_REFUND";
	    }
	    else if ("CANCELLED".equalsIgnoreCase(ticket.getCancellationStatus())) {
	        refundStatus = "ELIGIBLE FOR REFUND : REFUND_NOT_INITIATED";
	    }
	    else {
	        refundStatus = "NOT_APPLICABLE";
	    }

	    ResponseStructure<String> rs = new ResponseStructure<>();

	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("REFUND STATUS FETCHED SUCCESSFULLY");
	    rs.setData(refundStatus);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}

}
