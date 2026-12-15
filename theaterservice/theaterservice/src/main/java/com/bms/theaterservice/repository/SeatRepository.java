package com.bms.theaterservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bms.theaterservice.entity.Seat;


public interface SeatRepository extends JpaRepository<Seat, Integer> {

	List<Seat> findByShow_IdAndStatus(long showId, String string);
//	  List<Seat> findByShow_IdAndSeatnoIn(long showId, List<String> seatno);
	  
	  List<Seat> findByShow_IdOrderBySeatnoAsc(long showId);
	  List<Seat> findByShow_Id(long showId);
	  List<Seat> findByShow_IdAndStatusIgnoreCase(long showId, String string);
	  List<Seat> findByShow_IdAndSeatnoIn(
		        long showId, List<String> seatNumbers);
	
}