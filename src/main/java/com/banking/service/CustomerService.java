
package com.banking.service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import org.springframework.stereotype.Service;

import com.banking.dto.LoginRequest;
import com.banking.dto.LoginResponse;
import com.banking.entity.Customer;
import com.banking.exception.DuplicateResourceException;
import com.banking.exception.ResourceNotFoundException;
import com.banking.repository.CustomerRepository;
import com.banking.security.JwtService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final JwtService jwtService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    private static final Logger log =
            LoggerFactory.getLogger(CustomerService.class);

    // Constructor Injection
    public CustomerService(CustomerRepository customerRepository,PasswordEncoder passwordEncoder,JwtService jwtService) {
        this.customerRepository = customerRepository;
        this.passwordEncoder=passwordEncoder;
        this.jwtService=jwtService;
    }

    public Customer registerCustomer(Customer customer) {

        log.info("Customer registration started");

        if (customer.getPassword() == null ||
                customer.getPassword().isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required");
        }

        customer.setPassword(
                passwordEncoder.encode(customer.getPassword())
        );

        Customer savedCustomer =
                customerRepository.save(customer);

        log.info("Customer registered successfully");

        return savedCustomer;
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
    
    public LoginResponse login(LoginRequest request) {

        Customer customer = customerRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Invalid email or password"));

        boolean passwordMatched = passwordEncoder.matches(
                request.getPassword(),
                customer.getPassword()
        );

        if (!passwordMatched) {
            throw new IllegalArgumentException(
                    "Invalid email or password");
        }

        String token = jwtService.generateToken(
                customer.getEmail()
        );

        return new LoginResponse(
                "Login successful",
                customer.getEmail(),
                token
        );
    }
    
}
