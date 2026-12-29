
package com.banking.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.banking.entity.Customer;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {
	Optional<Customer> findByEmail(String email);
	
	boolean existsByEmail(String email);

	boolean existsByMobile(String mobile);
	
}
