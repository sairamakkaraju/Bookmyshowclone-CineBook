package com.bms.theaterservice.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bms.theaterservice.dto.ResponseStructure;
import com.bms.theaterservice.dto.UpdateShowDto;
import com.bms.theaterservice.dto.UpdateTheaterDto;
import com.bms.theaterservice.dto.ShowDto;
import com.bms.theaterservice.dto.createTheaterDto;
import com.bms.theaterservice.entity.Movie;
import com.bms.theaterservice.entity.Seat;
import com.bms.theaterservice.entity.Show;
import com.bms.theaterservice.entity.Theater;
import com.bms.theaterservice.repository.TheaterRepository;
import com.bms.theaterservice.service.MovieService;
import com.bms.theaterservice.service.ShowService;
import com.bms.theaterservice.service.TheaterService;

@RestController
public class TheaterController {

	@Autowired
	public TheaterService theaterservice;
	@Autowired
	public MovieService ms;
	@PostMapping("/create/theater")
	public ResponseEntity<ResponseStructure<Theater>> createTheater(@RequestBody createTheaterDto t) {
		ResponseEntity<ResponseStructure<Theater>> createtheater = theaterservice.createTheaterAccount(t);
		System.out.println(t);
		return createtheater;
		
	}
	
//	find theater
	@GetMapping("/theater/find")
	public ResponseEntity<ResponseStructure<Theater>> getTheaterById(@RequestParam Long id) {

	    return theaterservice.getTheaterById(id);
	}
//	delete theater
	@DeleteMapping("/delete/theater")
	public ResponseEntity<ResponseStructure<String>> deleteTheater( @RequestParam Long id) {

	    return theaterservice.deleteTheater(id);
	}
	
//	find all avaiable movies
	@GetMapping("/theater/findallavaialemovies")
	public ResponseEntity<ResponseStructure<List<Movie>>> findAllMovie() {
		
	    return ms.findAllMovies();
	}
	
//	create newshow
	@RestController
	@RequestMapping("/theater")
	public class AdminController {

	    @Autowired
	    private ShowService showService;

	    @PostMapping("/createNewShow")
	    public ResponseEntity<ResponseStructure<Show>> createNewShow(@RequestParam Long theaterId, @RequestBody ShowDto dto) {

	        return showService.createNewShow(theaterId, dto);
	    }
	    
//		allplayingshows
	
		@GetMapping("/findAllPlayingShows")
		public ResponseEntity<ResponseStructure<List<Show>>> findAllPlayingShows( @RequestParam Long theaterId) {

		    return showService.findAllPlayingShows(theaterId);
		}
		
//		find show by id
		

		@GetMapping("/findShow")
		public ResponseEntity<ResponseStructure<ShowDto>> findShowById(@RequestParam Long showId) {
			
			return showService.findShowById(showId);
		}

//		update show
		@PutMapping("/updateShow")
		public ResponseEntity<ResponseStructure<Show>> updateShow(@RequestBody UpdateShowDto updateShowDto) {

		    return showService.updateShow(updateShowDto);
		}
	}
		
//	find movie by title
	
	@Autowired
	private ShowService showService;
	@GetMapping("customer/findMovie")
	public ResponseEntity<ResponseStructure<List<Movie>>> findMovie(@RequestParam String movieName) {

	    return showService.findByTitleIgnoreCase(movieName);
	}

// find theater by title ,language,date
	@GetMapping("customer/buyTickets")
	public ResponseEntity<ResponseStructure<List<Theater>>> 	buyTickets(@RequestParam String movieName,@RequestParam String language,@RequestParam String date) {

	    return showService.buyTickets(movieName, language, date);
	}

// update theater
	@PatchMapping("/theater/updateAccount")
	public Theater updateTheaterAccount(
	        @RequestParam Long theaterid,
	        @RequestBody UpdateTheaterDto dto) {

	    return theaterservice.updateTheaterAccount(theaterid, dto);
	}
	
// delete show
	
