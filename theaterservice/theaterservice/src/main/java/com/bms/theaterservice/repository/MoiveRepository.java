package com.bms.theaterservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bms.theaterservice.entity.Movie;

@Repository
public interface MoiveRepository extends JpaRepository<Movie, Long> {

	Optional<Movie> findBytitle (String title);
	List<Movie> findByTitleIgnoreCase(String movieName);
}
