package com.declanhurneytransport.customeruser.controller;

import java.util.UUID;

import com.declanhurneytransport.authentication.dto.RegisterResponse;
import com.declanhurneytransport.authentication.service.AuthenticationService;
import com.declanhurneytransport.customeruser.dto.CustomerUserCreateRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.declanhurneytransport.customeruser.dto.CustomerUserResponse;

@RestController
@RequestMapping("/api/customers/{customerId}/users")
public class CustomerUserController {

    private final AuthenticationService authenticationService;

    public CustomerUserController(
            AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Create an additional login account for an existing customer.
     * ADMIN access only.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RegisterResponse> createCustomerUser(
            @PathVariable UUID customerId,
            @Valid @RequestBody CustomerUserCreateRequest request) {

        RegisterResponse response =
                authenticationService.registerAdditionalCustomerUser(
                        customerId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    /**
     * Retrieve all login accounts associated with a customer.
     * ADMIN access only.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CustomerUserResponse>> getCustomerUsers(
            @PathVariable UUID customerId) {

        List<CustomerUserResponse> users =
                authenticationService.getCustomerUsers(customerId);

        return ResponseEntity.ok(users);
    }
}
