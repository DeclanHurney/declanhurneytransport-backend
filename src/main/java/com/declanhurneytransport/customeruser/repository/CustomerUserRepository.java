package com.declanhurneytransport.customeruser.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.declanhurneytransport.customeruser.entity.CustomerUser;

public interface CustomerUserRepository
        extends JpaRepository<CustomerUser, UUID> {

    // Find the customer association for a particular user
    Optional<CustomerUser> findByUser_Id(UUID userId);

    // Find all users associated with a particular customer
    List<CustomerUser> findByCustomer_Id(UUID customerId);

    // Check whether a user already has a customer association
    boolean existsByUser_Id(UUID userId);

    // Check whether a customer-user association exists
    boolean existsByCustomer_IdAndUser_Id(
            UUID customerId,
            UUID userId
    );
    
    Optional<CustomerUser> findByUser_Username(String username);
}