
package com.bms.theaterservice.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.RedisTemplate;
import com.bms.theaterservice.dto.ResponseStructure;
import com.bms.theaterservice.dto.UpdateShowDto;
import com.bms.theaterservice.dto.ShowDto;
import com.bms.theaterservice.entity.Movie;
import com.bms.theaterservice.entity.Seat;
import com.bms.theaterservice.entity.Show;
import com.bms.theaterservice.entity.Theater;
import com.bms.theaterservice.exception.ShowAlreadyExistsException;
import com.bms.theaterservice.exception.ShowNotFoundException;
import com.bms.theaterservice.exception.TheaterNotFoundException;
import com.bms.theaterservice.exception.MovieNotFoundException;
import com.bms.theaterservice.exception.SeatNotAvailableException;
import com.bms.theaterservice.exception.SeatNotFoundException;
import com.bms.theaterservice.repository.MoiveRepository;
import com.bms.theaterservice.repository.SeatRepository;
import com.bms.theaterservice.repository.ShowRepository;
import com.bms.theaterservice.repository.TheaterRepository;

import jakarta.transaction.Transactional;

@Service
public class ShowService {


    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private TheaterRepository theaterRepository;

    @Autowired
    private MoiveRepository movieRepository;
    
    @Autowired
    private SeatRepository seatRepository;
    
