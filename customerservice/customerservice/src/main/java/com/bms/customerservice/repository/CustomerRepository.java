package com.bms.customerservice.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bms.customerservice.entity.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

	Optional<Customer> findByPhone(long phoneNumber);
	
	Optional<Customer> findByEmail(String email);

	boolean existsByEmail(String email);
}
