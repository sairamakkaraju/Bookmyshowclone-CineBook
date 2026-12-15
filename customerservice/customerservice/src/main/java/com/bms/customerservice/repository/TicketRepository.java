package com.bms.customerservice.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bms.customerservice.entity.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByCustomerId(long customerId);

    List<Ticket> findByCustomerIdAndDateGreaterThanEqual(
        long customerId, LocalDate now
    );
}