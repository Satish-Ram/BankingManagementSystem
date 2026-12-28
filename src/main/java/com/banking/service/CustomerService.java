
package com.banking.service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import org.springframework.stereotype.Service;

import com.banking.entity.Customer;
import com.banking.exception.DuplicateResourceException;
import com.banking.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    private static final Logger log =
            LoggerFactory.getLogger(CustomerService.class);

    // Constructor Injection
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Register Customer
    public Customer registerCustomer(Customer customer) {

        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new DuplicateResourceException(
                    "Email already registered"
            );
        }

        if (customerRepository.existsByMobile(customer.getMobile())) {
            throw new DuplicateResourceException(
                    "Mobile number already registered"
            );
        }
        
        log.info("Customer registration started");

        log.info("Saving new customer");

        log.info("Customer registered successfully");
        
        customer.setPassword(
        	    passwordEncoder.encode(customer.getPassword())
        	);

        return customerRepository.save(customer);
    }

    // Get All Customers
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // Get Customer By ID
    public Customer getCustomerById(Long id) {

        return customerRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Customer not found with ID: " + id));
    }
    
    public Page<Customer> getCustomersWithPagination(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return customerRepository.findAll(pageable);
    }
    
    
}
