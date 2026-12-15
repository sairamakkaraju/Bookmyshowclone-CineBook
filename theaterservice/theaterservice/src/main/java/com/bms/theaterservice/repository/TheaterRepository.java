     package com.bms.theaterservice.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bms.theaterservice.entity.Theater;

@Repository
public interface TheaterRepository extends JpaRepository<Theater, Long> {Optional<Theater> findByPhone(long phoneNumber);

	

}
