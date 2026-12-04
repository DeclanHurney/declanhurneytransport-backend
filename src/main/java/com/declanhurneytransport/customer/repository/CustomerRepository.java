package com.declanhurneytransport.customer.repository;

import com.declanhurneytransport.customer.entity.Customer;
import com.declanhurneytransport.customer.entity.CustomerStatus;
import com.declanhurneytransport.customer.entity.CustomerType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository
        extends JpaRepository<Customer, UUID> {

    Optional<Customer> findByCustomerNumber(
        String customerNumber
    );


    boolean existsByCustomerNumber(
        String customerNumber
    );


    List<Customer> findByCustomerType(
        CustomerType customerType
    );


    List<Customer> findByStatus(
        CustomerStatus status
    );


    List<Customer> findByStatusAndCustomerType(
        CustomerStatus status,
        CustomerType customerType
    );


    List<Customer> findByNameContainingIgnoreCase(
        String name
    );


    List<Customer> findByEmailIgnoreCase(
        String email
    );
    
    Optional<Customer> findByEmail(String email);

}