	@DeleteMapping("/theater/show/delete")
	public String deleteShow(@RequestParam Long theaterid, @RequestParam Long showid) {

	    return showService.deleteShow(theaterid, showid);
	}

//	find show by date
	@GetMapping("/theater/show/findByDate")
	public List<Show> findShowsByDate(
	        @RequestParam Long theaterid,
	        @RequestParam String date) {

	    return showService.findShowsByDate(theaterid, date);
	}
	
//	find show by theater and movie
	@GetMapping("/theater/show/findByMovie")
	public List<Show> findShowsByMovie( @RequestParam Long theaterid,@RequestParam String movieName) {

	    return showService.findShowsByMovie(theaterid, movieName);
	}
	
//	find show by screen no
	@GetMapping("/theater/show/findByScreen")
	public List<Show> findShowsByScreen(@RequestParam Long theaterid, @RequestParam int screenno) {

	    return showService.findShowsByScreen(theaterid, screenno);
	}
	
//	find show details
	@GetMapping("/theater/show/getShowDetails")
	public Show getShowDetails(@RequestParam Long theaterid, @RequestParam Long showid) {

	    return showService.getShowDetails(theaterid, showid);
	}
	
	
//	seat available
	
	@GetMapping("/shows/seats/available")
	public ResponseEntity<ResponseStructure<List<Seat>>> getAvailableSeats(
	        @RequestParam long showId) {

	    return showService.findAvailableSeats(showId, "AVAILABLE");
	}
//	    freezee seats 
	  
	    @PostMapping("/shows/seats/lock")
	    public ResponseEntity<List<Seat>> lockSeats(@RequestParam long showId,@RequestBody List<String> seatNumbers) {

	        List<Seat> seats = showService.lockSeats(showId, seatNumbers);

	        return ResponseEntity.ok(seats);
	    }
	    
//	    get show deatils
	    
	    @GetMapping("/show/getShowDetails")
	    public ResponseEntity<ResponseStructure<Show>> getShowDetails(
	            @RequestParam long theaterId,
	            @RequestParam long showId) {

	        return showService.getShowDetails(theaterId, showId);
	    }
	    
	    
//	    cancel confirm ticket seats 
	    @PutMapping("/shows/seats/cancel")
	    public ResponseEntity<List<Seat>> cancelBookedSeats(
	            @RequestParam long showId,
	            @RequestBody List<String> seatNumbers) {

	        return ResponseEntity.ok(
	                showService.cancelBookedSeats(showId, seatNumbers));
	    }
	    
//	    update show status
	    @PatchMapping("/theater/show/updateStatus")
	    public ResponseEntity<ResponseStructure<Show>> updateShowStatus(@RequestParam long showId,@RequestParam String status) {

	        return showService.updateShowStatus(showId, status);
	    }
	    
//	    seat occupancy stats
	    @GetMapping("/theater/show/occupancy")
	    public ResponseEntity<ResponseStructure<Map<String, Object>>> getShowOccupancy(@RequestParam long showId) {

	        return showService.getShowOccupancy(showId);
	    }
	    
	//   complete seat layout
	    @GetMapping("/theater/show/seatLayout")
	    public ResponseEntity<ResponseStructure<List<Seat>>> getSeatLayout(@RequestParam long showId) {

	        return showService.getSeatLayout(showId);
	    }
	    
	//  booked seats
	    @GetMapping("/theater/show/bookedSeats")
	    public ResponseEntity<ResponseStructure<List<Seat>>> getBookesSeats(@RequestParam long showId) {

	        return showService.getBookedSeats(showId);
	    }
	    
	    @PostMapping("/theater/show/bookSeats")
	    public ResponseEntity<ResponseStructure<List<Seat>>> bookSeats(
	            @RequestParam long showId,
	            @RequestBody List<String> seatNumbers) {

	        return showService.bookSeats(showId, seatNumbers);
	    }
//	    get locked seats from redis 
	    @GetMapping("/theater/show/lockedSeats")
	    public ResponseEntity<ResponseStructure<List<String>>> getLockedSeats(@RequestParam long showId) {

	        return showService.getLockedSeats(showId);
	    }
	    
//	    get seats with status
	    @GetMapping("/theater/show/seatStatus")
	    public ResponseEntity<ResponseStructure<List<Seat>>> getSeatsWithStatus(@RequestParam long showId){
	    	
	    	return showService.getSeatsWithStatus(showId);
	    }
	    
	    @Autowired
	    private TheaterRepository theaterRepository;

	    @GetMapping("/theater/all")
	    public List<Theater> allTheaters() {
	        return theaterRepository.findAll();
	    }
}
