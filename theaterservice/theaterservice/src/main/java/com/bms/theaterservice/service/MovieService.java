package com.bms.theaterservice.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.bms.theaterservice.dto.MovieDto;
import com.bms.theaterservice.dto.ResponseStructure;
import com.bms.theaterservice.dto.createMovieDto;
import com.bms.theaterservice.entity.Movie;
import com.bms.theaterservice.exception.MovieAlreadyExistWithTitleException;
import com.bms.theaterservice.exception.MovieNotFoundException;
import com.bms.theaterservice.repository.MoiveRepository;

@Service
public class MovieService {

    @Autowired
    private MoiveRepository movieRepository;

// create movie
    public ResponseEntity<ResponseStructure<Movie>> createMovie( createMovieDto createMovieDto) {

        Optional<Movie> movieOptional = movieRepository.findBytitle(createMovieDto.getTitle());

        if (movieOptional.isPresent()) {
            throw new MovieAlreadyExistWithTitleException();
        }

        Movie newMovie = new Movie();

        newMovie.setTitle(createMovieDto.getTitle());
        newMovie.setDescription(createMovieDto.getDescription());
        newMovie.setCasts(createMovieDto.getCasts());
        newMovie.setDuration(createMovieDto.getDuration());
        newMovie.setLanguage(createMovieDto.getLanguage());
        newMovie.setPosterUrl(createMovieDto.getPosterUrl());   // NEW: save the poster

        Movie savedMovie = movieRepository.save(newMovie);

        ResponseStructure<Movie> responseStructure = new ResponseStructure<Movie>();

        responseStructure.setStatuscode(HttpStatus.CREATED.value());
        responseStructure.setMessage("NEW MOVIE CREATED SUCCESSFULLY");
        responseStructure.setData(savedMovie);

        return new ResponseEntity<ResponseStructure<Movie>>(responseStructure, HttpStatus.CREATED);
    }

    // find movie by id
    public ResponseEntity<ResponseStructure<Movie>> findMovieById(Long id) {

        Optional<Movie> movieOptional = movieRepository.findById(id);

        if (movieOptional.isEmpty()) {
            throw new MovieNotFoundException();
        }

        Movie movie = movieOptional.get();

        ResponseStructure<Movie> responseStructure = new ResponseStructure<Movie>();

        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("MOVIE FOUND SUCCESSFULLY");
        responseStructure.setData(movie);

        return new ResponseEntity<ResponseStructure<Movie>>(responseStructure, HttpStatus.OK);
    }

    //find all movies
    public ResponseEntity<ResponseStructure<List<Movie>>> findAllMovies() {

        List<Movie> movies = movieRepository.findAll();

        ResponseStructure<List<Movie>> responseStructure =new ResponseStructure<List<Movie>>();

        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("ALL MOVIES FETCHED SUCCESSFULLY");
        responseStructure.setData(movies);

        return new ResponseEntity<ResponseStructure<List<Movie>>>(responseStructure, HttpStatus.OK);
    }

    // delete
    public ResponseEntity<ResponseStructure<String>> deleteMovie(Long id) {

        Optional<Movie> movieOptional = movieRepository.findById(id);

        if (movieOptional.isEmpty()) {
            throw new MovieNotFoundException();
        }

        movieRepository.delete(movieOptional.get());

        ResponseStructure<String> responseStructure = new ResponseStructure<String>();

        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("MOVIE DELETED SUCCESSFULLY");
        responseStructure.setData("Movie ID: " + id);

        return new ResponseEntity<ResponseStructure<String>>(responseStructure, HttpStatus.OK);
    }
    
    
    // Update movie
    public Movie updateMovie(MovieDto dto) {

        Movie movie = movieRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        movie.setTitle(dto.getTitle());
        movie.setDescription(dto.getDescription());

        // NEW: update the poster only when a link is given, so a blank field keeps the old poster
        if (dto.getPosterUrl() != null && !dto.getPosterUrl().isBlank()) {
            movie.setPosterUrl(dto.getPosterUrl());
        }

        return movieRepository.save(movie);
    }
    
    // Search movie by name
    public List<Movie> searchMovie(String movieName) {

        return movieRepository.findByTitleIgnoreCase(movieName);
    }


}