package com.bms.theaterservice.controller;

import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bms.theaterservice.dto.MovieDto;
import com.bms.theaterservice.dto.ResponseStructure;
import com.bms.theaterservice.dto.createMovieDto;
import com.bms.theaterservice.entity.Movie;
import com.bms.theaterservice.service.MovieService;


@RestController
@RequestMapping("/admin")
public class AdminController {

	@Autowired
	private MovieService movieService;

	@PostMapping("/create/movie")
	public ResponseEntity<ResponseStructure<Movie>> createMovie(@RequestBody createMovieDto dto) {

	    return movieService.createMovie(dto);
	}

//	find
	@GetMapping("/movie/find")
	public ResponseEntity<ResponseStructure<Movie>> findMovieById(@RequestParam Long id) {

	    return movieService.findMovieById(id);
	}
//	all movies

	@GetMapping("/movie/all")
	public ResponseEntity<ResponseStructure<List<Movie>>> findAllMovies() {

	    return movieService.findAllMovies();
	}
// delete movie
	@DeleteMapping("/movie/delete")
	public ResponseEntity<ResponseStructure<String>> deleteMovie(@RequestParam Long id) {

	    return movieService.deleteMovie(id);
	}
	
	// Update movie
    @PutMapping("/movie/update")
    public Movie updateMovie(@RequestBody MovieDto dto) {

        return movieService.updateMovie(dto);
    }
    
    // Search movie by name
    @GetMapping("/movie/search")
    public List<Movie> searchMovie(@RequestParam String movieName) {

        return movieService.searchMovie(movieName);
    }
}