    @Autowired
	 private RedisTemplate<String, String> redisTemplate;

//    create newshow
    public ResponseEntity<ResponseStructure<Show>> createNewShow(Long theaterId, ShowDto dto) {

        // find theater by id
        Theater th = theaterRepository.findById(theaterId)
                .orElseThrow(() -> new TheaterNotFoundException());

       
        Optional<Show> showOptional =
                showRepository.findByDateAndTimeAndScreennoAndTheater_Id(dto.getDate(),dto.getTime(), dto.getScreenno(),theaterId);

        if (showOptional.isPresent()) {
        	throw new ShowAlreadyExistsException();
        }

        Show show = new Show();

        show.setTitle(dto.getTitle());
        show.setDescription(dto.getDescription());
        show.setLanguage(dto.getLanguage());
        show.setDate(dto.getDate());
        show.setTime(dto.getTime());
        show.setScreenno(dto.getScreenno());
        show.setDuration(dto.getDuration());

        show.setCapacity(dto.getCapacity());
        show.setPrice(dto.getPrice());

        show.setStatus("ACTIVE");

        //to add list of seats
	    List<Seat> seats = generateSeats(dto.getCapacity(), show);
	    show.setSeats(seats);
        
        Movie m = movieRepository.findById(dto.getMovie_id())
                .orElseThrow(() -> new MovieNotFoundException());

        // Set movie and theater
        show.setMovie(m);
        show.setTheater(th);

        th.getAllplayingshows().add(show);

        // Save show
        Show savedShow = showRepository.save(show);

        ResponseStructure<Show> response = new ResponseStructure<>();

        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("NEW SHOW CREATED SUCCESSFULLY");
        response.setData(savedShow);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
//	generate seats function
	public List<Seat> generateSeats(int capacity,Show show){
		 if (capacity <= 0 ) {
		        throw new IllegalArgumentException(
		                "Capacity must be a positive");
		    }
		    List<Seat> seats = new ArrayList<>();
		    int catCapacity = capacity / 3;
		    int rows = catCapacity / 10;
		    String[] categories = {"SILVER", "GOLD", "DIAMOND"};
		    char row = 'A';
		    for (String category : categories) {
		        for (int i = 1; i <= rows; i++) {
		            for (int j = 1; j <= 10; j++) {
		                Seat seat = new Seat();
		                seat.setSeatno(row + String.valueOf(j));
		                seat.setCategory(category);
		                seat.setStatus("AVAILABLE");
		                seat.setShow(show);
		                seats.add(seat);
		            }
		            row++;
		        }
		    }
		    return seats;
	}
    
//    AllplayingShows
    public ResponseEntity<ResponseStructure<List<Show>>> findAllPlayingShows(Long theaterId) {

        List<Show> shows = showRepository.findByTheater_id(theaterId);

        ResponseStructure<List<Show>> responseStructure = new ResponseStructure<List<Show>>();

        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("ALL PLAYING SHOWS FETCHED SUCCESSFULLY");
        responseStructure.setData(shows);

        return new ResponseEntity<ResponseStructure<List<Show>>>(responseStructure, HttpStatus.OK);
    }
    
 // Find show by ID

    public ResponseEntity<ResponseStructure<ShowDto>> findShowById(Long showId) {

        Show show = showRepository.findById(showId)
                .orElseThrow(() ->
                        new ShowNotFoundException(
                                "Show not found with ID: " + showId
                        )
                );

        ShowDto dto = new ShowDto();

        dto.setId(show.getId());
        dto.setTitle(show.getTitle());
        dto.setDescription(show.getDescription());
        dto.setLanguage(show.getLanguage());
        dto.setDate(show.getDate());
        dto.setTime(show.getTime());
        dto.setScreenno(show.getScreenno());

        // Additional show details
        dto.setDuration(show.getDuration());
        dto.setCapacity(show.getCapacity());
        dto.setPrice(show.getPrice());

        // Movie ID
        if (show.getMovie() != null) {
            dto.setMovie_id(show.getMovie().getId());
        }

        // Theater ID
        if (show.getTheater() != null) {
            dto.setTheaterId(show.getTheater().getId());
        }
        // TheaterName
        if (show.getTheater() != null) {
            dto.setTheaterId(show.getTheater().getId());
           
        }
        ResponseStructure<ShowDto> response = new ResponseStructure<>();

        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("SHOW FETCHED SUCCESSFULLY");
        response.setData(dto);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
//    update show
    
    public ResponseEntity<ResponseStructure<Show>> updateShow(UpdateShowDto updateShowDto) {

        Show show = showRepository.findById(updateShowDto.getId())
                .orElseThrow(() -> new ShowNotFoundException("Show not found with ID: " + updateShowDto.getId()));

        show.setDate(updateShowDto.getDate());
        show.setTime(updateShowDto.getTime());
        show.setScreenno(updateShowDto.getScreenno());

        Show updatedShow = showRepository.save(show);

        ResponseStructure<Show> responseStructure = new ResponseStructure<Show>();

        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("SHOW UPDATED SUCCESSFULLY");
        responseStructure.setData(updatedShow);

        return new ResponseEntity<ResponseStructure<Show>>(responseStructure, HttpStatus.OK);
    }
//    find movie by title
    
    public ResponseEntity<ResponseStructure<List<Movie>>> findByTitleIgnoreCase(
            String movieName) {

        List<Movie> movies = movieRepository.findByTitleIgnoreCase(movieName);

        if (movies.isEmpty()) {
            throw new MovieNotFoundException();
        }

        ResponseStructure<List<Movie>> response = new ResponseStructure<>();

        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("MOVIES FETCHED SUCCESSFULLY");
        response.setData(movies);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    
    
//  find theaters playing shows with movie name show langugage and date
    
    public ResponseEntity<ResponseStructure<List<Theater>>> buyTickets(
            String title, String language, String date) {

        List<Show> shows = showRepository.findByMovie_TitleIgnoreCaseAndLanguageIgnoreCaseAndDate(title, language, date);

        List<Theater> theaters = shows.stream()
                .map(Show::getTheater)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();

        ResponseStructure<List<Theater>> response = new ResponseStructure<>();

        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("THEATERS FETCHED SUCCESSFULLY");
        response.setData(theaters);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    
//    delete show with theater id
    

    public String deleteShow(Long theaterid, Long showid) {

        Show show = showRepository.findById(showid)
                .orElseThrow(() -> new RuntimeException("Show not found"));

        if (!show.getTheater().getId().equals(theaterid)) {
            throw new RuntimeException("Show does not belong to this theater");
        }

        showRepository.delete(show);

        return "SHOW DELETED SUCCESSFULLY";
    }
    
//    find how by date
    
    public List<Show> findShowsByDate(Long theaterid, String date) {

        List<Show> shows = showRepository.findByTheater_IdAndDate(theaterid, date);

        if (shows.isEmpty()) {
            throw new RuntimeException("No shows found for this date");
        }

        return shows;
    }
    
//    find show by movie
    public List<Show> findShowsByMovie(Long theaterid, String movieName) {

        List<Show> shows = showRepository
                .findByTheater_IdAndMovie_TitleIgnoreCase(theaterid, movieName);

        if (shows.isEmpty()) {
            throw new RuntimeException("No shows found for this movie");
        }

        return shows;
    }
    
//    find show by screen no
    public List<Show> findShowsByScreen(Long theaterid, int screenno) {

        List<Show> shows = showRepository
                .findByTheater_IdAndScreenno(theaterid, screenno);

        if (shows.isEmpty()) {
            throw new RuntimeException("No shows found on this screen");
        }

        return shows;
    }
    
//    find show deatils 
    public Show getShowDetails(Long theaterid, Long showid) {

        Show show = showRepository
                .findByTheater_IdAndId(theaterid, showid)
                .orElseThrow(() ->
                    new RuntimeException("Show not found"));

        return show;
    }
    
//	to find all available seats..
    
    public ResponseEntity<ResponseStructure<List<Seat>>> findAvailableSeats(Long showId, String status) {

        List<Seat> seats = seatRepository.findByShow_IdAndStatus(showId, status);

        ResponseStructure<List<Seat>> response = new ResponseStructure<>();

        response.setStatuscode(200);
        response.setMessage("AVAILABLE SEATS FETCHED SUCCESSFULLY");
        response.setData(seats);

        return ResponseEntity.ok(response);
    }
    
    
//   seat lock
    
    @Transactional
	public List<Seat> lockSeats(long showId, List<String> seatNumbers) {

		for (int i = 0; i < seatNumbers.size(); i++) {
		    seatNumbers.set(i, seatNumbers.get(i).toUpperCase());
		}
	    List<Seat> seats = seatRepository.findByShow_IdAndSeatnoIn(showId, seatNumbers);

	    if (seats.size() != seatNumbers.size()) {
	        throw new SeatNotFoundException("SELECTED SEATS NOT FOUND");
	    }
	    for (Seat seat : seats) {

	    	if (!seat.getStatus().equalsIgnoreCase("AVAILABLE")) {
	    	    throw new SeatNotAvailableException(seat.getSeatno() + " is not available");
	    	}
	    }
	    for (Seat seat : seats) {
	        seat.setStatus("LOCKED");
	    }
	    seatRepository.saveAll(seats);
	    return seats;
	}
    
    
//	get show detailsss

	public ResponseEntity<ResponseStructure<Show>> getShowDetails(
	        long theaterId, long showId) {

	    Theater theater = theaterRepository.findById(theaterId)
	            .orElseThrow(() ->
	                new TheaterNotFoundException("THEATER NOT FOUND"));

	    Show show = showRepository.findById(showId)
	            .orElseThrow(() ->
	                new ShowNotFoundException("SHOW NOT FOUND"));

	    if (show.getTheater() == null ||
	            show.getTheater().getId() != theaterId) {
	        throw new ShowNotFoundException(
	                "SHOW DOES NOT BELONG TO THIS THEATER");
	    }

	    ResponseStructure<Show> response = new ResponseStructure<>();
	    response.setStatuscode(HttpStatus.OK.value());
	    response.setMessage("SHOW DETAILS FETCHED SUCCESSFULLY");
	    response.setData(show);

	    return new ResponseEntity<>(response, HttpStatus.OK);
	}
	
	
//	cancel confirmed ticket seats 
	@Transactional
	public List<Seat> cancelBookedSeats(long showId, List<String> seatNumbers) {

	    List<Seat> seats =
	            seatRepository.findByShow_IdAndSeatnoIn(showId, seatNumbers);

	    if (seats.size() != seatNumbers.size()) {
	        throw new SeatNotFoundException("SELECTED SEATS NOT FOUND");
	    }

	    for (Seat seat : seats) {
	        seat.setStatus("AVAILABLE");
	    }

	    return seatRepository.saveAll(seats);
	   }
	
	
//	update show status
	public ResponseEntity<ResponseStructure<Show>> updateShowStatus(long showId, String status) {

	    Show show = showRepository.findById(showId)
	            .orElseThrow(() ->
	                    new ShowNotFoundException("SHOW NOT FOUND"));

	    if (status == null ||
	            (!status.equalsIgnoreCase("ACTIVE")
	            && !status.equalsIgnoreCase("INACTIVE"))) {

	        throw new IllegalArgumentException(
	                "INVALID STATUS. USE ACTIVE OR INACTIVE");
	    }

	    show.setStatus(status.toUpperCase());

	    showRepository.save(show);

	    ResponseStructure<Show> rs = new ResponseStructure<>();

	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("SHOW STATUS UPDATED SUCCESSFULLY");
	    rs.setData(show);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}
	
//	seat occupany startss
	public ResponseEntity<ResponseStructure<Map<String, Object>>> getShowOccupancy(long showId) {

	    Show show = showRepository.findById(showId)
	            .orElseThrow(() ->
	                    new ShowNotFoundException("SHOW NOT FOUND"));

	    List<Seat> seats = show.getSeats();

	    int totalSeats = seats.size();
        
	    long bookedSeats = seats.stream()
	            .filter(seat -> "LOCKED".equalsIgnoreCase(seat.getStatus()))
	            .count();
	    
	    long availableSeat = totalSeats-bookedSeats;

	    double occupancy = totalSeats == 0
	            ? 0.0
	            : (bookedSeats * 100.0) / totalSeats;
	    
	    Map<String, Object> data = new HashMap<>();

	    data.put("totalSeats", totalSeats);
	    data.put("availableSeats", availableSeat);
	    data.put("bookedSeats", bookedSeats);
	    data.put("occupancyPercentage", occupancy);
	    
	    
	    ResponseStructure< Map<String, Object>> rs = new ResponseStructure<>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("SHOW OCCUPANCY FETCHED SUCCESSFULLY");
	    rs.setData(data);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}

	
//	seat layout
	public ResponseEntity<ResponseStructure<List<Seat>>> getSeatLayout(long showId) {
		Show show = showRepository.findById(showId)
				.orElseThrow(()-> new ShowNotFoundException("show not found"));
		
		List<Seat> seats = seatRepository.findByShow_Id(showId);

	    ResponseStructure<List<Seat>> rs = new ResponseStructure<>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("SEAT LAYOUT FETCHED SUCCESSFULLY");
	    rs.setData(seats);

	    return new ResponseEntity<>(rs, HttpStatus.OK);

	}
	
//	get booked seats
	public ResponseEntity<ResponseStructure<List<Seat>>> getBookedSeats(long showId) {
		Show show = showRepository.findById(showId)
				.orElseThrow(()-> new ShowNotFoundException("show not found"));
		
		List<Seat> seats =
			    seatRepository.findByShow_IdAndStatusIgnoreCase(showId, "BOOKED");
		ResponseStructure<List<Seat>> rs = new ResponseStructure<>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("SEAT LAYOUT FETCHED SUCCESSFULLY");
	    rs.setData(seats);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}
	
	// Book selected seats after successful payment

	@Transactional
	public ResponseEntity<ResponseStructure<List<Seat>>> bookSeats(
	        long showId, List<String> seatNumbers) {

	    Show show = showRepository.findById(showId)
	            .orElseThrow(() ->
	                new ShowNotFoundException("SHOW NOT FOUND"));

	    List<Seat> seats =
	            seatRepository.findByShow_IdAndSeatnoIn(
	                    showId, seatNumbers);

	    if (seats.size() != seatNumbers.size()) {
	        throw new RuntimeException("INVALID SEAT NUMBERS");
	    }

	    for (Seat seat : seats) {

	        if (!"AVAILABLE".equalsIgnoreCase(seat.getStatus())) {
	            throw new RuntimeException(
	                    seat.getSeatno() + " IS NOT AVAILABLE");
	        }

	        seat.setStatus("BOOKED");
	    }

	    List<Seat> savedSeats = seatRepository.saveAll(seats);

	    ResponseStructure<List<Seat>> rs =
	            new ResponseStructure<>();

	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("SEATS BOOKED SUCCESSFULLY");
	    rs.setData(savedSeats);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}
	
//	get locked seats from reddis

	public ResponseEntity<ResponseStructure<List<String>>> getLockedSeats(long showId) {

	    Set<String> keys = redisTemplate.keys("lockseat:" + showId + ":*");

	    List<String> lockedSeats = new ArrayList<>();

	    if (keys != null) {
	        for (String key : keys) {
	            String[] parts = key.split(":");

	            if (parts.length == 3) {
	                lockedSeats.add(parts[2]);
	            }
	        }
	    }

	    ResponseStructure<List<String>> rs = new ResponseStructure<>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMessage("LOCKED SEATS FETCHED SUCCESSFULLY");
	    rs.setData(lockedSeats);

	    return new ResponseEntity<>(rs, HttpStatus.OK);
	}
	
//	get seats with status
	public ResponseEntity<ResponseStructure<List<Seat>>> getSeatsWithStatus(long showId) {
		
		Show show = showRepository.findById(showId)
				.orElseThrow(()-> new ShowNotFoundException("SHOW NOT FOUND"));
		
		List<Seat> seat = seatRepository.findByShow_Id(showId);
		ResponseStructure<List<Seat>> rs = new ResponseStructure<List<Seat>>();
		
		rs.setStatuscode(HttpStatus.OK.value());
		rs.setMessage("SEATS FETCHED SUCCESSFULLY");
		rs.setData(seat);
        return new ResponseEntity<>(rs,HttpStatus.OK);
	}
	
}